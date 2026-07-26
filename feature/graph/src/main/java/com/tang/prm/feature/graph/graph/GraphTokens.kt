package com.tang.prm.feature.graph.graph

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 图谱模块共享视觉令牌（Graph Visual Tokens）。
 *
 * 集中定义跨文件复用的颜色与尺寸常量，避免硬编码散落导致：
 * - 暗色模式适配失败（如 [CardBackground] 此前固定为纯白）
 * - 多处色值不一致（如 "我"节点金色此前 GraphCanvas 用 0xFFF59E0B、GalaxyCanvas 用 0xFFFBBF24）
 * - 调整时需 grep 全模块同步修改
 *
 * 命名约定：
 * - 语义化命名（SelfGold / DimGray），非色值描述（GoldColor / GrayColor）
 * - 动画时长 / scale 等运行时参数保留在 [NodeAnimations] 中
 * - 节点尺寸（半径/边框宽度）统一在此处定义，确保 GraphCanvas 与 GalaxyCanvas 一致
 */
object GraphTokens {
    /**
     * "我"节点金色（用于脉冲光环、选中描边、星系中心辉光）。
     *
     * 统一为 0xFFFBBF24（更亮的金色，与暗色画布对比度更佳）。
     * 此前 GraphCanvas 曾用 0xFFF59E0B（琥珀），已统一到此处。
     */
    val SelfGold = Color(0xFFFBBF24)

    /**
     * 家庭 tier 节点色（与 [SelfGold] 形成暖色呼应）。
     * 用于 GalaxyCanvas 的 tier 色值映射。
     */
    val FamilyAmber = Color(0xFFF59E0B)

    /**
     * 新认识 tier 节点色（冷灰，传达"疏远"语义）。
     * 用于 GalaxyCanvas 的 tier 色值映射。
     */
    val NewGray = Color(0xFF94A3B8)

    /**
     * 背景点阵纹理色（用于 [GraphEdgeRenderer.drawDotGrid]）。
     */
    val DotGridGray = Color(0xFF94A3B8)

    /**
     * 卡片浅灰背景（用于备注区、关闭按钮背景等）。
     *
     * 后续可迁移到 `MaterialTheme.colorScheme.surfaceVariant` 实现暗色模式适配。
     */
    val CardSurface = Color(0xFFF1F5F9)

    /**
     * 卡片次级背景（用于描述摘要区）。
     */
    val CardBackground = Color(0xFFF8FAFC)

    // ── 节点尺寸（Dp） ──
    // 普通人物节点半径：20dp（基础尺寸，所有节点半径以此为基准）
    val NodeRadiusDp: Dp = 20.dp
    // "我"节点半径：17dp（更小，凸显星系中心，与普通节点形成层次）
    val SelfNodeRadiusDp: Dp = 17.dp
    // 事件节点半径：18dp（略小于普通节点，凸显人物为主）
    val EventNodeRadiusDp: Dp = 18.dp
    // 命中测试阈值：14dp（点击点到线段距离小于此值视为点击该边）
    val EdgeHitThresholdDp: Dp = 14.dp

    /**
     * 边颜色解析失败时的回退色（紫罗兰，与事件类型 CALL 同色族）。
     *
     * 用于 [com.tang.prm.feature.graph.graph.GraphEdgeRenderer] 中
     * `edge.relationType.color` 为空或解析失败时的回退。
     */
    val DefaultEdgeColor: Color = Color(0xFF8B5CF6)

    /**
     * "未标注"关系类型的灰色 hex（用于 contactToRelationType 回退）。
     */
    const val UnlabeledRelationColor: String = "#9CA3AF"

    /**
     * 危险/删除操作色（用于 EdgeInfoCard 删除按钮的图标与文字色）。
     */
    val DestructiveRed = Color(0xFFE53935)

    /**
     * 危险/删除操作背景色（用于 EdgeInfoCard 删除按钮背景）。
     */
    val DestructiveRedBg = Color(0xFFFEF2F2)

    /**
     * 环境背景中心柔光色（用于 GraphCanvas 径向渐变中心）。
     */
    val AmbientBgCenter = Color(0xFFF8FAFC)

    /**
     * 环境背景边缘渐变色（用于 GraphCanvas 径向渐变中段）。
     */
    val AmbientBgEdge = Color(0xFFEEF2F7)

    /**
     * 图例选中文字色（深灰，用于 GalaxyCanvas 图例高亮态）。
     */
    val LegendTextSelected = Color(0xFF1F2937)

    /**
     * 图例未选中文字色（中灰，用于 GalaxyCanvas 图例默认态）。
     */
    val LegendTextUnselected = Color(0xFF4A4A4A)

    /**
     * 边标签文字色（中灰，用于 GraphEdgeRenderer 关系标签）。
     */
    val EdgeLabelText = Color(0xFF4A4A4A)
}

/**
 * 事件类型默认色（hex 字符串，用于无用户自定义类型时的回退）。
 *
 * 色值源于 Tailwind 调色板，与 :core:ui 的 `SignalXxx` 不同——
 * 图谱模块沿用此调色板以维持节点/边的视觉一致性；调整时仅需修改此处。
 *
 * 用于 [com.tang.prm.feature.graph.graph.GraphViewModel.eventTypeToCustomType]。
 */
internal object EventTypeColors {
    const val MEETUP = "#22C55E"        // 见面 - 绿
    const val DINING = "#F59E0B"        // 聚餐 - 琥珀
    const val TRAVEL = "#0EA5E9"        // 旅游 - 天蓝
    const val CALL = "#8B5CF6"          // 通话 - 紫罗兰
    const val GIFT = "#FB7185"          // 送礼/收礼 - 玫瑰
    const val CONVERSATION = "#6366F1"  // 对话记录 - 靛蓝
    const val OTHER = "#64748B"         // 其他 - 石板灰
}
