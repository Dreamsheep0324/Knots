package com.tang.prm.feature.remember.anniversary

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.AnniversaryType
import com.tang.prm.domain.repository.AnniversaryRepository
import com.tang.prm.domain.usecase.GetAnniversaryDisplayUseCase
import com.tang.prm.domain.util.DateCalcUtils
import com.tang.prm.domain.util.DateUtils
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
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
class AnniversariesViewModelTest {

    private lateinit var anniversaryRepository: AnniversaryRepository
    private lateinit var getAnniversaryDisplayUseCase: GetAnniversaryDisplayUseCase
    private lateinit var viewModel: AnniversariesViewModel

    private val testAnniversary = Anniversary(
        id = 1L,
        contactId = 1L,
        name = "Test Birthday",
        type = AnniversaryType.BIRTHDAY,
        date = System.currentTimeMillis() + 86400000L,
        isRepeat = true
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(DateUtils)
        mockkObject(DateCalcUtils)
        every { DateCalcUtils.getNextBirthdayDate(any()) } returns System.currentTimeMillis() + 86400000L
        every { DateCalcUtils.getNextRepeatDate(any()) } returns System.currentTimeMillis() + 86400000L
        every { DateCalcUtils.calculateDaysInfo(any()) } returns DateCalcUtils.DaysInfo(daysPassed = 0, daysUntil = 1, isPast = false)
        every { DateCalcUtils.getTodayStart() } returns System.currentTimeMillis()

        anniversaryRepository = mockk()
        getAnniversaryDisplayUseCase = GetAnniversaryDisplayUseCase()
        every { anniversaryRepository.getAllAnniversaries() } returns flowOf(listOf(testAnniversary))

        viewModel = AnniversariesViewModel(anniversaryRepository, getAnniversaryDisplayUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(DateUtils)
        unmockkObject(DateCalcUtils)
    }

    @Test
    fun initLoadsAnniversaries() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.allAnniversaries).contains(testAnniversary)
            assertThat(state.isLoading).isFalse()
        }
    }

    @Test
    fun onTabSelectedUpdatesSelectedTab() = runTest {
        viewModel.onTabSelected(1)
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.selectedTab).isEqualTo(1)
        }
    }

    @Test
    fun onSearchQueryChangeUpdatesSearchState() = runTest {
        viewModel.onSearchQueryChange("Test")
        viewModel.searchState.test {
            val state = awaitItem()
            assertThat(state.query).isEqualTo("Test")
        }
    }

    // T-1 补充：行为测试（搜索过滤、Tab 列表差异、空数据）

    @Test
    fun searchQueryFiltersDisplayListByName() = runTest {
        val a1 = testAnniversary.copy(id = 1, name = "张三生日")
        val a2 = testAnniversary.copy(id = 2, name = "结婚纪念")
        every { anniversaryRepository.getAllAnniversaries() } returns flowOf(listOf(a1, a2))
        viewModel = AnniversariesViewModel(anniversaryRepository, getAnniversaryDisplayUseCase)

        // 订阅 uiState 以激活 stateIn(WhileSubscribed)
        val collectorJob = launch { viewModel.uiState.collect { } }

        viewModel.onSearchQueryChange("张三")
        // 等待 debounce（300ms）触发后再读取 uiState
        advanceUntilIdle()

        collectorJob.cancel()

        val state = viewModel.uiState.value
        assertThat(state.displayList).hasSize(1)
        assertThat(state.displayList.first().name).isEqualTo("张三生日")
    }

    @Test
    fun searchQueryFiltersDisplayListByContactName() = runTest {
        val a1 = testAnniversary.copy(id = 1, name = "生日", contactName = "李四")
        val a2 = testAnniversary.copy(id = 2, name = "纪念", contactName = "王五")
        every { anniversaryRepository.getAllAnniversaries() } returns flowOf(listOf(a1, a2))
        viewModel = AnniversariesViewModel(anniversaryRepository, getAnniversaryDisplayUseCase)

        val collectorJob = launch { viewModel.uiState.collect { } }

        viewModel.onSearchQueryChange("李四")
        advanceUntilIdle()

        collectorJob.cancel()

        val state = viewModel.uiState.value
        assertThat(state.displayList).hasSize(1)
        assertThat(state.displayList.first().contactName).isEqualTo("李四")
    }

    @Test
    fun tabUpcomingShowsOnlyUpcomingAnniversaries() = runTest {
        val upcoming = testAnniversary.copy(
            id = 1,
            name = "未来",
            type = AnniversaryType.BIRTHDAY,
            date = System.currentTimeMillis() + 86400000L,
            isRepeat = true
        )
        // 一次性已过期：type != BIRTHDAY + isRepeat=false → effectiveDate() = date（不走 mock）
        val past = testAnniversary.copy(
            id = 2,
            name = "过去",
            type = AnniversaryType.ANNIVERSARY,
            date = System.currentTimeMillis() - 86400000L,
            isRepeat = false
        )
        every { anniversaryRepository.getAllAnniversaries() } returns flowOf(listOf(upcoming, past))
        viewModel = AnniversariesViewModel(anniversaryRepository, getAnniversaryDisplayUseCase)

        val collectorJob = launch { viewModel.uiState.collect { } }

        viewModel.onTabSelected(1) // upcoming
        advanceUntilIdle()

        collectorJob.cancel()

        val state = viewModel.uiState.value
        assertThat(state.displayList).hasSize(1)
        assertThat(state.displayList.first().name).isEqualTo("未来")
    }

    @Test
    fun tabPastShowsOnlyPastAnniversaries() = runTest {
        val upcoming = testAnniversary.copy(
            id = 1,
            name = "未来",
            type = AnniversaryType.BIRTHDAY,
            date = System.currentTimeMillis() + 86400000L,
            isRepeat = true
        )
        val past = testAnniversary.copy(
            id = 2,
            name = "过去",
            type = AnniversaryType.ANNIVERSARY,
            date = System.currentTimeMillis() - 86400000L,
            isRepeat = false
        )
        every { anniversaryRepository.getAllAnniversaries() } returns flowOf(listOf(upcoming, past))
        viewModel = AnniversariesViewModel(anniversaryRepository, getAnniversaryDisplayUseCase)

        val collectorJob = launch { viewModel.uiState.collect { } }

        viewModel.onTabSelected(2) // past
        advanceUntilIdle()

        collectorJob.cancel()

        val state = viewModel.uiState.value
        assertThat(state.displayList).hasSize(1)
        assertThat(state.displayList.first().name).isEqualTo("过去")
    }

    @Test
    fun emptyDataShowsEmptyDisplayList() = runTest {
        every { anniversaryRepository.getAllAnniversaries() } returns flowOf(emptyList())
        viewModel = AnniversariesViewModel(anniversaryRepository, getAnniversaryDisplayUseCase)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.displayList).isEmpty()
        assertThat(state.allAnniversaries).isEmpty()
        assertThat(state.upcomingAnniversaries).isEmpty()
        assertThat(state.pastAnniversaries).isEmpty()
    }
}
