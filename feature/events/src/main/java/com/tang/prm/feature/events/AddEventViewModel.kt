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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    private val _uiState = MutableStateFlow(AddEventUiState())
    val uiState: StateFlow<AddEventUiState> = _uiState.asStateFlow()

    private val _errorMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errorMessage: SharedFlow<String> = _errorMessage.asSharedFlow()

    private var editingEventId: Long? = null

    private fun launchWithErrorHandling(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }.onFailure { Log.e(TAG, "操作失败", it) }
        }
    }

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
                _uiState.update {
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
                _uiState.update {
                    it.copy(title = event.title, type = event.customTypeName ?: event.type.name, description = event.description ?: "",
                        time = event.time, endTime = event.endTime, location = event.location ?: "",
                        emotion = event.emotion ?: "", weather = event.weather ?: "",
                        conversationSummary = event.conversationSummary ?: "", remarks = event.remarks ?: "",
                        photos = event.photos, participants = event.participants)
                }
            }
        }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value, hasUnsavedChanges = true) }
    fun updateType(type: String) = _uiState.update { it.copy(type = type, hasUnsavedChanges = true) }
    fun updateDescription(value: String) = _uiState.update { it.copy(description = value, hasUnsavedChanges = true) }
    fun updateTime(value: Long) = _uiState.update { it.copy(time = value, hasUnsavedChanges = true) }
    fun updateEndTime(value: Long?) = _uiState.update { it.copy(endTime = value, hasUnsavedChanges = true) }
    fun updateLocation(value: String) = _uiState.update { it.copy(location = value, hasUnsavedChanges = true) }
    fun updateEmotion(value: String) = _uiState.update { it.copy(emotion = value, hasUnsavedChanges = true) }
    fun updateWeather(value: String) = _uiState.update { it.copy(weather = value, hasUnsavedChanges = true) }
    fun updateConversationSummary(value: String) = _uiState.update { it.copy(conversationSummary = value, hasUnsavedChanges = true) }
    fun updateRemarks(value: String) = _uiState.update { it.copy(remarks = value, hasUnsavedChanges = true) }
    fun updatePhotos(value: List<String>) = _uiState.update { it.copy(photos = value, hasUnsavedChanges = true) }
    fun addPhoto(uri: String) = _uiState.update { it.copy(photos = it.photos + uri, hasUnsavedChanges = true) }
    fun removePhotoAt(index: Int) = _uiState.update { it.copy(photos = it.photos.toMutableList().apply { removeAt(index) }, hasUnsavedChanges = true) }
    fun showContactPicker() = _uiState.update { it.copy(showContactPicker = true) }
    fun hideContactPicker() = _uiState.update { it.copy(showContactPicker = false) }

    fun addParticipantById(contactId: Long) {
        viewModelScope.launch { contactRepository.getContactById(contactId).first()?.let { addParticipant(it) } }
    }

    fun addParticipant(contact: Contact) {
        _uiState.update { state ->
            if (state.participants.any { it.id == contact.id }) state
            else state.copy(participants = state.participants + contact, hasUnsavedChanges = true)
        }
    }

    fun removeParticipant(contact: Contact) {
        _uiState.update { state -> state.copy(participants = state.participants.filter { it.id != contact.id }, hasUnsavedChanges = true) }
    }

    fun addEventType(name: String, color: String? = null, icon: String? = null) {
        launchWithErrorHandling {
            customTypeRepository.insertType(
                CustomType(
                    category = CustomCategory.EVENT_TYPE,
                    name = name,
                    color = color,
                    icon = icon,
                    sortOrder = _uiState.value.eventTypes.size
                )
            )
        }
    }
    fun deleteEventType(type: CustomType) { launchWithErrorHandling { customTypeRepository.deleteTypeById(type.id) } }
    fun addEmotion(name: String, color: String? = null) {
        launchWithErrorHandling {
            customTypeRepository.insertType(
                CustomType(
                    category = CustomCategory.EMOTION,
                    name = name,
                    color = color,
                    sortOrder = _uiState.value.emotions.size
                )
            )
        }
    }
    fun deleteEmotion(type: CustomType) { launchWithErrorHandling { customTypeRepository.deleteTypeById(type.id) } }
    fun addWeather(name: String, color: String? = null) {
        launchWithErrorHandling {
            customTypeRepository.insertType(
                CustomType(
                    category = CustomCategory.WEATHER,
                    name = name,
                    color = color,
                    sortOrder = _uiState.value.weathers.size
                )
            )
        }
    }
    fun deleteWeather(type: CustomType) { launchWithErrorHandling { customTypeRepository.deleteTypeById(type.id) } }

    fun saveEvent() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.title.isBlank() || state.type.isBlank()) {
                _errorMessage.emit("请填写标题和事件类型")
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
            if (editingEventId != null) {
                eventRepository.updateEventWithParticipants(event, state.participants.map { it.id })
                state.participants.forEach { p ->
                    updateInteractionUseCase(p.id, p.intimacyScore, state.time)
                }
            } else {
                eventRepository.insertEventWithParticipants(event, state.participants.map { it.id })
                state.participants.forEach { p ->
                    updateInteractionUseCase(p.id, p.intimacyScore, state.time)
                }
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    private companion object {
        const val TAG = "AddEventViewModel"
    }
}
