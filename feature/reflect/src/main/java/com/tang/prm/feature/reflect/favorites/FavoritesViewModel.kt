package com.tang.prm.feature.reflect.favorites

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Favorite
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.usecase.ObserveFavoritesUseCase
import com.tang.prm.ui.common.SearchStateManager
import com.tang.prm.ui.common.SearchState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@Immutable
data class FavoritesDataState(
    val favorites: List<Favorite> = emptyList(),
    val isLoading: Boolean = true
)

@Immutable
data class FavoritesFilterState(
    val selectedFilter: Int = 0,
    val searchQuery: String = ""
)

@Immutable
data class FavoritesUiState(
    val data: FavoritesDataState = FavoritesDataState(),
    val filter: FavoritesFilterState = FavoritesFilterState(),
    val error: String? = null
)

/** 收藏过滤选项：[label] 为 UI 显示文案，[code] 为对应 sourceType（null 表示"全部"）。 */
@Immutable
internal data class FavoriteFilterOption(
    val label: String,
    val code: String?
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val observeFavoritesUseCase: ObserveFavoritesUseCase
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(0)
    private val filterOptions = listOf(FavoriteFilterOption(AppStrings.Tabs.ALL, null)) +
        FavoriteType.entries.map { FavoriteFilterOption(it.filterLabel, it.code) }
    val filterLabels: List<String> get() = filterOptions.map { it.label }

    private val searchManager = SearchStateManager()
    val searchState: StateFlow<SearchState> = searchManager.state

    private val filterState = combine(
        _selectedFilter,
        searchManager.state
            .map { it.query }
            .debounce { query -> if (query.isBlank()) 0L else DEBOUNCE_MS }
    ) { selectedFilter, searchQuery ->
        FavoritesFilterState(selectedFilter, searchQuery)
    }

    val uiState: StateFlow<FavoritesUiState> = filterState
        .flatMapLatest { filter ->
            val sourceType = filterOptions.getOrNull(filter.selectedFilter)?.code
            observeFavoritesUseCase(sourceType).map { favorites ->
                val filtered = if (filter.searchQuery.isBlank()) favorites
                else favorites.filter { it.title.contains(filter.searchQuery, ignoreCase = true) }
                FavoritesUiState(
                    data = FavoritesDataState(favorites = filtered, isLoading = false),
                    filter = filter
                )
            }
        }
        .catch { emit(FavoritesUiState(data = FavoritesDataState(isLoading = false), error = it.message ?: "加载失败")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FavoritesUiState())

    fun setFilter(index: Int) {
        _selectedFilter.value = index
    }

    fun onSearchQueryChange(query: String) = searchManager.onQueryChange(query)

    companion object {
        private const val DEBOUNCE_MS = 300L
    }
}
