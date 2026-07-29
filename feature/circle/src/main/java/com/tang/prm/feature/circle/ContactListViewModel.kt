package com.tang.prm.feature.circle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Circle
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.usecase.CircleManageUseCase
import com.tang.prm.domain.usecase.CircleSortMode
import com.tang.prm.domain.usecase.ContactListAggregationUseCase
import com.tang.prm.ui.common.SearchState
import com.tang.prm.ui.common.SearchStateManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HologramCircle(
    val circle: Circle,
    val members: List<Contact> = emptyList(),
    val selectedMemberId: Long? = null
)

data class ContactListDataState(
    val circles: List<HologramCircle> = emptyList(),
    val contacts: List<Contact> = emptyList(),
    val sortedCircles: List<HologramCircle> = emptyList(),
    val isLoading: Boolean = false,
    val sortMode: CircleSortMode = CircleSortMode.DEFAULT
)

data class AddMemberDialogState(
    val circleId: Long,
    val availableContacts: List<Contact>
)

data class ContactListDialogState(
    val showCreate: Boolean = false,
    val showEdit: Circle? = null,
    val showAddMember: AddMemberDialogState? = null,
    val showDeleteConfirm: Long? = null
)

/**
 * 卡片相关 UI 状态：展开的 circle、翻转的卡片、选中的 circle/contact。
 * 合并为单一数据类以避免 combine 嵌套与类型不安全的 Array 转型。
 */
data class CardState(
    val expandedCircleId: Long? = null,
    val flippedCardId: Long? = null,
    val selectedCircleId: Long? = null,
    val selectedContactId: Long? = null
)

data class ContactListUiState(
    val data: ContactListDataState = ContactListDataState(),
    val dialog: ContactListDialogState = ContactListDialogState(),
    val card: CardState = CardState()
) {
    val expandedCircleId: Long? get() = card.expandedCircleId
    val flippedCardId: Long? get() = card.flippedCardId
    val selectedCircleId: Long? get() = card.selectedCircleId
    val selectedContactId: Long? get() = card.selectedContactId
}

@HiltViewModel
class ContactListViewModel @Inject constructor(
    private val aggregationUseCase: ContactListAggregationUseCase,
    private val circleManageUseCase: CircleManageUseCase
) : ViewModel() {

    private val searchManager = SearchStateManager()
    val searchState: StateFlow<SearchState> = searchManager.state

    private val _sortMode = MutableStateFlow(CircleSortMode.DEFAULT)
    private val _dialogState = MutableStateFlow(ContactListDialogState())
    private val _cardState = MutableStateFlow(CardState())

    @OptIn(FlowPreview::class)
    val uiState: StateFlow<ContactListUiState> = combine(
        aggregationUseCase(),
        searchManager.debouncedQuery,
        _sortMode,
        _dialogState,
        _cardState
    ) { aggregate, query, sortMode, dialog, card ->
        val hologramCircles = aggregate.circles.map { cwm ->
            val selectedMemberId = if (cwm.circle.id == card.selectedCircleId) card.selectedContactId else null
            HologramCircle(
                circle = cwm.circle,
                members = cwm.members,
                selectedMemberId = selectedMemberId
            )
        }
        val filteredCircles = if (query.isBlank()) hologramCircles
            else hologramCircles.filter { hc ->
                hc.circle.name.contains(query, ignoreCase = true) ||
                hc.members.any { it.name.contains(query, ignoreCase = true) }
            }
        val sortedCircles = aggregationUseCase.getSortedBy(
            filteredCircles, sortMode
        ) { it.members }
        ContactListUiState(
            data = ContactListDataState(
                circles = hologramCircles,
                contacts = aggregate.contacts,
                sortedCircles = sortedCircles,
                isLoading = false,
                sortMode = sortMode
            ),
            dialog = dialog,
            card = card
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ContactListUiState(data = ContactListDataState(isLoading = true))
    )

    fun toggleCircleExpand(circleId: Long) {
        val newExpandedId = if (_cardState.value.expandedCircleId == circleId) null else circleId
        _cardState.value = CardState(expandedCircleId = newExpandedId)
    }

    fun toggleCardFlip(contactId: Long) {
        _cardState.update { current ->
            current.copy(flippedCardId = if (current.flippedCardId == contactId) null else contactId)
        }
    }

    fun selectMember(circleId: Long, contactId: Long?) {
        _cardState.update { current ->
            current.copy(
                flippedCardId = null,
                selectedCircleId = if (contactId == null) null else circleId,
                selectedContactId = contactId
            )
        }
    }

    fun toggleSearch() = searchManager.toggleSearch()

    fun onSearchQueryChange(query: String) = searchManager.onQueryChange(query)

    fun showCreateDialog() {
        _dialogState.update { it.copy(showCreate = true) }
    }

    fun hideCreateDialog() {
        _dialogState.update { it.copy(showCreate = false) }
    }

    fun showEditDialog(circle: Circle) {
        _dialogState.update { it.copy(showEdit = circle) }
    }

    fun hideEditDialog() {
        _dialogState.update { it.copy(showEdit = null) }
    }

    fun showAddMemberDialog(circleId: Long) {
        viewModelScope.launch {
            val current = uiState.value
            val circle = current.data.circles.find { it.circle.id == circleId } ?: return@launch
            val available = aggregationUseCase.getAvailableContacts(current.data.contacts, circle.circle)
            _dialogState.update { it.copy(showAddMember = AddMemberDialogState(circleId, available)) }
        }
    }

    fun hideAddMemberDialog() {
        _dialogState.update { it.copy(showAddMember = null) }
    }

    fun showDeleteConfirm(circleId: Long) {
        _dialogState.update { it.copy(showDeleteConfirm = circleId) }
    }

    fun hideDeleteConfirm() {
        _dialogState.update { it.copy(showDeleteConfirm = null) }
    }

    fun createCircle(name: String, description: String?, color: String, waveform: String) {
        viewModelScope.launch {
            circleManageUseCase.createCircle(name, description, color, waveform)
            hideCreateDialog()
        }
    }

    fun updateCircle(circle: Circle, name: String, description: String?, color: String, waveform: String) {
        viewModelScope.launch {
            circleManageUseCase.updateCircle(circle, name, description, color, waveform)
            hideEditDialog()
        }
    }

    fun deleteCircle(circleId: Long) {
        viewModelScope.launch {
            circleManageUseCase.deleteCircle(circleId)
            hideDeleteConfirm()
            if (_cardState.value.expandedCircleId == circleId) {
                _cardState.update { it.copy(expandedCircleId = null) }
            }
        }
    }

    fun addMemberToCircle(circleId: Long, contactId: Long) {
        viewModelScope.launch {
            val hc = uiState.value.data.circles.find { it.circle.id == circleId } ?: return@launch
            circleManageUseCase.addMemberToCircle(hc.circle, contactId)
            hideAddMemberDialog()
        }
    }

    fun removeMemberFromCircle(circleId: Long, contactId: Long) {
        viewModelScope.launch {
            val hc = uiState.value.data.circles.find { it.circle.id == circleId } ?: return@launch
            circleManageUseCase.removeMemberFromCircle(hc.circle, contactId)
        }
    }

    fun toggleSortMode() {
        _sortMode.value = when (_sortMode.value) {
            CircleSortMode.DEFAULT -> CircleSortMode.MEMBER_COUNT_DESC
            CircleSortMode.MEMBER_COUNT_DESC -> CircleSortMode.MEMBER_COUNT_ASC
            CircleSortMode.MEMBER_COUNT_ASC -> CircleSortMode.INTIMACY_DESC
            CircleSortMode.INTIMACY_DESC -> CircleSortMode.INTIMACY_ASC
            CircleSortMode.INTIMACY_ASC -> CircleSortMode.DEFAULT
        }
    }

}
