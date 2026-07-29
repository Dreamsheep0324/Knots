package com.tang.prm.feature.circle

import com.tang.prm.domain.model.Circle
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.usecase.CircleManageUseCase
import com.tang.prm.domain.usecase.CircleWithMembers
import com.tang.prm.domain.usecase.ContactListAggregate
import com.tang.prm.domain.usecase.ContactListAggregationUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MockKExtension::class)
abstract class ContactListViewModelTestBase {

    protected lateinit var aggregationUseCase: ContactListAggregationUseCase
    protected lateinit var circleManageUseCase: CircleManageUseCase
    protected lateinit var viewModel: ContactListViewModel

    protected val testContact1 = Contact(id = 10, name = "Alice", intimacyScore = 80)
    protected val testContact2 = Contact(id = 20, name = "Bob", intimacyScore = 60)
    protected val testContact3 = Contact(id = 30, name = "Charlie", intimacyScore = 50)
    protected val testContacts = listOf(testContact1, testContact2, testContact3)
    protected val testCircle = Circle(id = 1, name = "朋友圈A", memberIds = listOf(10L, 20L))
    protected val testAggregate = ContactListAggregate(
        circles = listOf(CircleWithMembers(testCircle, listOf(testContact1, testContact2))),
        contacts = testContacts
    )

    @BeforeEach
    open fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        aggregationUseCase = mockk()
        circleManageUseCase = mockk()

        every { aggregationUseCase() } returns flowOf(testAggregate)
        every {
            aggregationUseCase.getSortedBy<HologramCircle>(any(), any(), any())
        } answers { firstArg() }
        every { aggregationUseCase.getAvailableContacts(any(), any()) } returns
            testContacts.filter { it.id !in testCircle.memberIds }
        coEvery { circleManageUseCase.createCircle(any(), any(), any(), any()) } returns 1L
        coEvery { circleManageUseCase.updateCircle(any(), any(), any(), any(), any()) } returns Unit
        coEvery { circleManageUseCase.deleteCircle(any()) } returns Unit
        coEvery { circleManageUseCase.addMemberToCircle(any(), any()) } returns Unit
        coEvery { circleManageUseCase.removeMemberFromCircle(any(), any()) } returns Unit

        viewModel = ContactListViewModel(aggregationUseCase, circleManageUseCase)
    }

    @AfterEach
    open fun tearDown() {
        Dispatchers.resetMain()
    }

    /** Start collecting uiState and wait for the combine to emit (debounce has 0ms for empty query). */
    protected fun TestScope.keepUiStateActive() {
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
    }
}
