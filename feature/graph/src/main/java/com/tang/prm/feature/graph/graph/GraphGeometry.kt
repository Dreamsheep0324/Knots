package com.tang.prm.feature.graph.graph

import androidx.compose.ui.geometry.Offset
import com.tang.prm.domain.model.IntimacyTier

/**
 * 命中测试：找到距离点击位置最近的边（距离 < threshold）。
 *
 * 算法：计算点 P 到线段 AB 的最短距离。
 * - 先将节点世界坐标转为屏幕坐标
 * - 若 P 在 AB 的垂足落在线段内，距离 = |AP·垂直方向|
 * - 否则距离 = min(|PA|, |PB|)
 *
 * @return 命中的边，或 null
 */
internal fun findHitEdge(
    point: Offset,
    edges: List<GraphEdge>,
    nodes: List<GraphNode>,
    viewport: GraphViewport,
    threshold: Float
): GraphEdge? {
    val nodeIndex = nodes.associateBy { it.id }
    var bestEdge: GraphEdge? = null
    var bestDist = threshold
    for (edge in edges) {
        // 跳过引用了不存在节点的边（提取到独立函数避免循环内多 continue）
        val candidate = resolveEdgeScreenDistance(edge, nodeIndex, viewport, point) ?: continue
        if (candidate < bestDist) {
            bestDist = candidate
            bestEdge = edge
        }
    }
    return bestEdge
}

/**
 * 解析单条边的两端节点屏幕坐标 + 点击点到该边的距离。
 * @return 距离；若边引用了不存在的节点则返回 null（调用方跳过该边）。
 */
private fun resolveEdgeScreenDistance(
    edge: GraphEdge,
    nodeIndex: Map<Long, GraphNode>,
    viewport: GraphViewport,
    point: Offset
): Float? {
    val a = nodeIndex[edge.sourceId] ?: return null
    val b = nodeIndex[edge.targetId] ?: return null
    val ax = viewport.worldToScreenX(a.x)
    val ay = viewport.worldToScreenY(a.y)
    val bx = viewport.worldToScreenX(b.x)
    val by = viewport.worldToScreenY(b.y)
    return distancePointToSegment(point.x, point.y, ax, ay, bx, by)
}

/**
 * 计算点 P(px,py) 到线段 AB(ax,ay)-(bx,by) 的最短距离。
 */
private fun distancePointToSegment(
    px: Float, py: Float,
    ax: Float, ay: Float,
    bx: Float, by: Float
): Float {
    val dx = bx - ax
    val dy = by - ay
    val lenSq = dx * dx + dy * dy
    if (lenSq < 1e-5f) {
        // A、B 重合，退化到点到点距离
        return kotlin.math.hypot(px - ax, py - ay)
    }
    // 投影参数 t ∈ [0,1] 表示垂足在线段上的位置
    var t = ((px - ax) * dx + (py - ay) * dy) / lenSq
    t = t.coerceIn(0f, 1f)
    val projX = ax + t * dx
    val projY = ay + t * dy
    return kotlin.math.hypot(px - projX, py - projY)
}

/**
 * 亲密度 tier → 边宽度（px）。亲密度越高边越粗，关系越紧密。
 */
internal fun tierEdgeWidth(tier: com.tang.prm.domain.model.IntimacyTier): Float = when (tier) {
    com.tang.prm.domain.model.IntimacyTier.FAMILY -> 3.0f
    com.tang.prm.domain.model.IntimacyTier.CLOSE -> 2.7f
    com.tang.prm.domain.model.IntimacyTier.FRIEND -> 2.4f
    com.tang.prm.domain.model.IntimacyTier.ACQUAINTANCE -> 2.0f
    com.tang.prm.domain.model.IntimacyTier.NEW -> 1.6f
}

/**
 * 将线段两端沿连线方向收缩到节点边缘。
 *
 * 视觉上让边"从节点边缘出发，到节点边缘结束"，而不是从中心被圆形遮挡。
 *
 * @param r1 起点节点半径（像素）
 * @param r2 终点节点半径（像素）
 * @return 收缩后的 (start, end)
 */
internal fun shrinkLineToNodeEdges(
    x1: Float, y1: Float,
    x2: Float, y2: Float,
    r1: Float, r2: Float
): Pair<Offset, Offset> {
    val dx = x2 - x1
    val dy = y2 - y1
    val dist = kotlin.math.hypot(dx, dy).coerceAtLeast(0.001f)
    val ux = dx / dist  // 单位向量 x
    val uy = dy / dist  // 单位向量 y
    val startX = x1 + ux * r1
    val startY = y1 + uy * r1
    val endX = x2 - ux * r2
    val endY = y2 - uy * r2
    return Offset(startX, startY) to Offset(endX, endY)
}
