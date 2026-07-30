package com.tang.prm.feature.divination

import com.google.common.truth.Truth.assertThat
import com.tang.prm.engine.divination.model.GanZhiInfo
import com.tang.prm.engine.divination.model.HexagramDetail
import com.tang.prm.engine.divination.model.MeihuaAnalysis
import com.tang.prm.engine.divination.model.MeihuaCalculation
import com.tang.prm.engine.divination.model.MeihuaData
import com.tang.prm.engine.divination.model.MeihuaYaoDetail
import com.tang.prm.engine.divination.model.MovingYaoInfo
import com.tang.prm.engine.divination.model.TiYongGuaInfo
import com.tang.prm.engine.divination.model.LiuyaoData
import com.tang.prm.domain.divination.repository.DivinationRepository
import com.tang.prm.engine.divination.data.ExternalOmenData
import com.tang.prm.engine.divination.data.ExternalOmenOption
import com.tang.prm.engine.divination.liuyao.LiuyaoEngine
import com.tang.prm.engine.divination.liuyao.YaoCastResult
import com.tang.prm.engine.divination.meihua.MeihuaEngine
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.slot
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class DivinationViewModelTest {

    private lateinit var repository: DivinationRepository
    private lateinit var viewModel: DivinationViewModel

    private val realMeihuaData = buildRealMeihuaData()
    private val mockLiuyaoData = mockk<LiuyaoData>()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = mockk()
        coEvery { repository.saveRecord(any()) } returns 1L
        coEvery { repository.updateAiAnalysis(any(), any()) } returns Unit

        mockkObject(MeihuaEngine)
        every { MeihuaEngine.generate(method = MeihuaEngine.Method.TIME) } returns realMeihuaData
        every { MeihuaEngine.generate(method = MeihuaEngine.Method.NUMBER, number = any(), numberB = any()) } returns realMeihuaData
        every { MeihuaEngine.generate(method = MeihuaEngine.Method.RANDOM) } returns realMeihuaData
        every {
            MeihuaEngine.generate(
                method = MeihuaEngine.Method.EXTERNAL,
                externalSelections = any(),
                externalCount = any()
            )
        } returns realMeihuaData

        mockkObject(LiuyaoEngine)
        every { LiuyaoEngine.castNextYao() } returns YaoCastResult(flips = listOf(2, 3, 2), total = 7)
        every { LiuyaoEngine.generate(yaoArray = any()) } returns mockLiuyaoData

        viewModel = DivinationViewModel(repository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(MeihuaEngine)
        unmockkObject(LiuyaoEngine)
    }

    @Test
    fun castMeihuaByTimeGeneratesData() = runTest {
        viewModel.selectMethod(DivinationMethod.Meihua)
        viewModel.selectMeihuaMethod(MeihuaMethodType.Time)
        viewModel.generateMeihuaResult()
        assertThat(viewModel.uiState.value.meihuaInput.data).isNotNull()
        assertThat(viewModel.uiState.value.meihuaInput.data).isEqualTo(realMeihuaData)
    }

    @Test
    fun castMeihuaByNumberGeneratesData() = runTest {
        viewModel.selectMethod(DivinationMethod.Meihua)
        viewModel.selectMeihuaMethod(MeihuaMethodType.Number)
        viewModel.updateNumberInput("3")
        viewModel.updateNumberInputB("5")
        viewModel.generateMeihuaResult()
        assertThat(viewModel.uiState.value.meihuaInput.data).isNotNull()
    }

    @Test
    fun castMeihuaByNumberWithInvalidInputShowsError() = runTest {
        viewModel.selectMeihuaMethod(MeihuaMethodType.Number)
        viewModel.updateNumberInput("0")
        viewModel.updateNumberInputB("0")
        viewModel.generateMeihuaResult()
        assertThat(viewModel.uiState.value.dialog.inputError).isNotEmpty()
        assertThat(viewModel.uiState.value.meihuaInput.data).isNull()
    }

    @Test
    fun castLiuyaoGeneratesData() = runTest {
        viewModel.selectMethod(DivinationMethod.Liuyao)
        repeat(6) { viewModel.castNextYao() }
        viewModel.generateLiuyaoResult()
        assertThat(viewModel.uiState.value.liuyaoCast.data).isNotNull()
        assertThat(viewModel.uiState.value.liuyaoCast.data).isEqualTo(mockLiuyaoData)
    }

    @Test
    fun saveRecordCallsInsert() = runTest {
        viewModel.selectMethod(DivinationMethod.Meihua)
        viewModel.selectMeihuaMethod(MeihuaMethodType.Time)
        viewModel.generateMeihuaResult()
        viewModel.saveResult()
        coVerify { repository.saveRecord(any()) }
    }

    @Test
    fun persistAiAnalysis_queuedWhenSaveNotCompleted_thenFlushedOnSave() = runTest {
        viewModel.selectMethod(DivinationMethod.Meihua)
        viewModel.selectMeihuaMethod(MeihuaMethodType.Time)
        viewModel.generateMeihuaResult()

        // 在 saveResult 完成前调用 persistAiAnalysis，应暂存而非直接写库
        viewModel.persistAiAnalysis("AI 分析结果")
        coVerify(exactly = 0) { repository.updateAiAnalysis(any(), any()) }

        // saveResult 完成后应回写暂存的分析
        viewModel.saveResult()
        val analysisSlot = slot<String>()
        coVerify(exactly = 1) { repository.updateAiAnalysis(any(), capture(analysisSlot)) }
        assertThat(analysisSlot.captured).isEqualTo("AI 分析结果")
    }

    @Test
    fun persistAiAnalysis_writesDirectlyWhenRecordExists() = runTest {
        viewModel.selectMethod(DivinationMethod.Meihua)
        viewModel.selectMeihuaMethod(MeihuaMethodType.Time)
        viewModel.generateMeihuaResult()
        viewModel.saveResult()

        // 保存完成后再调用 persistAiAnalysis，应直接写库
        viewModel.persistAiAnalysis("后续分析")
        val analysisSlot = slot<String>()
        coVerify(exactly = 1) { repository.updateAiAnalysis(any(), capture(analysisSlot)) }
        assertThat(analysisSlot.captured).isEqualTo("后续分析")
    }

    @Test
    fun resetMeihuaClearsState() = runTest {
        viewModel.selectMeihuaMethod(MeihuaMethodType.Time)
        viewModel.generateMeihuaResult()
        viewModel.resetMeihua()
        assertThat(viewModel.uiState.value.meihuaInput.data).isNull()
        assertThat(viewModel.uiState.value.meihuaInput.numberInput).isEmpty()
        assertThat(viewModel.uiState.value.aiSession.currentQuestion).isEmpty()
    }

    // --- T-2: External/Random 起卦分支测试 ---

    @Test
    fun castMeihuaByRandomGeneratesData() = runTest {
        viewModel.selectMethod(DivinationMethod.Meihua)
        viewModel.selectMeihuaMethod(MeihuaMethodType.Random)
        viewModel.generateMeihuaResult()
        assertThat(viewModel.uiState.value.meihuaInput.data).isEqualTo(realMeihuaData)
        assertThat(viewModel.uiState.value.dialog.inputError).isEmpty()
    }

    @Test
    fun castMeihuaByExternalWithValidCountGeneratesData() = runTest {
        viewModel.selectMethod(DivinationMethod.Meihua)
        viewModel.selectMeihuaMethod(MeihuaMethodType.External)
        viewModel.updateExternalSelection("direction", ExternalOmenData.directionOptions.first())
        viewModel.updateExternalSelection("person", ExternalOmenData.personOptions.first())
        viewModel.updateExternalCount("5")
        viewModel.generateMeihuaResult()
        assertThat(viewModel.uiState.value.meihuaInput.data).isEqualTo(realMeihuaData)
        assertThat(viewModel.uiState.value.dialog.inputError).isEmpty()
    }

    @Test
    fun castMeihuaByExternalWithInvalidCountShowsError() = runTest {
        viewModel.selectMeihuaMethod(MeihuaMethodType.External)
        viewModel.updateExternalSelection("direction", ExternalOmenData.directionOptions.first())
        viewModel.updateExternalSelection("person", ExternalOmenData.personOptions.first())
        viewModel.updateExternalCount("0")
        viewModel.generateMeihuaResult()
        assertThat(viewModel.uiState.value.dialog.inputError).isNotEmpty()
        assertThat(viewModel.uiState.value.meihuaInput.data).isNull()
    }

    // --- T-6: resetLiuyao 测试 ---

    @Test
    fun resetLiuyaoClearsState() = runTest {
        viewModel.selectMethod(DivinationMethod.Liuyao)
        repeat(LiuyaoEngine.YAO_COUNT) { viewModel.castNextYao() }
        viewModel.generateLiuyaoResult()
        viewModel.updateQuestion("test question")
        viewModel.resetLiuyao()
        assertThat(viewModel.uiState.value.liuyaoCast.data).isNull()
        assertThat(viewModel.uiState.value.liuyaoCast.currentYaoIndex).isEqualTo(0)
        assertThat(viewModel.uiState.value.liuyaoCast.yaoResults).isEmpty()
        assertThat(viewModel.uiState.value.aiSession.currentQuestion).isEmpty()
    }

    // --- T-7: castNextYao 边界（>=6）测试 ---

    @Test
    fun castNextYaoAfterSixIsIgnored() = runTest {
        viewModel.selectMethod(DivinationMethod.Liuyao)
        repeat(LiuyaoEngine.YAO_COUNT) { viewModel.castNextYao() }
        assertThat(viewModel.uiState.value.liuyaoCast.currentYaoIndex).isEqualTo(LiuyaoEngine.YAO_COUNT)
        // 第 7 次调用应被忽略
        viewModel.castNextYao()
        assertThat(viewModel.uiState.value.liuyaoCast.currentYaoIndex).isEqualTo(LiuyaoEngine.YAO_COUNT)
        assertThat(viewModel.uiState.value.liuyaoCast.yaoResults).hasSize(LiuyaoEngine.YAO_COUNT)
    }

    // --- T-8: updateExternalCount/Selection 输入校验测试 ---

    @Test
    fun updateExternalCountRejectsNonDigit() = runTest {
        viewModel.updateExternalCount("abc")
        assertThat(viewModel.uiState.value.meihuaInput.externalCount).isEmpty()
        viewModel.updateExternalCount("123")
        assertThat(viewModel.uiState.value.meihuaInput.externalCount).isEqualTo("123")
    }

    @Test
    fun updateExternalSelectionTogglesOption() = runTest {
        val option: ExternalOmenOption = ExternalOmenData.directionOptions.first()
        // add
        viewModel.updateExternalSelection("direction", option)
        assertThat(viewModel.uiState.value.meihuaInput.externalSelections["direction"]).isEqualTo(option)
        // remove (pass null)
        viewModel.updateExternalSelection("direction", null)
        assertThat(viewModel.uiState.value.meihuaInput.externalSelections).doesNotContainKey("direction")
    }
}

/** 构造可被 kotlinx-serialization 序列化的真实 MeihuaData 测试夹具 */
private fun buildRealMeihuaData(): MeihuaData = MeihuaData(
    originalName = "火水未济",
    changedName = "雷水解",
    interName = "水火既济",
    ganzhi = GanZhiInfo(year = "甲辰", month = "己巳", day = "丙午", hour = "甲午"),
    timestamp = 1700000000000L,
    tiGua = TiYongGuaInfo(name = "离", element = "火", nature = "丽"),
    yongGua = TiYongGuaInfo(name = "坎", element = "水", nature = "险"),
    changedTiGua = TiYongGuaInfo(name = "震", element = "木", nature = "动"),
    changedYongGua = TiYongGuaInfo(name = "坎", element = "水", nature = "险"),
    movingYao = MovingYaoInfo(position = 3, description = "第3爻动", yaoName = "三爻"),
    analysis = MeihuaAnalysis(
        season = "夏",
        tiYongRelation = "用克体",
        tiSeasonState = "旺",
        yongSeasonState = "囚",
        inter1Relation = "生",
        inter2Relation = "克",
        changedRelation = "体克变",
        changedTiYongRelation = "用生体"
    ),
    mainHexagram = HexagramDetail(
        name = "火水未济",
        symbol = "☲☵",
        upper = "离",
        lower = "坎",
        description = "未济：亨，小狐汔济，濡其尾，无攸利。"
    ),
    interHexagram = HexagramDetail(
        name = "水火既济",
        symbol = "☵☲",
        upper = "坎",
        lower = "离",
        description = "既济：亨小，利贞，初吉终乱。"
    ),
    changedHexagram = HexagramDetail(
        name = "雷水解",
        symbol = "☳☵",
        upper = "震",
        lower = "坎",
        description = "解：利西南，无所往，其来复吉。"
    ),
    yaosDetail = listOf(
        MeihuaYaoDetail(position = 1, yaoType = "阳", isChanging = false, tiYong = "用"),
        MeihuaYaoDetail(position = 2, yaoType = "阴", isChanging = false, tiYong = "用"),
        MeihuaYaoDetail(position = 3, yaoType = "阳", isChanging = true, tiYong = "用"),
        MeihuaYaoDetail(position = 4, yaoType = "阴", isChanging = false, tiYong = "体"),
        MeihuaYaoDetail(position = 5, yaoType = "阳", isChanging = false, tiYong = "体"),
        MeihuaYaoDetail(position = 6, yaoType = "阳", isChanging = false, tiYong = "体")
    ),
    calculation = MeihuaCalculation(
        method = "时间起卦",
        methodKey = "TIME",
        month = 5,
        day = 15,
        timeZhiIndex = 6
    )
)
