package com.tang.prm.feature.subscription.subscription

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.Subscription
import com.tang.prm.domain.model.SubscriptionCycle
import com.tang.prm.domain.model.SubscriptionStatus
import com.tang.prm.domain.model.computeNextBillingDate
import com.tang.prm.domain.repository.CustomTypeRepository
import com.tang.prm.domain.repository.SubscriptionRepository
import io.mockk.coEvery
import io.mockk.coVerify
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
class AddSubscriptionViewModelTest {

    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var customTypeRepository: CustomTypeRepository
    private lateinit var viewModel: AddSubscriptionViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        subscriptionRepository = mockk()
        customTypeRepository = mockk()

        every { customTypeRepository.getTypesByCategory(CustomCategory.SUBSCRIPTION_CATEGORY) } returns flowOf(emptyList())
        coEvery { subscriptionRepository.insertSubscription(any()) } returns 1L
        coEvery { subscriptionRepository.updateSubscription(any()) } returns Unit
        coEvery { subscriptionRepository.getSubscriptionById(any()) } returns null

        viewModel = AddSubscriptionViewModel(subscriptionRepository, customTypeRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has default values`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.name).isEmpty()
            assertThat(state.cycle).isEqualTo(SubscriptionCycle.MONTHLY)
            assertThat(state.isSaved).isFalse()
            assertThat(state.isEdit).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updateName changes state`() = runTest {
        viewModel.updateName("Netflix")
        assertThat(viewModel.uiState.value.name).isEqualTo("Netflix")
    }

    @Test
    fun `updateCycle recalculates nextBillingDate`() = runTest {
        viewModel.updateCycle(SubscriptionCycle.YEARLY)
        val state = viewModel.uiState.value
        assertThat(state.cycle).isEqualTo(SubscriptionCycle.YEARLY)
        val diffMs = state.nextBillingDate - state.startDate
        assertThat(diffMs).isGreaterThan(365L * 24 * 60 * 60 * 900)
    }

    @Test
    fun `saveSubscription inserts new subscription`() = runTest {
        viewModel.updateName("Netflix")
        viewModel.updatePrice("15.0")
        viewModel.saveSubscription()
        coVerify { subscriptionRepository.insertSubscription(match { it.name == "Netflix" && it.price == 15.0 }) }
    }

    @Test
    fun `saveSubscription marks isSaved true`() = runTest {
        viewModel.updateName("Test")
        viewModel.updatePrice("10")
        viewModel.saveSubscription()
        assertThat(viewModel.uiState.value.isSaved).isTrue()
    }

    @Test
    fun `initForEdit loads existing subscription`() = runTest {
        val existing = Subscription(
            id = 5L, name = "Spotify", price = 9.99,
            cycle = SubscriptionCycle.MONTHLY, startDate = System.currentTimeMillis(),
            nextBillingDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
            status = SubscriptionStatus.ACTIVE
        )
        coEvery { subscriptionRepository.getSubscriptionById(5L) } returns existing

        viewModel.initForEdit(5L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.name).isEqualTo("Spotify")
        assertThat(state.isEdit).isTrue()
        assertThat(state.subscriptionId).isEqualTo(5L)
    }

    @Test
    fun `saveSubscription in edit mode calls update`() = runTest {
        val existing = Subscription(
            id = 5L, name = "Spotify", price = 9.99,
            cycle = SubscriptionCycle.MONTHLY, startDate = System.currentTimeMillis(),
            nextBillingDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
        )
        coEvery { subscriptionRepository.getSubscriptionById(5L) } returns existing

        viewModel.initForEdit(5L)
        advanceUntilIdle()

        viewModel.updateName("Spotify Premium")
        viewModel.saveSubscription()

        coVerify { subscriptionRepository.updateSubscription(any()) }
    }

    @Test
    fun `update methods set hasUnsavedChanges`() = runTest {
        viewModel.updateName("Test")
        assertThat(viewModel.uiState.value.hasUnsavedChanges).isTrue()
    }

    @Test
    fun `ONE_TIME cycle nextBillingDate equals startDate`() = runTest {
        viewModel.updateCycle(SubscriptionCycle.ONE_TIME)
        val state = viewModel.uiState.value
        assertThat(state.nextBillingDate).isEqualTo(state.startDate)
    }

    // ── T-3：补充缺失方法测试 ──

    @Test
    fun `updateCategory changes category and marks unsaved`() = runTest {
        viewModel.updateCategory("娱乐")
        val state = viewModel.uiState.value
        assertThat(state.category).isEqualTo("娱乐")
        assertThat(state.hasUnsavedChanges).isTrue()
    }

    @Test
    fun `updateCurrency changes currency and marks unsaved`() = runTest {
        viewModel.updateCurrency("USD")
        val state = viewModel.uiState.value
        assertThat(state.currency).isEqualTo("USD")
        assertThat(state.hasUnsavedChanges).isTrue()
    }

    @Test
    fun `updateStartDate recalculates nextBillingDate`() = runTest {
        val newDate = System.currentTimeMillis() + 10L * 24 * 60 * 60 * 1000
        viewModel.updateStartDate(newDate)
        val state = viewModel.uiState.value
        assertThat(state.startDate).isEqualTo(newDate)
        assertThat(state.nextBillingDate).isGreaterThan(newDate)
        assertThat(state.hasUnsavedChanges).isTrue()
    }

    @Test
    fun `updateNotes changes notes and marks unsaved`() = runTest {
        viewModel.updateNotes("月度订阅备注")
        val state = viewModel.uiState.value
        assertThat(state.notes).isEqualTo("月度订阅备注")
        assertThat(state.hasUnsavedChanges).isTrue()
    }

    @Test
    fun `addCustomType calls repository insertType`() = runTest {
        coEvery { customTypeRepository.insertType(any()) } returns 1L
        viewModel.addCustomType("新分类", "#FF0000", "icon_name")
        advanceUntilIdle()
        coVerify { customTypeRepository.insertType(match { it.name == "新分类" && it.color == "#FF0000" }) }
    }

    @Test
    fun `deleteCustomType clears category when matching selected`() = runTest {
        viewModel.updateCategory("待删除")
        assertThat(viewModel.uiState.value.category).isEqualTo("待删除")

        val type = CustomType(
            id = 10L, category = CustomCategory.SUBSCRIPTION_CATEGORY,
            name = "待删除", sortOrder = 0
        )
        coEvery { customTypeRepository.deleteTypeById(10L) } returns Unit
        viewModel.deleteCustomType(type)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.category).isNull()
    }

    @Test
    fun `deleteCustomType does not clear category when not matching`() = runTest {
        viewModel.updateCategory("保留")
        val type = CustomType(
            id = 11L, category = CustomCategory.SUBSCRIPTION_CATEGORY,
            name = "其他分类", sortOrder = 0
        )
        coEvery { customTypeRepository.deleteTypeById(11L) } returns Unit
        viewModel.deleteCustomType(type)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.category).isEqualTo("保留")
    }

    @Test
    fun `WEEKLY cycle nextBillingDate is 7 days after startDate`() = runTest {
        val start = System.currentTimeMillis()
        val next = computeNextBillingDate(start, SubscriptionCycle.WEEKLY, "Asia/Shanghai")
        val diffDays = (next - start) / (24L * 60 * 60 * 1000)
        assertThat(diffDays).isEqualTo(7)
    }

    @Test
    fun `QUARTERLY cycle nextBillingDate is ~3 months after startDate`() = runTest {
        val start = System.currentTimeMillis()
        val next = computeNextBillingDate(start, SubscriptionCycle.QUARTERLY, "Asia/Shanghai")
        assertThat(next).isGreaterThan(start + 80L * 24 * 60 * 60 * 1000)
        assertThat(next).isLessThan(start + 95L * 24 * 60 * 60 * 1000)
    }

    @Test
    fun `YEARLY cycle nextBillingDate is ~365 days after startDate`() = runTest {
        val start = System.currentTimeMillis()
        val next = computeNextBillingDate(start, SubscriptionCycle.YEARLY, "Asia/Shanghai")
        val diffDays = (next - start) / (24L * 60 * 60 * 1000)
        assertThat(diffDays).isIn(364L..366L)
    }

    @Test
    fun `invalid timezone falls back to system default`() = runTest {
        val start = System.currentTimeMillis()
        val invalidResult = computeNextBillingDate(start, SubscriptionCycle.MONTHLY, "Invalid/Timezone")
        // 无效时区回退到系统默认，仍应正确计算约 30 天后
        assertThat(invalidResult).isGreaterThan(start)
        assertThat(invalidResult).isGreaterThan(start + 25L * 24 * 60 * 60 * 1000)
        assertThat(invalidResult).isLessThan(start + 35L * 24 * 60 * 60 * 1000)
    }

    @Test
    fun `updateCycle with MONTHLY recalculates nextBillingDate correctly`() = runTest {
        viewModel.updateCycle(SubscriptionCycle.MONTHLY)
        val state = viewModel.uiState.value
        val diffMs = state.nextBillingDate - state.startDate
        // MONTHLY 约 28-31 天
        assertThat(diffMs).isGreaterThan(27L * 24 * 60 * 60 * 1000)
        assertThat(diffMs).isLessThan(32L * 24 * 60 * 60 * 1000)
    }
}
