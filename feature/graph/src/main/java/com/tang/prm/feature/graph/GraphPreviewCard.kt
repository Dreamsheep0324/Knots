package com.tang.prm.feature.graph

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.feature.graph.graph.ForceSimulator
import com.tang.prm.feature.graph.graph.GraphCanvas
import com.tang.prm.feature.graph.graph.GraphCanvasCallbacks
import com.tang.prm.feature.graph.graph.GraphEdge
import com.tang.prm.feature.graph.graph.GraphNode
import com.tang.prm.feature.graph.graph.GraphViewModel
import com.tang.prm.feature.graph.graph.GraphViewport
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SignalPurple
import kotlin.math.max
import kotlin.math.min

/**
 * 首页力导向图预览卡片（只读）。
 *
 * 公共入口 Composable，供 `:feature:home` 等 feature 模块通过 `:app` 注入使用，
 * 避免 feature→feature 直接依赖（架构 #1 修复）。
 *
 * - 固定高度，复用 [GraphCanvas] 渲染关系图谱
 * - 只读模式：不渲染顶部栏 / 筛选 chips / 编辑模式 / 缩放控件 / 底部信息卡
 * - 隐藏事件节点与事件连线，仅展示人物关系
 * - 点击人物节点直接跳转人物详情（不显示底部信息卡，不进入"选中→再点跳转"两段式）
 * - "我"节点点击不跳转
 * - 自适应缩放：根据人物节点包围盒计算合适的 scale，确保所有节点在画布内
 * - 用 [AppCard] 包裹，顶部标题栏 + 画布 + 底部图例，与首页整体风格协调
 * - 纯白背景（项目硬约束：禁用 GraphCanvas 内部径向渐变和点阵纹理网格）
 *
 * @param onContactClick 点击人物节点的回调，参数为 contactId
 * @param modifier 外部布局修饰符
 * @param viewModel 图谱 ViewModel，由 Hilt 自动注入
 */
@Composable
public fun GraphPreviewCard(
    onContactClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GraphViewModel = hiltViewModel()
) {
    val state = rememberGraphPreviewState(viewModel)
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .height(420.dp),
        color = GraphPreviewBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            GraphPreviewHeader(
                contactCount = state.contactCount,
                relationCount = state.relationCount
            )
            Spacer(modifier = Modifier.height(8.dp))
            GraphPreviewCanvas(
                state = state,
                onContactClick = onContactClick,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            // 底部提示
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(SignalPurple))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "点击节点查看详情",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 力导向图预览状态：ViewModel 订阅 + 数据过滤 + Viewport/fit 逻辑。
 *
 * 返回 [GraphPreviewState] 供 UI 渲染，以及 [onCanvasSizeChanged] 回调供画布
 * 通过 `.onSizeChanged` 回写尺寸——fit 逻辑在本函数内监听 canvasSize 变化。
 */
@Composable
private fun rememberGraphPreviewState(viewModel: GraphViewModel): GraphPreviewState {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val redrawTrigger by viewModel.redrawTrigger.collectAsStateWithLifecycle()

    val data = uiState.data

    // 过滤事件节点和事件边，仅保留人物节点与人物关系边
    val personNodes = remember(data.nodes) {
        data.nodes.filterNot { it.isEvent }
    }
    val personEdges = remember(data.edges, personNodes) {
        val personIds = personNodes.mapTo(HashSet()) { it.id }
        data.edges.filter { edge ->
            !edge.isEventRelation &&
                edge.sourceId in personIds &&
                edge.targetId in personIds
        }
    }

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    // rememberSaveable：跨 LazyColumn item 销毁/重建保持 hasFit=true，
    // 避免上下滑动时 item 移出视口再回来导致重新 fit，图谱"重新出现"的割裂感。
    var hasFit by rememberSaveable { mutableStateOf(false) }
    val density = LocalDensity.current.density

    // fit 逻辑：GraphCanvas 传入 autoCenterOnReady=false，跳过内部 centerOn(scale=1)，
    // 完全由这里控制 viewport 初始化。canvasSize 由 onSizeChanged 回调更新。
    LaunchedEffect(canvasSize, personNodes.size, hasFit) {
        if (!hasFit && canvasSize.width > 0 && canvasSize.height > 0) {
            if (personNodes.isNotEmpty()) {
                resetToDeterministicCircle(personNodes)
                fitNodesToView(
                    nodes = personNodes,
                    viewWidth = canvasSize.width.toFloat(),
                    viewHeight = canvasSize.height.toFloat(),
                    viewport = viewModel.viewport,
                    nodeRadiusPx = 20f * density
                )
                hasFit = true
            } else {
                viewModel.viewport.centerOn(
                    viewWidth = canvasSize.width.toFloat(),
                    viewHeight = canvasSize.height.toFloat(),
                    targetWorldX = 0f,
                    targetWorldY = 0f,
                    targetScale = 1f
                )
            }
        }
    }

    val contactCount = remember(personNodes) {
        personNodes.count { !it.isSelf }
    }
    val relationCount = personEdges.size

    return GraphPreviewState(
        personNodes = personNodes,
        personEdges = personEdges,
        canvasSize = canvasSize,
        onCanvasSizeChanged = { canvasSize = it },
        redrawTrigger = redrawTrigger,
        eventTypes = data.eventTypes,
        viewport = viewModel.viewport,
        simulator = viewModel.simulator,
        contactCount = contactCount,
        relationCount = relationCount,
        callbacks = GraphPreviewCallbacks(
            onNodeDrag = viewModel::onNodeDrag,
            onNodeDragEnd = viewModel::onNodeDragEnd,
            onCanvasPan = viewModel::onCanvasPan,
            onCanvasZoom = viewModel::onCanvasZoom
        )
    )
}

/**
 * 力导向图预览回调集合：把 4 个 ViewModel 回调打包，避免 State 类参数超阈值。
 */
private class GraphPreviewCallbacks(
    val onNodeDrag: (Long, Float, Float) -> Unit,
    val onNodeDragEnd: (Long) -> Unit,
    val onCanvasPan: (Float, Float) -> Unit,
    val onCanvasZoom: (Float, Float, Float) -> Unit
)

/**
 * 力导向图预览状态集合：封装 ViewModel 引用 + 派生数据 + 回调。
 */
private class GraphPreviewState(
    val personNodes: List<GraphNode>,
    val personEdges: List<GraphEdge>,
    val canvasSize: IntSize,
    val onCanvasSizeChanged: (IntSize) -> Unit,
    val redrawTrigger: Long,
    val eventTypes: List<com.tang.prm.domain.model.CustomType>,
    val viewport: GraphViewport,
    val simulator: ForceSimulator,
    val contactCount: Int,
    val relationCount: Int,
    val callbacks: GraphPreviewCallbacks
)

/**
 * 顶部标题栏：图标 + 标题 + 统计。
 */
@Composable
private fun GraphPreviewHeader(contactCount: Int, relationCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SignalPurple.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AccountTree,
                    contentDescription = null,
                    tint = SignalPurple,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "关系图谱",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$contactCount 人",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.outline))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                "$relationCount 关系",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 画布区域：自适应缩放后的力导向图。
 *
 * @param modifier 由调用方传入，用于在 ColumnScope 中应用 weight 等布局修饰符
 */
@Composable
private fun GraphPreviewCanvas(
    state: GraphPreviewState,
    onContactClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(GraphPreviewBackground)
            .onSizeChanged(state.onCanvasSizeChanged)
    ) {
        GraphCanvas(
            nodes = state.personNodes,
            edges = state.personEdges,
            viewport = state.viewport,
            simulator = state.simulator,
            canvasSize = state.canvasSize,
            isEditMode = false,
            selectedNodeId = null,
            selectedEdgeId = null,
            dimmedNodeIds = emptySet(),
            externalRedrawTrigger = state.redrawTrigger,
            eventTypes = state.eventTypes,
            onCanvasReady = { },
            showAmbientBackground = false,
            autoCenterOnReady = false,
            callbacks = GraphCanvasCallbacks(
                onNodeClick = { id ->
                    // "我"节点不跳转；其他人物节点直接跳转详情
                    if (id != GraphViewModel.SELF_NODE_ID) {
                        onContactClick(id)
                    }
                },
                onNodeLongPress = { },
                onNodeDrag = state.callbacks.onNodeDrag,
                onNodeDragEnd = state.callbacks.onNodeDragEnd,
                onCanvasPan = state.callbacks.onCanvasPan,
                onCanvasZoom = state.callbacks.onCanvasZoom,
                onEdgeTap = { },
                onEdgeLongPress = { },
                onCanvasClick = { }
            ),
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * 将节点重置为确定性圆环分布（无随机），与 GraphViewModel 首次构建节点时的公式一致：
 * angle = 2π · index / size，半径 = INITIAL_RADIUS(560f)。
 * "我"节点保持 (0,0)。确保每次进入预览时图谱起点完全相同。
 */
private fun resetToDeterministicCircle(nodes: List<GraphNode>) {
    val personNodes = nodes.filter { !it.isSelf }
    personNodes.forEachIndexed { index, node ->
        val angle = 2.0 * Math.PI * index / personNodes.size.coerceAtLeast(1)
        node.x = (560f * Math.cos(angle)).toFloat()
        node.y = (560f * Math.sin(angle)).toFloat()
        node.vx = 0f
        node.vy = 0f
        node.isFixed = false
    }
}

/**
 * 根据节点包围盒自适应缩放并居中视图。
 *
 * 计算所有节点的世界坐标包围盒，先用粗略 scale 把节点半径（px）换算为世界坐标加入包围盒，
 * 再算出能让节点完整显示在画布内的最大 scale，最后调用 centerOn 居中。
 */
private fun fitNodesToView(
    nodes: List<GraphNode>,
    viewWidth: Float,
    viewHeight: Float,
    viewport: GraphViewport,
    nodeRadiusPx: Float
) {
    if (nodes.isEmpty()) return
    var minX = Float.MAX_VALUE
    var minY = Float.MAX_VALUE
    var maxX = Float.MIN_VALUE
    var maxY = Float.MIN_VALUE
    nodes.forEach { node ->
        minX = min(minX, node.x)
        minY = min(minY, node.y)
        maxX = max(maxX, node.x)
        maxY = max(maxY, node.y)
    }
    val centerX = (minX + maxX) / 2f
    val centerY = (minY + maxY) / 2f
    val rawContentWidth = (maxX - minX).coerceAtLeast(1f)
    val rawContentHeight = (maxY - minY).coerceAtLeast(1f)
    // 用粗略 scale 把节点半径 px 换算为世界坐标
    val roughScale = min(viewWidth / rawContentWidth, viewHeight / rawContentHeight) * 0.6f
    val nodeRadiusWorld = nodeRadiusPx / roughScale.coerceAtLeast(0.1f)
    // 包围盒扩展节点半径，留 10% 额外边距
    val paddingRatio = 0.9f
    val contentWidth = (rawContentWidth + nodeRadiusWorld * 2) / paddingRatio
    val contentHeight = (rawContentHeight + nodeRadiusWorld * 2) / paddingRatio
    val scaleByWidth = viewWidth / contentWidth
    val scaleByHeight = viewHeight / contentHeight
    val targetScale = min(scaleByWidth, scaleByHeight).coerceIn(viewport.minScale, viewport.maxScale)
    viewport.centerOn(viewWidth, viewHeight, centerX, centerY, targetScale)
}

/**
 * 力导向图预览背景色。
 *
 * 项目硬约束：预览版使用纯白背景，禁用 GraphCanvas 内部径向渐变和点阵纹理网格。
 * 提取为常量让约束可见，避免散落在多处硬编码 Color.White。
 */
private val GraphPreviewBackground: Color = Color.White
