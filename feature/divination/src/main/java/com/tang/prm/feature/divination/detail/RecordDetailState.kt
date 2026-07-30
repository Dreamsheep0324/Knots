package com.tang.prm.feature.divination.detail

import com.tang.prm.domain.divination.model.DivinationRecord
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.engine.divination.model.LiuyaoData
import com.tang.prm.engine.divination.model.MeihuaData
import com.tang.prm.feature.divination.components.LiuyaoYaoRecord
import com.tang.prm.feature.divination.components.toYaoRecords
import com.tang.prm.feature.divination.decodeDivinationRecord

/**
 * 记录详情的渲染状态（Q-8：从 [RecordDetailScreen] 提取的纯数据模型）。
 *
 * 由 [DivinationRecord.toDetailState] 构造，封装从 [LiuyaoData]/[MeihuaData] 提取的
 * 30+ 展示字段。将数据准备与 UI 渲染分离，使 [RecordDetailScreen] 仅负责渲染，
 * 本函数可独立单测。
 */
internal data class RecordDetailState(
    val isMeihua: Boolean,
    val methodLabel: String,
    val originalName: String,
    val changedName: String,
    val interName: String,
    val calculationMethod: String,
    val ganzhiStr: String,
    val dateStr: String,
    val description: String,
    val guaciMeaning: String,
    val hexagramMeaning: String,
    val tiYongRelation: String,
    val season: String,
    val tiSeasonState: String,
    val yongSeasonState: String,
    val inter1Relation: String,
    val inter2Relation: String,
    val changedRelation: String,
    val tiGuaName: String,
    val tiGuaElement: String,
    val tiGuaNature: String,
    val yongGuaName: String,
    val yongGuaElement: String,
    val yongGuaNature: String,
    val movingYaoName: String,
    val movingYaoDesc: String,
    val palaceName: String,
    val palaceWuxing: String,
    val voidBranches: List<String>,
    val specialPattern: String?,
    val specialAdvice: String?,
    val isChaotic: Boolean,
    val chaoticReason: String,
    val changingYaos: List<ChangingYaoInfo>,
    val yaosDetail: List<LiuyaoYaoRecord>,
    val lowerName: String,
    val upperName: String,
    val aiAnalysis: String
)

/**
 * 将 [DivinationRecord] 解码并提取为 [RecordDetailState]（Q-8 纯函数）。
 *
 * 内部根据 `record.method` 分派到 [LiuyaoData] 或 [MeihuaData] 的解码路径，
 * 然后提取所有展示字段。解码失败时返回全空字段的兜底状态。
 */
internal fun DivinationRecord.toDetailState(): RecordDetailState {
    val isMeihua = method == "meihua"
    val liuyaoData: LiuyaoData? = if (!isMeihua) decodeDivinationRecord(resultJson) else null
    val meihuaData: MeihuaData? = if (isMeihua) decodeDivinationRecord(resultJson) else null

    val ganzhi = liuyaoData?.ganzhi ?: meihuaData?.ganzhi
    val ganzhiStr = if (ganzhi != null) {
        "${ganzhi.year} ${ganzhi.month} ${ganzhi.day} ${ganzhi.hour}"
    } else ""

    val mainHexagram = meihuaData?.mainHexagram
    val analysis = meihuaData?.analysis
    val tiGua = meihuaData?.tiGua
    val yongGua = meihuaData?.yongGua
    val movingYao = meihuaData?.movingYao
    val palace = liuyaoData?.palace

    return RecordDetailState(
        isMeihua = isMeihua,
        methodLabel = if (isMeihua) "梅花" else "六爻",
        originalName = liuyaoData?.originalName ?: meihuaData?.originalName ?: "—",
        changedName = liuyaoData?.changedName ?: meihuaData?.changedName ?: "",
        interName = liuyaoData?.interName ?: meihuaData?.interName ?: "",
        calculationMethod = meihuaData?.calculation?.methodKey ?: "",
        ganzhiStr = ganzhiStr,
        dateStr = DateUtils.formatYearMonthDaySlashTime(createdAt),
        description = mainHexagram?.description
            ?: palace?.let { "${it.name}（${it.wuxing}）" } ?: "",
        guaciMeaning = mainHexagram?.guaciMeaning ?: "",
        hexagramMeaning = mainHexagram?.hexagramMeaning ?: "",
        tiYongRelation = analysis?.tiYongRelation ?: "",
        season = analysis?.season ?: "",
        tiSeasonState = analysis?.tiSeasonState ?: "",
        yongSeasonState = analysis?.yongSeasonState ?: "",
        inter1Relation = analysis?.inter1Relation ?: "",
        inter2Relation = analysis?.inter2Relation ?: "",
        changedRelation = analysis?.changedRelation ?: "",
        tiGuaName = tiGua?.name ?: "",
        tiGuaElement = tiGua?.element ?: "",
        tiGuaNature = tiGua?.nature ?: "",
        yongGuaName = yongGua?.name ?: "",
        yongGuaElement = yongGua?.element ?: "",
        yongGuaNature = yongGua?.nature ?: "",
        movingYaoName = movingYao?.yaoName ?: "",
        movingYaoDesc = movingYao?.description ?: "",
        palaceName = palace?.name ?: "",
        palaceWuxing = palace?.wuxing ?: "",
        voidBranches = liuyaoData?.voidBranches ?: emptyList(),
        specialPattern = liuyaoData?.specialPattern,
        specialAdvice = liuyaoData?.specialAdvice,
        isChaotic = liuyaoData?.isChaotic ?: false,
        chaoticReason = liuyaoData?.chaoticReason ?: "",
        changingYaos = liuyaoData?.changingYaos?.map { ChangingYaoInfo(it.position, it.type) }
            ?: emptyList(),
        yaosDetail = liuyaoData?.toYaoRecords() ?: emptyList(),
        lowerName = mainHexagram?.lower ?: "",
        upperName = mainHexagram?.upper ?: "",
        aiAnalysis = aiAnalysis
    )
}
