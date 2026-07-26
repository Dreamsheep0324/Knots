package com.tang.prm.feature.graph.graph

/**
 * 图谱选中态计算器（纯函数）。
 *
 * 从 [GraphViewModel] 抽取的 4 个 `compute*` 方法，改为接收 [GraphUiState] 的纯函数：
 * - 不依赖 ViewModel 实例，便于单测覆盖（无需 mock UseCase/Repository）
 * - 输入输出确定，相同 state 产生相同结果
 * - 调用方（ViewModel）仅做透传：`computeX(): X? = GraphSelectionCalculator.computeX(uiState.value, ...)`
 *
 * 设计动机见 [feature-graph-optimization.md] #18：原方法含复杂业务逻辑
 * （邻居查找、事件参与者反查、ID 偏移计算），无单测守护，且 ViewModel 依赖
 * 链长（UseCase + Repository）导致 mock 成本高。抽取后测试只需构造 [GraphUiState]。
 */
internal object GraphSelectionCalculator {

    /**
     * 计算选中边的展示信息（用于 EdgeInfoCard）。
     *
     * - 虚拟"我→联系人"边（[GraphEdge.isVirtual]）显示来源标识为"亲密度等级"
     * - 人物关系边（[GraphEdge.isPersonRelation]）显示"人物关系"
     * - 真实手动边显示"手动添加"
     *
     * @return null 表示无选中边、边不存在、或两端节点缺失
     */
    fun computeSelectedEdgeInfo(state: GraphUiState): SelectedEdgeInfo? {
        val edgeId = state.view.selectedEdgeId ?: return null
        val edge = state.data.edges.firstOrNull { it.id == edgeId } ?: return null
        val nodes = state.data.nodes
        val source = nodes.firstOrNull { it.id == edge.sourceId }
        val target = nodes.firstOrNull { it.id == edge.targetId }
        if (source == null || target == null) return null
        val sourceLabel = when {
            edge.isVirtual -> "亲密度等级"
            edge.isPersonRelation -> "人物关系"
            else -> "手动添加"
        }
        return SelectedEdgeInfo(
            id = edge.id,
            sourceName = if (source.isSelf) "我" else source.name,
            targetName = if (target.isSelf) "我" else target.name,
            relationTypeName = edge.relationType.name,
            relationTypeColor = edge.relationType.color,
            label = edge.label,
            sourceLabel = sourceLabel
        )
    }

    /**
     * 计算变暗节点集合：选中节点时，非邻居节点变暗。
     *
     * - 选中"我"节点 → 全部不变暗（返回空集）
     * - 选中其他节点 → 邻居 + "我" + 选中节点本身不变暗，其余变暗
     *
     * @param selfNodeId "我"节点 ID（用于判断是否选中"我"节点）
     */
    fun computeDimmedNodeIds(state: GraphUiState, selfNodeId: Long): Set<Long> {
        val selectedId = state.view.selectedNodeId ?: return emptySet()
        if (selectedId == selfNodeId) return emptySet()

        val neighborIds = mutableSetOf<Long>(selectedId, selfNodeId)
        state.data.edges.forEach { edge ->
            if (edge.sourceId == selectedId) neighborIds.add(edge.targetId)
            if (edge.targetId == selectedId) neighborIds.add(edge.sourceId)
        }
        return state.data.nodes.map { it.id }.filter { it !in neighborIds }.toSet()
    }

    /**
     * 计算选中节点的展示信息（用于底部 NodeInfoCard）。
     *
     * - 事件节点不返回 [SelectedNodeInfo]（由 [computeSelectedEventInfo] 单独处理）
     * - 邻居列表过滤掉"我"节点（避免"我→联系人"虚拟边让"我"作为邻居出现）
     * - [SelectedNodeInfo.topRelations] 最多取 3 条
     *
     * @param selfNodeId "我"节点 ID（用于从邻居列表中过滤）
     * @return null 表示无选中、选中节点不存在、或选中事件节点
     */
    fun computeSelectedNodeInfo(state: GraphUiState, selfNodeId: Long): SelectedNodeInfo? {
        val selectedId = state.view.selectedNodeId ?: return null
        val nodes = state.data.nodes
        val node = nodes.firstOrNull { it.id == selectedId } ?: return null
        if (node.isEvent) return null

        val neighbors = mutableListOf<NeighborRelation>()
        state.data.edges.forEach { edge ->
            val otherId = when {
                edge.sourceId == selectedId -> edge.targetId
                edge.targetId == selectedId -> edge.sourceId
                else -> return@forEach
            }
            val other = nodes.firstOrNull { it.id == otherId }
            if (other != null && other.id != selfNodeId) {
                neighbors.add(
                    NeighborRelation(
                        otherName = other.name,
                        relationTypeName = edge.relationType.name,
                        relationTypeColor = edge.relationType.color
                    )
                )
            }
        }

        return SelectedNodeInfo(
            id = node.id,
            name = node.name,
            avatarUri = node.avatarUri,
            tier = node.tier,
            tierLabel = node.tier.label,
            neighborCount = neighbors.size,
            topRelations = neighbors.take(3),
            isSelf = node.isSelf
        )
    }

    /**
     * 计算选中事件节点的展示信息（用于底部 EventInfoCard）。
     *
     * 完整 Event 对象（含 description/location/photos）从 [GraphDataState.recentEvents] 反查。
     * eventId 反推：`eventId = eventNodeIdOffset - node.id`。
     *
     * @param eventNodeIdOffset 事件节点 ID 偏移量（见 GraphViewModel.EVENT_NODE_ID_OFFSET）
     * @return null 表示无选中、选中非事件节点、或事件节点缺少 eventInfo
     */
    fun computeSelectedEventInfo(
        state: GraphUiState,
        eventNodeIdOffset: Long
    ): SelectedEventInfo? {
        val selectedId = state.view.selectedNodeId ?: return null
        val nodes = state.data.nodes
        val node = nodes.firstOrNull { it.id == selectedId } ?: return null
        if (!node.isEvent) return null
        val eventInfo = node.eventInfo ?: return null

        // 找出该事件的所有参与者（通过事件边反查）
        val participantIds = mutableSetOf<Long>()
        state.data.edges.forEach { edge ->
            if (edge.isEventRelation) {
                when {
                    edge.sourceId == selectedId -> participantIds.add(edge.targetId)
                    edge.targetId == selectedId -> participantIds.add(edge.sourceId)
                }
            }
        }
        val participantNames = nodes
            .filter { it.id in participantIds && !it.isSelf && !it.isEvent }
            .map { it.name }

        // 反查 eventId：节点 ID = eventNodeIdOffset - eventId
        val eventId = eventNodeIdOffset - node.id
        val event = state.data.recentEvents.firstOrNull { it.id == eventId }

        return SelectedEventInfo(
            id = node.id,
            eventId = eventId,
            title = eventInfo.title,
            type = eventInfo.type,
            customTypeName = eventInfo.customTypeName,
            time = eventInfo.time,
            location = event?.location,
            description = event?.description,
            photos = event?.photos?.take(4) ?: emptyList(),
            participants = participantNames
        )
    }
}
