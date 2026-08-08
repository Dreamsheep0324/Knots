package com.tang.prm.ui.theme.tokens

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

/**
 * 阴影令牌（多档位）。
 *
 * 收编原散落的 elevation = N.dp（71 处，阶段 3 迁移）。
 * 档位值在皮肤实例内联定义（无独立 SSOT）。
 */
data class ElevationToken(
    val none: Dp,        // 0dp
    val card: Dp,        // 3dp
    val dialog: Dp,      // 12dp
    val nav: Dp,         // 8dp
    val dragged: Dp      // 16dp
)

val LocalElevationToken = staticCompositionLocalOf<ElevationToken> {
    error("ElevationToken 未提供")
}
