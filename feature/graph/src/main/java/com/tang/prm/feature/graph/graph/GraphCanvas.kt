package com.tang.prm.feature.graph.graph

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.tang.prm.ui.animation.core.rememberIsResumed
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.model.CustomType
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.resolveEventIcon
import com.tang.prm.ui.theme.resolveEventAccentColor
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 图谱画布 Composable。
 *
 * 架构（参考 graph-mobile-preview.html）：
 * 1. [BackgroundCanvas]：Canvas 绘制边 + 响应画布平移/缩放
 * 2. [NodeLayer]：每个节点一个 Composable，AsyncImage 加载头像 + 响应节点拖拽/点击
 *
 * 手势分派（关键）：
 * - 节点层在 BackgroundCanvas 之上（Box 后添加的子项在上方）
 * - 节点用 detectDragGestures + detectTapGestures 两个 pointerInput
 *   Compose 自动协调：touchSlop 内不消费 down，事件可同时被两个 pointerInput 接收
 * - 节点 detectDragGestures 的 onDrag 回调中 consume change，阻止 BackgroundCanvas 接管
 * - 空白区域 down 不到节点，事件传到 BackgroundCanvas，触发画布平移
 *
 * 重绘驱动：
 * - [frameTick] mutableLongStateOf，物理模拟每帧 bump
 * - viewport 的 scale/offsetX/offsetY 是 mutableStateOf，自动触发依赖它的 Composable 重组
 */
@Suppress("LongParameterList")
@Composable
fun GraphCanvas(
    nodes: List<GraphNode>,
    edges: List<GraphEdge>,
    viewport: GraphViewport,
    simulator: ForceSimulator,
    canvasSize: IntSize,
    selectedNodeId: Long?,
    selectedEdgeId: Long?,
    dimmedNodeIds: Set<Long>,
    callbacks: GraphCanvasCallbacks,
    eventTypes: List<CustomType> = emptyList(),
    onCanvasReady: () -> Unit,
    showAmbientBackground: Boolean = true,
    autoCenterOnReady: Boolean = true,
    modifier: Modifier = Modifier
) {
    var frameTick by remember { mutableLongStateOf(0L) }
    var hasCentered by remember { mutableStateOf(false) }
    // 选中边的流动动画相位（每帧递增，驱动 dashPhase 动画）
    var flowPhase by remember { mutableStateOf(0f) }

    CenterOnReadyEffect(
        canvasSize = canvasSize,
        hasCentered = hasCentered,
        autoCenterOnReady = autoCenterOnReady,
        viewport = viewport,
        onCentered = {
            hasCentered = true
            onCanvasReady()
            frameTick++
        }
    )

    PhysicsLoopEffect(
        nodes = nodes,
        edges = edges,
        simulator = simulator,
        selectedEdgeId = selectedEdgeId,
        currentFlowPhase = flowPhase,
        onFrame = { nano, converged ->
            // P0-2 修复：收敛且无选中边时跳过 frameTick 写入，
            // 节点位置不再每帧重组（节点坐标未变，无需触发 BackgroundCanvas + NodeLayer 全量重组）
            if (!converged || selectedEdgeId != null) {
                frameTick = nano
            }
        },
        onFlowPhase = { phase -> flowPhase = phase }
    )

    // 包装回调：每次触发后 bump frameTick，驱动 BackgroundCanvas + NodeLayer 重组
    val handleNodeDrag: (Long, Float, Float) -> Unit = { id, dx, dy ->
        callbacks.onNodeDrag(id, dx, dy)
        frameTick++
    }
    val handleNodeDragEnd: (Long) -> Unit = { id ->
        callbacks.onNodeDragEnd(id)
        frameTick++
    }
    val handleCanvasPan: (Float, Float) -> Unit = { dx, dy ->
        callbacks.onCanvasPan(dx, dy)
        frameTick++
    }
    val handleCanvasZoom: (Float, Float, Float) -> Unit = { fx, fy, s ->
        callbacks.onCanvasZoom(fx, fy, s)
        frameTick++
    }

    val tick = frameTick  // 读取建立状态依赖

    Box(modifier = modifier.fillMaxSize()) {
        BackgroundCanvas(
            nodes = nodes,
            edges = edges,
            viewport = viewport,
            selectedNodeId = selectedNodeId,
            selectedEdgeId = selectedEdgeId,
            flowPhase = flowPhase,
            frameTick = tick,
            showAmbientBackground = showAmbientBackground,
            onCanvasPan = handleCanvasPan,
            onCanvasZoom = handleCanvasZoom,
            onEdgeTap = callbacks.onEdgeTap,
            onEdgeLongPress = callbacks.onEdgeLongPress,
            onCanvasClick = callbacks.onCanvasClick
        )
        NodeLayer(
            nodes = nodes,
            viewport = viewport,
            selectedNodeId = selectedNodeId,
            dimmedNodeIds = dimmedNodeIds,
            frameTick = tick,
            eventTypes = eventTypes,
            onNodeClick = callbacks.onNodeClick,
            onNodeLongPress = callbacks.onNodeLongPress,
            onNodeDrag = handleNodeDrag,
            onNodeDragEnd = handleNodeDragEnd
        )
    }
}

/** 首次拿到有效尺寸时把"我"(0,0)居中到屏幕中央。autoCenterOnReady=false 时跳过。 */
@Composable
private fun CenterOnReadyEffect(
    canvasSize: IntSize,
    hasCentered: Boolean,
    autoCenterOnReady: Boolean,
    viewport: GraphViewport,
    onCentered: () -> Unit
) {
    LaunchedEffect(canvasSize) {
        if (!hasCentered && canvasSize.width > 0 && canvasSize.height > 0) {
            if (autoCenterOnReady) {
                viewport.centerOn(
                    viewWidth = canvasSize.width.toFloat(),
                    viewHeight = canvasSize.height.toFloat(),
                    targetWorldX = 0f,
                    targetWorldY = 0f,
                    targetScale = 1f
                )
            }
            onCentered()
        }
    }
}

/** 物理模拟主循环：每帧 step + flowPhase 推进 + 收敛后慢轮询。 */
@Composable
private fun PhysicsLoopEffect(
    nodes: List<GraphNode>,
    edges: List<GraphEdge>,
    simulator: ForceSimulator,
    selectedEdgeId: Long?,
    currentFlowPhase: Float,
    onFrame: (Long, Boolean) -> Unit,
    onFlowPhase: (Float) -> Unit
) {
    // App 进入后台时暂停物理模拟，避免无谓的电量损耗（withFrameNanos 已暂停，但 delay 仍会唤醒）
    val isResumed by rememberIsResumed()
    LaunchedEffect(nodes, edges, isResumed) {
        if (!isResumed) return@LaunchedEffect
        while (true) {
            withFrameNanos { nano ->
                simulator.step(nodes, edges, centerX = 0f, centerY = 0f)
                val converged = simulator.isConverged(nodes)
                onFrame(nano, converged)
                // flowPhase 持续递增：驱动所有边的流动光粒子 + 人物关系虚线脉搏波
                // 选中边时递增更快（-2.5f），增强选中态视觉冲击
                val phase = if (selectedEdgeId != null) {
                    (currentFlowPhase - 2.5f) % 1000f
                } else {
                    (currentFlowPhase - 1.2f) % 1000f
                }
                onFlowPhase(phase)
            }
            if (simulator.isConverged(nodes) && selectedEdgeId == null) {
                // P0-2 修复：收敛后慢轮询，从 50ms 降到 200ms（约 5fps），
                // 仅维持边的流光动画，不触发节点位置重组
                kotlinx.coroutines.delay(200)
            }
        }
    }
}

@Composable
private fun BackgroundCanvas(
    nodes: List<GraphNode>,
    edges: List<GraphEdge>,
    viewport: GraphViewport,
    selectedNodeId: Long?,
    selectedEdgeId: Long?,
    flowPhase: Float,
    frameTick: Long,
    showAmbientBackground: Boolean = true,
    onCanvasPan: (Float, Float) -> Unit,
    onCanvasZoom: (Float, Float, Float) -> Unit,
    onEdgeTap: (Long) -> Unit,
    onEdgeLongPress: (Long) -> Unit,
    onCanvasClick: () -> Unit = {}
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // 命中测试阈值：点击点到线段距离 < GraphTokens.EdgeHitThresholdDp 视为点击该边
    val hitThresholdPx = with(density) { GraphTokens.EdgeHitThresholdDp.toPx() }
    // 节点半径（px）：必须与 NodeLayer 中 NodeComposable 的 size(radiusDp * 2) 一致，
    // 否则连线收缩位置与节点视觉尺寸不匹配，导致连线穿入节点或悬空。
    // 半径常量集中在 GraphTokens，确保与 NodeLayer 一致。
    val nodeRadiusPx = with(density) { GraphTokens.NodeRadiusDp.toPx() }
    val selfNodeRadiusPx = with(density) { GraphTokens.SelfNodeRadiusDp.toPx() }
    val eventNodeRadiusPx = with(density) { GraphTokens.EventNodeRadiusDp.toPx() }
    // 关键：读取 frameTick 建立状态依赖。
    // GraphNode.x 是普通 var Float，物理引擎 in-place 修改不触发重组。
    // 若不读 frameTick，Compose 会因参数（nodes/edges/viewport 对象引用）不变跳过重组，
    // 导致 draw lambda 不重新执行，边停留在旧位置——与节点视觉分离。
    val tick = frameTick

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            // 统一手势处理：detectTransformGestures 同时处理单指拖拽（pan）和双指缩放+平移
            // 避免 detectDragGestures 与 detectTransformGestures 共存时的手势消费冲突
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    if (zoom != 1f) {
                        onCanvasZoom(centroid.x, centroid.y, viewport.scale * zoom)
                    }
                    if (pan != Offset.Zero) {
                        onCanvasPan(pan.x, pan.y)
                    }
                }
            }
            .pointerInput(edges, viewport, hitThresholdPx) {
                detectTapGestures(
                    onTap = { offset ->
                        val hit = findHitEdge(offset, edges, nodes, viewport, hitThresholdPx)
                        if (hit != null) {
                            onEdgeTap(hit.id)
                        } else {
                            // 点击空白区域：清除选中
                            onCanvasClick()
                        }
                    },
                    onLongPress = { offset ->
                        val hit = findHitEdge(offset, edges, nodes, viewport, hitThresholdPx)
                        if (hit != null) onEdgeLongPress(hit.id)
                    }
                )
            }
    ) {
        val nodeIndex = nodes.associateBy { it.id }
        // 引用 tick 确保 draw lambda 随 frameTick 变化重新执行（读取最新 node.x/y）
        val currentTick = tick

        // ── 背景氛围层：径向渐变（中心柔光）──
        // showAmbientBackground=false 时跳过，让背景保持纯白（首页预览用）
        if (showAmbientBackground) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val maxRadius = kotlin.math.max(size.width, size.height)
            drawRect(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(
                        GraphTokens.AmbientBgCenter.copy(alpha = 0.6f),
                        GraphTokens.AmbientBgEdge.copy(alpha = 0.3f),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = maxRadius * 0.7f
                ),
                size = size
            )

            // ── 背景氛围层：点阵纹理（随缩放密度变化）──
            drawDotGrid(viewport, size)
        }

        // 渲染所有边（选中边由 drawSelectedEdgeGlow 单独绘制，drawEdgeLine 内部会跳过）
        // 渲染顺序：虚拟"我→联系人"边（底层）→ 真实关系边（上层）
        val edgeCtx = EdgeRenderContext(
            viewport = viewport,
            selectedNodeId = selectedNodeId,
            selectedEdgeId = selectedEdgeId,
            flowPhase = flowPhase,
            nodeRadiusPx = nodeRadiusPx,
            selfNodeRadiusPx = selfNodeRadiusPx,
            eventNodeRadiusPx = eventNodeRadiusPx
        )
        for (edge in edges) {
            if (!edge.isVirtual) continue
            drawEdgeLine(edge, nodeIndex, edgeCtx)
        }
        for (edge in edges) {
            if (edge.isVirtual) continue
            drawEdgeLine(edge, nodeIndex, edgeCtx)
        }
        // 选中边的发光层 + 流动动画 + 标签（最上层）
        if (currentTick >= 0L) {
            for (edge in edges) {
                if (edge.id != selectedEdgeId) continue
                drawSelectedEdgeGlow(edge, nodeIndex, edgeCtx, flowPhase)
                drawEdgeLabelIfHighlighted(edge, nodeIndex, viewport, selectedNodeId ?: edge.sourceId, textMeasurer)
            }
        }
    }
}

@Composable
private fun NodeLayer(
    nodes: List<GraphNode>,
    viewport: GraphViewport,
    selectedNodeId: Long?,
    dimmedNodeIds: Set<Long>,
    frameTick: Long,
    eventTypes: List<CustomType>,
    onNodeClick: (Long) -> Unit,
    onNodeLongPress: (Long) -> Unit,
    onNodeDrag: (Long, Float, Float) -> Unit,
    onNodeDragEnd: (Long) -> Unit
) {
    val scale = viewport.scale
    val offsetX = viewport.offsetX
    val offsetY = viewport.offsetY
    val density = LocalDensity.current
    val nodeRadiusDp = GraphTokens.NodeRadiusDp
    val selfNodeRadiusDp = GraphTokens.SelfNodeRadiusDp
    val eventNodeRadiusDp = GraphTokens.EventNodeRadiusDp
    // 关键：radiusPx 必须用 density 把 dp 转 px，与 Box.size(radiusDp * 2) 保持一致。
    // 之前写死 26f（px），但 Box 尺寸是 26.dp（≈67px @density=2.6），
    // 导致 offset(sx - 26) 把节点中心放偏了 41px，与连线错位。
    val nodeRadiusPx = with(density) { nodeRadiusDp.toPx() }
    val selfNodeRadiusPx = with(density) { selfNodeRadiusDp.toPx() }
    val eventNodeRadiusPx = with(density) { eventNodeRadiusDp.toPx() }

    // 读取 frameTick 建立状态依赖：物理引擎每帧 in-place 修改 node.x/y，
    // 但 GraphNode.x 是普通 var Float 不触发重组，所以需要 frameTick 驱动 NodeLayer 重组
    val tick = frameTick

    Box(modifier = Modifier.fillMaxSize()) {
        nodes.forEach { node ->
            val radiusDp = when {
                node.isSelf -> selfNodeRadiusDp
                node.isEvent -> eventNodeRadiusDp
                else -> nodeRadiusDp
            }
            val radiusPx = when {
                node.isSelf -> selfNodeRadiusPx
                node.isEvent -> eventNodeRadiusPx
                else -> nodeRadiusPx
            }
            val sx = (node.x - offsetX) * scale
            val sy = (node.y - offsetY) * scale

            NodeComposable(
                node = node,
                sx = sx,
                sy = sy,
                radiusDp = radiusDp,
                radiusPx = radiusPx,
                scale = scale,
                isSelected = node.id == selectedNodeId,
                isDimmed = node.id in dimmedNodeIds,
                eventTypes = eventTypes,
                onNodeClick = onNodeClick,
                onNodeLongPress = onNodeLongPress,
                onNodeDrag = onNodeDrag,
                onNodeDragEnd = onNodeDragEnd
            )
        }
    }
}

/**
 * 单个节点 Composable。
 *
 * 视觉层次（从外到内）：
 * 1. 拖拽放大发光（isDragging 时 scale 1.15 + 阴影增强 + 金色辉光）
 * 2. 松手回弹（animateFloatAsState + spring，从放大状态回弹到 1.0）
 * 3. 选中态光环（animated ring，仅 isSelected 时显示）
 * 4. 阴影（柔和投影，"我"节点更深）
 * 5. 外边框（tier 色，2dp，"我"节点为金色 3dp）
 * 6. 内边框（白色 1.5dp，增加层次感）
 * 7. 头像（AsyncImage）或 placeholder（tier 色背景 + 首字母/"我"）
 *
 * "我"节点特殊处理：
 * - 外边框为金色（[GraphTokens.SelfGold] = 0xFFFBBF24）
 * - 阴影更深（elevation 8dp）
 * - 头像 placeholder 显示"我"字
 * - 边框宽度 3dp（普通节点 2dp）
 *
 * 手势策略：
 * - detectDragGestures + detectTapGestures 两个 pointerInput
 * - onDrag 中 change.consume() 阻止 BackgroundCanvas 抢事件
 * - 空白区域事件传到 BackgroundCanvas 触发画布平移
 */
@Composable
private fun NodeComposable(
    node: GraphNode,
    sx: Float,
    sy: Float,
    radiusDp: androidx.compose.ui.unit.Dp,
    radiusPx: Float,
    scale: Float,
    isSelected: Boolean,
    isDimmed: Boolean,
    eventTypes: List<CustomType>,
    onNodeClick: (Long) -> Unit,
    onNodeLongPress: (Long) -> Unit,
    onNodeDrag: (Long, Float, Float) -> Unit,
    onNodeDragEnd: (Long) -> Unit
) {
    val alpha = if (isDimmed) 0.35f else 1f
    val context = LocalContext.current
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val elevations = LocalElevationToken.current
    val borders = LocalBorderToken.current
    val tierColor = Color(node.tier.colorValue)
    val selfGoldColor = GraphTokens.SelfGold
    // 事件节点：用事件类型主色 + 智能匹配的事件类型图标
    // 注意：getEventTypeStyle 是 @Composable 函数，不能在 if 条件分支中调用
    // （Compose 调用位置追踪在条件分支中行为不一致），因此始终调用，仅在 isEvent 时使用返回值
    val eventType = node.eventInfo?.type ?: EventType.OTHER
    // 智能图标：优先使用用户自定义类型的 icon 字段，其次按关键词匹配
    val eventIcon = resolveEventIcon(
        type = eventType,
        customTypeName = node.eventInfo?.customTypeName,
        title = node.eventInfo?.title,
        eventTypes = eventTypes
    )
    // 事件节点颜色：优先使用用户自定义类型的 color 字段
    val eventColor = resolveEventAccentColor(eventType, node.eventInfo?.customTypeName, eventTypes)
    val nodeColor = when {
        node.isSelf -> selfGoldColor
        node.isEvent -> eventColor
        else -> tierColor
    }
    val borderColor = nodeColor
    // Phase3-Custom: 2.5dp 非标准档位（选中态边框），其余映射到 heavy/thick
    val borderWidth = if (node.isSelf) borders.heavy else if (isSelected) 2.5.dp else borders.thick
    // Phase3-Rounded: 10dp→dialog(12dp), 4dp→raised(6dp) 就近映射
    val elevation = if (isSelected) elevations.dialog else if (node.isSelf) elevations.nav else elevations.raised

    // 节点名称首字（用于 placeholder）
    val placeholderText = if (node.isSelf) "我" else node.name.firstOrNull()?.toString() ?: "?"
    // 事件节点始终显示呼吸光晕；人物节点仅高 tier(FAMILY/CLOSE) 显示
    val isHighTier = node.isEvent ||
        node.tier == IntimacyTier.FAMILY || node.tier == IntimacyTier.CLOSE

    // ── 节点光晕系统：4 类无限动画 ──
    // 共享动画状态由 rememberNodeAnimations 提供，与 GalaxyCanvas 完全一致，
    // 调整任一动画参数（时长/初值/终值）只需修改 NodeAnimations.kt 一处。
    val animations = rememberNodeAnimations(labelPrefix = "node")
    val breathAlpha by animations.breathAlpha
    val pulseScale by animations.pulseScale
    val pulseAlpha by animations.pulseAlpha
    val ringRotation by animations.ringRotation

    // ── P2-2 交互反馈：拖拽状态追踪 ──
    // isDragging 在 onDragStart 时置 true，onDragEnd/onDragCancel 时置 false
    // 配合 animateFloatAsState + spring 实现松手回弹动画
    var isDragging by remember { mutableStateOf(false) }
    val dragScale by animateFloatAsState(
        targetValue = if (isDragging) 1.15f else 1f,
        // Phase3-Custom: spring 带额外 stiffness 参数，非简单形式，保留原值
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "node_drag_scale"
    )
    val dragGlowAlpha by animateFloatAsState(
        targetValue = if (isDragging) 0.55f else 0f,
        // Phase3-Custom: DampingRatioNoBouncy 不在映射表 + 带额外 stiffness，保留原值
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "node_drag_glow"
    )

    // 外层 Box：承载定位 + 光晕层（光晕可超出节点边界）
    Box(
        modifier = Modifier
            .size(radiusDp * 2)
            .offset { IntOffset((sx - radiusPx).toInt(), (sy - radiusPx).toInt()) }
    ) {
        // ── 光晕层（节点主体下方，可向外扩展）──

        // 1. 高 tier 呼吸光晕：FAMILY/CLOSE 节点 + 事件节点外层柔光
        if (isHighTier && !isDimmed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.6f
                        scaleY = 1.6f
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                nodeColor.copy(alpha = breathAlpha * alpha * 0.55f),
                                nodeColor.copy(alpha = breathAlpha * alpha * 0.2f),
                                Color.Transparent
                            )
                        ),
                        shape = shapes.full
                    )
            )
        }

        // 2. "我"节点金色脉冲光环：外扩动画
        if (node.isSelf) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        this.alpha = pulseAlpha
                    }
                    .border(
                        width = borders.thick,
                        color = selfGoldColor,
                        shape = shapes.full
                    )
            )
        }

        // 3. 选中节点旋转双色光环（Canvas 绘制两段弧线）
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.25f
                        scaleY = 1.25f
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 2.dp.toPx()
                    val diameter = size.minDimension
                    // 关键：drawArc 的 stroke 居中绘制（一半在外接矩形外，一半在内）。
                    // 要让弧线视觉中心精确对齐 canvas 中心且 stroke 不被裁剪：
                    // - 外接矩形 size = diameter - strokePx（留出 stroke 半宽的空间）
                    // - topLeft = (size - arcSize) / 2，即 strokePx/2（居中放置）
                    val arcDiameter = diameter - strokePx
                    val topLeft = Offset(
                        (size.width - arcDiameter) / 2f,
                        (size.height - arcDiameter) / 2f
                    )
                    val arcSize = androidx.compose.ui.geometry.Size(arcDiameter, arcDiameter)
                    rotate(degrees = ringRotation) {
                        // 紫色弧（上半）
                        drawArc(
                            color = SignalPurple,
                            startAngle = -90f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        // 金色弧（下半，180° 对称）
                        drawArc(
                            color = selfGoldColor,
                            startAngle = 90f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        // ── 节点圆形主体 ──
        Box(
            modifier = Modifier
                .fillMaxSize()
                // P2-2: 拖拽放大 + 松手回弹
                .graphicsLayer {
                    scaleX = dragScale
                    scaleY = dragScale
                }
                .shadow(
                    // Phase3-Custom: 14dp 拖拽态阴影非标准档位，保留原值
                    elevation = if (isDragging) 14.dp else elevation,
                    shape = shapes.full,
                    ambientColor = Color.Black.copy(alpha = if (node.isSelf) 0.35f else 0.25f),
                    spotColor = Color.Black.copy(alpha = if (node.isSelf) 0.45f else 0.35f)
                )
                .clip(shapes.full)
                // P2-2: 拖拽时的金色辉光（绘制在背景层，透过半透明 tier 色显现）
                .background(
                    color = if (dragGlowAlpha > 0.01f) {
                        selfGoldColor.copy(alpha = dragGlowAlpha)
                    } else {
                        Color.Transparent
                    }
                )
                .background(nodeColor.copy(alpha = 0.85f * alpha))
                // 节点边框双层：外层柔光（更宽、半透明）+ 内层实色
                // Phase3-Custom: width 是 borderWidth + 1dp 叠加表达式，1dp 为设计偏移保留
                .border(width = borderWidth + 1.dp, color = borderColor.copy(alpha = alpha * 0.35f), shape = shapes.full)
                .border(width = borderWidth, color = borderColor.copy(alpha = alpha), shape = shapes.full)
                .pointerInput(node.id) {
                    detectDragGestures(
                        onDragStart = {
                            // 拖拽开始：标记 dragging 状态触发放大动画
                            // ViewModel 内 onNodeDrag 会设 isFixed=true
                            isDragging = true
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val worldDx = dragAmount.x / scale
                            val worldDy = dragAmount.y / scale
                            onNodeDrag(node.id, worldDx, worldDy)
                        },
                        onDragEnd = {
                            isDragging = false
                            onNodeDragEnd(node.id)
                        },
                        onDragCancel = {
                            isDragging = false
                            onNodeDragEnd(node.id)
                        }
                    )
                }
                .pointerInput(node.id) {
                    detectTapGestures(
                        onTap = { onNodeClick(node.id) },
                        onLongPress = { onNodeLongPress(node.id) }
                    )
                }
        ) {
            if (node.isEvent) {
                // 事件节点：事件类型图标（满铺节点，白色图标 + 类型色背景）
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(nodeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = eventIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size((radiusDp.value * 0.85f).dp)
                    )
                }
            } else {
                // 人物节点：头像 + placeholder
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(node.avatarUri)
                        .crossfade(true)
                        .build(),
                    contentDescription = node.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        // 加载中：tier 色背景 + 首字母
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(nodeColor.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = placeholderText,
                                color = Color.White,
                                fontSize = (radiusDp.value * 0.9f).sp,
                                fontWeight = typography.weightSemiBold
                            )
                        }
                    },
                    error = {
                        // 加载失败/无头像：tier 色背景 + 首字母
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(nodeColor.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = placeholderText,
                                color = Color.White,
                                fontSize = (radiusDp.value * 0.9f).sp,
                                fontWeight = typography.weightSemiBold
                            )
                        }
                    }
                )
            }

            // 节点边框双层：内层细白边（增加层次感）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp)
                    .border(borders.hairline, Color.White.copy(alpha = 0.4f), shapes.full)
            )

            // 选中态内层光环（沿边框内侧绘制，与外层旋转光环呼应）
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .border(
                            width = borders.medium,
                            color = SignalPurple.copy(alpha = 0.6f),
                            shape = shapes.full
                        )
                )
            }

            // "我"节点中心标识（金色小圆点）
            if (node.isSelf) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(1.dp)
                        .size(7.dp)
                        .clip(shapes.full)
                        .background(selfGoldColor)
                        .border(borders.thin, Color.White, shapes.full)
                )
            }
        }
    }
}
