package com.tang.prm.feature.events

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.CustomTypeRepository
import com.tang.prm.domain.repository.EventRepository
import com.tang.prm.domain.usecase.ObserveEventReferenceDataUseCase
import com.tang.prm.domain.usecase.UpdateInteractionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.tang.prm.ui.theme.weatherIconDefs
import com.tang.prm.ui.theme.emotionIconDefs

@HiltViewModel
class AddEventViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val contactRepository: ContactRepository,
    private val customTypeRepository: CustomTypeRepository,
    private val updateInteractionUseCase: UpdateInteractionUseCase,
    private val observeReferenceDataUseCase: ObserveEventReferenceDataUseCase
) : ViewModel() {

    private val _dataState = MutableStateFlow(AddEventDataState())
    private val _dialogState = MutableStateFlow(AddEventDialogState())

    /**
     * 一次性 UI 消息（Snackbar）。使用 Channel + receiveAsFlow 保证订阅前发射的消息不丢失，
     * 同时避免 Snackbar 事件被 StateFlow 缓存导致旋转屏幕后重复显示。
     * 与 :feature:chat / :feature:profile 的 Channel 模式对齐。
     */
    private val _errorMessage = Channel<String>(Channel.BUFFERED)
    val errorMessage: Flow<String> = _errorMessage.receiveAsFlow()

    private var editingEventId: Long? = null

    val uiState: StateFlow<AddEventUiState> = combine(
        _dataState,
        _dialogState
    ) { data, dialog ->
        AddEventUiState(data = data, dialog = dialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AddEventUiState())

    init { loadReferenceData() }

    /**
     * 订阅参照数据流，确保新建/删除标签后 UI 实时刷新。
     *
     * 修复：原先用 `.first()` 只取一次数据，导致用户新建自定义类型后必须退出界面再重进才能看到，
     * 改为 `.collect` 持续订阅，DB 变化会自动通过 Room Flow → UseCase combine → StateFlow 链路刷新。
     * seed 默认情绪/天气用单独的挂起函数，仅执行一次，避免每次 Flow 发射都重复 seed。
     */
    private fun loadReferenceData() {
        viewModelScope.launch {
            var defaultsSeeded = false
            observeReferenceDataUseCase.invoke().collect { data ->
                if (!defaultsSeeded) {
                    if (data.emotions.isEmpty()) seedDefaultEmotions()
                    if (data.weathers.isEmpty()) seedDefaultWeathers()
                    defaultsSeeded = true
                }
                _dataState.update {
                    it.copy(
                        availableContacts = data.contacts,
                        eventTypes = data.eventTypes,
                        emotions = data.emotions,
                        weathers = data.weathers
                    )
                }
            }
        }
    }

    private suspend fun seedDefaultWeathers() {
        if (customTypeRepository.getTypeCountByCategory(CustomCategory.WEATHER) > 0) return
        customTypeRepository.insertTypes(weatherIconDefs.mapIndexed { index, def ->
            CustomType(category = CustomCategory.WEATHER, name = def.name, color = def.color, sortOrder = index)
        })
    }

    private suspend fun seedDefaultEmotions() {
        if (customTypeRepository.getTypeCountByCategory(CustomCategory.EMOTION) > 0) return
        customTypeRepository.insertTypes(emotionIconDefs.mapIndexed { index, def ->
            CustomType(category = CustomCategory.EMOTION, name = def.name, color = def.color, sortOrder = index)
        })
    }

    fun loadEvent(eventId: Long) {
        editingEventId = eventId
        viewModelScope.launch {
            eventRepository.getEventById(eventId).first()?.let { event ->
                _dataState.update {
                    it.copy(title = event.title, type = event.customTypeName ?: event.type.name, description = event.description ?: "",
                        time = event.time, endTime = event.endTime, location = event.location ?: "",
                        emotion = event.emotion ?: "", weather = event.weather ?: "",
                        conversationSummary = event.conversationSummary ?: "", remarks = event.remarks ?: "",
                        photos = event.photos, participants = event.participants)
                }
            }
        }
    }

    fun updateTitle(value: String) = _dataState.update { it.copy(title = value, hasUnsavedChanges = true) }
    fun updateType(type: String) = _dataState.update { it.copy(type = type, hasUnsavedChanges = true) }
    fun updateDescription(value: String) = _dataState.update { it.copy(description = value, hasUnsavedChanges = true) }
    fun updateTime(value: Long) = _dataState.update { it.copy(time = value, hasUnsavedChanges = true) }
    fun updateLocation(value: String) = _dataState.update { it.copy(location = value, hasUnsavedChanges = true) }
    fun updateEmotion(value: String) = _dataState.update { it.copy(emotion = value, hasUnsavedChanges = true) }
    fun updateWeather(value: String) = _dataState.update { it.copy(weather = value, hasUnsavedChanges = true) }
    fun updateConversationSummary(value: String) = _dataState.update { it.copy(conversationSummary = value, hasUnsavedChanges = true) }
    fun updateRemarks(value: String) = _dataState.update { it.copy(remarks = value, hasUnsavedChanges = true) }
    fun addPhoto(uri: String) = _dataState.update { it.copy(photos = it.photos + uri, hasUnsavedChanges = true) }
    fun removePhotoAt(index: Int) {
        _dataState.update {
            it.copy(
                photos = it.photos.toMutableList().apply { removeAt(index) },
                hasUnsavedChanges = true
            )
        }
    }
    fun showContactPicker() = _dialogState.update { it.copy(showContactPicker = true) }
    fun hideContactPicker() = _dialogState.update { it.copy(showContactPicker = false) }

    fun addParticipantById(contactId: Long) {
        viewModelScope.launch { contactRepository.getContactById(contactId).first()?.let { addParticipant(it) } }
    }

    fun addParticipant(contact: Contact) {
        _dataState.update { state ->
            if (state.participants.any { it.id == contact.id }) state
            else state.copy(participants = state.participants + contact, hasUnsavedChanges = true)
        }
    }

    fun removeParticipant(contact: Contact) {
        _dataState.update { state ->
            state.copy(
                participants = state.participants.filter { it.id != contact.id },
                hasUnsavedChanges = true
            )
        }
    }

    fun addEventType(name: String, color: String? = null, icon: String? = null) {
        launchWithErrorHandling {
            customTypeRepository.insertType(
                CustomType(
                    category = CustomCategory.EVENT_TYPE,
                    name = name,
                    color = color,
                    icon = icon,
                    sortOrder = _dataState.value.eventTypes.size
                )
            )
        }
    }
    fun deleteEventType(type: CustomType) { launchWithErrorHandling { customTypeRepository.deleteTypeById(type.id) } }

    /**
     * 保存事件：新建或更新。
     *
     * 修复（P0 #1）：原先写库逻辑无 try-catch，DB 异常（SQL 约束冲突、磁盘满、IO 错误）会
     * 抛出未捕获异常，协程被取消，`isSaved = true` 永不执行，UI 停留在表单页且无任何错误提示，
     * 用户辛苦填写的事件信息从用户视角"无声丢失"。
     *
     * 现在用 try-catch 包装写库逻辑，失败时 Log.e + 发射 errorMessage 提示用户重试。
     * 同时提取公共尾部逻辑（updateInteractionUseCase + isSaved），消除编辑/新建两分支重复。
     */
    fun saveEvent() {
        viewModelScope.launch {
            val state = _dataState.value
            if (state.title.isBlank() || state.type.isBlank()) {
                _errorMessage.send("请填写标题和事件类型")
                return@launch
            }
            val eventType = EventType.entries.find { it.name == state.type }
            val customTypeName = if (eventType == null) state.type else null
            val event = Event(id = editingEventId ?: 0, title = state.title, type = eventType ?: EventType.OTHER,
                customTypeName = customTypeName,
                description = state.description.ifBlank { null }, time = state.time, endTime = state.endTime,
                location = state.location.ifBlank { null }, emotion = state.emotion.ifBlank { null },
                weather = state.weather.ifBlank { null }, conversationSummary = state.conversationSummary.ifBlank { null },
                remarks = state.remarks.ifBlank { null }, photos = state.photos, participants = state.participants)
            try {
                if (editingEventId != null) {
                    eventRepository.updateEventWithParticipants(event, state.participants.map { it.id })
                } else {
                    eventRepository.insertEventWithParticipants(event, state.participants.map { it.id })
                }
                state.participants.forEach { p ->
                    updateInteractionUseCase(p.id, p.intimacyScore, state.time)
                }
                _dataState.update { it.copy(isSaved = true) }
            } catch (e: Exception) {
                Log.e(TAG, "saveEvent: 保存失败 editingEventId=$editingEventId", e)
                _errorMessage.send("保存失败，请稍后重试")
            }
        }
    }

    private fun launchWithErrorHandling(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }.onFailure { Log.e(TAG, "操作失败", it) }
        }
    }

    private companion object {
        const val TAG = "AddEventViewModel"
    }
}
