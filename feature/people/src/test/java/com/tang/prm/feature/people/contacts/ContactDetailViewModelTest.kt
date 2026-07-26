package com.tang.prm.feature.people.contacts

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.model.Thought
import com.tang.prm.domain.usecase.ContactDetailAggregateData
import com.tang.prm.domain.usecase.ContactDetailAggregationUseCase
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.ThoughtWriteUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class ContactDetailViewModelTest {

    private lateinit var aggregationUseCase: ContactDetailAggregationUseCase
    private lateinit var favoriteToggleUseCase: FavoriteToggleUseCase
    private lateinit var thoughtWriteUseCase: ThoughtWriteUseCase
    private lateinit var viewModel: ContactDetailViewModel

    private fun aggregateData(
        contact: Contact = Contact(id = 1, name = "测试"),
        events: List<Event> = listOf(Event(id = 1, title = "事件", time = 1000L)),
        thoughts: List<Thought> = listOf(Thought(id = 1, contactId = 1, content = "感悟")),
        isLoading: Boolean = false
    ) = ContactDetailAggregateData(
        contact = contact,
        events = events,
        thoughts = thoughts,
        isLoading = isLoading
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        aggregationUseCase = mockk()
        favoriteToggleUseCase = mockk()
        thoughtWriteUseCase = mockk()

        every { aggregationUseCase(1L) } returns flowOf(aggregateData())
        coEvery { aggregationUseCase.deleteContact(any()) } just Runs
        coEvery { thoughtWriteUseCase.toggleDone(any()) } just Runs
        coEvery { thoughtWriteUseCase.delete(any()) } just Runs
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } returns true

        viewModel = buildViewModel(contactId = 1L)
    }

    private fun buildViewModel(contactId: Long): ContactDetailViewModel {
        val savedStateHandle = SavedStateHandle(mapOf("contactId" to contactId))
        return ContactDetailViewModel(
            aggregationUseCase,
            favoriteToggleUseCase,
            thoughtWriteUseCase,
            savedStateHandle
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init_emitsLoadedData_afterLoading`() = runTest {
        // StateFlow 只保留当前值；由于 UnconfinedTestDispatcher 急切执行，
        // 订阅时已抵达 loaded 状态。
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.contact?.name).isEqualTo("测试")
            assertThat(state.data.isLoading).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onTabSelected_updatesDialogSelectedTab`() = runTest {
        viewModel.onTabSelected(ContactDetailTab.ANNIVERSARY)
        viewModel.uiState.test {
            assertThat(awaitItem().dialog.selectedTab).isEqualTo(ContactDetailTab.ANNIVERSARY)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `showDeleteDialog_setsDialogFlag`() = runTest {
        viewModel.showDeleteDialog()
        viewModel.uiState.test {
            assertThat(awaitItem().dialog.showDeleteDialog).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `hideDeleteDialog_clearsDialogFlag`() = runTest {
        viewModel.showDeleteDialog()
        viewModel.hideDeleteDialog()
        viewModel.uiState.test {
            assertThat(awaitItem().dialog.showDeleteDialog).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteContact_emitsContactDeletedEvent_andCallsUseCase`() = runTest {
        viewModel.events.test {
            viewModel.deleteContact()
            assertThat(awaitItem()).isEqualTo(ContactDetailEvent.ContactDeleted)
        }
        coVerify(exactly = 1) { aggregationUseCase.deleteContact(1L) }
    }

    @Test
    fun `deleteContact_swallowsException_whenUseCaseFails`() = runTest {
        coEvery { aggregationUseCase.deleteContact(any()) } throws RuntimeException("db error")
        viewModel.events.test {
            viewModel.deleteContact()
            expectNoEvents()
        }
        coVerify(exactly = 1) { aggregationUseCase.deleteContact(1L) }
    }

    @Test
    fun `toggleFavorite_callsUseCase_withShortContentTruncatedTo50`() = runTest {
        val content = "短内容"
        viewModel.toggleFavorite(1L, content)
        coVerify(exactly = 1) {
            favoriteToggleUseCase(
                type = SourceTypes.THOUGHT,
                sourceId = 1L,
                title = content,
                description = content
            )
        }
    }

    @Test
    fun `toggleFavorite_callsUseCase_withLongContentTruncatedTo50`() = runTest {
        val content = "0123456789".repeat(10) // 100 chars
        viewModel.toggleFavorite(1L, content)
        coVerify(exactly = 1) {
            favoriteToggleUseCase(
                type = SourceTypes.THOUGHT,
                sourceId = 1L,
                title = content.take(50),
                description = content
            )
        }
    }

    @Test
    fun `toggleFavorite_swallowsException_whenUseCaseFails`() = runTest {
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } throws RuntimeException("io error")
        viewModel.toggleFavorite(1L, "内容")
        coVerify(exactly = 1) { favoriteToggleUseCase(any(), any(), any(), any()) }
    }

    @Test
    fun `toggleTodoDone_callsUseCase`() = runTest {
        val thought = Thought(id = 1, contactId = 1, content = "待办", isDone = false)
        viewModel.toggleTodoDone(thought)
        coVerify(exactly = 1) { thoughtWriteUseCase.toggleDone(thought) }
    }

    @Test
    fun `toggleTodoDone_swallowsException_whenUseCaseFails`() = runTest {
        coEvery { thoughtWriteUseCase.toggleDone(any()) } throws RuntimeException("db error")
        viewModel.toggleTodoDone(Thought(id = 1, contactId = 1, content = "x"))
        coVerify(exactly = 1) { thoughtWriteUseCase.toggleDone(any()) }
    }

    @Test
    fun `deleteThought_callsUseCase`() = runTest {
        viewModel.deleteThought(1L)
        coVerify(exactly = 1) { thoughtWriteUseCase.delete(1L) }
    }

    @Test
    fun `deleteThought_swallowsException_whenUseCaseFails`() = runTest {
        coEvery { thoughtWriteUseCase.delete(any()) } throws RuntimeException("db error")
        viewModel.deleteThought(1L)
        coVerify(exactly = 1) { thoughtWriteUseCase.delete(1L) }
    }

    @Test
    fun `setContactId_switchesToNewContact_whenIdChanges`() = runTest {
        val newAggregate = aggregateData(contact = Contact(id = 2, name = "新联系人"))
        every { aggregationUseCase(2L) } returns flowOf(newAggregate)

        viewModel.uiState.test {
            // 当前 1L 数据
            assertThat(awaitItem().data.contact?.id).isEqualTo(1L)
            // 切换到 2L
            viewModel.setContactId(2L)
            // 切换后 onStart 先 emit loading（contact=null），然后加载 2L 数据
            val loading = awaitItem()
            assertThat(loading.data.isLoading).isTrue()
            val loaded = awaitItem()
            assertThat(loaded.data.contact?.id).isEqualTo(2L)
            assertThat(loaded.data.contact?.name).isEqualTo("新联系人")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setContactId_resetsDialogState_whenIdChanges`() = runTest {
        // 先选中非默认 Tab 并显示删除对话框
        viewModel.onTabSelected(ContactDetailTab.THOUGHTS)
        viewModel.showDeleteDialog()

        every { aggregationUseCase(2L) } returns flowOf(aggregateData(contact = Contact(id = 2, name = "新")))
        viewModel.setContactId(2L)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.dialog.selectedTab).isEqualTo(ContactDetailTab.PROFILE)
            assertThat(state.dialog.showDeleteDialog).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setContactId_isNoop_whenIdUnchanged`() = runTest {
        viewModel.setContactId(1L)
        // 验证 aggregationUseCase 没被再次调用（除了 init 时的那次）
        coVerify(exactly = 0) { aggregationUseCase(any()) }
    }
}
