package com.tang.prm.ui.theme.tokens

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 边框令牌（多档位）。
 *
 * 收编原散落的 border(N.dp, ...)（176 处，阶段 3 迁移）。
 * 现有 Dimens.hairline 作为 hairline 档位值来源。
 */
data class BorderToken(
    val hairline: Dp,    // 0.5dp
    val thin: Dp,        // 1dp
    val medium: Dp,      // 1.5dp
    val thick: Dp,       // 2dp
    val heavy: Dp        // 3dp
)

val LocalBorderToken = staticCompositionLocalOf<BorderToken> {
    error("BorderToken 未提供")
}

/** 1dp 便捷引用（Classic thin 档位默认值） */
val TokenBorderThin: Dp = 1.dp
