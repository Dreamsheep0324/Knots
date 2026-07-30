package com.tang.prm.feature.divination.detail

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.divination.model.DivinationRecord
import com.tang.prm.engine.divination.liuyao.LiuyaoEngine
import com.tang.prm.engine.divination.model.GanZhiInfo
import com.tang.prm.engine.divination.model.HexagramDetail
import com.tang.prm.engine.divination.model.MeihuaAnalysis
import com.tang.prm.engine.divination.model.MeihuaCalculation
import com.tang.prm.engine.divination.model.MeihuaData
import com.tang.prm.engine.divination.model.MovingYaoInfo
import com.tang.prm.engine.divination.model.TiYongGuaInfo
import com.tang.prm.feature.divination.DivinationJson
import kotlinx.serialization.encodeToString
import org.junit.jupiter.api.Test

class RecordDetailStateTest {

    @Test
    fun toDetailState_meihuaRecordExtractsAllFields() {
        val meihua = buildRealMeihuaData()
        val json = DivinationJson.encodeToString(MeihuaData.serializer(), meihua)
        val record = DivinationRecord(
            id = 1L,
            method = "meihua",
            question = "测试问题",
            resultJson = json,
            createdAt = 1700000000000L,
            aiAnalysis = "AI分析内容"
        )

        val state = record.toDetailState()

        assertThat(state.isMeihua).isTrue()
        assertThat(state.methodLabel).isEqualTo("梅花")
        assertThat(state.originalName).isEqualTo("火水未济")
        assertThat(state.changedName).isEqualTo("雷水解")
        assertThat(state.interName).isEqualTo("水火既济")
        assertThat(state.ganzhiStr).isEqualTo("甲辰 己巳 丙午 甲午")
        assertThat(state.tiGuaName).isEqualTo("离")
        assertThat(state.tiGuaElement).isEqualTo("火")
        assertThat(state.yongGuaName).isEqualTo("坎")
        assertThat(state.yongGuaElement).isEqualTo("水")
        assertThat(state.movingYaoName).isEqualTo("三爻")
        assertThat(state.aiAnalysis).isEqualTo("AI分析内容")
        assertThat(state.yaosDetail).isEmpty()
        assertThat(state.changingYaos).isEmpty()
    }

    @Test
    fun toDetailState_liuyaoRecordExtractsAllFields() {
        val liuyao = LiuyaoEngine.generate(yaoArray = listOf(7, 7, 8, 8, 9, 6))
        val json = DivinationJson.encodeToString(liuyao)
        val record = DivinationRecord(
            id = 2L,
            method = "liuyao",
            question = "六爻测试",
            resultJson = json,
            createdAt = 1700000000000L,
            aiAnalysis = ""
        )

        val state = record.toDetailState()

        assertThat(state.isMeihua).isFalse()
        assertThat(state.methodLabel).isEqualTo("六爻")
        assertThat(state.originalName).isNotEmpty()
        assertThat(state.yaosDetail).hasSize(6)
        assertThat(state.changingYaos).isNotEmpty()
        assertThat(state.palaceName).isNotEmpty()
        assertThat(state.voidBranches).isNotEmpty()
        assertThat(state.tiGuaName).isEmpty()
        assertThat(state.aiAnalysis).isEmpty()
    }

    @Test
    fun toDetailState_invalidJsonReturnsFallbackState() {
        val record = DivinationRecord(
            id = 3L,
            method = "meihua",
            question = "",
            resultJson = "{ invalid json }",
            createdAt = 1700000000000L,
            aiAnalysis = ""
        )

        val state = record.toDetailState()

        assertThat(state.isMeihua).isTrue()
        assertThat(state.originalName).isEqualTo("—")
        assertThat(state.ganzhiStr).isEmpty()
        assertThat(state.tiGuaName).isEmpty()
        assertThat(state.yaosDetail).isEmpty()
    }

    @Test
    fun toDetailState_unknownMethodReturnsFallbackState() {
        val record = DivinationRecord(
            id = 4L,
            method = "unknown",
            question = "",
            resultJson = "{}",
            createdAt = 1700000000000L,
            aiAnalysis = ""
        )

        val state = record.toDetailState()

        assertThat(state.isMeihua).isFalse()
        assertThat(state.methodLabel).isEqualTo("六爻")
        assertThat(state.originalName).isEqualTo("—")
    }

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
            tiSeasonState = "旺",
            yongSeasonState = "囚",
            tiYongRelation = "体克用",
            inter1Relation = "用克体",
            inter2Relation = "体生用",
            changedRelation = "用生体",
            changedTiYongRelation = "用生体"
        ),
        mainHexagram = HexagramDetail(
            name = "火水未济",
            symbol = "火水未济",
            upper = "离",
            lower = "坎",
            description = "未济：亨，小狐汔济，濡其尾，无攸利。",
            guaciMeaning = "卦辞含义",
            hexagramMeaning = "卦象含义"
        ),
        interHexagram = null,
        changedHexagram = null,
        yaosDetail = emptyList(),
        calculation = MeihuaCalculation(
            method = "时间起卦",
            methodKey = "time"
        )
    )
}
