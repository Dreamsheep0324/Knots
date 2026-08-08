package com.tang.prm.ui.theme.tokens

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 间距令牌（多档位）。
 *
 * 复用现有 Dimens 的值，重组为语义化档位。
 * feature 层迁移时从 Dimens.xxx 改为 LocalSpacingToken.current.xxx。
 */
data class SpacingToken(
    val none: Dp,
    val xs: Dp,          // 4dp
    val sm: Dp,          // 8dp
    val md: Dp,          // 12dp
    val lg: Dp,          // 16dp
    val xl: Dp,          // 20dp
    val xxl: Dp,         // 24dp
    val xxxl: Dp         // 32dp
)

val LocalSpacingToken = staticCompositionLocalOf<SpacingToken> {
    error("SpacingToken 未提供")
}

/** 0dp 便捷引用 */
val TokenSpacingNone: Dp = 0.dp
