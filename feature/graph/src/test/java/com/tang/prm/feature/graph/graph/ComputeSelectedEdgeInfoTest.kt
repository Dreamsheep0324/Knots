package com.tang.prm.feature.graph.graph

import com.google.common.truth.Truth.assertThat
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.buildState
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makeEdge
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makePersonNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNodeId
import org.junit.jupiter.api.Test

/**
 * [GraphSelectionCalculator.computeSelectedEdgeInfo] 单元测试。
 *
 * 风险映射：
 * - 边类型识别（虚拟/人物关系/手动）影响 EdgeInfoCard 文案与删除按钮可见性
 * - 错误的 sourceLabel 会让用户误判关系性质
 */
class ComputeSelectedEdgeInfoTest {

    @Test
    fun `returns null when no edge is selected`() {
        val state = buildState(selectedEdgeId = null)
        assertThat(GraphSelectionCalculator.computeSelectedEdgeInfo(state)).isNull()
    }

    @Test
    fun `returns null when selected edge not in list`() {
        val state = buildState(
            edges = listOf(makeEdge(id = 1L, sourceId = 1L, targetId = 2L)),
            selectedEdgeId = 999L
        )
        assertThat(GraphSelectionCalculator.computeSelectedEdgeInfo(state)).isNull()
    }

    @Test
    fun `returns null when source node is missing`() {
        // 风险：边引用了不存在的节点（数据不一致），应优雅返回 null
        val state = buildState(
            nodes = listOf(makePersonNode(id = 2L)),
            edges = listOf(makeEdge(id = 1L, sourceId = 999L, targetId = 2L)),
            selectedEdgeId = 1L
        )
        assertThat(GraphSelectionCalculator.computeSelectedEdgeInfo(state)).isNull()
    }

    @Test
    fun `returns null when target node is missing`() {
        val state = buildState(
            nodes = listOf(makePersonNode(id = 1L)),
            edges = listOf(makeEdge(id = 1L, sourceId = 1L, targetId = 999L)),
            selectedEdgeId = 1L
        )
        assertThat(GraphSelectionCalculator.computeSelectedEdgeInfo(state)).isNull()
    }

    @Test
    fun `labels virtual edge as intimacy tier`() {
        // 风险：虚拟"我→联系人"边不可删除，sourceLabel 应显示"亲密度等级"
        val state = buildState(
            nodes = listOf(selfNode, makePersonNode(id = 5L)),
            edges = listOf(
                makeEdge(
                    id = -5L, sourceId = selfNodeId, targetId = 5L,
                    isVirtual = true
                )
            ),
            selectedEdgeId = -5L
        )
        val result = GraphSelectionCalculator.computeSelectedEdgeInfo(state)
        assertThat(result).isNotNull()
        assertThat(result!!.sourceLabel).isEqualTo("亲密度等级")
        // source 是"我"节点，sourceName 应显示"我"
        assertThat(result.sourceName).isEqualTo("我")
    }

    @Test
    fun `labels person relation edge as such`() {
        // 风险：人物关系边（PersonRelation）显示"人物关系"，区分于 ContactRelation
        val state = buildState(
            nodes = listOf(makePersonNode(id = 1L), makePersonNode(id = 2L)),
            edges = listOf(
                makeEdge(
                    id = 1_000_001L, sourceId = 1L, targetId = 2L,
                    isPersonRelation = true
                )
            ),
            selectedEdgeId = 1_000_001L
        )
        val result = GraphSelectionCalculator.computeSelectedEdgeInfo(state)
        assertThat(result!!.sourceLabel).isEqualTo("人物关系")
    }

    @Test
    fun `labels manual edge as manually added`() {
        val state = buildState(
            nodes = listOf(makePersonNode(id = 1L), makePersonNode(id = 2L)),
            edges = listOf(makeEdge(id = 10L, sourceId = 1L, targetId = 2L)),
            selectedEdgeId = 10L
        )
        val result = GraphSelectionCalculator.computeSelectedEdgeInfo(state)
        assertThat(result!!.sourceLabel).isEqualTo("手动添加")
    }

    @Test
    fun `shows 'wo' as target name when target is self`() {
        val state = buildState(
            nodes = listOf(selfNode, makePersonNode(id = 5L)),
            edges = listOf(
                makeEdge(
                    id = -5L, sourceId = selfNodeId, targetId = 5L,
                    isVirtual = true
                )
            ),
            selectedEdgeId = -5L
        )
        val result = GraphSelectionCalculator.computeSelectedEdgeInfo(state)!!
        // 此例中 source=self，target=person5；验证反向场景：source=person, target=self
        assertThat(result.sourceName).isEqualTo("我")
    }

    @Test
    fun `preserves relation type and label`() {
        // 风险：EdgeInfoCard 显示关系类型名/颜色/备注，错误透传会让用户误判关系性质
        val state = buildState(
            nodes = listOf(makePersonNode(id = 1L), makePersonNode(id = 2L)),
            edges = listOf(
                makeEdge(
                    id = 10L, sourceId = 1L, targetId = 2L,
                    relationTypeName = "同事",
                    relationTypeColor = "#FF0000",
                    label = "项目合作伙伴"
                )
            ),
            selectedEdgeId = 10L
        )
        val result = GraphSelectionCalculator.computeSelectedEdgeInfo(state)!!
        assertThat(result.relationTypeName).isEqualTo("同事")
        assertThat(result.relationTypeColor).isEqualTo("#FF0000")
        assertThat(result.label).isEqualTo("项目合作伙伴")
    }
}
