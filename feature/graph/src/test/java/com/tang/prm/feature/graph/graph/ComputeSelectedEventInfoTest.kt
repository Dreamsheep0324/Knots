package com.tang.prm.feature.graph.graph

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.buildState
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.eventNodeIdOffset
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makeEdge
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makeEvent
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makeEventNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.makePersonNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNode
import com.tang.prm.feature.graph.graph.GraphSelectionTestFixtures.selfNodeId
import org.junit.jupiter.api.Test

/**
 * [GraphSelectionCalculator.computeSelectedEventInfo] 单元测试。
 *
 * 风险映射：
 * - 事件节点 ID 反推 eventId 错误会导致 EventInfoCard 显示错误事件数据
 * - recentEvents 缺失时字段降级处理影响 UI 显示
 * - 参与者列表收集错误会让用户看到错误的参与者
 */
class ComputeSelectedEventInfoTest {

    @Test
    fun `returns null when no node is selected`() {
        val state = buildState(selectedNodeId = null)
        assertThat(
            GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)
        ).isNull()
    }

    @Test
    fun `returns null when non-event node is selected`() {
        val state = buildState(
            nodes = listOf(makePersonNode(id = 1L)),
            selectedNodeId = 1L
        )
        assertThat(
            GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)
        ).isNull()
    }

    @Test
    fun `returns null when event node has no eventInfo`() {
        // 风险：节点 isEvent=true 但 eventInfo=null（数据不一致）应优雅返回 null
        val brokenNode = GraphNode(
            id = eventNodeIdOffset - 1L,
            name = "broken",
            avatarUri = null,
            tier = IntimacyTier.NEW,
            isSelf = false,
            x = 0f, y = 0f,
            nodeType = NodeType.EVENT,
            eventInfo = null
        )
        val state = buildState(nodes = listOf(brokenNode), selectedNodeId = brokenNode.id)
        assertThat(
            GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)
        ).isNull()
    }

    @Test
    fun `reverse-calculates eventId from node id`() {
        // 风险：节点 ID = eventNodeIdOffset - eventId，反推 eventId = eventNodeIdOffset - node.id
        // 负数运算易错（如 eventId=42 → nodeId=-100042 → 反推应得 42）
        val eventNode = makeEventNode(eventId = 42L)
        val recentEvent = makeEvent(eventId = 42L)
        val state = buildState(
            nodes = listOf(eventNode),
            selectedNodeId = eventNode.id,
            recentEvents = listOf(recentEvent)
        )

        val result = GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)!!

        assertThat(result.eventId).isEqualTo(42L)
        // 反向校验：node.id + eventId == eventNodeIdOffset
        assertThat(eventNodeIdOffset - eventNode.id).isEqualTo(42L)
    }

    @Test
    fun `returns null location when event not in recentEvents`() {
        // 风险：recentEvents 中找不到对应 event（数据未加载）时，location/description/photos 为 null/空
        val eventNode = makeEventNode(eventId = 1L)
        val state = buildState(
            nodes = listOf(eventNode),
            selectedNodeId = eventNode.id,
            recentEvents = emptyList()
        )

        val result = GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)!!

        // eventInfo 字段（来自节点本身）应有值
        assertThat(result.title).isEqualTo("event1")
        assertThat(result.type).isEqualTo(EventType.MEETUP)
        assertThat(result.time).isEqualTo(1000L)
        // 来自 Event 对象的字段（未加载到 recentEvents）应为 null/空
        assertThat(result.location).isNull()
        assertThat(result.description).isNull()
        assertThat(result.photos).isEmpty()
    }

    @Test
    fun `populates all fields when event is in recentEvents`() {
        // 风险：完整 Event 字段（location/description/photos）需正确从 recentEvents 反查
        val eventNode = makeEventNode(eventId = 5L, title = "聚会")
        val recentEvent = makeEvent(
            eventId = 5L,
            title = "聚会",
            location = "上海",
            description = "年度聚会",
            photos = listOf("uri1", "uri2", "uri3", "uri4", "uri5", "uri6")
        )
        val state = buildState(
            nodes = listOf(eventNode),
            selectedNodeId = eventNode.id,
            recentEvents = listOf(recentEvent)
        )

        val result = GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)!!

        assertThat(result.location).isEqualTo("上海")
        assertThat(result.description).isEqualTo("年度聚会")
        // photos 应限制为 4 张
        assertThat(result.photos).hasSize(4)
        assertThat(result.photos).containsExactly("uri1", "uri2", "uri3", "uri4").inOrder()
    }

    @Test
    fun `collects participant names from event edges`() {
        // 风险：参与者通过事件边反查（isEventRelation=true），错误的边过滤会漏掉或误加参与者
        val eventNode = makeEventNode(eventId = 1L)
        val p1 = makePersonNode(id = 10L, name = "Alice")
        val p2 = makePersonNode(id = 20L, name = "Bob")
        val otherEvent = makeEventNode(eventId = 99L) // 不应被收集
        val nodes = listOf(eventNode, p1, p2, otherEvent, selfNode)
        val edges = listOf(
            makeEdge(id = 1L, sourceId = eventNode.id, targetId = 10L, isEventRelation = true),
            makeEdge(id = 2L, sourceId = eventNode.id, targetId = 20L, isEventRelation = true),
            // 其他事件的边，不应被误加为当前事件的参与者
            makeEdge(id = 3L, sourceId = otherEvent.id, targetId = 10L, isEventRelation = true),
            // 非事件边，不应被收集
            makeEdge(id = 4L, sourceId = 10L, targetId = 20L)
        )
        val state = buildState(nodes = nodes, edges = edges, selectedNodeId = eventNode.id)

        val result = GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)!!

        assertThat(result.participants).containsExactly("Alice", "Bob")
    }

    @Test
    fun `filters self and event nodes from participants`() {
        // 风险：参与者列表不应包含"我"或其他事件节点（仅人物节点）
        val eventNode = makeEventNode(eventId = 1L)
        val otherEvent = makeEventNode(eventId = 2L)
        val nodes = listOf(eventNode, otherEvent, selfNode, makePersonNode(id = 10L, name = "Alice"))
        val edges = listOf(
            makeEdge(id = 1L, sourceId = eventNode.id, targetId = selfNodeId, isEventRelation = true),
            makeEdge(id = 2L, sourceId = eventNode.id, targetId = 10L, isEventRelation = true),
            makeEdge(id = 3L, sourceId = eventNode.id, targetId = otherEvent.id, isEventRelation = true)
        )
        val state = buildState(nodes = nodes, edges = edges, selectedNodeId = eventNode.id)

        val result = GraphSelectionCalculator.computeSelectedEventInfo(state, eventNodeIdOffset)!!

        assertThat(result.participants).containsExactly("Alice")
    }
}
