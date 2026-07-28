package com.tang.prm.feature.events

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.repository.EventRepository
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.ObserveFavoritesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventDetailDataState(
    val event: Event? = null,
    val isLoading: Boolean = true,
    val isFavorite: Boolean = false
)

data class EventDetailDialogState(
    val isRemarkSaved: Boolean = false
)

data class EventDetailUiState(
    val data: EventDetailDataState = EventDetailDataState(),
    val dialog: EventDetailDialogState = EventDetailDialogState()
)

/**
 * 删除事件结果：成功（Unit）或失败（异常）。
 *
 * UI 通过 [deleteResult] 订阅，成功时 popBackStack，失败时显示 Snackbar，
 * 避免 DB 异常时 UI 已离开详情页（P0 #2 修复：删除竞态）。
 */
sealed interface DeleteEventResult {
    data object Success : DeleteEventResult
    data class Failure(val error: Throwable) : DeleteEventResult
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val eventRepository: EventRepository,
    private val favoriteToggleUseCase: FavoriteToggleUseCase,
    private val observeFavoritesUseCase: ObserveFavoritesUseCase
) : ViewModel() {

    private val _eventIdFlow = MutableStateFlow(savedStateHandle["eventId"] ?: 0L)
    private val _dialogState = MutableStateFlow(EventDetailDialogState())

    /**
     * 删除事件一次性事件流。
     *
     * 使用 Channel + receiveAsFlow 保证订阅前发射的消息不丢失，
     * 同时避免 Snackbar 事件被 StateFlow 缓存导致旋转屏幕后重复显示。
     * 与 :feature:chat / :feature:profile 的 Channel 模式对齐。
     */
    private val _deleteResult = Channel<DeleteEventResult>(Channel.BUFFERED)
    val deleteResult = _deleteResult.receiveAsFlow()

    val uiState: StateFlow<EventDetailUiState> = _eventIdFlow.flatMapLatest { eventId ->
        if (eventId == 0L) {
            combine(flowOf(EventDetailDataState()), _dialogState) { data, dialog ->
                EventDetailUiState(data = data, dialog = dialog)
            }
        } else {
            combine(
                eventRepository.getEventById(eventId),
                observeFavoritesUseCase.isFavorite(SourceTypes.EVENT, eventId),
                _dialogState
            ) { event, isFavorite, dialog ->
                EventDetailUiState(
                    data = EventDetailDataState(
                        event = event,
                        isLoading = false,
                        isFavorite = isFavorite
                    ),
                    dialog = dialog
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EventDetailUiState())

    fun toggleFavorite() {
        viewModelScope.launch {
            val event = uiState.value.data.event ?: return@launch
            favoriteToggleUseCase(
                type = SourceTypes.EVENT,
                sourceId = event.id,
                title = event.title,
                description = event.description
            )
        }
    }

    fun updateRemarks(remarks: String) {
        viewModelScope.launch {
            uiState.value.data.event?.let { event ->
                val updated = event.copy(remarks = remarks.ifBlank { null })
                eventRepository.updateEvent(updated)
                _dialogState.update { it.copy(isRemarkSaved = true) }
            }
        }
    }

    fun consumeRemarkSaved() {
        _dialogState.update { it.copy(isRemarkSaved = false) }
    }

    /**
     * 删除当前事件。
     *
     * 修复（P0 #2）：原先调用方在 `viewModel.deleteEvent()` 之后立即 `navController.popBackStack()`，
     * 但 `deleteEvent` 内部 `viewModelScope.launch { ... }` 立即返回，导航与 DB 操作无同步。
     * 若 DB 删除抛异常（外键约束、磁盘 IO、SQL 错误），UI 已返回列表页但事件仍在列表中，
     * 用户看到详情页"消失"但事件"还在"，以为应用故障。
     *
     * 现在用 `runCatching` 包装 DB 调用，结果通过 [_deleteResult] 通知 UI：
     * - 成功 → UI 监听后 popBackStack
     * - 失败 → UI 监听后显示 Snackbar，停留在详情页让用户重试
     */
    fun deleteEvent() {
        viewModelScope.launch {
            val event = uiState.value.data.event ?: return@launch
            runCatching { eventRepository.deleteEvent(event.id) }
                .onSuccess { _deleteResult.send(DeleteEventResult.Success) }
                .onFailure {
                    Log.e(TAG, "deleteEvent: 删除失败 eventId=${event.id}", it)
                    _deleteResult.send(DeleteEventResult.Failure(it))
                }
        }
    }

    private companion object {
        const val TAG = "EventDetailViewModel"
    }
}
