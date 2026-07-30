package com.tang.prm.feature.divination

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.divination.model.DivinationRecord
import com.tang.prm.domain.divination.repository.DivinationRepository
import io.mockk.coEvery
import io.mockk.coVerify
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
class DivinationHistoryViewModelTest {

    private lateinit var repository: DivinationRepository
    private lateinit var viewModel: DivinationHistoryViewModel

    private val testRecord = DivinationRecord(
        id = 1L,
        method = "meihua",
        question = "Test question",
        resultJson = "{}",
        createdAt = System.currentTimeMillis()
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = mockk()
        coEvery { repository.getAllRecords() } returns flowOf(listOf(testRecord))
        coEvery { repository.deleteRecord(any()) } returns Unit

        viewModel = DivinationHistoryViewModel(repository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initLoadsRecords() = runTest {
        viewModel.records.test {
            val records = awaitItem()
            assertThat(records).hasSize(1)
            assertThat(records.first()).isEqualTo(testRecord)
        }
    }

    @Test
    fun deleteRecordCallsRepository() = runTest {
        viewModel.deleteRecord(testRecord)
        coVerify { repository.deleteRecord(testRecord) }
    }

    // --- T-9: 补充空列表、多记录、删除后列表更新测试 ---

    @Test
    fun emptyRecordsInitially() = runTest {
        coEvery { repository.getAllRecords() } returns flowOf(emptyList())
        val emptyViewModel = DivinationHistoryViewModel(repository)
        emptyViewModel.records.test {
            assertThat(awaitItem()).isEmpty()
        }
    }

    @Test
    fun multipleRecordsLoaded() = runTest {
        val records = listOf(testRecord, testRecord.copy(id = 2L, question = "second"))
        coEvery { repository.getAllRecords() } returns flowOf(records)
        val multiViewModel = DivinationHistoryViewModel(repository)
        multiViewModel.records.test {
            val loaded = awaitItem()
            assertThat(loaded).hasSize(2)
            assertThat(loaded[1].question).isEqualTo("second")
        }
    }

    @Test
    fun deleteRecordUpdatesListViaRepository() = runTest {
        val recordsFlow = MutableStateFlow(listOf(testRecord))
        coEvery { repository.getAllRecords() } returns recordsFlow
        coEvery { repository.deleteRecord(any()) } answers {
            recordsFlow.value = emptyList()
        }
        val deleteViewModel = DivinationHistoryViewModel(repository)
        deleteViewModel.records.test {
            assertThat(awaitItem()).hasSize(1)
            deleteViewModel.deleteRecord(testRecord)
            assertThat(awaitItem()).isEmpty()
        }
    }
}
