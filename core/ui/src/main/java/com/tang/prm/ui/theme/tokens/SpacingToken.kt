package com.tang.prm.ui.theme.tokens

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

/**
 * 间距令牌（多档位）。
 *
 * 值复用重构前 Dimens 的对应档位。
 * feature 层迁移时从 Dimens.xxx 改为 LocalSpacingToken.current.xxx。
 */
data class SpacingToken(
    val xs: Dp,          // 4dp
    val sm: Dp,          // 8dp
    val lg: Dp,          // 16dp
    val xxxl: Dp         // 32dp
)

val LocalSpacingToken = staticCompositionLocalOf<SpacingToken> {
    error("SpacingToken 未提供")
}
