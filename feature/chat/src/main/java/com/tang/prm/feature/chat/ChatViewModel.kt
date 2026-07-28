package com.tang.prm.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.usecase.ConversationItem
import com.tang.prm.domain.usecase.ObserveConversationsUseCase
import com.tang.prm.ui.common.SearchState
import com.tang.prm.ui.common.SearchStateManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ChatDataState(
    val conversations: List<ConversationItem> = emptyList(),
    val filteredConversations: List<ConversationItem> = emptyList(),
    val isLoading: Boolean = false
)

data class ChatUiState(
    val data: ChatDataState = ChatDataState()
)

@OptIn(FlowPreview::class)
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val observeConversationsUseCase: ObserveConversationsUseCase
) : ViewModel() {

    private val searchManager = SearchStateManager()
    val searchState: StateFlow<SearchState> = searchManager.state

    // 搜索过滤下沉 ViewModel：
    // - 空查询立即发射（清空即时响应），非空查询防抖 300ms（减少中间态搜索）
    // - 过滤逻辑与列表数据源 combine 后输出 filteredConversations，UI 仅消费结果
    val uiState: StateFlow<ChatUiState> = combine(
        observeConversationsUseCase(),
        searchManager.state
            .map { it.query }
            .debounce { query -> if (query.isBlank()) 0L else DEBOUNCE_MS }
    ) { conversations, query ->
        ChatUiState(
            data = ChatDataState(
                conversations = conversations,
                filteredConversations = filterConversations(conversations, query),
                isLoading = false
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChatUiState())

    fun onSearchQueryChange(query: String) = searchManager.onQueryChange(query)

    private fun filterConversations(
        conversations: List<ConversationItem>,
        query: String
    ): List<ConversationItem> {
        if (query.isBlank()) return conversations
        return conversations.filter {
            it.contactName.contains(query, ignoreCase = true) ||
                it.lastMessage.contains(query, ignoreCase = true)
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 300L
    }
}
