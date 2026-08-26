package com.tang.prm.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min

private const val MIN_BODY_CONTRAST = 4.5f

/**
 * WCAG 对比度安全网。
 *
 * 供皮肤色板作者（设计期）与运行期取色（徽章/强调文字）使用——
 * 皮肤设计文档将本工具列为色板交付的验收工具。
 */

/** WCAG 对比度：`(L_hi + 0.05) / (L_lo + 0.05)`。 */
fun contrastRatio(a: Color, b: Color): Float {
    val hi = max(a.luminance(), b.luminance())
    val lo = min(a.luminance(), b.luminance())
    return (hi + 0.05f) / (lo + 0.05f)
}

/** 不达标回退链：[preferred] 不及 [minRatio] 时返回 [fallback]（AA 级正文 4.5:1）。 */
fun ensureContrast(
    preferred: Color,
    background: Color,
    fallback: Color,
    minRatio: Float = MIN_BODY_CONTRAST,
): Color =
    if (contrastRatio(preferred, background) >= minRatio) preferred else fallback
