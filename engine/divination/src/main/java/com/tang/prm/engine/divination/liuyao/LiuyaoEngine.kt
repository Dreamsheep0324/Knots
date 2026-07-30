package com.tang.prm.engine.divination.liuyao

import com.tang.prm.engine.divination.model.*
import com.tang.prm.engine.divination.core.GanZhiCalculator
import com.tang.prm.engine.divination.core.WuXingHelper
import com.tang.prm.engine.divination.data.HexagramData
import com.tang.prm.engine.divination.data.NaJiaData
import com.tang.prm.engine.divination.data.PalaceData
import java.util.Calendar
import java.util.Date
import kotlin.random.Random

object LiuyaoEngine {

    // 六爻起卦公开常量
    const val YAO_COUNT = 6
    const val COIN_COUNT = 3
    const val COIN_YIN = 2
    const val COIN_YANG = 3

    // LCG（线性同余生成器）常量，来自 Numerical Recipes
    private const val LCG_MULTIPLIER = 1664525L
    private const val LCG_INCREMENT = 1013904223L
    private const val LCG_MODULUS = 2147483647L // 2^31 - 1
    private const val LCG_TIME_STEP = 1000L
    private const val LCG_COIN_STEP = 97L

    // 八宫世爻查找表：索引=世代（0=本宫/八纯，1-5=一世~五世，6=游魂，7=归魂）
    private val SHI_YAO_MAP = mapOf(0 to 6, 1 to 1, 2 to 2, 3 to 3, 4 to 4, 5 to 5, 6 to 4, 7 to 3)

    /**
     * 三钱起卦：模拟掷三枚铜钱一次，返回每枚正反面及总和。
     *
     * 总和含义：6=老阴（阴动）、7=少阳（阳）、8=少阴（阴）、9=老阳（阳动）。
     * 使用 [Random] 提供非确定性随机，符合手动摇卦的不可预测性。
     */
    fun castNextYao(): YaoCastResult {
        val flips = List(COIN_COUNT) {
            if (Random.nextBoolean()) COIN_YIN else COIN_YANG
        }
        return YaoCastResult(flips, flips.sum())
    }

    /**
     * 按卦名查询卦象信息（封装 engine.data 层访问）。
     * Feature 模块应通过此 API 获取卦象描述，而非直接访问 [HexagramData]。
     */
    fun getHexagramInfo(name: String): HexagramInfo? = HexagramData.findByName(name)

    fun generate(yaoArray: List<Int>? = null, customDate: Date? = null): LiuyaoData {
        val targetDate = customDate ?: Date()
        val calendar = Calendar.getInstance().apply { time = targetDate }

        val ganzhi = GanZhiCalculator.fromCalendar(calendar)
        val timestamp = targetDate.time

        val rawYaos = yaoArray ?: generateYaosByTime(timestamp, 6)
        val mainYaos = rawYaos.map { if (it == 7 || it == 9) "阳" else "阴" }
        val changedYaos = rawYaos.mapIndexed { index, yao ->
            when (yao) {
                6 -> "阳"
                9 -> "阴"
                else -> mainYaos[index]
            }
        }

        val mainBinary = mainYaos.map { if (it == "阳") "1" else "0" }.reversed().joinToString("")
        val changedBinary = changedYaos.map { if (it == "阳") "1" else "0" }.reversed().joinToString("")

        val interYaos = getInterHexagram(mainYaos)
        val interBinary = interYaos.map { if (it == "阳") "1" else "0" }.reversed().joinToString("")

        val mainHexagram = HexagramData.findByBinary(mainBinary)
            ?: throw IllegalStateException("无法识别主卦 (binary=$mainBinary)")
        val changedHexagram = HexagramData.findByBinary(changedBinary)
            ?: throw IllegalStateException("无法识别变卦 (binary=$changedBinary)")
        val interHexagram = HexagramData.findByBinary(interBinary)
            ?: throw IllegalStateException("无法识别互卦 (binary=$interBinary)")

        val palaceName = PalaceData.hexagramPalaceMap[mainHexagram.name]
            ?: throw IllegalStateException("无法识别卦宫 (hexagram=${mainHexagram.name})")
        val palace = PalaceData.palaces[palaceName]
            ?: throw IllegalStateException("无法识别宫数据 (palace=$palaceName)")

        val yaosInfo = getNaJiaAndLiuQin(mainHexagram.name, palace)
        val shiYing = getShiYing(mainHexagram.name, palaceName)
        val worldAndResponse = getWorldAndResponseArray(shiYing)

        val dayGan = ganzhi.day.substring(0, 1)
        val animals = WuXingHelper.getSixAnimals(dayGan)

        val voids = WuXingHelper.getVoidBranches(ganzhi.day)

        val changedYaosInfo = getNaJiaAndLiuQin(changedHexagram.name, palace)

        val changingYaos = rawYaos.mapIndexed { index, yao ->
            ChangingYao(
                position = index + 1,
                isChanging = yao == 6 || yao == 9,
                type = when (yao) { 6 -> "老阴"; 9 -> "老阳"; else -> "静爻" }
            )
        }.filter { it.isChanging }

        val special = getSpecialPattern(changingYaos.size, mainHexagram.name)

        val yaosDetail = yaosInfo.mapIndexed { index, info ->
            val isChanging = rawYaos[index] == 6 || rawYaos[index] == 9
            val changedInfo = if (isChanging) changedYaosInfo[index] else null
            LiuyaoYaoDetail(
                position = index + 1,
                rawValue = rawYaos[index],
                yaoType = mainYaos[index],
                isChanging = isChanging,
                changeType = when (rawYaos[index]) { 6 -> "老阴"; 9 -> "老阳"; else -> "静爻" },
                sixGod = animals[index],
                sixRelative = info.liuqin,
                najiaDizhi = info.dizhi,
                wuxing = info.wuxing,
                isWorld = shiYing.shi == index + 1,
                isResponse = shiYing.ying == index + 1,
                isVoid = voids.contains(info.dizhi),
                changedYao = changedInfo?.let {
                    ChangedYaoInfo(it.dizhi, it.wuxing, it.liuqin, voids.contains(it.dizhi))
                }
            )
        }

        return LiuyaoData(
            originalName = mainHexagram.name,
            changedName = changedHexagram.name,
            interName = interHexagram.name,
            ganzhi = ganzhi,
            timestamp = timestamp,
            yaoArray = rawYaos,
            changingYaos = changingYaos,
            sixGods = animals,
            sixRelatives = yaosInfo.map { it.liuqin },
            najiaDizhi = yaosInfo.map { it.dizhi },
            wuxing = yaosInfo.map { it.wuxing },
            worldAndResponse = worldAndResponse,
            voidBranches = voids,
            palace = PalaceInfo(palace.name, palace.wuxing),
            yaosDetail = yaosDetail,
            specialPattern = special.first,
            specialAdvice = special.second,
            isChaotic = special.third,
            chaoticReason = special.fourth
        )
    }

    private fun generateYaosByTime(timestamp: Long, count: Int): List<Int> =
        (0 until count).map { yaoIndex ->
            var total = 0
            for (coinIndex in 0..2) {
                val seed = (timestamp + yaoIndex * LCG_TIME_STEP + coinIndex * LCG_COIN_STEP) % LCG_MODULUS
                val bit = ((seed * LCG_MULTIPLIER + LCG_INCREMENT) % LCG_MODULUS) % 2
                total += if (bit == 0L) 2 else 3
            }
            total
        }

    private fun getInterHexagram(mainYaos: List<String>): List<String> {
        val interLower = mainYaos.slice(1..3)
        val interUpper = mainYaos.slice(2..4)
        return interLower + interUpper
    }

    private fun getNaJiaAndLiuQin(hexagramName: String, palace: PalaceData.Palace): List<YaoInfo> {
        val najiaDizhiArray = NaJiaData.hexagramNaJia[hexagramName]
            ?: throw IllegalStateException("无法找到纳甲数据 (hexagram=$hexagramName)")
        return najiaDizhiArray.map { dizhi ->
            val yaoWuxing = WuXingHelper.getWuXing(dizhi)
            val liuqin = WuXingHelper.getLiuQin(palace.wuxing, yaoWuxing)
            YaoInfo(dizhi, yaoWuxing, liuqin)
        }
    }

    private data class YaoInfo(val dizhi: String, val wuxing: String, val liuqin: String)

    private data class ShiYing(val shi: Int, val ying: Int)

    private fun getShiYing(hexagramName: String, palaceName: String): ShiYing {
        val hexagramsInPalace = PalaceData.palaceHexagrams[palaceName]
            ?: throw IllegalStateException("无法找到宫卦数据 (palace=$palaceName)")
        val generation = hexagramsInPalace.indexOf(hexagramName)
        // 数据不一致时 fail-fast，避免静默返回错误世应导致断卦错误
        require(generation >= 0) {
            "卦 '$hexagramName' 不在宫 '$palaceName' 的列表中（PalaceData 与 HexagramData 数据不一致）"
        }
        val shiYao = SHI_YAO_MAP.getValue(generation)
        val yingYao = if (shiYao + 3 > 6) shiYao - 3 else shiYao + 3
        return ShiYing(shiYao, yingYao)
    }

    private fun getWorldAndResponseArray(shiYing: ShiYing): List<String> {
        return (1..6).map { i ->
            when (i) {
                shiYing.shi -> "世"
                shiYing.ying -> "应"
                else -> ""
            }
        }
    }

    private data class SpecialResult(
        val first: String?,
        val second: String?,
        val third: Boolean,
        val fourth: String?
    )

    private fun getSpecialPattern(changingCount: Int, mainHexagramName: String): SpecialResult {
        return when {
            changingCount == 0 -> SpecialResult("静卦", "六爻安静，以本卦卦意和世应用神为主，不取变爻之象。", false, null)
            changingCount == 5 -> SpecialResult("独静卦", "五爻俱动，一爻独静。常见取法以独静爻为关键，同时兼看变卦所示趋势。", false, null)
            changingCount == 6 && mainHexagramName == "乾为天" ->
                SpecialResult("乾卦用九", "乾卦六爻皆动，宜以用九\"见群龙无首，吉\"为主，兼参之卦总势，不按常规逐爻细断。", false, null)
            changingCount == 6 && mainHexagramName == "坤为地" ->
                SpecialResult("坤卦用六", "坤卦六爻皆动，宜以用六\"利永贞\"为主，兼参之卦总势，不按常规逐爻细断。", false, null)
            changingCount == 6 ->
                SpecialResult("全动卦", "六爻全动，宜总观本卦与变卦气势，不宜按常规逐爻细碎分断。", true, "六爻全动，属于乱动卦。传统上此类卦不宜按常规多爻细断，宜另取用神旺衰总观。")
            else -> SpecialResult(null, null, false, null)
        }
    }
}

/**
 * 三钱起卦单次结果。
 *
 * @param flips 每枚铜钱的值（[LiuyaoEngine.COIN_YIN]=2 字面/[LiuyaoEngine.COIN_YANG]=3 背面）
 * @param total 三枚之和：6=老阴、7=少阳、8=少阴、9=老阳
 */
data class YaoCastResult(
    val flips: List<Int>,
    val total: Int
)
