package com.tang.prm.feature.graph.graph

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.buildState
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.eventNodeIdOffset
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makeEdge
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makeEventNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makePersonNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNodeId
import org.junit.jupiter.api.Test

/**
 * [GraphSelectionCalculator.computeSelectedNodeInfo] 单元测试。
 *
 * 风险映射：
 * - 邻居列表的"我"节点过滤失败会让"我"作为邻居出现，违反 UI 设计
 * - topRelations 限制为 3，错误会让卡片过长
 * - tier/avatar 字段透传错误会让 NodeInfoCard 色条与亲密度不一致
 */
class ComputeSelectedNodeInfoTest {

    @Test
    fun `returns null when no node is selected`() {
        val state = buildState(selectedNodeId = null)
        assertThat(GraphSelectionCalculator.computeSelectedNodeInfo(state, selfNodeId)).isNull()
    }

    @Test
    fun `returns null when selected node not in list`() {
        val state = buildState(
            nodes = listOf(makePersonNode(id = 1L)),
            selectedNodeId = 999L
        )
        assertThat(GraphSelectionCalculator.computeSelectedNodeInfo(state, selfNodeId)).isNull()
    }

    @Test
    fun `returns null when event node is selected`() {
        // 风险：事件节点由 computeSelectedEventInfo 单独处理，不应返回 SelectedNodeInfo
        val eventNode = makeEventNode(eventId = 1L)
        val state = buildState(nodes = listOf(eventNode), selectedNodeId = eventNode.id)
        assertThat(GraphSelectionCalculator.computeSelectedNodeInfo(state, selfNodeId)).isNull()
    }

    @Test
    fun `returns info for self node`() {
        val state = buildState(nodes = listOf(selfNode), selectedNodeId = selfNodeId)
        val result = GraphSelectionCalculator.computeSelectedNodeInfo(state, selfNodeId)!!
        assertThat(result.isSelf).isTrue()
        assertThat(result.id).isEqualTo(selfNodeId)
        assertThat(result.name).isEqualTo("我")
    }

    @Test
    fun `returns top 3 neighbors when more than 3`() {
        // 风险：topRelations 限制为 3，避免卡片过长；neighborCount 仍显示真实总数
        val nodes = listOf(
            selfNode,
            makePersonNode(id = 1L),
            makePersonNode(id = 2L),
            makePersonNode(id = 3L),
            makePersonNode(id = 4L)
        )
        val edges = listOf(
            makeEdge(id = 1L, sourceId = 1L, targetId = 2L),
            makeEdge(id = 2L, sourceId = 1L, targetId = 3L),
            makeEdge(id = 3L, sourceId = 1L, targetId = 4L)
        )
        val state = buildState(nodes = nodes, edges = edges, selectedNodeId = 1L)

        val result = GraphSelectionCalculator.computeSelectedNodeInfo(state, selfNodeId)!!

        assertThat(result.neighborCount).isEqualTo(3)
        assertThat(result.topRelations).hasSize(3)
    }

    @Test
    fun `filters self from neighbor list`() {
        // 风险：选中节点 1 与"我"(-1) 之间有虚拟边时，"我"不应作为邻居出现
        val nodes = listOf(selfNode, makePersonNode(id = 1L), makePersonNode(id = 2L))
        val edges = listOf(
            makeEdge(id = -1L, sourceId = selfNodeId, targetId = 1L, isVirtual = true),
            makeEdge(id = 1L, sourceId = 1L, targetId = 2L)
        )
        val state = buildState(nodes = nodes, edges = edges, selectedNodeId = 1L)

        val result = GraphSelectionCalculator.computeSelectedNodeInfo(state, selfNodeId)!!

        // 邻居只有 2，"我"被过滤掉
        assertThat(result.neighborCount).isEqualTo(1)
        assertThat(result.topRelations.map { it.otherName }).containsExactly("person2")
    }

    @Test
    fun `preserves tier and avatar fields`() {
        // 风险：NodeInfoCard 左侧色条由 tier 决定，错误透传会让色条与亲密度不一致
        val node = GraphNode(
            id = 1L, name = "Alice", avatarUri = "content://avatar/1",
            tier = IntimacyTier.CLOSE, isSelf = false, x = 0f, y = 0f
        )
        val state = buildState(nodes = listOf(node), selectedNodeId = 1L)

        val result = GraphSelectionCalculator.computeSelectedNodeInfo(state, selfNodeId)!!

        assertThat(result.name).isEqualTo("Alice")
        assertThat(result.avatarUri).isEqualTo("content://avatar/1")
        assertThat(result.tier).isEqualTo(IntimacyTier.CLOSE)
        assertThat(result.tierLabel).isEqualTo("密友")
    }
}
