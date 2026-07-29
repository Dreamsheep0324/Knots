package com.tang.prm.feature.remember.anniversary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.repository.AnniversaryRepository
import com.tang.prm.domain.usecase.GetAnniversaryDisplayUseCase
import com.tang.prm.ui.common.SearchState
import com.tang.prm.ui.common.SearchStateManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AnniversariesDataState(
    val allAnniversaries: List<Anniversary> = emptyList(),
    val filteredAllAnniversaries: List<Anniversary> = emptyList(),
    val upcomingAnniversaries: List<Anniversary> = emptyList(),
    val pastAnniversaries: List<Anniversary> = emptyList(),
    val selectedTab: Int = 0,
    val displayList: List<Anniversary> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class AnniversariesViewModel @Inject constructor(
    private val anniversaryRepository: AnniversaryRepository,
    private val getAnniversaryDisplayUseCase: GetAnniversaryDisplayUseCase
) : ViewModel() {

    private val searchManager = SearchStateManager()
    val searchState: StateFlow<SearchState> = searchManager.state

    private val _selectedTab = MutableStateFlow(0)

    companion object {
        private const val DEBOUNCE_MS = 300L
    }

    val uiState: StateFlow<AnniversariesDataState> = combine(
        anniversaryRepository.getAllAnniversaries()
            .map { allList ->
                getAnniversaryDisplayUseCase.categorizeAnniversaries(allList)
            },
        _selectedTab,
        searchManager.state
            .map { it.query }
            .debounce { query -> if (query.isBlank()) 0L else DEBOUNCE_MS }
    ) { categorized, tab, query ->
        val source = when (tab) {
            1 -> categorized.upcoming
            2 -> categorized.past
            else -> categorized.all
        }
        val filteredAll = if (query.isNotBlank()) {
            categorized.all.filter { anniversary ->
                anniversary.name.contains(query, ignoreCase = true) ||
                    anniversary.contactName?.contains(query, ignoreCase = true) == true
            }
        } else {
            categorized.all
        }
        val filtered = if (query.isNotBlank()) {
            source.filter { anniversary ->
                anniversary.name.contains(query, ignoreCase = true) ||
                    anniversary.contactName?.contains(query, ignoreCase = true) == true
            }
        } else {
            source
        }
        // Q-5 修复：原 sortedBy calculateDaysInfo(date).daysUntil 与 UseCase 语义冲突
        // （calculateDaysInfo 把已过期日期滚动到次年，导致排序错乱）。
        // 现与 GetAnniversaryDisplayUseCase.categorizeAnniversaries 保持一致：
        // - past Tab：按 effectiveDate 降序（最近的过期在前）
        // - all / upcoming Tab：按 effectiveDate 升序（最近的将到来在前）
        val displayList = when (tab) {
            2 -> filtered.sortedByDescending { it.effectiveDate() }
            else -> filtered.sortedBy { it.effectiveDate() }
        }
        AnniversariesDataState(
            allAnniversaries = categorized.all,
            filteredAllAnniversaries = filteredAll,
            upcomingAnniversaries = categorized.upcoming,
            pastAnniversaries = categorized.past,
            selectedTab = tab,
            displayList = displayList,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnniversariesDataState())

    fun onSearchQueryChange(query: String) = searchManager.onQueryChange(query)

    fun onTabSelected(tab: Int) {
        _selectedTab.value = tab
    }
}
