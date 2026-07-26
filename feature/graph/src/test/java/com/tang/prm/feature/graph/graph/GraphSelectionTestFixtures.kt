package com.tang.prm.feature.graph.graph

import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.model.IntimacyTier

/**
 * [GraphSelectionCalculator] 系列测试共享的 fixtures。
 *
 * 抽出目的：让 4 个测试类各自只关注单个 compute* 函数的测试逻辑，
 * 避免重复定义节点/边/事件构造器，减少 LargeClass 违规。
 */
internal object GraphSelectionTestFixtures {

    val selfNodeId: Long = -1L
    val eventNodeIdOffset: Long = -100_000L

    val selfNode: GraphNode = GraphNode(
        id = selfNodeId, name = "我", avatarUri = null,
        tier = IntimacyTier.FAMILY, isSelf = true, x = 0f, y = 0f
    )

    fun makePersonNode(
        id: Long,
        name: String = "person$id",
        tier: IntimacyTier = IntimacyTier.FRIEND
    ): GraphNode = GraphNode(
        id = id, name = name, avatarUri = null,
        tier = tier, isSelf = false, x = 0f, y = 0f
    )

    fun makeEventNode(
        eventId: Long,
        title: String = "event$eventId",
        type: EventType = EventType.MEETUP,
        customTypeName: String? = null
    ): GraphNode = GraphNode(
        id = eventNodeIdOffset - eventId,
        name = title,
        avatarUri = null,
        tier = IntimacyTier.NEW,
        isSelf = false,
        x = 0f,
        y = 0f,
        nodeType = NodeType.EVENT,
        eventInfo = EventNodeInfo(
            type = type,
            time = 1000L,
            title = title,
            customTypeName = customTypeName
        )
    )

    /**
     * 构造 [GraphEdge] 测试数据。
     *
     * 9 个参数中 6 个有默认值，调用方仅传需要的字段。
     * 测试 helper 长参数列表是常见模式（参数均为业务字段，无法再聚合），
     * 因此显式 suppress LongParameterList 而非引入复杂的 builder。
     */
    @Suppress("LongParameterList")
    fun makeEdge(
        id: Long,
        sourceId: Long,
        targetId: Long,
        relationTypeName: String = "关系",
        relationTypeColor: String? = null,
        label: String? = null,
        isVirtual: Boolean = false,
        isPersonRelation: Boolean = false,
        isEventRelation: Boolean = false
    ): GraphEdge = GraphEdge(
        id = id,
        sourceId = sourceId,
        targetId = targetId,
        relationType = CustomType(
            category = CustomCategory.RELATIONSHIP,
            name = relationTypeName,
            color = relationTypeColor
        ),
        label = label,
        isVirtual = isVirtual,
        isPersonRelation = isPersonRelation,
        isEventRelation = isEventRelation
    )

    fun makeEvent(
        eventId: Long,
        title: String = "event$eventId",
        type: EventType = EventType.MEETUP,
        location: String? = null,
        description: String? = null,
        photos: List<String> = emptyList(),
        participants: List<Contact> = emptyList()
    ): Event = Event(
        id = eventId,
        type = type,
        title = title,
        description = description,
        time = 1000L,
        location = location,
        photos = photos,
        participants = participants
    )

    fun buildState(
        nodes: List<GraphNode> = emptyList(),
        edges: List<GraphEdge> = emptyList(),
        selectedNodeId: Long? = null,
        selectedEdgeId: Long? = null,
        recentEvents: List<Event> = emptyList()
    ): GraphUiState = GraphUiState(
        data = GraphDataState(
            nodes = nodes,
            edges = edges,
            recentEvents = recentEvents
        ),
        view = GraphViewState(
            selectedNodeId = selectedNodeId,
            selectedEdgeId = selectedEdgeId
        )
    )
}
