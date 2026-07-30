package com.tang.prm.feature.divination

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.divination.model.DivinationRecord
import com.tang.prm.engine.divination.model.LiuyaoData
import com.tang.prm.engine.divination.model.MeihuaData
import com.tang.prm.domain.divination.repository.DivinationRepository
import com.tang.prm.engine.divination.liuyao.LiuyaoEngine
import com.tang.prm.engine.divination.liuyao.YaoCastResult
import com.tang.prm.engine.divination.meihua.MeihuaEngine
import com.tang.prm.engine.divination.data.ExternalOmenOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DivinationMethod {
    object Liuyao : DivinationMethod()
    object Meihua : DivinationMethod()
}

sealed class MeihuaMethodType {
    object Time : MeihuaMethodType()
    object Number : MeihuaMethodType()
    object Random : MeihuaMethodType()
    object External : MeihuaMethodType()
}

data class DivinationUiState(
    val selectedMethod: DivinationMethod = DivinationMethod.Meihua,
    val selectedMeihuaMethod: MeihuaMethodType = MeihuaMethodType.Time,
    val liuyaoCast: LiuyaoCastState = LiuyaoCastState(),
    val meihuaInput: MeihuaInputState = MeihuaInputState(),
    val aiSession: AiSessionState = AiSessionState(),
    val dialog: DivinationDialogState = DivinationDialogState()
)

/** 六爻起卦状态：摇卦进度与结果 */
data class LiuyaoCastState(
    val data: LiuyaoData? = null,
    val currentYaoIndex: Int = 0,
    val yaoResults: List<Int> = emptyList(),
    val lastCoinFlips: List<Int> = emptyList()
)

/** 梅花起卦输入状态：数字、外应等 */
data class MeihuaInputState(
    val data: MeihuaData? = null,
    val numberInput: String = "",
    val numberInputB: String = "",
    val externalSelections: Map<String, ExternalOmenOption> = emptyMap(),
    val externalCount: String = ""
)

/** AI 解读会话状态 */
data class AiSessionState(
    val currentQuestion: String = "",
    val currentAiAnalysis: String = ""
)

/** 对话/进度状态：错误提示与起卦中标志 */
data class DivinationDialogState(
    val inputError: String = "",
    val isCasting: Boolean = false
)

@HiltViewModel
class DivinationViewModel @Inject constructor(
    private val repository: DivinationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DivinationUiState())
    val uiState: StateFlow<DivinationUiState> = _uiState.asStateFlow()

    private val _lastSavedRecordId = MutableStateFlow(0L)

    /**
     * 暂存 AI 分析文本。当 [saveResult] 尚未完成（[_lastSavedRecordId] 仍为 0）时，
     * [persistAiAnalysis] 会将分析内容暂存于此；[saveResult] 完成后会检查并写入。
     */
    private var pendingAiAnalysis: String? = null

    fun selectMethod(method: DivinationMethod) {
        _uiState.update { it.copy(selectedMethod = method) }
    }

    fun selectMeihuaMethod(method: MeihuaMethodType) {
        _uiState.update { it.copy(selectedMeihuaMethod = method) }
    }

    fun updateNumberInput(input: String) {
        _uiState.update { it.copy(meihuaInput = it.meihuaInput.copy(numberInput = input)) }
    }

    fun updateNumberInputB(input: String) {
        _uiState.update { it.copy(meihuaInput = it.meihuaInput.copy(numberInputB = input)) }
    }

    fun updateExternalSelection(category: String, option: ExternalOmenOption?) {
        _uiState.update { state ->
            val updated = if (option != null) {
                state.meihuaInput.externalSelections + (category to option)
            } else {
                state.meihuaInput.externalSelections - category
            }
            state.copy(meihuaInput = state.meihuaInput.copy(externalSelections = updated))
        }
    }

    fun updateExternalCount(input: String) {
        if (input.isEmpty() || input.all { it.isDigit() }) {
            _uiState.update { it.copy(meihuaInput = it.meihuaInput.copy(externalCount = input)) }
        }
    }

    fun updateQuestion(q: String) {
        _uiState.update { it.copy(aiSession = it.aiSession.copy(currentQuestion = q)) }
    }

    fun updateAiAnalysis(analysis: String) {
        _uiState.update { it.copy(aiSession = it.aiSession.copy(currentAiAnalysis = analysis)) }
    }

    /**
     * 持久化 AI 分析到数据库。若 [saveResult] 尚未完成则暂存，由 [saveResult] 完成后写入。
     * 与 [updateAiAnalysis] 分离，避免 UI 状态突变中夹带持久化副作用（B-3）。
     */
    fun persistAiAnalysis(analysis: String) {
        val recordId = _lastSavedRecordId.value
        if (recordId > 0) {
            viewModelScope.launch {
                repository.updateAiAnalysis(recordId, analysis)
            }
        } else {
            pendingAiAnalysis = analysis
        }
    }

    fun castNextYao() {
        val state = _uiState.value
        if (state.liuyaoCast.currentYaoIndex >= LiuyaoEngine.YAO_COUNT) return
        val result: YaoCastResult = LiuyaoEngine.castNextYao()
        _uiState.update { it.copy(
            liuyaoCast = it.liuyaoCast.copy(
                lastCoinFlips = result.flips,
                yaoResults = it.liuyaoCast.yaoResults + result.total,
                currentYaoIndex = it.liuyaoCast.currentYaoIndex + 1
            )
        ) }
    }

    fun generateLiuyaoResult() {
        val state = _uiState.value
        if (state.liuyaoCast.yaoResults.size != LiuyaoEngine.YAO_COUNT) return
        _uiState.update { it.copy(liuyaoCast = it.liuyaoCast.copy(data = LiuyaoEngine.generate(yaoArray = state.liuyaoCast.yaoResults))) }
    }

    fun generateMeihuaResult() {
        val state = _uiState.value
        _uiState.update { it.copy(dialog = it.dialog.copy(isCasting = true, inputError = "")) }
        val result = when (state.selectedMeihuaMethod) {
            MeihuaMethodType.Time -> MeihuaEngine.generate(method = MeihuaEngine.Method.TIME)
            MeihuaMethodType.Number -> {
                val (numA, numB) = validateNumberInput(
                    state.meihuaInput.numberInput,
                    state.meihuaInput.numberInputB
                ).getOrElse { e ->
                    setDialogError(e.message ?: "输入无效")
                    return
                }
                MeihuaEngine.generate(method = MeihuaEngine.Method.NUMBER, number = numA, numberB = numB)
            }
            MeihuaMethodType.Random -> MeihuaEngine.generate(method = MeihuaEngine.Method.RANDOM)
            MeihuaMethodType.External -> {
                val count = validateExternalCount(state.meihuaInput.externalCount)
                    .getOrElse { e ->
                        setDialogError(e.message ?: "输入无效")
                        return
                    }
                MeihuaEngine.generate(
                    method = MeihuaEngine.Method.EXTERNAL,
                    externalSelections = state.meihuaInput.externalSelections,
                    externalCount = count
                )
            }
        }
        _uiState.update { it.copy(meihuaInput = it.meihuaInput.copy(data = result), dialog = it.dialog.copy(isCasting = false)) }
    }

    fun resetLiuyao() {
        _uiState.update { it.copy(
            liuyaoCast = LiuyaoCastState(),
            aiSession = AiSessionState()
        ) }
        _lastSavedRecordId.value = 0
    }

    fun resetMeihua() {
        _uiState.update { it.copy(
            meihuaInput = MeihuaInputState(),
            aiSession = AiSessionState()
        ) }
        _lastSavedRecordId.value = 0
    }

    fun saveResult() {
        val state = _uiState.value
        val json = encodeResultJson(state.liuyaoCast.data, state.meihuaInput.data) ?: return
        viewModelScope.launch {
            val recordId = repository.saveRecord(
                DivinationRecord(
                    method = state.selectedMethod.toMethodString(),
                    question = state.aiSession.currentQuestion,
                    resultJson = json,
                    createdAt = System.currentTimeMillis(),
                    aiAnalysis = state.aiSession.currentAiAnalysis
                )
            )
            _lastSavedRecordId.value = recordId

            // B-2 修复：保存完成后回写暂存的 AI 分析（若有）
            pendingAiAnalysis?.let { analysis ->
                repository.updateAiAnalysis(recordId, analysis)
                pendingAiAnalysis = null
            }
        }
    }

    // --- Q-1/Q-2 提取的私有方法 ---

    private fun DivinationMethod.toMethodString(): String = when (this) {
        is DivinationMethod.Liuyao -> "liuyao"
        is DivinationMethod.Meihua -> "meihua"
    }

    private fun encodeResultJson(liuyao: LiuyaoData?, meihua: MeihuaData?): String? =
        when (val d = liuyao ?: meihua) {
            is LiuyaoData -> DivinationJson.encodeToString(LiuyaoData.serializer(), d)
            is MeihuaData -> DivinationJson.encodeToString(MeihuaData.serializer(), d)
            else -> null
        }

    private fun validateNumberInput(input: String, inputB: String): Result<Pair<Int, Int>> {
        val numA = input.toIntOrNull()
        val numB = inputB.toIntOrNull()
        return if (numA == null || numB == null || numA <= 0 || numB <= 0) {
            Result.failure(IllegalArgumentException("请输入大于0的数字"))
        } else {
            Result.success(numA to numB)
        }
    }

    private fun validateExternalCount(count: String): Result<Int> {
        val n = count.toIntOrNull()
        return if (n == null || n <= 0) {
            Result.failure(IllegalArgumentException("外应数必须大于0"))
        } else {
            Result.success(n)
        }
    }

    private fun setDialogError(error: String) {
        _uiState.update { it.copy(dialog = it.dialog.copy(inputError = error, isCasting = false)) }
    }
}
