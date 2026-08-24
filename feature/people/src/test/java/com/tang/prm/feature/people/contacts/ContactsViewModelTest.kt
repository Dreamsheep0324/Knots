package com.tang.prm.feature.people.contacts

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.ContactGroup
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.repository.ContactGroupRepository
import com.tang.prm.domain.repository.ContactOrderSettings
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.CustomTypeRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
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
class ContactsViewModelTest {

    private lateinit var contactRepository: ContactRepository
    private lateinit var groupRepository: ContactGroupRepository
    private lateinit var customTypeRepository: CustomTypeRepository
    private lateinit var contactOrderSettings: ContactOrderSettings
    private lateinit var viewModel: ContactsViewModel

    // Contacts with distinct intimacyScores so sorting order is deterministic.
    // A(80) > B(50) > C(30). A/C share relationship "同事", B is "朋友".
    private val contactA = Contact(id = 1L, name = "Alice", intimacyScore = 80, relationship = "同事")
    private val contactB = Contact(id = 2L, name = "Bob", intimacyScore = 50, relationship = "朋友")
    private val contactC = Contact(id = 3L, name = "Carol", intimacyScore = 30, relationship = "同事")
    private val testContacts = listOf(contactA, contactB, contactC)

    private val testGroups = listOf(
        ContactGroup(id = 1L, name = "分组一")
    )

    private val testRelationships = listOf(
        CustomType(id = 1L, category = CustomCategory.RELATIONSHIP, name = "同事"),
        CustomType(id = 2L, category = CustomCategory.RELATIONSHIP, name = "朋友")
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        contactRepository = mockk()
        groupRepository = mockk()
        customTypeRepository = mockk()
        contactOrderSettings = mockk()

        every { contactRepository.getContactListItems() } returns flowOf(testContacts)
        every { groupRepository.getAllGroups() } returns flowOf(testGroups)
        every { customTypeRepository.getTypesByCategory(CustomCategory.RELATIONSHIP) } returns flowOf(testRelationships)
        every { contactOrderSettings.manualContactOrder } returns flowOf(emptyList())
        coEvery { contactOrderSettings.setManualContactOrder(any()) } just Runs

        viewModel = ContactsViewModel(contactRepository, groupRepository, customTypeRepository, contactOrderSettings)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init_sortsByIntimacyDescending_whenNotInReorderMode`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.isReorderMode).isFalse()
            // intimacyScore: A(80) > B(50) > C(30)
            assertThat(state.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `moveContact_updatesManualOrder_andAffectsReorderModeSorting`() = runTest {
        viewModel.uiState.test {
            // Consume initial state so the upstream is active and uiState.value is populated.
            val initial = awaitItem()
            assertThat(initial.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            viewModel.toggleReorderMode()
            // moveContact reads uiState.value, so the subscription must be active (it is).
            viewModel.moveContact(fromIndex = 0, toIndex = 2) // [A, B, C] -> [B, C, A]

            val state = viewModel.uiState.value
            assertThat(state.data.isReorderMode).isTrue()
            assertThat(state.data.contacts.map { it.id }).containsExactly(2L, 3L, 1L).inOrder()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `moveContact_withOutOfRangeIndices_isNoop`() = runTest {
        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            viewModel.toggleReorderMode()
            viewModel.moveContact(fromIndex = 0, toIndex = 2) // establish manual order [B, C, A]

            val beforeInvalid = viewModel.uiState.value
            assertThat(beforeInvalid.data.contacts.map { it.id }).containsExactly(2L, 3L, 1L).inOrder()

            // Out-of-range and same-index calls must not crash or change state.
            viewModel.moveContact(fromIndex = -1, toIndex = 0)
            viewModel.moveContact(fromIndex = 0, toIndex = 99)
            viewModel.moveContact(fromIndex = 1, toIndex = 1)

            val afterInvalid = viewModel.uiState.value
            assertThat(afterInvalid.data.contacts.map { it.id }).containsExactly(2L, 3L, 1L).inOrder()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggleReorderMode_preservesManualOrderAcrossToggle`() = runTest {
        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            viewModel.toggleReorderMode() // reorder on
            viewModel.moveContact(fromIndex = 0, toIndex = 2) // [A, B, C] -> [B, C, A]

            val afterMove = viewModel.uiState.value
            assertThat(afterMove.data.contacts.map { it.id }).containsExactly(2L, 3L, 1L).inOrder()

            viewModel.toggleReorderMode() // reorder off -> intimacy sort [A, B, C]; manualOrder preserved
            val afterToggleOff = viewModel.uiState.value
            assertThat(afterToggleOff.data.isReorderMode).isFalse()
            assertThat(afterToggleOff.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            viewModel.toggleReorderMode() // reorder on -> manualOrder still [B, C, A]
            val afterToggleOn = viewModel.uiState.value
            assertThat(afterToggleOn.data.isReorderMode).isTrue()
            assertThat(afterToggleOn.data.contacts.map { it.id }).containsExactly(2L, 3L, 1L).inOrder()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onViewModeChange_clearsManualOrderAndDialogState`() = runTest {
        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            viewModel.toggleReorderMode() // reorder on
            viewModel.moveContact(fromIndex = 0, toIndex = 2) // manual order [B, C, A]
            viewModel.selectCard(1L)
            viewModel.toggleCardFlip(2L)

            val beforeViewModeChange = viewModel.uiState.value
            assertThat(beforeViewModeChange.dialog.selectedCardId).isEqualTo(1L)
            assertThat(beforeViewModeChange.dialog.flippedCardId).isEqualTo(2L)

            viewModel.onViewModeChange(1) // switch view mode; clears manualOrder + dialog

            val afterViewModeChange = viewModel.uiState.value
            assertThat(afterViewModeChange.data.viewMode).isEqualTo(1)
            assertThat(afterViewModeChange.data.isReorderMode).isFalse()
            assertThat(afterViewModeChange.dialog.selectedCardId).isNull()
            assertThat(afterViewModeChange.dialog.flippedCardId).isNull()
            // manualOrder cleared -> intimacy sort restores [A, B, C]
            assertThat(afterViewModeChange.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            // Re-entering reorder mode must NOT restore the old manual order.
            viewModel.toggleReorderMode()
            val afterReorderOn = viewModel.uiState.value
            assertThat(afterReorderOn.data.isReorderMode).isTrue()
            assertThat(afterReorderOn.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggleReorderMode_persistsOrder_andRestoresAfterRestart`() = runTest {
        // 用可变 StateFlow 模拟持久层：setManualContactOrder 即「落盘」，新 VM 实例读取同一数据源
        val persisted = MutableStateFlow<List<Long>>(emptyList())
        every { contactOrderSettings.manualContactOrder } returns persisted
        coEvery { contactOrderSettings.setManualContactOrder(any()) } answers { persisted.value = firstArg() }

        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            viewModel.toggleReorderMode()
            viewModel.moveContact(fromIndex = 0, toIndex = 2) // [A, B, C] -> [B, C, A]
            viewModel.toggleReorderMode() // 「完成」→ 持久化 [2, 3, 1]

            assertThat(persisted.value).containsExactly(2L, 3L, 1L).inOrder()
            cancelAndIgnoreRemainingEvents()
        }

        // 新 VM 实例 = 进程重启：非排序模式仍按亲密度降序；进入排序模式恢复已保存的顺序
        val restarted = ContactsViewModel(contactRepository, groupRepository, customTypeRepository, contactOrderSettings)
        restarted.uiState.test {
            val initial = awaitItem()
            assertThat(initial.data.isReorderMode).isFalse()
            assertThat(initial.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            restarted.toggleReorderMode()
            val afterReorderOn = restarted.uiState.value
            assertThat(afterReorderOn.data.isReorderMode).isTrue()
            assertThat(afterReorderOn.data.contacts.map { it.id }).containsExactly(2L, 3L, 1L).inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onViewModeChange_clearsPersistedOrder`() = runTest {
        val persisted = MutableStateFlow<List<Long>>(emptyList())
        every { contactOrderSettings.manualContactOrder } returns persisted
        coEvery { contactOrderSettings.setManualContactOrder(any()) } answers { persisted.value = firstArg() }

        viewModel.uiState.test {
            awaitItem()
            viewModel.toggleReorderMode()
            viewModel.moveContact(fromIndex = 0, toIndex = 2) // manual order [B, C, A]
            viewModel.toggleReorderMode() // 完成 → 持久化
            assertThat(persisted.value).containsExactly(2L, 3L, 1L).inOrder()

            // 切换视图 = 放弃自定义排序（含持久化）
            viewModel.onViewModeChange(1)
            assertThat(persisted.value).isEmpty()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onRelationshipSelected_filtersContactsByRelationshipName`() = runTest {
        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.data.selectedRelationship).isNull()
            assertThat(initial.data.contacts.map { it.id }).containsExactly(1L, 2L, 3L).inOrder()

            viewModel.onRelationshipSelected("同事") // matches A(80) and C(30)

            val afterFilter = viewModel.uiState.value
            assertThat(afterFilter.data.selectedRelationship).isEqualTo("同事")
            // Filtered to A, C; sorted by intimacy descending: A(80), C(30)
            assertThat(afterFilter.data.contacts.map { it.id }).containsExactly(1L, 3L).inOrder()

            cancelAndIgnoreRemainingEvents()
        }
    }
}
