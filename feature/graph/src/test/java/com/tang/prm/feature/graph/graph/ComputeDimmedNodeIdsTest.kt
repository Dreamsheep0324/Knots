package com.tang.prm.feature.graph.graph

import com.google.common.truth.Truth.assertThat
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.buildState
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makeEdge
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makePersonNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNodeId
import org.junit.jupiter.api.Test

/**
 * [GraphSelectionCalculator.computeDimmedNodeIds] 单元测试。
 *
 * 风险映射：
 * - 变暗集合错误会让用户看到错误的"邻居"或"陌生人"
 */
class ComputeDimmedNodeIdsTest {

    @Test
    fun `returns empty set when no node is selected`() {
        val state = buildState(
            nodes = listOf(selfNode, makePersonNode(id = 1L)),
            selectedNodeId = null
        )
        assertThat(GraphSelectionCalculator.computeDimmedNodeIds(state, selfNodeId)).isEmpty()
    }

    @Test
    fun `returns empty set when self node is selected`() {
        // 风险：选中"我"节点时全部不变暗，让用户看到全局视图
        val state = buildState(
            nodes = listOf(selfNode, makePersonNode(id = 1L), makePersonNode(id = 2L)),
            selectedNodeId = selfNodeId
        )
        assertThat(GraphSelectionCalculator.computeDimmedNodeIds(state, selfNodeId)).isEmpty()
    }

    @Test
    fun `dims non-neighbors when a node is selected`() {
        // 节点 1 与 2、3 相连，4 无连接 → 选中 1 时只有 4 应变暗
        val nodes = listOf(
            selfNode,
            makePersonNode(id = 1L),
            makePersonNode(id = 2L),
            makePersonNode(id = 3L),
            makePersonNode(id = 4L)
        )
        val edges = listOf(
            makeEdge(id = 1L, sourceId = 1L, targetId = 2L),
            makeEdge(id = 2L, sourceId = 1L, targetId = 3L)
        )
        val state = buildState(nodes = nodes, edges = edges, selectedNodeId = 1L)

        val result = GraphSelectionCalculator.computeDimmedNodeIds(state, selfNodeId)

        // 选中节点 1 + 邻居 2/3 + "我"(-1) 不变暗；只有 4 变暗
        assertThat(result).containsExactly(4L)
    }

    @Test
    fun `dims all others when selected node has no neighbors`() {
        val nodes = listOf(
            selfNode,
            makePersonNode(id = 1L),
            makePersonNode(id = 2L),
            makePersonNode(id = 3L)
        )
        val state = buildState(nodes = nodes, edges = emptyList(), selectedNodeId = 1L)

        val result = GraphSelectionCalculator.computeDimmedNodeIds(state, selfNodeId)

        // 选中节点 1 无邻居，除 1 和 self(-1) 外都变暗
        assertThat(result).containsExactly(2L, 3L)
    }
}
