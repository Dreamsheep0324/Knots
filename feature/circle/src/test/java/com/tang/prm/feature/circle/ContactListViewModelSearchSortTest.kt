package com.tang.prm.feature.circle

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Circle
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.usecase.CircleSortMode
import com.tang.prm.domain.usecase.CircleWithMembers
import com.tang.prm.domain.usecase.ContactListAggregate
import io.mockk.every
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactListViewModelSearchSortTest : ContactListViewModelTestBase() {

    /**
     * 构造 2 个 circle 的聚合数据：
     * - circle 1 "朋友圈A"：成员 Alice(80) + Bob(60)，平均亲密度 70
     * - circle 2 "同事圈B"：成员 Charlie(50)，平均亲密度 50
     */
    private fun setupMultiCircleViewModel() {
        val circleA = Circle(id = 1, name = "朋友圈A", memberIds = listOf(10L, 20L))
        val circleB = Circle(id = 2, name = "同事圈B", memberIds = listOf(30L))
        val aggregate = ContactListAggregate(
            circles = listOf(
                CircleWithMembers(circleA, listOf(testContact1, testContact2)),
                CircleWithMembers(circleB, listOf(testContact3))
            ),
            contacts = testContacts
        )
        every { aggregationUseCase() } returns flowOf(aggregate)
        every {
            aggregationUseCase.getSortedBy<HologramCircle>(any(), any(), any())
        } answers {
            val items = firstArg<List<HologramCircle>>()
            val sortMode = secondArg<CircleSortMode>()
            val membersOf = thirdArg<(HologramCircle) -> List<Contact>>()
            when (sortMode) {
                CircleSortMode.DEFAULT -> items
                CircleSortMode.MEMBER_COUNT_ASC -> items.sortedBy { membersOf(it).size }
                CircleSortMode.MEMBER_COUNT_DESC -> items.sortedByDescending { membersOf(it).size }
                CircleSortMode.INTIMACY_ASC -> items.sortedBy { avgIntimacy(membersOf(it)) }
                CircleSortMode.INTIMACY_DESC -> items.sortedByDescending { avgIntimacy(membersOf(it)) }
            }
        }
        every { aggregationUseCase.getAvailableContacts(any(), any()) } returns emptyList()
        viewModel = ContactListViewModel(aggregationUseCase, circleManageUseCase)
    }

    private fun avgIntimacy(contacts: List<Contact>): Double =
        if (contacts.isEmpty()) 0.0 else contacts.map { it.intimacyScore }.average()

    // ==================== T-2: 搜索过滤测试 ====================

    @Test
    fun `search query filters circles by circle name`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.onSearchQueryChange("朋")
        advanceUntilIdle()

        val sortedCircles = viewModel.uiState.value.data.sortedCircles
        assertThat(sortedCircles).hasSize(1)
        assertThat(sortedCircles[0].circle.name).isEqualTo("朋友圈A")
    }

    @Test
    fun `search query filters circles by member name case insensitive`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.onSearchQueryChange("ali")
        advanceUntilIdle()

        val sortedCircles = viewModel.uiState.value.data.sortedCircles
        assertThat(sortedCircles).hasSize(1)
        assertThat(sortedCircles[0].circle.id).isEqualTo(1L)
    }

    @Test
    fun `search query with no match returns empty list`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.onSearchQueryChange("xyz")
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.data.sortedCircles).isEmpty()
    }

    @Test
    fun `empty query returns all circles`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.onSearchQueryChange("")
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.data.sortedCircles).hasSize(2)
    }

    @Test
    fun `search query matches circle containing member in another circle`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        // "Charlie" 仅在 circle 2 中
        viewModel.onSearchQueryChange("charlie")
        advanceUntilIdle()

        val sortedCircles = viewModel.uiState.value.data.sortedCircles
        assertThat(sortedCircles).hasSize(1)
        assertThat(sortedCircles[0].circle.id).isEqualTo(2L)
    }

    // ==================== T-3: 排序结果测试 ====================

    @Test
    fun `sortedCircles reflects MEMBER_COUNT_DESC order`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.toggleSortMode()  // DEFAULT -> MEMBER_COUNT_DESC
        advanceUntilIdle()

        val sorted = viewModel.uiState.value.data.sortedCircles
        // circle 1 有 2 个成员，circle 2 有 1 个成员 → 降序：1, 2
        assertThat(sorted.map { it.circle.id }).containsExactly(1L, 2L).inOrder()
    }

    @Test
    fun `sortedCircles reflects MEMBER_COUNT_ASC order`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.toggleSortMode()  // DEFAULT -> MEMBER_COUNT_DESC
        viewModel.toggleSortMode()  // MEMBER_COUNT_DESC -> MEMBER_COUNT_ASC
        advanceUntilIdle()

        val sorted = viewModel.uiState.value.data.sortedCircles
        // circle 2 有 1 个成员，circle 1 有 2 个成员 → 升序：2, 1
        assertThat(sorted.map { it.circle.id }).containsExactly(2L, 1L).inOrder()
    }

    @Test
    fun `sortedCircles reflects INTIMACY_DESC order`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.toggleSortMode()  // DEFAULT -> MEMBER_COUNT_DESC
        viewModel.toggleSortMode()  // -> MEMBER_COUNT_ASC
        viewModel.toggleSortMode()  // -> INTIMACY_DESC
        advanceUntilIdle()

        val sorted = viewModel.uiState.value.data.sortedCircles
        // circle 1 平均 70，circle 2 平均 50 → 降序：1, 2
        assertThat(sorted.map { it.circle.id }).containsExactly(1L, 2L).inOrder()
    }

    @Test
    fun `sortedCircles reflects INTIMACY_ASC order`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        viewModel.toggleSortMode()  // DEFAULT -> MEMBER_COUNT_DESC
        viewModel.toggleSortMode()  // -> MEMBER_COUNT_ASC
        viewModel.toggleSortMode()  // -> INTIMACY_DESC
        viewModel.toggleSortMode()  // -> INTIMACY_ASC
        advanceUntilIdle()

        val sorted = viewModel.uiState.value.data.sortedCircles
        // circle 2 平均 50，circle 1 平均 70 → 升序：2, 1
        assertThat(sorted.map { it.circle.id }).containsExactly(2L, 1L).inOrder()
    }

    @Test
    fun `sortedCircles DEFAULT mode preserves original order`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        // DEFAULT 模式下应保持聚合数据的原始顺序：1, 2
        val sorted = viewModel.uiState.value.data.sortedCircles
        assertThat(sorted.map { it.circle.id }).containsExactly(1L, 2L).inOrder()
    }

    @Test
    fun `search filter and sort work together`() = runTest {
        setupMultiCircleViewModel()
        keepUiStateActive()

        // 先切换到 MEMBER_COUNT_ASC（circle 2 在前）
        viewModel.toggleSortMode()
        viewModel.toggleSortMode()
        advanceUntilIdle()

        // 搜索 "圈"（匹配两个 circle 的名称）
        viewModel.onSearchQueryChange("圈")
        advanceUntilIdle()

        val sorted = viewModel.uiState.value.data.sortedCircles
        // 两个 circle 都匹配搜索，按成员数升序：2(1人), 1(2人)
        assertThat(sorted).hasSize(2)
        assertThat(sorted.map { it.circle.id }).containsExactly(2L, 1L).inOrder()
    }
}
