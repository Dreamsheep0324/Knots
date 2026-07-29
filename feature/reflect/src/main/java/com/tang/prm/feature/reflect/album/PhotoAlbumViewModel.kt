package com.tang.prm.feature.reflect.album

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.database.sqlite.SQLiteException
import com.tang.prm.domain.model.AlbumPhoto
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.ObserveFavoritesUseCase
import com.tang.prm.domain.util.filterBy
import com.tang.prm.domain.usecase.PhotoAlbumAggregationUseCase
import com.tang.prm.domain.usecase.PhotoAlbumAggregateData
import com.tang.prm.ui.common.SearchStateManager
import com.tang.prm.ui.common.SearchState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@Immutable
data class PhotoAlbumDataState(
    val photos: List<AlbumPhoto> = emptyList(),
    val allContacts: List<Contact> = emptyList(),
    val totalPhotoCount: Int = 0,
    val totalContactCount: Int = 0,
    val totalLocationCount: Int = 0,
    val favoritePhotoIds: Set<Long> = emptySet(),
    val isLoading: Boolean = true
)

@Immutable
data class PhotoAlbumFilterState(
    val selectedContactId: Long? = null,
    val filterSourceType: String? = null,
    val searchQuery: String = ""
)

@Immutable
data class PhotoAlbumUiState(
    val data: PhotoAlbumDataState = PhotoAlbumDataState(),
    val filter: PhotoAlbumFilterState = PhotoAlbumFilterState(),
    val error: String? = null
)

/**
 * 一次性 UI 事件：写操作失败通知。
 *
 * 使用 [Channel] + [receiveAsFlow] 保证订阅前发射的消息不丢失，
 * 与 :feature:reflect/thoughts 的 ThoughtsEvent 模式对齐。
 */
internal sealed interface PhotoAlbumEvent {
    data object FavoriteToggleFailed : PhotoAlbumEvent
}

@OptIn(FlowPreview::class)
@HiltViewModel
class PhotoAlbumViewModel @Inject constructor(
    private val photoAlbumAggregationUseCase: PhotoAlbumAggregationUseCase,
    private val favoriteToggleUseCase: FavoriteToggleUseCase,
    private val observeFavoritesUseCase: ObserveFavoritesUseCase
) : ViewModel() {

    private val _selectedContactId = MutableStateFlow<Long?>(null)
    private val _filterSourceType = MutableStateFlow<String?>(null)
    private val _favoritePhotoIds = MutableStateFlow<Set<Long>>(emptySet())
    private val searchManager = SearchStateManager()
    val searchState: StateFlow<SearchState> = searchManager.state

    private val _events = Channel<PhotoAlbumEvent>(Channel.BUFFERED)
    internal val events = _events.receiveAsFlow()

    private val aggregateData = photoAlbumAggregationUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PhotoAlbumAggregateData(emptyList(), emptyList()))

    init {
        viewModelScope.launch {
            observeFavoritesUseCase.getFavoriteIds(SourceTypes.PHOTO).collect { ids ->
                _favoritePhotoIds.value = ids
            }
        }
    }

    private val filterState = combine(
        _selectedContactId,
        _filterSourceType,
        searchManager.state
            .map { it.query }
            .debounce { query -> if (query.isBlank()) 0L else DEBOUNCE_MS }
    ) { selectedContactId, filterSourceType, searchQuery ->
        PhotoAlbumFilterState(selectedContactId, filterSourceType, searchQuery)
    }

    val uiState: StateFlow<PhotoAlbumUiState> = combine(
        aggregateData,
        _favoritePhotoIds,
        filterState
    ) { data, favoritePhotoIds, filter ->
        val totalPhotoCount = data.allPhotos.size
        val totalContactCount = data.allPhotos.mapNotNull { it.contactId }.distinct().size
        val totalLocationCount = data.allPhotos.mapNotNull { it.location }.distinct().size

        val filtered = data.allPhotos
            .filterBy(
                selectedContactId = filter.selectedContactId,
                filterSourceType = filter.filterSourceType
            )
            .filterByQuery(filter.searchQuery)

        PhotoAlbumUiState(
            data = PhotoAlbumDataState(
                photos = filtered,
                allContacts = data.contacts,
                totalPhotoCount = totalPhotoCount,
                totalContactCount = totalContactCount,
                totalLocationCount = totalLocationCount,
                favoritePhotoIds = favoritePhotoIds,
                isLoading = false
            ),
            filter = filter
        )
    }
        .catch { emit(PhotoAlbumUiState(data = PhotoAlbumDataState(isLoading = false), error = it.message ?: "加载失败")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PhotoAlbumUiState())

    fun filterByContact(contactId: Long?) {
        _selectedContactId.value = contactId
    }

    fun filterBySourceType(sourceType: String?) {
        _filterSourceType.value = sourceType
    }

    fun clearFilters() {
        _selectedContactId.value = null
        _filterSourceType.value = null
    }

    fun onSearchQueryChange(query: String) = searchManager.onQueryChange(query)

    fun toggleFavorite(photo: AlbumPhoto) {
        val photoId = photo.stableId
        val previousIds = _favoritePhotoIds.value
        val wasFavorite = photoId in previousIds
        val newIds = if (wasFavorite) previousIds - photoId else previousIds + photoId
        _favoritePhotoIds.value = newIds

        viewModelScope.launch {
            try {
                val sourceLabel = AlbumSourceKind.from(photo.sourceType).label
                if (wasFavorite) {
                    favoriteToggleUseCase.deleteFavoriteBySource(SourceTypes.PHOTO, photoId)
                } else {
                    favoriteToggleUseCase(
                        type = SourceTypes.PHOTO,
                        sourceId = photoId,
                        title = "图片 · ${photo.sourceTitle}",
                        description = "$sourceLabel · ${photo.sourceTitle}"
                    )
                }
            } catch (e: IOException) {
                _favoritePhotoIds.value = previousIds
                _events.send(PhotoAlbumEvent.FavoriteToggleFailed)
            } catch (e: SQLiteException) {
                _favoritePhotoIds.value = previousIds
                _events.send(PhotoAlbumEvent.FavoriteToggleFailed)
            }
        }
    }

    private fun List<AlbumPhoto>.filterByQuery(query: String): List<AlbumPhoto> {
        if (query.isBlank()) return this
        return filter {
            it.sourceTitle.contains(query, ignoreCase = true) ||
                it.contactName?.contains(query, ignoreCase = true) == true
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 300L
    }
}
