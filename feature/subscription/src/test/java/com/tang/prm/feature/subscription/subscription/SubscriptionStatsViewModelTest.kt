package com.tang.prm.feature.subscription.subscription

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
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
class SubscriptionStatsViewModelTest {

    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var statsUseCase: SubscriptionStatsUseCase
    private lateinit var viewModel: SubscriptionStatsViewModel
    private lateinit var subscriptionsFlow: MutableStateFlow<List<Subscription>>

    private val now = System.currentTimeMillis()
    private val dayMs = 24L * 60 * 60 * 1000

    private val activeSubs = listOf(
        Subscription(
            id = 1L, name = "Netflix", price = 30.0,
            category = "娱乐", cycle = SubscriptionCycle.MONTHLY,
            startDate = now - 30 * dayMs, nextBillingDate = now + 30 * dayMs,
            status = SubscriptionStatus.ACTIVE
        ),
        Subscription(
            id = 2L, name = "iCloud", price = 68.0,
            category = "工具", cycle = SubscriptionCycle.YEARLY,
            startDate = now - 100 * dayMs, nextBillingDate = now + 265 * dayMs,
            status = SubscriptionStatus.ACTIVE
        )
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        subscriptionRepository = mockk()
        // 使用 MutableStateFlow 以便每个测试可动态更新数据；
        // ViewModel 构造时立即调用 getAllSubscriptions()，必须在构造前配置 mock。
        subscriptionsFlow = MutableStateFlow(emptyList())
        every { subscriptionRepository.getAllSubscriptions() } returns subscriptionsFlow
        statsUseCase = SubscriptionStatsUseCase(subscriptionRepository)
        viewModel = SubscriptionStatsViewModel(statsUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty data produces zero stats`() = runTest {
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.monthlyTotal).isEqualTo(0.0)
        assertThat(state.yearlyTotal).isEqualTo(0.0)
        assertThat(state.activeCount).isEqualTo(0)
    }

    @Test
    fun `monthlyTotal sums monthlyEquivalent of active subscriptions`() = runTest {
        subscriptionsFlow.value = activeSubs
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        // Netflix: 30/月, iCloud: 68/年 → 68/12 ≈ 5.67/月
        // monthlyTotal = 30 + 5.67 ≈ 35.67
        assertThat(state.monthlyTotal).isWithin(0.01).of(30.0 + 68.0 / 12.0)
    }

    @Test
    fun `yearlyTotal sums yearlyEquivalent of active subscriptions`() = runTest {
        subscriptionsFlow.value = activeSubs
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        // Netflix: 30*12=360, iCloud: 68
        assertThat(state.yearlyTotal).isWithin(0.01).of(360.0 + 68.0)
    }

    @Test
    fun `monthlyAverage equals yearlyTotal divided by 12`() = runTest {
        subscriptionsFlow.value = activeSubs
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertThat(state.monthlyAverage).isWithin(0.01).of(state.yearlyTotal / 12.0)
    }

    @Test
    fun `dailyAverage equals yearlyTotal divided by 365`() = runTest {
        subscriptionsFlow.value = activeSubs
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertThat(state.dailyAverage).isWithin(0.01).of(state.yearlyTotal / 365.0)
    }

    @Test
    fun `categoryPercentages calculated correctly`() = runTest {
        subscriptionsFlow.value = activeSubs
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        val total = state.yearlyTotal
        assertThat(state.categoryPercentages["娱乐"]).isWithin(0.1f).of((360.0 / total * 100).toFloat())
        assertThat(state.categoryPercentages["工具"]).isWithin(0.1f).of((68.0 / total * 100).toFloat())
    }

    @Test
    fun `expired subscriptions excluded from stats`() = runTest {
        val expiredSub = Subscription(
            id = 3L, name = "Old", price = 100.0,
            category = "废弃", cycle = SubscriptionCycle.MONTHLY,
            startDate = now - 60 * dayMs, nextBillingDate = now - 10 * dayMs,
            status = SubscriptionStatus.ACTIVE
        )
        subscriptionsFlow.value = activeSubs + expiredSub
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertThat(state.activeCount).isEqualTo(2)
        assertThat(state.byCategory.keys).doesNotContain("废弃")
    }

    @Test
    fun `cancelled subscriptions excluded from stats`() = runTest {
        val cancelledSub = Subscription(
            id = 4L, name = "Cancelled", price = 50.0,
            category = "娱乐", cycle = SubscriptionCycle.MONTHLY,
            startDate = now - 60 * dayMs, nextBillingDate = now + 30 * dayMs,
            status = SubscriptionStatus.CANCELLED
        )
        subscriptionsFlow.value = activeSubs + cancelledSub
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertThat(state.activeCount).isEqualTo(2)
    }

    @Test
    fun `uiState emits with isLoading false after data loaded`() = runTest {
        subscriptionsFlow.value = activeSubs
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.activeCount).isEqualTo(2)
    }

    @Test
    fun `null category grouped into uncategorized in byCategory`() = runTest {
        val subWithNullCategory = Subscription(
            id = 5L, name = "Unknown", price = 10.0,
            category = null, cycle = SubscriptionCycle.MONTHLY,
            startDate = now - 30 * dayMs, nextBillingDate = now + 30 * dayMs,
            status = SubscriptionStatus.ACTIVE
        )
        subscriptionsFlow.value = listOf(subWithNullCategory)
        backgroundScope.launch { viewModel.uiState.collect { } }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertThat(state.byCategory).containsKey("未分类")
    }
}
