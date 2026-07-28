package com.tang.prm.feature.chat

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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatDetailDataState(
    val event: Event? = null,
    val isLoading: Boolean = true,
    val isFavorite: Boolean = false,
    /** 由 ViewModel 解析后的对话行，UI 直接读取，无需在 Composable 中实例化 DialogueLineManager。 */
    val dialogueLines: List<DialogueLineInput> = emptyList()
)
data class ChatDetailDialogState(
    val showDeleteConfirm: Boolean = false
)
data class ChatDetailUiState(
    val data: ChatDetailDataState = ChatDetailDataState(),
    val dialog: ChatDetailDialogState = ChatDetailDialogState()
)

/** 内部中间态：event 与已解析的对话行打包，用于 distinctUntilChanged 去重。 */
private data class ParsedEvent(
    val event: Event?,
    val dialogueLines: List<DialogueLineInput>
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ChatDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val eventRepository: EventRepository,
    private val favoriteToggleUseCase: FavoriteToggleUseCase,
    private val observeFavoritesUseCase: ObserveFavoritesUseCase,
    private val dialogueLineManager: DialogueLineManager
) : ViewModel() {

    private val _eventIdFlow = MutableStateFlow(savedStateHandle["eventId"] ?: 0L)
    private val _dialogState = MutableStateFlow(ChatDetailDialogState())

    private companion object {
        const val TAG = "ChatDetailViewModel"
    }

    /**
     * 一次性 UI 消息（Snackbar）。删除失败等异常路径通过此通道反馈给用户，
     * 避免 UI 已"假装"删除成功后用户无感知。
     */
    private val _uiMessage = Channel<String>(Channel.BUFFERED)
    val uiMessage = _uiMessage.receiveAsFlow()

    val uiState: StateFlow<ChatDetailUiState> = _eventIdFlow.flatMapLatest { eventId ->
        if (eventId == 0L) {
            flowOf(ChatDetailDataState())
        } else {
            // 解耦 event 解析与 isFavorite 状态：
            // - parsedEventFlow 仅在 event 实质内容（id/description/首要联系人）变化时重新解析对话行，
            //   避免 isFavorite 切换触发 combine transform 时重复执行 JSON 解析（长对话性能优化）
            // - distinctUntilChanged 进一步过滤 Room 等上游的等价重发，确保解析只执行一次
            val parsedEventFlow = eventRepository.getEventById(eventId)
                .map { event ->
                    ParsedEvent(
                        event = event,
                        dialogueLines = event?.let {
                            dialogueLineManager.parseDescriptionToLines(
                                it.description,
                                it.participants?.firstOrNull()?.name
                            )
                        } ?: emptyList()
                    )
                }
                .distinctUntilChanged { old, new ->
                    old.event?.id == new.event?.id &&
                        old.event?.description == new.event?.description &&
                        old.event?.participants?.firstOrNull()?.name ==
                            new.event?.participants?.firstOrNull()?.name
                }

            combine(
                parsedEventFlow,
                observeFavoritesUseCase.isFavorite(SourceTypes.DIALOG, eventId)
            ) { parsed, isFavorite ->
                ChatDetailDataState(
                    event = parsed.event,
                    isLoading = false,
                    isFavorite = isFavorite,
                    dialogueLines = parsed.dialogueLines
                )
            }
        }
    }.combine(_dialogState) { data, dialog ->
        ChatDetailUiState(data = data, dialog = dialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChatDetailUiState())

    /** 平板双栏模式：选中项变化时调用，触发详情刷新。 */
    fun setEventId(id: Long) {
        if (_eventIdFlow.value != id) {
            _dialogState.value = ChatDetailDialogState()
            _eventIdFlow.value = id
        }
    }

    fun showDeleteConfirm() {
        _dialogState.value = ChatDetailDialogState(showDeleteConfirm = true)
    }

    fun hideDeleteConfirm() {
        _dialogState.value = _dialogState.value.copy(showDeleteConfirm = false)
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            // 重读 _eventIdFlow.value 而非 uiState.value.data.event，避免平板双栏切换 selectedId
            // 时快照不一致导致收藏到错误事件
            val eventId = _eventIdFlow.value
            if (eventId == 0L) return@launch
            try {
                val event = eventRepository.getEventById(eventId).first() ?: return@launch
                val contactName = event.participants?.firstOrNull()?.name ?: "对话"
                // 提取第一条对话内容作为人可读摘要，避免 description（JSON 字符串）直接展示给用户
                val firstLine = dialogueLineManager.parseDescriptionToLines(event.description, contactName)
                    .firstOrNull()
                val summary = firstLine?.content?.take(50)?.ifBlank { null } ?: "无对话内容"
                favoriteToggleUseCase(
                    type = SourceTypes.DIALOG,
                    sourceId = eventId,
                    title = "与${contactName}的对话",
                    description = summary
                )
            } catch (e: Exception) {
                Log.e(TAG, "toggleFavorite: 收藏切换失败 eventId=$eventId", e)
                _uiMessage.send("收藏操作失败，请稍后重试")
            }
        }
    }

    fun deleteEvent() {
        viewModelScope.launch {
            val eventId = _eventIdFlow.value
            if (eventId == 0L) return@launch
            try {
                eventRepository.deleteEvent(eventId)
            } catch (e: Exception) {
                Log.e(TAG, "deleteEvent: 删除失败 eventId=$eventId", e)
                _uiMessage.send("删除失败，请稍后重试")
            }
        }
    }
}
