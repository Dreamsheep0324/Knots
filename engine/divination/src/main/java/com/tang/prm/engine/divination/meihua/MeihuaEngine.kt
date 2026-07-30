package com.tang.prm.engine.divination.meihua

import com.tang.prm.engine.divination.core.DivinationMath
import com.tang.prm.engine.divination.model.*
import com.tang.prm.engine.divination.core.GanZhiCalculator
import com.tang.prm.engine.divination.core.WuXingHelper
import com.tang.prm.engine.divination.data.ExternalOmenData
import com.tang.prm.engine.divination.data.ExternalOmenOption
import com.tang.prm.engine.divination.data.HexagramData
import com.tang.prm.engine.divination.data.TrigramData
import java.util.Calendar
import java.util.Date

object MeihuaEngine {

    enum class Method { TIME, NUMBER, RANDOM, EXTERNAL }

    private val YAO_NAMES = listOf("初爻", "二爻", "三爻", "四爻", "五爻", "上爻")

    fun generate(
        method: Method = Method.TIME,
        number: Int = 0,
        numberB: Int = 0,
        externalSelections: Map<String, ExternalOmenOption> = emptyMap(),
        externalCount: Int = 0,
        customDate: Date? = null
    ): MeihuaData {
        val targetDate = customDate ?: Date()
        val calendar = Calendar.getInstance().apply { time = targetDate }
        val timestamp = targetDate.time

        val ganzhi = GanZhiCalculator.fromCalendar(calendar)
        val (lunarMonth, lunarDay) = GanZhiCalculator.getLunarMonthDay(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        val methodResult = when (method) {
            Method.TIME -> resolveTimeMethod(ganzhi, lunarMonth, lunarDay)
            Method.NUMBER -> resolveNumberMethod(number, numberB)
            Method.RANDOM -> resolveRandomMethod()
            Method.EXTERNAL -> resolveExternalMethod(externalSelections, externalCount)
        }

        val hexagrams = deriveHexagrams(methodResult)
        return buildMeihuaData(hexagrams, methodResult, ganzhi, calendar, timestamp)
    }

    /**
     * 卦象推导层：根据起卦策略结果，推导主卦、互卦、变卦、体用、爻详情。
     * 仅负责领域逻辑，不涉及最终 MeihuaData 的组装。
     */
    private fun deriveHexagrams(methodResult: MethodResult): HexagramSet {
        val upperTrigram = trigramByIndex(methodResult.upperTrigramIndex)
        val lowerTrigram = trigramByIndex(methodResult.lowerTrigramIndex)

        val mainHexagram = findHexagramByTrigrams(methodResult.upperTrigramIndex, methodResult.lowerTrigramIndex)

        val mainLines = lowerTrigram.lines + upperTrigram.lines
        val interLowerLines = mainLines.slice(1..3)
        val interUpperLines = mainLines.slice(2..4)
        val interLowerTrigram = TrigramData.findByLines(interLowerLines)
        val interUpperTrigram = TrigramData.findByLines(interUpperLines)
        val interHexagram = if (interLowerTrigram != null && interUpperTrigram != null) {
            findHexagramByTrigrams(interUpperTrigram.first, interLowerTrigram.first)
        } else null

        val changedLines = mainLines.toMutableList()
        changedLines[methodResult.movingYaoIndex - 1] = 1 - changedLines[methodResult.movingYaoIndex - 1]
        val changedLowerLines = changedLines.slice(0..2)
        val changedUpperLines = changedLines.slice(3..5)
        val changedLowerTrigram = TrigramData.findByLines(changedLowerLines)
        val changedUpperTrigram = TrigramData.findByLines(changedUpperLines)
        val changingHexagram = if (changedLowerTrigram != null && changedUpperTrigram != null) {
            findHexagramByTrigrams(changedUpperTrigram.first, changedLowerTrigram.first)
        } else null

        val tiYong = resolveTiYongByMovingYao(upperTrigram, lowerTrigram, methodResult.movingYaoIndex)
        val changedTiYong = if (changedUpperTrigram != null && changedLowerTrigram != null) {
            resolveTiYongByMovingYao(
                changedUpperTrigram.second,
                changedLowerTrigram.second,
                methodResult.movingYaoIndex
            )
        } else null

        // 体卦位于上卦还是下卦：动爻 > 3 → 上卦为用、下卦为体；否则上卦为体、下卦为用
        // 按位置判断而非按卦名比较，避免八纯卦（上下卦同名）时全部爻被标为"体"
        val tiIsUpper = methodResult.movingYaoIndex <= 3
        val yaosDetail = mainLines.mapIndexed { index, line ->
            val isUpperYao = index >= 3
            MeihuaYaoDetail(
                position = index + 1,
                yaoType = if (line == 1) "阳" else "阴",
                isChanging = index == methodResult.movingYaoIndex - 1,
                tiYong = if (isUpperYao == tiIsUpper) "体" else "用"
            )
        }

        return HexagramSet(
            mainHexagram = mainHexagram,
            interHexagram = interHexagram,
            changingHexagram = changingHexagram,
            upperTrigram = upperTrigram,
            lowerTrigram = lowerTrigram,
            interLowerTrigram = interLowerTrigram?.second,
            interUpperTrigram = interUpperTrigram?.second,
            changedLowerTrigram = changedLowerTrigram?.second,
            changedUpperTrigram = changedUpperTrigram?.second,
            tiYong = tiYong,
            changedTiYong = changedTiYong,
            yaosDetail = yaosDetail
        )
    }

    /**
     * 结果组装层：将推导出的卦象、体用、爻详情等中间结果，组装为最终的 [MeihuaData]。
     * 仅负责数据映射，不涉及卦象推导逻辑。
     */
    private fun buildMeihuaData(
        hexagrams: HexagramSet,
        methodResult: MethodResult,
        ganzhi: GanZhiInfo,
        calendar: Calendar,
        timestamp: Long
    ): MeihuaData {
        val season = WuXingHelper.getSeasonByJieQi(calendar)
        val tiSeasonState = WuXingHelper.getElementSeasonState(hexagrams.tiYong.tiGua.element, season)
        val yongSeasonState = WuXingHelper.getElementSeasonState(hexagrams.tiYong.yongGua.element, season)

        return MeihuaData(
            originalName = hexagrams.mainHexagram.name,
            changedName = hexagrams.changingHexagram?.name ?: "",
            interName = hexagrams.interHexagram?.name ?: "",
            ganzhi = ganzhi,
            timestamp = timestamp,
            tiGua = TiYongGuaInfo(hexagrams.tiYong.tiGua.name, hexagrams.tiYong.tiGua.element, hexagrams.tiYong.tiGua.nature),
            yongGua = TiYongGuaInfo(hexagrams.tiYong.yongGua.name, hexagrams.tiYong.yongGua.element, hexagrams.tiYong.yongGua.nature),
            changedTiGua = hexagrams.changedTiYong?.let { TiYongGuaInfo(it.tiGua.name, it.tiGua.element, it.tiGua.nature) },
            changedYongGua = hexagrams.changedTiYong?.let { TiYongGuaInfo(it.yongGua.name, it.yongGua.element, it.yongGua.nature) },
            movingYao = MovingYaoInfo(
                position = methodResult.movingYaoIndex,
                description = "第${methodResult.movingYaoIndex}爻动",
                yaoName = YAO_NAMES[methodResult.movingYaoIndex - 1]
            ),
            analysis = MeihuaAnalysis(
                season = season,
                tiYongRelation = WuXingHelper.getElementRelation(hexagrams.tiYong.yongGua.element, hexagrams.tiYong.tiGua.element),
                tiSeasonState = tiSeasonState,
                yongSeasonState = yongSeasonState,
                inter1Relation = hexagrams.interLowerTrigram?.let {
                    WuXingHelper.getElementRelation(it.element, hexagrams.tiYong.tiGua.element)
                } ?: "无",
                inter2Relation = hexagrams.interUpperTrigram?.let {
                    WuXingHelper.getElementRelation(it.element, hexagrams.tiYong.tiGua.element)
                } ?: "无",
                changedRelation = hexagrams.changedTiYong?.let {
                    // 变卦用卦与原卦体卦的五行关系
                    WuXingHelper.getElementRelation(it.yongGua.element, hexagrams.tiYong.tiGua.element)
                } ?: "无变卦",
                changedTiYongRelation = hexagrams.changedTiYong?.let {
                    // 变卦内部体用关系
                    WuXingHelper.getElementRelation(it.yongGua.element, it.tiGua.element)
                } ?: "无变卦"
            ),
            mainHexagram = HexagramDetail(
                hexagrams.mainHexagram.name, hexagrams.mainHexagram.symbol,
                hexagrams.upperTrigram.name, hexagrams.lowerTrigram.name, hexagrams.mainHexagram.description,
                hexagrams.mainHexagram.guaciMeaning, hexagrams.mainHexagram.hexagramMeaning
            ),
            interHexagram = hexagrams.interHexagram?.let {
                HexagramDetail(
                    it.name, it.symbol,
                    hexagrams.interUpperTrigram?.name ?: "", hexagrams.interLowerTrigram?.name ?: "", it.description,
                    it.guaciMeaning, it.hexagramMeaning
                )
            },
            changedHexagram = hexagrams.changingHexagram?.let {
                HexagramDetail(
                    it.name, it.symbol,
                    hexagrams.changedUpperTrigram?.name ?: "", hexagrams.changedLowerTrigram?.name ?: "", it.description,
                    it.guaciMeaning, it.hexagramMeaning
                )
            },
            yaosDetail = hexagrams.yaosDetail,
            calculation = methodResult.calculation
        )
    }

    private data class MethodResult(
        val upperTrigramIndex: Int,
        val lowerTrigramIndex: Int,
        val movingYaoIndex: Int,
        val calculation: MeihuaCalculation
    )

    private data class TiYongResult(
        val tiGua: TrigramInfo,
        val yongGua: TrigramInfo
    )

    /**
     * 卦象推导的中间结果集，避免 [deriveHexagrams] 与 [buildMeihuaData] 之间传递大量局部变量。
     */
    private data class HexagramSet(
        val mainHexagram: HexagramInfo,
        val interHexagram: HexagramInfo?,
        val changingHexagram: HexagramInfo?,
        val upperTrigram: TrigramInfo,
        val lowerTrigram: TrigramInfo,
        val interLowerTrigram: TrigramInfo?,
        val interUpperTrigram: TrigramInfo?,
        val changedLowerTrigram: TrigramInfo?,
        val changedUpperTrigram: TrigramInfo?,
        val tiYong: TiYongResult,
        val changedTiYong: TiYongResult?,
        val yaosDetail: List<MeihuaYaoDetail>
    )

    private fun resolveTimeMethod(ganzhi: GanZhiInfo, lunarMonth: Int, lunarDay: Int): MethodResult {
        val yearZhiIndex = GanZhiCalculator.getYearZhiIndex(ganzhi.year)
        val timeZhiIndex = GanZhiCalculator.getTimeZhiIndex(ganzhi.hour)

        val upperTrigramIndex = DivinationMath.mod1(yearZhiIndex + lunarMonth + lunarDay, 8)
        val lowerTrigramIndex = DivinationMath.mod1(yearZhiIndex + lunarMonth + lunarDay + timeZhiIndex, 8)
        val movingYaoIndex = DivinationMath.mod1(yearZhiIndex + lunarMonth + lunarDay + timeZhiIndex, 6)

        return MethodResult(
            upperTrigramIndex, lowerTrigramIndex, movingYaoIndex,
            MeihuaCalculation(
                method = "年月日时起卦法", methodKey = "time",
                yearZhi = ganzhi.year.substring(1, 2), yearZhiIndex = yearZhiIndex,
                month = lunarMonth, day = lunarDay,
                timeZhi = ganzhi.hour.substring(1, 2), timeZhiIndex = timeZhiIndex,
                upperTrigramIndex = upperTrigramIndex, lowerTrigramIndex = lowerTrigramIndex,
                movingYaoIndex = movingYaoIndex
            )
        )
    }

    private fun resolveNumberMethod(numberA: Int, numberB: Int): MethodResult {
        require(numberA > 0) { "第一组数字必须为正整数" }
        require(numberB > 0) { "第二组数字必须为正整数" }

        val upperTrigramIndex = DivinationMath.mod1(numberA, 8)
        val lowerTrigramIndex = DivinationMath.mod1(numberB, 8)
        val movingYaoIndex = DivinationMath.mod1(numberA + numberB, 6)

        return MethodResult(
            upperTrigramIndex, lowerTrigramIndex, movingYaoIndex,
            MeihuaCalculation(
                method = "数字起卦法", methodKey = "number",
                number = numberA, numberB = numberB,
                upperTrigramIndex = upperTrigramIndex, lowerTrigramIndex = lowerTrigramIndex,
                movingYaoIndex = movingYaoIndex
            )
        )
    }

    private fun resolveRandomMethod(): MethodResult {
        val upperTrigramIndex = (1..8).random()
        val lowerTrigramIndex = (1..8).random()
        val movingYaoIndex = (1..6).random()

        return MethodResult(
            upperTrigramIndex, lowerTrigramIndex, movingYaoIndex,
            MeihuaCalculation(
                method = "随机起卦法", methodKey = "random",
                upperTrigramIndex = upperTrigramIndex, lowerTrigramIndex = lowerTrigramIndex,
                movingYaoIndex = movingYaoIndex
            )
        )
    }

    private fun resolveExternalMethod(
        selections: Map<String, ExternalOmenOption>,
        count: Int
    ): MethodResult {
        val (upperTrigramIndex, lowerTrigramIndex, movingYaoIndex) =
            ExternalOmenData.resolveOmens(selections, count)

        val summary = ExternalOmenData.buildSummary(selections, count)

        return MethodResult(
            upperTrigramIndex, lowerTrigramIndex, movingYaoIndex,
            MeihuaCalculation(
                method = "外应起卦法", methodKey = "external",
                externalSummary = summary,
                upperTrigramIndex = upperTrigramIndex, lowerTrigramIndex = lowerTrigramIndex,
                movingYaoIndex = movingYaoIndex
            )
        )
    }

    private fun resolveTiYongByMovingYao(
        upper: TrigramInfo,
        lower: TrigramInfo,
        movingYaoIndex: Int
    ): TiYongResult {
        return if (movingYaoIndex > 3) {
            TiYongResult(tiGua = lower, yongGua = upper)
        } else {
            TiYongResult(tiGua = upper, yongGua = lower)
        }
    }

    private fun findHexagramByTrigrams(upperIndex: Int, lowerIndex: Int): HexagramInfo {
        val upperTrigram = trigramByIndex(upperIndex)
        val lowerTrigram = trigramByIndex(lowerIndex)
        val symbol = "${upperTrigram.symbol}${lowerTrigram.symbol}"
        return requireNotNull(HexagramData.findBySymbol(symbol)) {
            "未找到符号为 '$symbol' 的卦象（上卦索引=$upperIndex, 下卦索引=$lowerIndex）"
        }
    }

    /** 安全获取卦象信息：校验索引范围后 getValue，未来数据变更时 fail-fast 且错误信息有用 */
    private fun trigramByIndex(index: Int): TrigramInfo {
        require(index in 1..8) { "卦索引越界: $index（有效范围 1..8）" }
        return TrigramData.byIndex.getValue(index)
    }
}
