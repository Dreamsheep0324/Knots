package com.tang.prm.feature.chat

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.EventRepository
import com.tang.prm.domain.usecase.UpdateInteractionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddChatDataState(
    val selectedContact: Contact? = null,
    val title: String = "",
    val dialogueLines: List<DialogueLineInput> = emptyList(),
    val remarks: String? = null,
    val selectedDate: Long = System.currentTimeMillis(),
    val contacts: List<Contact> = emptyList(),
    val hasUnsavedChanges: Boolean = false,
    val isSaved: Boolean = false,
    val editingEventId: Long? = null,
    val pendingImageLineId: Long? = null
)
data class AddChatDialogState(
    val showContactPicker: Boolean = false
)
data class AddChatUiState(
    val data: AddChatDataState = AddChatDataState(),
    val dialog: AddChatDialogState = AddChatDialogState()
)

@HiltViewModel
class AddChatViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val contactRepository: ContactRepository,
    private val dialogueLineManager: DialogueLineManager,
    private val updateInteractionUseCase: UpdateInteractionUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val contactId: Long? = savedStateHandle.get<Long>("contactId")?.let { if (it == 0L) null else it }
    private val eventId: Long? = savedStateHandle.get<Long>("eventId")

    private val _dataState = MutableStateFlow(AddChatDataState())
    private val _dialogState = MutableStateFlow(AddChatDialogState())

    private companion object {
        const val TAG = "AddChatViewModel"
    }

    /**
     * 一次性 UI 消息（Snackbar）。使用 Channel + receiveAsFlow 保证订阅前发射的消息不丢失，
     * 同时避免 Snackbar 事件被 StateFlow 缓存导致旋转屏幕后重复显示。
     */
    private val _uiMessage = Channel<String>(Channel.BUFFERED)
    val uiMessage = _uiMessage.receiveAsFlow()

    val uiState: StateFlow<AddChatUiState> = combine(
        _dataState,
        _dialogState
    ) { data, dialog ->
        AddChatUiState(data = data, dialog = dialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AddChatUiState())

    init {
        loadContacts()
        if (eventId != null && eventId > 0) {
            loadEventForEdit(eventId)
        } else if (contactId != null && contactId > 0) {
            loadContact(contactId)
        }
    }

    private fun loadContacts() {
        viewModelScope.launch {
            contactRepository.getAllContacts().collectLatest { contacts ->
                _dataState.update { it.copy(contacts = contacts) }
            }
        }
    }

    private fun loadContact(id: Long) {
        viewModelScope.launch {
            contactRepository.getContactById(id).first()?.let { contact ->
                _dataState.update { it.copy(selectedContact = contact) }
            }
        }
    }

    private fun loadEventForEdit(id: Long) {
        viewModelScope.launch {
            // 编辑表单使用 .first() 一次性加载是合理模式：用户进入编辑界面后，外部数据变化不应覆盖用户编辑（#12）
            // 此处记录日志便于排查加载失败/数据不一致问题
            Log.d(TAG, "loadEventForEdit: 开始加载 eventId=$id")
            eventRepository.getEventById(id).first()?.let { event ->
                val contact = event.participants.firstOrNull()
                val parsedLines = dialogueLineManager.parseDescriptionToLines(event.description, contact?.name)
                Log.d(TAG, "loadEventForEdit: 加载成功，对话行数=${parsedLines.size}")
                _dataState.update {
                    it.copy(
                        editingEventId = id,
                        selectedContact = contact,
                        title = event.title,
                        dialogueLines = parsedLines,
                        remarks = event.remarks,
                        selectedDate = event.time
                    )
                }
            } ?: run {
                Log.w(TAG, "loadEventForEdit: eventId=$id 对应事件不存在")
            }
        }
    }

    fun selectContact(contact: Contact) {
        _dataState.update { it.copy(selectedContact = contact, hasUnsavedChanges = true) }
        _dialogState.update { it.copy(showContactPicker = false) }
    }

    fun showContactPicker() {
        _dialogState.update { it.copy(showContactPicker = true) }
    }

    fun hideContactPicker() {
        _dialogState.update { it.copy(showContactPicker = false) }
    }

    fun updateTitle(value: String) {
        _dataState.update { it.copy(title = value, hasUnsavedChanges = true) }
    }

    fun updateRemarks(value: String) {
        _dataState.update { it.copy(remarks = value.ifBlank { null }, hasUnsavedChanges = true) }
    }

    fun updateDate(dateMillis: Long) {
        _dataState.update { it.copy(selectedDate = dateMillis, hasUnsavedChanges = true) }
    }

    fun addDialogueLine(isMe: Boolean) {
        val speaker = if (isMe) "我" else "对方"
        _dataState.update { it.copy(dialogueLines = dialogueLineManager.addLine(it.dialogueLines, speaker), hasUnsavedChanges = true) }
    }

    fun updateDialogueLine(lineId: Long, content: String) {
        _dataState.update { state ->
            state.copy(dialogueLines = dialogueLineManager.updateLine(state.dialogueLines, lineId, content), hasUnsavedChanges = true)
        }
    }

    fun updateDialogueLineImage(lineId: Long, imageUri: String?) {
        _dataState.update { state ->
            state.copy(dialogueLines = dialogueLineManager.updateLineImage(state.dialogueLines, lineId, imageUri), hasUnsavedChanges = true)
        }
    }

    fun requestImageForLine(lineId: Long) {
        _dataState.update { it.copy(pendingImageLineId = lineId) }
    }

    fun onImagePicked(uri: String) {
        val lineId = _dataState.value.pendingImageLineId ?: return
        _dataState.update { state ->
            state.copy(
                pendingImageLineId = null,
                dialogueLines = dialogueLineManager.updateLineImage(state.dialogueLines, lineId, uri),
                hasUnsavedChanges = true
            )
        }
    }

    fun cancelImageRequest() {
        _dataState.update { it.copy(pendingImageLineId = null) }
    }

    fun toggleDialogueSpeaker(lineId: Long) {
        _dataState.update { state ->
            state.copy(dialogueLines = dialogueLineManager.toggleSpeaker(state.dialogueLines, lineId), hasUnsavedChanges = true)
        }
    }

    fun removeDialogueLine(lineId: Long) {
        _dataState.update { state ->
            state.copy(dialogueLines = dialogueLineManager.removeLine(state.dialogueLines, lineId), hasUnsavedChanges = true)
        }
    }

    fun moveDialogueLine(lineId: Long, direction: Int) {
        _dataState.update { state ->
            val lines = state.dialogueLines
            val index = lines.indexOfFirst { it.id == lineId }
            if (index < 0) return@update state
            // 边界检查由 DialogueLineManager.moveLine 统一处理（#19 去重复）
            val newIndex = (index + direction).coerceIn(0, lines.lastIndex)
            state.copy(dialogueLines = dialogueLineManager.moveLine(lines, index, newIndex), hasUnsavedChanges = true)
        }
    }

    fun saveChat() {
        viewModelScope.launch {
            val state = _dataState.value
            val contact = state.selectedContact ?: return@launch
            val description = dialogueLineManager.buildDescription(state.dialogueLines, contact.name).ifBlank { null }
            val imageUris = state.dialogueLines.mapNotNull { it.imageUri }

            try {
                if (state.editingEventId != null) {
                    // 使用现成的事务化 API：单一事务内更新 Event + participants 关联表，
                    // 替代此前 updateEvent + deleteEventParticipant + insertEventParticipant 三步非原子操作
                    val existingEvent = eventRepository.getEventById(state.editingEventId).first()
                        ?: run {
                            _uiMessage.send("原对话已不存在，无法保存")
                            return@launch
                        }
                    val event = existingEvent.copy(
                        title = state.title.ifBlank { "与${contact.name}的对话" },
                        description = description,
                        photos = imageUris,
                        remarks = state.remarks,
                        time = state.selectedDate,
                        participants = listOf(contact)
                    )
                    eventRepository.updateEventWithParticipants(event, listOf(contact.id))
                } else {
                    val event = Event(
                        type = EventType.CONVERSATION,
                        title = state.title.ifBlank { "与${contact.name}的对话" },
                        description = description,
                        photos = imageUris,
                        remarks = state.remarks,
                        time = state.selectedDate,
                        participants = listOf(contact)
                    )

                    eventRepository.insertEventWithParticipants(event, listOf(contact.id))

                    updateInteractionUseCase(
                        contact.id,
                        contact.intimacyScore,
                        state.selectedDate
                    )
                }

                _dataState.update { it.copy(isSaved = true) }
            } catch (e: Exception) {
                Log.e(TAG, "saveChat: 保存失败 editingEventId=${state.editingEventId}", e)
                _uiMessage.send("保存失败，请稍后重试")
            }
        }
    }
}
