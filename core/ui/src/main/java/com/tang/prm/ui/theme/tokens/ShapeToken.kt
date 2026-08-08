package com.tang.prm.ui.theme.tokens

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape

/**
 * 形状令牌（多档位圆角 + 语义化别名）。
 *
 * 收编原散落的 RoundedCornerShape(N.dp)（345 处，阶段 3 迁移）。
 * 皮肤可差异化圆角风格。
 */
data class ShapeToken(
    // ── 基础档位 ────────────────────────────────────────
    val none: Shape,           // 0dp
    val xs: Shape,             // 4dp
    val sm: Shape,             // 8dp
    val md: Shape,             // 12dp
    val lg: Shape,             // 16dp
    val xl: Shape,             // 20dp
    val xxl: Shape,            // 24dp
    val xxxl: Shape,           // 28dp
    val full: Shape,           // CircleShape
    // ── 语义化别名 ──────────────────────────────────────
    val card: Shape,           // 卡片（默认 lg=16dp）
    val dialog: Shape,         // 对话框（默认 xxl=24dp）
    val chip: Shape,           // 标签（默认 sm=8dp）
    val button: Shape,         // 按钮（默认 md=12dp）
    val avatar: Shape,         // 头像（默认 full）
    val entryBg: Shape,        // 设置项背景（默认 sm=8dp）
    val iconBg: Shape,         // 图标背景（默认 xs=4dp）
    val navRail: Shape         // 导航栏（默认 xxxl=28dp）
)

val LocalShapeToken = staticCompositionLocalOf<ShapeToken> {
    error("ShapeToken 未提供")
}

/** CircleShape 便捷引用，避免每处重复 import */
val TokenCircleShape: Shape = CircleShape
