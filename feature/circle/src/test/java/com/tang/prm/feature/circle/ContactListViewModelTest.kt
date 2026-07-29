package com.tang.prm.feature.circle

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.usecase.CircleSortMode
import io.mockk.coVerify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactListViewModelTest : ContactListViewModelTestBase() {

    @Test
    fun `createCircle delegates to useCase and hides create dialog`() = runTest {
        keepUiStateActive()
        viewModel.showCreateDialog()
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.dialog.showCreate).isTrue()

        viewModel.createCircle("新圈子", "描述", "#FF0000", "sine")
        advanceUntilIdle()

        coVerify(exactly = 1) {
            circleManageUseCase.createCircle("新圈子", "描述", "#FF0000", "sine")
        }
        assertThat(viewModel.uiState.value.dialog.showCreate).isFalse()
    }

    @Test
    fun `updateCircle delegates to useCase with updated fields and hides edit dialog`() = runTest {
        keepUiStateActive()
        viewModel.showEditDialog(testCircle)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.dialog.showEdit).isEqualTo(testCircle)

        viewModel.updateCircle(testCircle, "改名", "新描述", "#00FF00", "square")
        advanceUntilIdle()

        coVerify(exactly = 1) {
            circleManageUseCase.updateCircle(testCircle, "改名", "新描述", "#00FF00", "square")
        }
        assertThat(viewModel.uiState.value.dialog.showEdit).isNull()
    }

    @Test
    fun `deleteCircle delegates to useCase and hides delete confirm`() = runTest {
        keepUiStateActive()
        viewModel.showDeleteConfirm(testCircle.id)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.dialog.showDeleteConfirm).isEqualTo(testCircle.id)

        viewModel.deleteCircle(testCircle.id)
        advanceUntilIdle()

        coVerify(exactly = 1) { circleManageUseCase.deleteCircle(testCircle.id) }
        assertThat(viewModel.uiState.value.dialog.showDeleteConfirm).isNull()
    }

    @Test
    fun `deleteCircle clears expandedCircleId when it matches deleted circle`() = runTest {
        keepUiStateActive()
        viewModel.toggleCircleExpand(testCircle.id)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.expandedCircleId).isEqualTo(testCircle.id)

        viewModel.deleteCircle(testCircle.id)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.expandedCircleId).isNull()
    }

    @Test
    fun `deleteCircle does not clear expandedCircleId when it does not match`() = runTest {
        keepUiStateActive()
        viewModel.toggleCircleExpand(999L)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.expandedCircleId).isEqualTo(999L)

        viewModel.deleteCircle(testCircle.id)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.expandedCircleId).isEqualTo(999L)
    }

    @Test
    fun `addMemberToCircle delegates to useCase with correct circle and hides addMember dialog`() = runTest {
        keepUiStateActive()
        viewModel.showAddMemberDialog(testCircle.id)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.dialog.showAddMember).isNotNull()
        assertThat(viewModel.uiState.value.dialog.showAddMember?.circleId).isEqualTo(testCircle.id)

        viewModel.addMemberToCircle(testCircle.id, 30L)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            circleManageUseCase.addMemberToCircle(testCircle, 30L)
        }
        assertThat(viewModel.uiState.value.dialog.showAddMember).isNull()
    }

    @Test
    fun `removeMemberFromCircle delegates to useCase with correct circle`() = runTest {
        keepUiStateActive()

        viewModel.removeMemberFromCircle(testCircle.id, 20L)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            circleManageUseCase.removeMemberFromCircle(testCircle, 20L)
        }
    }

    @Test
    fun `showAddMemberDialog computes availableContacts excluding existing members`() = runTest {
        keepUiStateActive()

        viewModel.showAddMemberDialog(testCircle.id)
        advanceUntilIdle()

        val dialogState = viewModel.uiState.value.dialog.showAddMember
        assertThat(dialogState).isNotNull()
        assertThat(dialogState?.circleId).isEqualTo(testCircle.id)
        // testCircle already has members 10 and 20; only 30 should be available
        assertThat(dialogState?.availableContacts?.map { it.id }).containsExactly(30L)
    }

    @Test
    fun `sortMode cycles through all modes`() = runTest {
        keepUiStateActive()

        val expectedSequence = listOf(
            CircleSortMode.MEMBER_COUNT_DESC,
            CircleSortMode.MEMBER_COUNT_ASC,
            CircleSortMode.INTIMACY_DESC,
            CircleSortMode.INTIMACY_ASC,
            CircleSortMode.DEFAULT
        )

        expectedSequence.forEach { expected ->
            viewModel.toggleSortMode()
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.sortMode).isEqualTo(expected)
        }
    }
}
