package com.tang.prm.ui.theme.tokens

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 阴影令牌（多档位）。
 *
 * 收编原散落的 elevation = N.dp（71 处，阶段 3 迁移）。
 * 现有 Dimens.elevationCard 作为 card 档位值来源。
 */
data class ElevationToken(
    val none: Dp,        // 0dp
    val card: Dp,        // 3dp
    val raised: Dp,      // 6dp
    val dialog: Dp,      // 12dp
    val nav: Dp,         // 8dp
    val dragged: Dp      // 16dp
)

val LocalElevationToken = staticCompositionLocalOf<ElevationToken> {
    error("ElevationToken 未提供")
}

/** 0dp 便捷引用 */
val TokenElevationNone: Dp = 0.dp
