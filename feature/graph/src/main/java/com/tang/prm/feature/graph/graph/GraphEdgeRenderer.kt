package com.tang.prm.feature.graph.graph

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.ui.theme.toComposeColor

/**
 * 边端点 + 端点节点信息（避免重复 pair 解构）。
 */
private data class EdgeEndpoints(
    val a: GraphNode,
    val b: GraphNode,
    val start: Offset,
    val end: Offset
)

/**
 * 边渲染派生量：颜色、宽度、alpha、是否虚线等。
 *
 * 由 [computeEdgeVisual] 一次性计算，供多个子绘制函数复用。
 */
private data class EdgeVisual(
    val isSelfEdge: Boolean,
    val isEventRelation: Boolean,
    val isRelated: Boolean,
    val isDimmed: Boolean,
    val relationColor: Color,
    val colorA: Color,
    val colorB: Color,
    val tierWidth: Float,
    val strokeWidth: Float,
    val alpha: Float,
    val useDash: Boolean,
    val isHighTier: Boolean,
    val haloExtra: Float
)

/**
 * 计算节点半径（按节点类型分派）。
 */
private fun nodeRadius(
    node: GraphNode,
    ctx: EdgeRenderContext
): Float = when {
    node.isSelf -> ctx.selfNodeRadiusPx
    node.isEvent -> ctx.eventNodeRadiusPx
    else -> ctx.nodeRadiusPx
}

/**
 * 解析边两端节点 + 屏幕端点（已按节点半径收缩）。
 *
 * @return null 表示边引用了不存在的节点或两端均不可见，调用方应跳过绘制。
 */
private fun resolveEdgeEndpoints(
    edge: GraphEdge,
    nodeIndex: Map<Long, GraphNode>,
    ctx: EdgeRenderContext,
    canvasWidth: Float,
    canvasHeight: Float
): EdgeEndpoints? {
    val a = nodeIndex[edge.sourceId] ?: return null
    val b = nodeIndex[edge.targetId] ?: return null
    if (!ctx.viewport.isVisible(a.x, a.y, canvasWidth, canvasHeight) &&
        !ctx.viewport.isVisible(b.x, b.y, canvasWidth, canvasHeight)) return null

    val sx1 = ctx.viewport.worldToScreenX(a.x)
    val sy1 = ctx.viewport.worldToScreenY(a.y)
    val sx2 = ctx.viewport.worldToScreenX(b.x)
    val sy2 = ctx.viewport.worldToScreenY(b.y)

    val r1 = nodeRadius(a, ctx)
    val r2 = nodeRadius(b, ctx)
    val (start, end) = shrinkLineToNodeEdges(sx1, sy1, sx2, sy2, r1, r2)
    return EdgeEndpoints(a, b, start, end)
}

/**
 * 计算边视觉派生量（颜色/宽度/alpha/虚线等）。
 *
 * 业务规则见 [drawEdgeLine] KDoc。计算被拆分为四个子函数以控制圈复杂度：
 * - [computeEdgeAlpha]：透明度
 * - [computeEdgeStrokeWidth]：线宽
 * - [computeEdgeColors]：渐变端点色
 * - [computeEdgeHighTier]：高 tier 标识与光晕附加宽度
 */
private fun computeEdgeVisual(
    edge: GraphEdge,
    endpoints: EdgeEndpoints,
    ctx: EdgeRenderContext
): EdgeVisual {
    val a = endpoints.a
    val b = endpoints.b
    val isSelfEdge = edge.isVirtual
    val relationColor = edge.relationType.color.toComposeColor(GraphTokens.DefaultEdgeColor)
    val selfGold = GraphTokens.SelfGold
    val tierColorA = Color(a.tier.colorValue)
    val tierColorB = Color(b.tier.colorValue)

    val tierWidth = tierEdgeWidth(if (a.isSelf) b.tier else if (b.isSelf) a.tier else a.tier)

    val isRelated = ctx.selectedNodeId != null &&
        (edge.sourceId == ctx.selectedNodeId || edge.targetId == ctx.selectedNodeId)
    val isDimmed = (ctx.selectedNodeId != null && !isRelated) || (ctx.selectedEdgeId != null)

    val alpha = computeEdgeAlpha(isDimmed, isRelated, edge.isEventRelation)
    val strokeWidth = computeEdgeStrokeWidth(isRelated, isSelfEdge, edge, tierWidth)
    val (colorA, colorB) = computeEdgeColors(isSelfEdge, edge, a, b, selfGold, tierColorA, tierColorB, relationColor)
    val (isHighTier, haloExtra) = computeEdgeHighTier(a, b, edge.isEventRelation)

    return EdgeVisual(
        isSelfEdge = isSelfEdge,
        isEventRelation = edge.isEventRelation,
        isRelated = isRelated,
        isDimmed = isDimmed,
        relationColor = relationColor,
        colorA = colorA,
        colorB = colorB,
        tierWidth = tierWidth,
        strokeWidth = strokeWidth,
        alpha = alpha,
        useDash = edge.isPersonRelation || edge.isEventRelation,
        isHighTier = isHighTier,
        haloExtra = haloExtra
    )
}

/** 计算边透明度：选中态相关边 1.0，dimmed 0.08，事件边 0.7，默认 0.85。 */
private fun computeEdgeAlpha(
    isDimmed: Boolean,
    isRelated: Boolean,
    isEventRelation: Boolean
): Float = when {
    isDimmed -> 0.08f
    isRelated -> 1.0f
    isEventRelation -> 0.7f
    else -> 0.85f
}

/** 计算边线宽：选中相关边 tier+1，虚拟边 tier 宽，人物关系 2.0，事件 1.6，默认 2.5。 */
private fun computeEdgeStrokeWidth(
    isRelated: Boolean,
    isSelfEdge: Boolean,
    edge: GraphEdge,
    tierWidth: Float
): Float = when {
    isRelated -> tierWidth + 1f
    isSelfEdge -> tierWidth
    edge.isPersonRelation -> 2.0f
    edge.isEventRelation -> 1.6f
    else -> 2.5f
}

/** 计算渐变端点色：虚拟"我→联系人"边由 self 端决定金色位置；其余边用关系色两端同色。 */
private fun computeEdgeColors(
    isSelfEdge: Boolean,
    edge: GraphEdge,
    a: GraphNode,
    b: GraphNode,
    selfGold: Color,
    tierColorA: Color,
    tierColorB: Color,
    relationColor: Color
): Pair<Color, Color> = when {
    isSelfEdge -> if (a.isSelf) selfGold to tierColorB else tierColorA to selfGold
    edge.isEventRelation -> relationColor to relationColor
    else -> relationColor to relationColor
}

/** 判断是否为高 tier 节点边并返回光晕附加宽度（高 tier 5f，否则 3f）。 */
private fun computeEdgeHighTier(
    a: GraphNode,
    b: GraphNode,
    isEventRelation: Boolean
): Pair<Boolean, Float> {
    val tier = if (a.isSelf) b.tier else if (b.isSelf) a.tier else a.tier
    val isHighTier = !isEventRelation && (tier == IntimacyTier.FAMILY || tier == IntimacyTier.CLOSE)
    return isHighTier to if (isHighTier) 5f else 3f
}

/**
 * 绘制虚线边（人物关系边 + 事件边）。
 *
 * dashPhase 随 [EdgeRenderContext.flowPhase] 变化形成脉搏波流动；
 * 事件边用更短的 dash 节奏，与人物关系边区分。
 */
private fun DrawScope.drawDashedEdge(
    endpoints: EdgeEndpoints,
    visual: EdgeVisual,
    ctx: EdgeRenderContext
) {
    val dashPhase = ctx.flowPhase * 1.2f
    // 事件边用更短的 dash 节奏，与人物关系边区分
    val dashPattern = if (visual.isEventRelation) floatArrayOf(4f, 4f) else floatArrayOf(6f, 5f)
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(visual.colorA.copy(alpha = visual.alpha), visual.colorB.copy(alpha = visual.alpha)),
            start = endpoints.start,
            end = endpoints.end
        ),
        start = endpoints.start,
        end = endpoints.end,
        strokeWidth = visual.strokeWidth,
        pathEffect = PathEffect.dashPathEffect(dashPattern, phase = dashPhase),
        cap = StrokeCap.Round
    )
}

/**
 * 绘制实线边（虚拟"我→联系人"边 + ContactRelation 真实边）。
 *
 * 含高 tier 外层柔和光晕 + 主线（渐变色）。
 */
private fun DrawScope.drawSolidEdge(
    endpoints: EdgeEndpoints,
    visual: EdgeVisual
) {
    if (visual.alpha > 0.5f) {
        drawLine(
            color = visual.colorA.copy(alpha = visual.alpha * 0.22f),
            start = endpoints.start,
            end = endpoints.end,
            strokeWidth = visual.strokeWidth + visual.haloExtra,
            cap = StrokeCap.Round
        )
    }
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(visual.colorA.copy(alpha = visual.alpha), visual.colorB.copy(alpha = visual.alpha)),
            start = endpoints.start,
            end = endpoints.end
        ),
        start = endpoints.start,
        end = endpoints.end,
        strokeWidth = visual.strokeWidth,
        cap = StrokeCap.Round
    )
}

/**
 * 绘制边流光粒子。
 *
 * - 选中态相关边：3 个强光粒子（alpha 0.9）
 * - 普通显示边：1 个弱光粒子（alpha 0.5），营造"能量流动"氛围
 * - 事件边粒子使用事件类型色，强化事件类型识别
 */
private fun DrawScope.drawEdgeFlowParticles(
    edge: GraphEdge,
    endpoints: EdgeEndpoints,
    visual: EdgeVisual,
    ctx: EdgeRenderContext
) {
    if (visual.alpha <= 0.3f || visual.isDimmed) return
    val particleCount = if (visual.isRelated) 3 else 1
    val particleAlpha = if (visual.isRelated) 0.9f else 0.5f
    val particleRadius = if (visual.isRelated) 2.8f else 2.0f
    val particleColor = if (edge.isEventRelation) visual.relationColor else Color.White
    val baseProgress = ((-ctx.flowPhase % 1000f) / 1000f).coerceIn(0f, 1f)

    for (i in 0 until particleCount) {
        val t = ((baseProgress + i.toFloat() / particleCount) % 1f)
        val px = endpoints.start.x + (endpoints.end.x - endpoints.start.x) * t
        val py = endpoints.start.y + (endpoints.end.y - endpoints.start.y) * t
        // 外层柔光
        drawCircle(
            color = particleColor.copy(alpha = particleAlpha * 0.3f),
            radius = particleRadius * 2.2f,
            center = Offset(px, py)
        )
        // 内层亮点
        drawCircle(
            color = particleColor.copy(alpha = particleAlpha),
            radius = particleRadius,
            center = Offset(px, py)
        )
    }
}

/**
 * 绘制单条边线段（无标签）。
 *
 * 视觉规则（P1 增强版：渐变色 + 宽度梯度）：
 * - 虚拟"我→联系人"边（id<0 或 sourceId=SELF_NODE_ID）：
 *   实线，宽度按目标 tier 递减（FAMILY 3.0 → NEW 1.6），
 *   渐变色（金色 → tier 色），opacity 0.8
 * - 真实手动边（isManual）：实线，关系类型色渐变，opacity 1.0
 * - 真实自动边：虚线 1.8px，tier 色渐变，opacity 0.5（替代灰色，让关系强弱可感知）
 * - 选中节点相关：opacity 1.0，宽度 +1px
 * - 选中边：跳过（由 drawSelectedEdgeGlow 单独绘制）
 * - 选中节点/边时非相关边：opacity 0.08
 */
internal fun DrawScope.drawEdgeLine(
    edge: GraphEdge,
    nodeIndex: Map<Long, GraphNode>,
    ctx: EdgeRenderContext
) {
    // 选中边由 drawSelectedEdgeGlow 单独绘制，此处跳过避免重叠
    if (edge.id == ctx.selectedEdgeId) return

    val endpoints = resolveEdgeEndpoints(edge, nodeIndex, ctx, size.width, size.height) ?: return
    val visual = computeEdgeVisual(edge, endpoints, ctx)

    if (visual.useDash) {
        drawDashedEdge(endpoints, visual, ctx)
    } else {
        drawSolidEdge(endpoints, visual)
    }
    drawEdgeFlowParticles(edge, endpoints, visual, ctx)
}

/**
 * 绘制点阵背景纹理。
 *
 * 视觉效果：世界坐标中的点阵网格，随缩放密度变化，营造空间深度感。
 * - 点阵间距：世界坐标 60f 单位
 * - 点半径：1.2px，alpha 0.18，颜色浅灰
 * - 仅绘制屏幕可见范围内的点阵（性能优化）
 */
internal fun DrawScope.drawDotGrid(
    viewport: GraphViewport,
    canvasSize: androidx.compose.ui.geometry.Size
) {
    // 屏幕像素恒定方案：无论缩放多少，屏幕上网格点间距视觉一致（约 48px）
    // 世界间距 = 屏幕间距 / scale，缩小时世界间距变大（覆盖更大范围），放大时变小（更精细）
    val screenSpacing = 48f
    val gridSpacing = (screenSpacing / viewport.scale).coerceIn(30f, 240f)
    // 点半径固定屏幕像素，不随缩放变化
    val dotRadius = 1.4f
    // alpha 随缩放微调：极度缩小时更淡（避免密集），极度放大时稍清晰
    val baseAlpha = 0.22f
    val alphaScale = when {
        viewport.scale < 0.5f -> 0.6f
        viewport.scale > 2.5f -> 1.2f
        else -> 1f
    }
    val dotColor = GraphTokens.DotGridGray.copy(alpha = (baseAlpha * alphaScale).coerceAtMost(0.35f))

    // 计算屏幕可见范围对应的世界坐标范围
    val worldLeft = viewport.offsetX - (canvasSize.width / 2f) / viewport.scale
    val worldRight = viewport.offsetX + (canvasSize.width / 2f) / viewport.scale
    val worldTop = viewport.offsetY - (canvasSize.height / 2f) / viewport.scale
    val worldBottom = viewport.offsetY + (canvasSize.height / 2f) / viewport.scale

    // 对齐到网格
    val startX = kotlin.math.floor(worldLeft / gridSpacing) * gridSpacing
    val startY = kotlin.math.floor(worldTop / gridSpacing) * gridSpacing

    var wx = startX
    while (wx <= worldRight) {
        var wy = startY
        while (wy <= worldBottom) {
            val sx = viewport.worldToScreenX(wx)
            val sy = viewport.worldToScreenY(wy)
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(sx, sy)
            )
            wy += gridSpacing
        }
        wx += gridSpacing
    }
}

/**
 * 绘制选中边的发光效果 + 流动虚线 + 流动光粒子。
 *
 * 视觉创新设计（四层叠加）：
 * 1. 外层光晕：14px 宽，关系色 alpha 0.18，营造发光感
 * 2. 中层主线：5px 宽，关系色渐变 alpha 1.0
 * 3. 顶层流动虚线：白色 alpha 0.85，dashPathEffect 动画，营造"能量流动"
 * 4. 流动光粒子：3 个发光小圆沿边路径运动，增强能量感
 *
 * @param phase 流动相位（每帧递减，负方向流动）
 */
internal fun DrawScope.drawSelectedEdgeGlow(
    edge: GraphEdge,
    nodeIndex: Map<Long, GraphNode>,
    ctx: EdgeRenderContext,
    phase: Float
) {
    val endpoints = resolveEdgeEndpoints(edge, nodeIndex, ctx, size.width, size.height) ?: return

    val isSelfEdge = edge.id < 0L || edge.sourceId == -1L || edge.targetId == -1L
    val relationColor = edge.relationType.color.toComposeColor(GraphTokens.DefaultEdgeColor)
    val selfGold = GraphTokens.SelfGold
    val tierColorA = Color(endpoints.a.tier.colorValue)
    val tierColorB = Color(endpoints.b.tier.colorValue)

    // 渐变色端点：事件边用事件类型色两端同色
    val (colorA, colorB) = when {
        isSelfEdge -> if (endpoints.a.isSelf) selfGold to tierColorB else tierColorA to selfGold
        edge.isEventRelation -> relationColor to relationColor
        else -> relationColor to relationColor
    }

    drawSelectedEdgeHalo(endpoints.start, endpoints.end, colorA)
    drawSelectedEdgeMainLine(endpoints.start, endpoints.end, colorA, colorB)
    drawSelectedEdgeFlowDash(edge, endpoints.start, endpoints.end, phase)
    drawSelectedEdgeParticles(edge, relationColor, endpoints.start, endpoints.end, phase)
}

/**
 * 1. 外层光晕：14px 宽，关系色 alpha 0.18，营造发光感。
 */
private fun DrawScope.drawSelectedEdgeHalo(
    start: Offset,
    end: Offset,
    colorA: Color
) {
    drawLine(
        color = colorA.copy(alpha = 0.18f),
        start = start,
        end = end,
        strokeWidth = 14f,
        cap = StrokeCap.Round
    )
}

/**
 * 2. 中层主线：5px 宽，关系色渐变 alpha 1.0。
 */
private fun DrawScope.drawSelectedEdgeMainLine(
    start: Offset,
    end: Offset,
    colorA: Color,
    colorB: Color
) {
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(colorA, colorB),
            start = start,
            end = end
        ),
        start = start,
        end = end,
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
}

/**
 * 3. 顶层流动虚线：白色 alpha 0.85，dashPathEffect 动画。
 *
 * 事件边用更细更柔的虚线，凸显其"轻量"属性。
 */
private fun DrawScope.drawSelectedEdgeFlowDash(
    edge: GraphEdge,
    start: Offset,
    end: Offset,
    phase: Float
) {
    val dashWidth = if (edge.isEventRelation) 6f else 12f
    val dashGap = if (edge.isEventRelation) 5f else 8f
    val flowWidth = if (edge.isEventRelation) 1.4f else 2.2f
    val flowAlpha = if (edge.isEventRelation) 0.75f else 0.85f
    drawLine(
        color = Color.White.copy(alpha = flowAlpha),
        start = start,
        end = end,
        strokeWidth = flowWidth,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashWidth, dashGap), phase = phase),
        cap = StrokeCap.Round
    )
}

/**
 * 4. 流动光粒子：3 个发光小圆沿边路径运动，增强能量感。
 *
 * 事件边粒子用事件类型色，强化类型识别。
 * phase 范围 [-1000, 0]，映射到 [0, 1] 的粒子位置 t。
 */
private fun DrawScope.drawSelectedEdgeParticles(
    edge: GraphEdge,
    relationColor: Color,
    start: Offset,
    end: Offset,
    phase: Float
) {
    val particleColor = if (edge.isEventRelation) relationColor else Color.White
    val particleProgress = ((-phase % 1000f) / 1000f).coerceIn(0f, 1f)
    val particleCount = 3
    for (i in 0 until particleCount) {
        val t = ((particleProgress + i.toFloat() / particleCount) % 1f)
        val px = start.x + (end.x - start.x) * t
        val py = start.y + (end.y - start.y) * t
        // 粒子发光（外层柔光 + 内层亮点）
        drawCircle(
            color = particleColor.copy(alpha = 0.25f),
            radius = 6f,
            center = Offset(px, py)
        )
        drawCircle(
            color = particleColor.copy(alpha = 0.9f),
            radius = 2.5f,
            center = Offset(px, py)
        )
    }
}

/**
 * 高亮状态下绘制边标签。
 * 仅当 selectedNodeId 与该边相关 且 edge 为 manual 时绘制。
 *
 * 标签样式（对齐 HTML）：
 * - 白色圆角背景（rx=8，alpha 0.92）
 * - 文字 9sp（约 18px @2x），#4A4A4A
 * - 居中于边中点
 */
internal fun DrawScope.drawEdgeLabelIfHighlighted(
    edge: GraphEdge,
    nodeIndex: Map<Long, GraphNode>,
    viewport: GraphViewport,
    selectedNodeId: Long?,
    textMeasurer: TextMeasurer
) {
    val sid = selectedNodeId ?: return
    if (edge.sourceId != sid && edge.targetId != sid) return
    val a = nodeIndex[edge.sourceId] ?: return
    val b = nodeIndex[edge.targetId] ?: return
    val label = edge.label?.takeIf { it.isNotBlank() } ?: edge.relationType.name.takeIf { it.isNotBlank() } ?: return

    val midX = (viewport.worldToScreenX(a.x) + viewport.worldToScreenX(b.x)) / 2f
    val midY = (viewport.worldToScreenY(a.y) + viewport.worldToScreenY(b.y)) / 2f

    val textResult = textMeasurer.measure(
        text = AnnotatedString(label),
        style = androidx.compose.ui.text.TextStyle(
            color = GraphTokens.EdgeLabelText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    )
    val textWidth = textResult.size.width.toFloat()
    val textHeight = textResult.size.height.toFloat()
    val padX = 8f
    val padY = 3f
    val bgLeft = midX - textWidth / 2f - padX
    val bgTop = midY - textHeight / 2f - padY
    val bgWidth = textWidth + padX * 2
    val bgHeight = textHeight + padY * 2

    drawRoundRect(
        color = Color.White.copy(alpha = 0.92f),
        topLeft = Offset(bgLeft, bgTop),
        size = androidx.compose.ui.geometry.Size(bgWidth, bgHeight),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
    )
    drawText(
        textLayoutResult = textResult,
        topLeft = Offset(midX - textWidth / 2f, midY - textHeight / 2f)
    )
}
