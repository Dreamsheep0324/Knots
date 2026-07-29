package com.tang.prm.feature.reflect.thoughts

import android.database.sqlite.SQLiteException
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.model.Thought
import com.tang.prm.domain.model.ThoughtType
import com.tang.prm.domain.usecase.ContactThoughts
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.ObserveFavoritesUseCase
import com.tang.prm.domain.usecase.GamificationState
import com.tang.prm.domain.usecase.ThoughtListUseCase
import com.tang.prm.domain.usecase.ThoughtWriteUseCase
import com.tang.prm.ui.common.SearchStateManager
import com.tang.prm.ui.common.SearchState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@Immutable
data class ThoughtsDataState(
    val allThoughts: List<Thought> = emptyList(),
    val allThoughtsMap: Map<Long, Thought> = emptyMap(),
    val contacts: List<Contact> = emptyList(),
    val contactMap: Map<Long, Contact> = emptyMap(),
    val contactThoughts: List<ContactThoughts> = emptyList(),
    val todoThoughts: List<Thought> = emptyList(),
    val filteredThoughts: List<Thought> = emptyList(),
    val selectedFilter: String = "all",
    val selectedContactId: Long? = null,
    val favoriteIds: Set<Long> = emptySet()
)

@Immutable
data class ThoughtsDialogState(
    val showDialog: Boolean = false,
    val editingThought: Thought? = null,
    val dialogType: ThoughtType = ThoughtType.MURMUR
)

@Immutable
data class ThoughtsUiState(
    val data: ThoughtsDataState = ThoughtsDataState(),
    val dialog: ThoughtsDialogState = ThoughtsDialogState(),
    val gamification: GamificationState? = null,
    val error: String? = null
)

private data class FilterState(
    val selectedFilter: String,
    val selectedContactId: Long?,
    val searchQuery: String = ""
)

/**
 * 一次性 UI 事件：写操作成功/失败通知。
 *
 * 使用 [Channel] + [receiveAsFlow] 保证订阅前发射的消息不丢失，
 * 同时避免 Snackbar 事件被 StateFlow 缓存导致旋转屏后重复显示。
 * 与 :feature:events / :feature:chat 的 Channel 模式对齐。
 */
internal sealed interface ThoughtsEvent {
    data object Saved : ThoughtsEvent
    data object SaveFailed : ThoughtsEvent
    data object Deleted : ThoughtsEvent
    data object DeleteFailed : ThoughtsEvent
    data object FavoriteToggleFailed : ThoughtsEvent
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class ThoughtsViewModel @Inject constructor(
    private val thoughtWriteUseCase: ThoughtWriteUseCase,
    private val favoriteToggleUseCase: FavoriteToggleUseCase,
    private val observeFavoritesUseCase: ObserveFavoritesUseCase,
    private val thoughtListUseCase: ThoughtListUseCase
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("all")
    private val _selectedContactId = MutableStateFlow<Long?>(null)
    private val _showDialog = MutableStateFlow(false)
    private val _editingThought = MutableStateFlow<Thought?>(null)
    private val _dialogType = MutableStateFlow(ThoughtType.MURMUR)
    private val _favoriteIds = MutableStateFlow<Set<Long>>(emptySet())

    private val searchManager = SearchStateManager()
    val searchState: StateFlow<SearchState> = searchManager.state

    private val _events = Channel<ThoughtsEvent>(Channel.BUFFERED)
    internal val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeFavoritesUseCase.getFavoriteIds(SourceTypes.THOUGHT).collect { ids ->
                _favoriteIds.value = ids
            }
        }
    }

    private val filterState = combine(
        _selectedFilter,
        _selectedContactId,
        searchManager.state
            .map { it.query }
            .debounce { query -> if (query.isBlank()) 0L else DEBOUNCE_MS }
    ) { selectedFilter, selectedContactId, searchQuery ->
        FilterState(selectedFilter, selectedContactId, searchQuery)
    }

    // 直接复用公共 ThoughtsDialogState，不再维护私有 DialogState
    private val dialogState = combine(
        _showDialog,
        _editingThought,
        _dialogType
    ) { showDialog, editingThought, dialogType ->
        ThoughtsDialogState(showDialog, editingThought, dialogType)
    }

    private val thoughtListState = filterState.flatMapLatest { filter ->
        thoughtListUseCase(
            selectedFilter = filter.selectedFilter,
            selectedContactId = filter.selectedContactId,
            searchQuery = filter.searchQuery
        )
    }

    val uiState = combine(
        thoughtListState,
        filterState,
        dialogState,
        _favoriteIds
    ) { listState, filter, dialog, favIds ->
        ThoughtsUiState(
            data = ThoughtsDataState(
                allThoughts = listState.allThoughts,
                allThoughtsMap = listState.allThoughts.associateBy { it.id },
                contacts = listState.contacts,
                contactMap = listState.contactMap,
                contactThoughts = listState.contactThoughts,
                todoThoughts = listState.todoThoughts,
                filteredThoughts = listState.filteredThoughts,
                selectedFilter = filter.selectedFilter,
                selectedContactId = filter.selectedContactId,
                favoriteIds = favIds
            ),
            dialog = dialog,
            gamification = listState.gamification
        )
    }
        .catch { emit(ThoughtsUiState(error = it.message ?: "加载失败")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThoughtsUiState())

    fun thoughtExp(thought: Thought): Int = thoughtListUseCase.thoughtExp(thought)

    fun onFilterSelected(filter: String) {
        _selectedFilter.value = filter
        _selectedContactId.value = null
    }

    fun onSearchQueryChange(query: String) = searchManager.onQueryChange(query)

    fun onContactFilterSelected(contactId: Long?) {
        if (_selectedContactId.value == contactId) {
            _selectedContactId.value = null
        } else {
            _selectedContactId.value = contactId
        }
    }

    fun showAddDialog(type: ThoughtType) {
        _dialogType.value = type
        _editingThought.value = null
        _showDialog.value = true
    }

    fun showEditDialog(thought: Thought) {
        _dialogType.value = thought.type
        _editingThought.value = thought
        _showDialog.value = true
    }

    fun dismissDialog() {
        _showDialog.value = false
        _editingThought.value = null
    }

    fun insertThought(
        content: String,
        type: ThoughtType,
        contactId: Long? = null,
        isPrivate: Boolean = false,
        isTodo: Boolean = false,
        dueDate: Long? = null
    ) {
        viewModelScope.launch {
            try {
                val thought = Thought(
                    content = content,
                    type = type,
                    contactId = contactId,
                    isPrivate = isPrivate,
                    isTodo = isTodo,
                    dueDate = dueDate
                )
                thoughtWriteUseCase.insert(thought)
                _events.send(ThoughtsEvent.Saved)
                dismissDialog()
            } catch (e: IOException) {
                _events.send(ThoughtsEvent.SaveFailed)
            } catch (e: SQLiteException) {
                _events.send(ThoughtsEvent.SaveFailed)
            }
        }
    }

    fun updateThought(thought: Thought) {
        viewModelScope.launch {
            try {
                thoughtWriteUseCase.update(thought)
                _events.send(ThoughtsEvent.Saved)
                dismissDialog()
            } catch (e: IOException) {
                _events.send(ThoughtsEvent.SaveFailed)
            } catch (e: SQLiteException) {
                _events.send(ThoughtsEvent.SaveFailed)
            }
        }
    }

    fun deleteThought(id: Long) {
        viewModelScope.launch {
            try {
                thoughtWriteUseCase.delete(id)
                _events.send(ThoughtsEvent.Deleted)
            } catch (e: IOException) {
                _events.send(ThoughtsEvent.DeleteFailed)
            } catch (e: SQLiteException) {
                _events.send(ThoughtsEvent.DeleteFailed)
            }
        }
    }

    fun toggleTodoDone(thought: Thought) {
        viewModelScope.launch {
            try {
                thoughtWriteUseCase.toggleDone(thought)
            } catch (e: IOException) {
                _events.send(ThoughtsEvent.SaveFailed)
            } catch (e: SQLiteException) {
                _events.send(ThoughtsEvent.SaveFailed)
            }
        }
    }

    /**
     * 切换想法收藏状态（乐观更新 + 失败回滚）。
     *
     * 与 [com.tang.prm.feature.reflect.album.PhotoAlbumViewModel.toggleFavorite] 行为对齐：
     * 先立即翻转 [_favoriteIds] 使 UI 即时响应，写库失败时回滚到 [previousIds]。
     */
    fun toggleFavorite(thoughtId: Long, content: String) {
        val previousIds = _favoriteIds.value
        val wasFavorite = thoughtId in previousIds
        _favoriteIds.value = if (wasFavorite) previousIds - thoughtId else previousIds + thoughtId
        viewModelScope.launch {
            try {
                if (wasFavorite) {
                    favoriteToggleUseCase.deleteFavoriteBySource(SourceTypes.THOUGHT, thoughtId)
                } else {
                    favoriteToggleUseCase(
                        type = SourceTypes.THOUGHT,
                        sourceId = thoughtId,
                        title = content.take(50),
                        description = content
                    )
                }
            } catch (e: IOException) {
                _favoriteIds.value = previousIds
                _events.send(ThoughtsEvent.FavoriteToggleFailed)
            } catch (e: SQLiteException) {
                _favoriteIds.value = previousIds
                _events.send(ThoughtsEvent.FavoriteToggleFailed)
            }
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 300L
    }
}
