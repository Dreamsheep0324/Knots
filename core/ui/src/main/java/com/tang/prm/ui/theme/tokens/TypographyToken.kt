package com.tang.prm.ui.theme.tokens

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * 字体令牌（字号 + 字重 + 行高）。
 *
 * 收编原 Type.kt 的 10 个 TextStyle 与散落硬编码 fontSize/fontWeight。
 * 字族不在令牌内——当前唯一字族 [com.tang.prm.ui.theme.PixelFontFamily]
 * 由需要方（HomeSignalCard）直接引用；若 Gallery 皮肤需差异化字族，
 * 先恢复本令牌的 fontFamily 字段并让 [toMaterialTypography] 使用它。
 */
data class TypographyToken(
    // ── 语义化字号档位 ──────────────────────────────────
    val h1: TextStyle,         // 28sp
    val h2: TextStyle,         // 24sp
    val h3: TextStyle,         // 20sp
    val h4: TextStyle,         // 18sp
    val body: TextStyle,       // 16sp
    val bodySmall: TextStyle,  // 14sp
    val caption: TextStyle,    // 12sp
    val label: TextStyle,      // 10sp
    // ── 字重档位 ────────────────────────────────────────
    val weightRegular: FontWeight,
    val weightMedium: FontWeight,
    val weightSemiBold: FontWeight,
    val weightBold: FontWeight
) {
    /**
     * 转换为 Material3 Typography，保持 MaterialTheme.typography 兼容。
     *
     * 现有代码大量使用 MaterialTheme.typography.bodyMedium 等，
     * 此方法确保迁移期零回归。
     */
    fun toMaterialTypography(): Typography = Typography(
        headlineLarge = h1,
        headlineMedium = h2,
        titleLarge = h3,
        titleMedium = body.copy(fontWeight = weightMedium),
        bodyLarge = body,
        bodyMedium = bodySmall,
        bodySmall = caption,
        labelLarge = bodySmall.copy(fontWeight = weightMedium),
        labelMedium = caption.copy(fontWeight = weightMedium),
        labelSmall = label.copy(fontWeight = weightMedium)
    )
}

val LocalTypographyToken = staticCompositionLocalOf<TypographyToken> {
    error("TypographyToken 未提供")
}
