package com.tang.prm.feature.divination

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.repository.AiRepository
import com.tang.prm.domain.repository.SettingsRepository
import com.tang.prm.engine.divination.prompt.LiuyaoPromptBuilder
import com.tang.prm.engine.divination.prompt.MeihuaPromptBuilder
import io.mockk.coEvery
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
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
class AiViewModelTest {

    private lateinit var aiRepository: AiRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var viewModel: AiViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        aiRepository = mockk()
        settingsRepository = mockk()

        every { settingsRepository.aiGender } returns flowOf("男")
        every { settingsRepository.aiBirthDate } returns flowOf("")
        every { settingsRepository.aiApiKey } returns flowOf("test-api-key")

        mockkObject(MeihuaPromptBuilder)
        every { MeihuaPromptBuilder.getSystemPrompt() } returns "system"
        every { MeihuaPromptBuilder.buildUserPrompt(any(), any(), any(), any()) } returns "user"

        mockkObject(LiuyaoPromptBuilder)
        every { LiuyaoPromptBuilder.getSystemPrompt() } returns "system"
        every { LiuyaoPromptBuilder.buildUserPrompt(any(), any(), any(), any()) } returns "user"

        viewModel = AiViewModel(aiRepository, settingsRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(MeihuaPromptBuilder)
        unmockkObject(LiuyaoPromptBuilder)
    }

    @Test
    fun initialStateIsIdle() = runTest {
        viewModel.state.test {
            assertThat(awaitItem()).isInstanceOf(AiDeepState.Idle::class.java)
        }
    }

    @Test
    fun startMeihuaAnalysisSetsLoadingThenResult() = runTest {
        coEvery { aiRepository.streamChat(any(), any()) } returns flowOf("chunk1", "chunk2")

        viewModel.startMeihuaAnalysis(
            data = mockk(),
            gender = "男",
            birthDate = "",
            question = "test"
        )

        viewModel.state.test {
            val state = awaitItem()
            assertThat(state).isInstanceOf(AiDeepState.Result::class.java)
            assertThat((state as AiDeepState.Result).content).isEqualTo("chunk1chunk2")
        }
    }

    @Test
    fun apiKeyNotConfiguredSetsError() = runTest {
        every { settingsRepository.aiApiKey } returns flowOf("")

        val errorViewModel = AiViewModel(aiRepository, settingsRepository)
        errorViewModel.startMeihuaAnalysis(
            data = mockk(),
            gender = "男",
            birthDate = "",
            question = "test"
        )

        errorViewModel.state.test {
            val state = awaitItem()
            assertThat(state).isInstanceOf(AiDeepState.Error::class.java)
        }
    }

    @Test
    fun resetSetsIdleState() = runTest {
        coEvery { aiRepository.streamChat(any(), any()) } returns flowOf("chunk")
        viewModel.startMeihuaAnalysis(
            data = mockk(),
            gender = "男",
            birthDate = "",
            question = "test"
        )
        viewModel.reset()
        viewModel.state.test {
            assertThat(awaitItem()).isInstanceOf(AiDeepState.Idle::class.java)
        }
    }

    // --- T-3: startLiuyaoAnalysis 测试 ---

    @Test
    fun startLiuyaoAnalysisSetsLoadingThenResult() = runTest {
        coEvery { aiRepository.streamChat(any(), any()) } returns flowOf("chunk1", "chunk2")

        viewModel.startLiuyaoAnalysis(
            data = mockk(),
            gender = "男",
            birthDate = "",
            question = "test"
        )

        viewModel.state.test {
            val state = awaitItem()
            assertThat(state).isInstanceOf(AiDeepState.Result::class.java)
            assertThat((state as AiDeepState.Result).content).isEqualTo("chunk1chunk2")
        }
    }

    // --- T-4: AI 错误类型映射测试（parseStreamEvent） ---

    @Test
    fun parseStreamEvent_plainChunkReturnsChunk() {
        val event = parseStreamEvent("hello")
        assertThat(event).isInstanceOf(AiStreamEvent.Chunk::class.java)
        assertThat((event as AiStreamEvent.Chunk).content).isEqualTo("hello")
    }

    @Test
    fun parseStreamEvent_errorTypesMapCorrectly() {
        val cases = listOf(
            "ERROR:NO_API_KEY" to AiErrorType.NO_API_KEY,
            "ERROR:INVALID_API_KEY" to AiErrorType.INVALID_API_KEY,
            "ERROR:RATE_LIMIT" to AiErrorType.RATE_LIMIT,
            "ERROR:SERVER_ERROR" to AiErrorType.SERVER_ERROR,
            "ERROR:NETWORK" to AiErrorType.NETWORK,
            "ERROR:EMPTY_RESPONSE" to AiErrorType.EMPTY_RESPONSE
        )
        cases.forEach { (input, expected) ->
            val event = parseStreamEvent(input)
            assertThat(event).isInstanceOf(AiStreamEvent.Error::class.java)
            assertThat((event as AiStreamEvent.Error).type).isEqualTo(expected)
        }
    }

    @Test
    fun parseStreamEvent_unknownErrorReturnsUnknown() {
        val event = parseStreamEvent("ERROR:UNRECOGNIZED_CODE")
        assertThat(event).isInstanceOf(AiStreamEvent.Error::class.java)
        assertThat((event as AiStreamEvent.Error).type).isEqualTo(AiErrorType.UNKNOWN)
    }

    @Test
    fun streamErrorEventSetsErrorMessage() = runTest {
        coEvery { aiRepository.streamChat(any(), any()) } returns flowOf("ERROR:NO_API_KEY")

        viewModel.startMeihuaAnalysis(
            data = mockk(),
            gender = "男",
            birthDate = "",
            question = "test"
        )

        viewModel.state.test {
            val state = awaitItem()
            assertThat(state).isInstanceOf(AiDeepState.Error::class.java)
            assertThat((state as AiDeepState.Error).message).isEqualTo(AiErrorType.NO_API_KEY.message)
        }
    }

    // --- T-5: AI 超时路径测试 ---

    @Test
    fun streamTimeoutSetsError() = runTest {
        coEvery { aiRepository.streamChat(any(), any()) } returns flow { delay(61_000) }

        viewModel.startMeihuaAnalysis(
            data = mockk(),
            gender = "男",
            birthDate = "",
            question = "test"
        )
        testScheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state).isInstanceOf(AiDeepState.Error::class.java)
        assertThat((state as AiDeepState.Error).message).contains("超时")
    }
}
