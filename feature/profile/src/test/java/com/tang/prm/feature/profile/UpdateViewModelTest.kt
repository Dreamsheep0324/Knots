package com.tang.prm.feature.profile

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.UpdateResult
import com.tang.prm.domain.repository.UpdateRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class UpdateViewModelTest {

    @MockK
    private lateinit var updateRepository: UpdateRepository

    private lateinit var viewModel: UpdateViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = UpdateViewModel(updateRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    @DisplayName("初始状态")
    inner class InitTest {
        @Test
        fun state_isIdle() = runTest {
            assertThat(viewModel.updateState.value).isInstanceOf(UpdateCheckState.Idle::class.java)
        }
    }

    @Nested
    @DisplayName("checkForUpdate")
    inner class CheckForUpdateTest {
        @Test
        fun hasUpdate_setsHasUpdateState() = runTest {
            val result = UpdateResult.HasUpdate(
                latestVersion = "1.7.0",
                releaseUrl = "https://github.com/example/repo/releases/tag/v1.7.0"
            )
            coEvery { updateRepository.checkForUpdate(any()) } returns result
            viewModel.checkForUpdate("1.6.4")
            advanceUntilIdle()
            val state = viewModel.updateState.value
            assertThat(state).isInstanceOf(UpdateCheckState.HasUpdate::class.java)
            assertThat((state as UpdateCheckState.HasUpdate).update.latestVersion).isEqualTo("1.7.0")
        }

        @Test
        fun noUpdate_setsNoUpdateState() = runTest {
            coEvery { updateRepository.checkForUpdate(any()) } returns UpdateResult.NoUpdate
            viewModel.checkForUpdate("1.6.4")
            advanceUntilIdle()
            assertThat(viewModel.updateState.value).isInstanceOf(UpdateCheckState.NoUpdate::class.java)
        }

        @Test
        fun errorResult_setsErrorState() = runTest {
            coEvery { updateRepository.checkForUpdate(any()) } returns UpdateResult.Error("网络错误")
            viewModel.checkForUpdate("1.6.4")
            advanceUntilIdle()
            val state = viewModel.updateState.value
            assertThat(state).isInstanceOf(UpdateCheckState.Error::class.java)
            assertThat((state as UpdateCheckState.Error).message).isEqualTo("网络错误")
        }

        @Test
        fun exception_setsErrorState() = runTest {
            coEvery { updateRepository.checkForUpdate(any()) } throws RuntimeException("连接失败")
            viewModel.checkForUpdate("1.6.4")
            advanceUntilIdle()
            val state = viewModel.updateState.value
            assertThat(state).isInstanceOf(UpdateCheckState.Error::class.java)
            assertThat((state as UpdateCheckState.Error).message).isEqualTo("连接失败")
        }

        @Test
        fun checkForUpdate_whileChecking_isIgnored() = runTest {
            // 让 repository 调用挂起，使 ViewModel 停留在 Checking 状态
            coEvery { updateRepository.checkForUpdate(any()) } coAnswers {
                delay(1000)
                UpdateResult.NoUpdate
            }
            viewModel.checkForUpdate("1.6.4")  // 进入 Checking
            assertThat(viewModel.updateState.value).isInstanceOf(UpdateCheckState.Checking::class.java)

            // 在 Checking 时再次调用，应被原子守卫拒绝
            viewModel.checkForUpdate("1.6.4")

            advanceUntilIdle()
            // 仅第一次调用应到达 repository
            coVerify(exactly = 1) { updateRepository.checkForUpdate(any()) }
            assertThat(viewModel.updateState.value).isInstanceOf(UpdateCheckState.NoUpdate::class.java)
        }
    }

    @Nested
    @DisplayName("resetState")
    inner class ResetStateTest {
        @Test
        fun setsIdleState() = runTest {
            coEvery { updateRepository.checkForUpdate(any()) } returns UpdateResult.NoUpdate
            viewModel.checkForUpdate("1.6.4")
            advanceUntilIdle()
            viewModel.resetState()
            assertThat(viewModel.updateState.value).isInstanceOf(UpdateCheckState.Idle::class.java)
        }
    }
}
