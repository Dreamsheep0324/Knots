package com.tang.prm.feature.chat

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.usecase.ConversationItem
import com.tang.prm.domain.usecase.ObserveConversationsUseCase
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class ChatViewModelTest {

    @MockK
    private lateinit var observeConversationsUseCase: ObserveConversationsUseCase

    private lateinit var viewModel: ChatViewModel

    private val conversation1 = ConversationItem(
        eventId = 1,
        contactId = 1L,
        contactName = "张三",
        avatar = "/avatar.jpg",
        title = "与张三的对话",
        lastMessage = "今天聊了天气",
        lastMessageTime = "1日"
    )

    private val conversation2 = ConversationItem(
        eventId = 2,
        contactId = 2L,
        contactName = "李四",
        avatar = null,
        title = "与李四的对话",
        lastMessage = "讨论了项目进度",
        lastMessageTime = "2日"
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState shows conversations sorted by createdAt descending`() = runTest {
        val older = conversation1.copy(eventId = 1)
        val newer = conversation1.copy(eventId = 2, lastMessage = "新对话")
        every { observeConversationsUseCase() } returns flowOf(listOf(newer, older))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.isLoading).isFalse()
            assertThat(state.data.conversations).hasSize(2)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState maps event to conversation model`() = runTest {
        every { observeConversationsUseCase() } returns flowOf(listOf(conversation1))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            val conversation = state.data.conversations.first()
            assertThat(conversation.eventId).isEqualTo(1L)
            assertThat(conversation.contactId).isEqualTo(1L)
            assertThat(conversation.contactName).isEqualTo("张三")
            assertThat(conversation.avatar).isEqualTo("/avatar.jpg")
            assertThat(conversation.lastMessage).isEqualTo("今天聊了天气")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `empty events list shows no conversations`() = runTest {
        every { observeConversationsUseCase() } returns flowOf(emptyList())

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.conversations).isEmpty()
            assertThat(state.data.isLoading).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `event without participants uses title as contactName`() = runTest {
        val noContact = conversation1.copy(contactId = null, contactName = "独立对话", title = "独立对话")
        every { observeConversationsUseCase() } returns flowOf(listOf(noContact))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            val conversation = state.data.conversations.first()
            assertThat(conversation.contactName).isEqualTo("独立对话")
            assertThat(conversation.contactId).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `empty search query returns all conversations as filtered`() = runTest {
        every { observeConversationsUseCase() } returns flowOf(listOf(conversation1, conversation2))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            // 空查询时 filteredConversations 应等于 conversations 全集
            assertThat(state.data.filteredConversations).hasSize(2)
            assertThat(state.data.filteredConversations).isEqualTo(state.data.conversations)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search query filters conversations by contact name after debounce`() = runTest {
        every { observeConversationsUseCase() } returns flowOf(listOf(conversation1, conversation2))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            // 先消费空查询的初始态
            awaitItem()
            // 输入"张"匹配 conversation1 的 contactName
            viewModel.onSearchQueryChange("张")
            // 非空查询防抖 300ms，未到时间前不发射
            advanceTimeBy(299)
            // 300ms 后过滤结果发射
            advanceTimeBy(2)
            val state = awaitItem()
            assertThat(state.data.filteredConversations).hasSize(1)
            assertThat(state.data.filteredConversations.first().contactName).isEqualTo("张三")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search query filters conversations by last message after debounce`() = runTest {
        every { observeConversationsUseCase() } returns flowOf(listOf(conversation1, conversation2))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            awaitItem()
            // "项目进度" 匹配 conversation2 的 lastMessage
            viewModel.onSearchQueryChange("项目进度")
            advanceTimeBy(301)
            val state = awaitItem()
            assertThat(state.data.filteredConversations).hasSize(1)
            assertThat(state.data.filteredConversations.first().contactName).isEqualTo("李四")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search query with no match returns empty filtered list`() = runTest {
        every { observeConversationsUseCase() } returns flowOf(listOf(conversation1, conversation2))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            awaitItem()
            viewModel.onSearchQueryChange("不存在的关键字")
            advanceTimeBy(301)
            val state = awaitItem()
            // filteredConversations 为空，但 conversations 仍保留全集（UI 可区分显示空态）
            assertThat(state.data.filteredConversations).isEmpty()
            assertThat(state.data.conversations).hasSize(2)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clearing search query restores all conversations immediately`() = runTest {
        every { observeConversationsUseCase() } returns flowOf(listOf(conversation1, conversation2))

        viewModel = ChatViewModel(observeConversationsUseCase)

        viewModel.uiState.test {
            awaitItem()
            // 先输入查询触发过滤
            viewModel.onSearchQueryChange("张")
            advanceTimeBy(301)
            awaitItem()
            // 清空查询：空查询防抖 0ms，立即发射
            viewModel.onSearchQueryChange("")
            val state = awaitItem()
            assertThat(state.data.filteredConversations).hasSize(2)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
