package com.tang.prm.feature.home

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import com.tang.prm.domain.model.*
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.usecase.HomeAggregateData
import com.tang.prm.domain.usecase.HomeDataAggregationUseCase
import com.tang.prm.domain.usecase.HomeSettingsUseCase
import com.tang.prm.domain.usecase.HomeStats
import com.tang.prm.domain.usecase.HomeStatsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class HomeViewModelTest {

    @MockK
    private lateinit var homeDataUseCase: HomeDataAggregationUseCase

    @MockK
    private lateinit var homeStatsUseCase: HomeStatsUseCase

    @MockK
    private lateinit var homeSettingsUseCase: HomeSettingsUseCase

    private lateinit var viewModel: HomeViewModel

    // D-2~D-5 修复：HomeAggregateData 仅保留 recentEvents/upcomingAnniversaries/pendingTodos
    private val emptyHomeData = HomeAggregateData(
        recentEvents = emptyList(),
        upcomingAnniversaries = emptyList(),
        pendingTodos = emptyList()
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        every { homeDataUseCase() } returns flowOf(emptyHomeData)
        every { homeStatsUseCase() } returns flowOf(HomeStats())
        every { homeSettingsUseCase.getDecorPhotoPath() } returns flowOf(null)
        every { homeSettingsUseCase.getHomeOrbitalMode() } returns flowOf(HomeOrbitalMode.ORBITAL)

        // A-1 修复：ViewModel 通过 HomeSettingsUseCase 访问 Repository，不再直接依赖 Repository
        viewModel = HomeViewModel(
            homeDataUseCase,
            homeStatsUseCase,
            homeSettingsUseCase
        )
    }

    @AfterEach
    fun tearDown() {
        // 取消 ViewModel 的 viewModelScope，清理 greetingFlow 在 Dispatchers.Default 上
        // 运行的无限循环协程，避免未捕获异常推迟到下一个测试
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun init_loadsStats() = runTest {
        val stats = HomeStats(giftCount = 5, contactCount = 10)
        every { homeStatsUseCase() } returns flowOf(stats)

        val freshViewModel = HomeViewModel(
            homeDataUseCase, homeStatsUseCase, homeSettingsUseCase
        )

        freshViewModel.uiState.test {
            // UnconfinedTestDispatcher 下首个 item 可能是 initial 或 combined
            var state = awaitItem()
            // A-2 修复：isLoading 嵌套在 data 中，stats 嵌套在 data.stats 中
            if (state.data.isLoading) {
                state = awaitItem()
            }
            assertThat(state.data.stats.giftCount).isEqualTo(5)
            assertThat(state.data.stats.contactCount).isEqualTo(10)
            cancelAndIgnoreRemainingEvents()
        }
        // 清理 freshViewModel 的协程，避免 greetingFlow 在 Default 调度器上泄漏
        freshViewModel.viewModelScope.cancel()
    }

    // #3 修复：补充 retry / error / dialog / setDecorPhotoPath 测试覆盖

    @Test
    fun retry_afterError_reloadsData() = runTest {
        // 首次上游抛异常，第二次返回正常数据——用 answers + 计数器确保调用顺序可靠
        var statsCallCount = 0
        every { homeStatsUseCase() } answers {
            statsCallCount++
            if (statsCallCount == 1) {
                flow { throw IOException("network down") }
            } else {
                flowOf(HomeStats(contactCount = 42))
            }
        }

        val freshViewModel = HomeViewModel(
            homeDataUseCase, homeStatsUseCase, homeSettingsUseCase
        )

        // 启动一个长期订阅者，驱动 WhileSubscribed 上游
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            freshViewModel.uiState.collect { /* no-op，仅保持订阅活跃 */ }
        }
        // 仅跑当前批次挂起任务；不调用 advanceUntilIdle——greetingFlow 的
        // while(true) { emit(); delay(boundary) } 会让 advanceUntilIdle 永不返回。
        runCurrent()

        // 首次：上游异常，.catch 应发射 error 态
        assertEquals(1, statsCallCount)
        assertNotNull(freshViewModel.uiState.value.data.error)

        // 触发 retry：flatMapLatest 重新订阅上游，第二次返回正常数据
        assertTrue(freshViewModel.retry())
        runCurrent()

        // 验证 retry 触发了新一次上游调用并清除错误态
        assertEquals(2, statsCallCount)
        assertNull(freshViewModel.uiState.value.data.error)
        assertThat(freshViewModel.uiState.value.data.stats.contactCount).isEqualTo(42)

        collectJob.cancel()
        freshViewModel.viewModelScope.cancel()
    }

    @Test
    fun combine_error_emitsErrorState() = runTest {
        // 上游持续抛异常
        every { homeStatsUseCase() } returns flow {
            throw IllegalStateException("database corrupted")
        }

        val freshViewModel = HomeViewModel(
            homeDataUseCase, homeStatsUseCase, homeSettingsUseCase
        )

        freshViewModel.uiState.test {
            var state = awaitItem()
            if (state.data.isLoading) state = awaitItem()
            // B-2/A-5 修复：catch 捕获异常，发射 isLoading=false + error 态
            assertThat(state.data.isLoading).isFalse()
            assertTrue(state.data.error is IllegalStateException)
            cancelAndIgnoreRemainingEvents()
        }
        freshViewModel.viewModelScope.cancel()
    }

    @Test
    fun consumeTransientError_clearsDialogError() = runTest {
        coEvery { homeSettingsUseCase.setDecorPhotoPath(any()) } throws IOException("write failed")

        val freshViewModel = HomeViewModel(
            homeDataUseCase, homeStatsUseCase, homeSettingsUseCase
        )

        freshViewModel.uiState.test {
            // 跳过初始 loading
            var state = awaitItem()
            if (state.data.isLoading) state = awaitItem()

            // 触发写操作失败，应将异常写入 transientError
            freshViewModel.setDecorPhotoPath("/invalid/path")
            // 等待 launchWithErrorHandling 协程执行
            state = awaitItem()
            while (state.dialog.transientError == null) {
                state = awaitItem()
            }
            assertNotNull(state.dialog.transientError)

            // 消费后清空
            freshViewModel.consumeTransientError()
            state = awaitItem()
            assertNull(state.dialog.transientError)
            cancelAndIgnoreRemainingEvents()
        }
        freshViewModel.viewModelScope.cancel()
    }

    @Test
    fun setDecorPhotoPath_success_invokesUseCase() = runTest {
        coEvery { homeSettingsUseCase.setDecorPhotoPath("/new/path") } returns Unit

        val freshViewModel = HomeViewModel(
            homeDataUseCase, homeStatsUseCase, homeSettingsUseCase
        )

        freshViewModel.setDecorPhotoPath("/new/path")

        // 验证 useCase 被调用
        coVerify(exactly = 1) { homeSettingsUseCase.setDecorPhotoPath("/new/path") }
        freshViewModel.viewModelScope.cancel()
    }
}
