package com.tang.prm.feature.remember.anniversary

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.AnniversaryType
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.repository.AnniversaryRepository
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.CustomTypeRepository
import com.tang.prm.domain.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddAnniversaryViewModel @Inject constructor(
    private val anniversaryRepository: AnniversaryRepository,
    private val contactRepository: ContactRepository,
    private val customTypeRepository: CustomTypeRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val anniversaryId: Long = savedStateHandle.get<Long>("anniversaryId") ?: 0L

    private val _uiState = MutableStateFlow(AddAnniversaryUiState())
    val uiState: StateFlow<AddAnniversaryUiState> = _uiState.asStateFlow()

    init {
        loadContacts()
        loadAnniversaryTypes()
        if (anniversaryId != 0L) {
            loadAnniversary(anniversaryId)
        }
    }

    private fun loadContacts() {
        viewModelScope.launch {
            contactRepository.getAllContacts().collect { contacts ->
                _uiState.update { it.copy(contacts = contacts) }
            }
        }
    }

    /**
     * 订阅纪念日类型流，新建/删除类型后 UI 实时刷新。
     * 修复：原先用 `.first()` 只取一次，用户新建类型后必须退出再重进才能看到。
     */
    private fun loadAnniversaryTypes() {
        viewModelScope.launch {
            customTypeRepository.getTypesByCategory(CustomCategory.ANNIVERSARY_TYPE).collect { types ->
                _uiState.update { it.copy(anniversaryTypes = types) }
            }
        }
    }

    private fun loadAnniversary(id: Long) {
        viewModelScope.launch {
            val anniversary = anniversaryRepository.getAnniversaryById(id).first()
            anniversary?.let { ann ->
                val contactId = ann.contactId
                _uiState.update { state ->
                    state.copy(
                        id = ann.id,
                        name = ann.name,
                        contactId = if (contactId != null && contactId > 0) contactId else null,
                        contactName = ann.contactName,
                        selectedType = ann.type,
                        selectedIcon = ann.icon ?: "Cake",
                        date = ann.date,
                        dateText = DateUtils.formatDate(ann.date),
                        isRepeat = ann.isRepeat,
                        remarks = ann.remarks ?: "",
                        isEditing = true,
                        createdAt = ann.createdAt
                    )
                }
            }
        }
    }

    fun updateName(value: String) = _uiState.update { it.copy(name = value, hasUnsavedChanges = true) }
    fun updateContact(contact: Contact?) = _uiState.update {
        it.copy(contactId = contact?.id, contactName = contact?.name, hasUnsavedChanges = true)
    }
    fun updateSelectedType(value: AnniversaryType) = _uiState.update { it.copy(selectedType = value, hasUnsavedChanges = true) }
    fun updateTypeName(value: String) = _uiState.update { it.copy(typeName = value, hasUnsavedChanges = true) }
    fun updateSelectedIcon(value: String) = _uiState.update { it.copy(selectedIcon = value, hasUnsavedChanges = true) }
    fun updateDate(millis: Long) {
        val dateText = DateUtils.formatDate(millis)
        _uiState.update { it.copy(date = millis, dateText = dateText, hasUnsavedChanges = true) }
    }
    fun updateIsRepeat(value: Boolean) = _uiState.update { it.copy(isRepeat = value, hasUnsavedChanges = true) }
    fun updateRemarks(value: String) = _uiState.update { it.copy(remarks = value, hasUnsavedChanges = true) }

    fun addAnniversaryType(name: String) {
        viewModelScope.launch {
            val newType = CustomType(
                category = CustomCategory.ANNIVERSARY_TYPE,
                name = name,
                sortOrder = _uiState.value.anniversaryTypes.size
            )
            customTypeRepository.insertType(newType)
        }
    }

    fun deleteAnniversaryType(type: CustomType) {
        viewModelScope.launch {
            customTypeRepository.deleteTypeById(type.id)
        }
    }

    fun saveAnniversary() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.name.isBlank()) return@launch

            val anniversary = Anniversary(
                id = if (state.isEditing) state.id else 0,
                name = state.name,
                contactId = state.contactId,
                type = state.selectedType,
                date = state.date,
                isRepeat = state.isRepeat,
                reminderDays = Anniversary.DEFAULT_ANNIVERSARY_REMINDER_DAYS,
                remarks = state.remarks.ifBlank { null },
                contactName = state.contactName,
                icon = state.selectedIcon,
                createdAt = if (state.isEditing) state.createdAt else System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            if (state.isEditing) {
                anniversaryRepository.updateAnniversary(anniversary)
            } else {
                anniversaryRepository.insertAnniversary(anniversary)
            }

            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
