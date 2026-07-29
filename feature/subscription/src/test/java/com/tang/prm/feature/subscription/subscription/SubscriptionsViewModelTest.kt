package com.tang.prm.feature.subscription.subscription

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Subscription
import com.tang.prm.domain.model.SubscriptionCycle
import com.tang.prm.domain.model.SubscriptionStatus
import com.tang.prm.domain.repository.SubscriptionRepository
import com.tang.prm.domain.usecase.SubscriptionStatsUseCase
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class SubscriptionsViewModelTest {

    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var statsUseCase: SubscriptionStatsUseCase
    private lateinit var viewModel: SubscriptionsViewModel

    private val now = System.currentTimeMillis()
    private val dayMs = 24L * 60 * 60 * 1000

    private val activeSub = Subscription(
        id = 1L, name = "Netflix", price = 15.0,
        category = "娱乐", cycle = SubscriptionCycle.MONTHLY,
        startDate = now - 30 * dayMs, nextBillingDate = now + 30 * dayMs,
        status = SubscriptionStatus.ACTIVE
    )
    private val cancelledSub = Subscription(
        id = 2L, name = "Spotify", price = 9.99,
        category = "音乐", cycle = SubscriptionCycle.MONTHLY,
        startDate = now - 60 * dayMs, nextBillingDate = now + 30 * dayMs,
        status = SubscriptionStatus.CANCELLED
    )
    private val expiredSub = Subscription(
        id = 3L, name = "Adobe", price = 50.0,
        category = null, cycle = SubscriptionCycle.YEARLY,
        startDate = now - 400 * dayMs, nextBillingDate = now - 10 * dayMs,
        status = SubscriptionStatus.ACTIVE
    )
    private val testSubs = listOf(activeSub, cancelledSub, expiredSub)

    private val emptyStats = SubscriptionStatsUseCase.SubscriptionStats(
        monthlyTotal = 0.0, yearlyTotal = 0.0,
        byCategory = emptyMap(), byCategorySubscriptions = emptyMap(),
        expiringSoon = emptyList(), activeSubscriptions = emptyList(),
        activeCount = 0, monthlyAverage = 0.0, dailyAverage = 0.0,
        categoryPercentages = emptyMap()
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        subscriptionRepository = mockk()
        statsUseCase = mockk()

        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubs)
        every { statsUseCase() } returns flowOf(emptyStats)

        viewModel = SubscriptionsViewModel(subscriptionRepository, statsUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `tab 0 shows all subscriptions in displayList but excludes EXPIRED from grouping`() = runTest {
        advanceUntilIdle()
        val state = viewModel.dataState.value
        assertThat(state.selectedTab).isEqualTo(0)
        assertThat(state.displayList).hasSize(3)
        assertThat(state.groupedByCategory.keys).doesNotContain("未分类")
    }

    @Test
    fun `tab 1 shows only ACTIVE subscriptions`() = runTest {
        viewModel.onTabSelected(1)
        advanceUntilIdle()
        val state = viewModel.dataState.value
        assertThat(state.displayList).hasSize(1)
        assertThat(state.displayList.first().name).isEqualTo("Netflix")
    }

    @Test
    fun `tab 2 shows only CANCELLED subscriptions`() = runTest {
        viewModel.onTabSelected(2)
        advanceUntilIdle()
        val state = viewModel.dataState.value
        assertThat(state.displayList).hasSize(1)
        assertThat(state.displayList.first().name).isEqualTo("Spotify")
    }

    @Test
    fun `tab 3 shows only EXPIRED subscriptions including in grouping`() = runTest {
        viewModel.onTabSelected(3)
        advanceUntilIdle()
        val state = viewModel.dataState.value
        assertThat(state.displayList).hasSize(1)
        assertThat(state.displayList.first().name).isEqualTo("Adobe")
        assertThat(state.groupedByCategory.keys).contains("未分类")
    }

    @Test
    fun `null category grouped into uncategorized`() = runTest {
        viewModel.onTabSelected(3)
        advanceUntilIdle()
        val state = viewModel.dataState.value
        assertThat(state.groupedByCategory).containsKey("未分类")
        assertThat(state.groupedByCategory["未分类"]).hasSize(1)
    }

    @Test
    fun `empty data produces empty displayList and grouping`() = runTest {
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(emptyList())
        val vm = SubscriptionsViewModel(subscriptionRepository, statsUseCase)
        advanceUntilIdle()
        val state = vm.dataState.value
        assertThat(state.displayList).isEmpty()
        assertThat(state.groupedByCategory).isEmpty()
    }

    @Test
    fun `allSubscriptions holds unfiltered list`() = runTest {
        advanceUntilIdle()
        val state = viewModel.dataState.value
        assertThat(state.allSubscriptions).hasSize(3)
    }

    @Test
    fun `stats are loaded into dataState`() = runTest {
        val stats = emptyStats.copy(monthlyTotal = 100.0, activeCount = 2)
        every { statsUseCase() } returns flowOf(stats)
        val vm = SubscriptionsViewModel(subscriptionRepository, statsUseCase)
        advanceUntilIdle()
        assertThat(vm.dataState.value.stats).isNotNull()
        assertThat(vm.dataState.value.stats?.monthlyTotal).isEqualTo(100.0)
    }

    @Test
    fun `search query does not filter when search is inactive`() = runTest {
        viewModel.onSearchQueryChange("Netflix")
        advanceUntilIdle()
        val state = viewModel.dataState.value
        assertThat(state.displayList).hasSize(3)
    }

    @Test
    fun `dataState test collects expected state`() = runTest {
        advanceUntilIdle()
        viewModel.dataState.test {
            val state = awaitItem()
            assertThat(state.allSubscriptions).hasSize(3)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
