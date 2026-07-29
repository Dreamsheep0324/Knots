package com.tang.prm.feature.reflect.footprints

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.FootprintItem
import com.tang.prm.domain.util.filterBy
import com.tang.prm.domain.usecase.FootprintAggregationUseCase
import com.tang.prm.ui.common.SearchStateManager
import com.tang.prm.ui.common.SearchState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@Immutable
data class FootprintsDataState(
    val footprints: List<FootprintItem> = emptyList(),
    val eventTypes: List<CustomType> = emptyList(),
    val totalFootprintCount: Int = 0,
    val totalCityCount: Int = 0,
    val totalContactCount: Int = 0,
    val availableYears: List<Int> = emptyList(),
    val totalFootprintsByYear: Map<Int, Int> = emptyMap()
)

@Immutable
data class FootprintsFilterState(
    val selectedYear: Int? = null,
    val isTimelineView: Boolean = true,
    val searchQuery: String = ""
)

@Immutable
data class FootprintsUiState(
    val data: FootprintsDataState = FootprintsDataState(),
    val filter: FootprintsFilterState = FootprintsFilterState(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class FootprintsViewModel @Inject constructor(
    private val footprintAggregationUseCase: FootprintAggregationUseCase
) : ViewModel() {

    private val _selectedYear = MutableStateFlow<Int?>(null)
    private val _isTimelineView = MutableStateFlow(true)
    private val searchManager = SearchStateManager()
    val searchState: StateFlow<SearchState> = searchManager.state

    private val filterState = combine(
        _selectedYear,
        _isTimelineView,
        searchManager.state
            .map { it.query }
            .debounce { query -> if (query.isBlank()) 0L else DEBOUNCE_MS }
    ) { selectedYear, isTimelineView, searchQuery ->
        FootprintsFilterState(selectedYear, isTimelineView, searchQuery)
    }

    val uiState: StateFlow<FootprintsUiState> = combine(
        footprintAggregationUseCase(),
        filterState
    ) { aggregate, filter ->
        val filtered = aggregate.footprints
            .filterBy(selectedYear = filter.selectedYear)
            .filterByQuery(filter.searchQuery)
        val totalContactCount = aggregate.footprints.mapNotNull { it.contactId }.distinct().size

        FootprintsUiState(
            data = FootprintsDataState(
                footprints = filtered,
                eventTypes = aggregate.eventTypes,
                totalFootprintCount = aggregate.footprints.size,
                totalCityCount = aggregate.stats.totalCityCount,
                totalContactCount = totalContactCount,
                availableYears = aggregate.stats.availableYears,
                totalFootprintsByYear = aggregate.stats.totalFootprintsByYear
            ),
            filter = filter,
            isLoading = false
        )
    }
        .catch { emit(FootprintsUiState(isLoading = false, error = it.message ?: "加载失败")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FootprintsUiState())

    fun toggleView() {
        _isTimelineView.value = !_isTimelineView.value
    }

    fun selectYear(year: Int?) {
        _selectedYear.value = year
    }

    fun onSearchQueryChange(query: String) = searchManager.onQueryChange(query)

    private fun List<FootprintItem>.filterByQuery(query: String): List<FootprintItem> {
        if (query.isBlank()) return this
        return filter {
            it.location.contains(query, ignoreCase = true) ||
                it.eventTitle.contains(query, ignoreCase = true)
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 300L
    }
}
