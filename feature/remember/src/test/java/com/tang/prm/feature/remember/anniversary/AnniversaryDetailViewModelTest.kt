package com.tang.prm.feature.remember.anniversary

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.AnniversaryType
import com.tang.prm.domain.repository.AnniversaryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MockKExtension::class)
class AnniversaryDetailViewModelTest {

    private lateinit var anniversaryRepository: AnniversaryRepository
    private lateinit var viewModel: AnniversaryDetailViewModel

    private val testAnniversary = Anniversary(
        id = 1L,
        contactId = 1L,
        name = "Test Anniversary",
        type = AnniversaryType.ANNIVERSARY,
        date = System.currentTimeMillis()
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        anniversaryRepository = mockk()
        coEvery { anniversaryRepository.getAnniversaryById(any()) } returns flowOf(testAnniversary)
        coEvery { anniversaryRepository.deleteAnniversary(any()) } returns Unit
        viewModel = AnniversaryDetailViewModel(anniversaryRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadAnniversaryUpdatesUiState() = runTest {
        viewModel.loadAnniversary(1L)
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.anniversary).isEqualTo(testAnniversary)
            assertThat(state.isLoading).isFalse()
        }
    }

    @Test
    fun deleteAnniversaryCallsRepository() = runTest {
        viewModel.loadAnniversary(1L)
        viewModel.uiState.test {
            awaitItem()
        }
        viewModel.deleteAnniversary()
        coVerify { anniversaryRepository.deleteAnniversary(1L) }
    }

    // T-3 补充：id=0 初始状态、加载中状态、删除后状态

    @Test
    fun initialStateHasIsLoadingTrueAndNullAnniversary() = runTest {
        // stateIn 初始值：isLoading=true, anniversary=null
        val state = viewModel.uiState.value
        assertThat(state.isLoading).isTrue()
        assertThat(state.anniversary).isNull()
    }

    @Test
    fun loadAnniversaryWithZeroIdKeepsEmptyState() = runTest {
        viewModel.loadAnniversary(0L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.anniversary).isNull()
    }

    @Test
    fun deleteAnniversaryPreservesAnniversaryInState() = runTest {
        // 订阅 uiState 以激活 stateIn(WhileSubscribed)
        val collectorJob = launch { viewModel.uiState.collect { } }

        viewModel.loadAnniversary(1L)
        advanceUntilIdle()

        // 删除前 anniversary 存在
        assertThat(viewModel.uiState.value.anniversary).isNotNull()

        viewModel.deleteAnniversary()
        advanceUntilIdle()

        collectorJob.cancel()

        // 删除后 anniversary 仍保留在状态中（deleteAnniversary 不清除 uiState）
        assertThat(viewModel.uiState.value.anniversary).isNotNull()
        assertThat(viewModel.uiState.value.anniversary?.id).isEqualTo(1L)
    }
}
