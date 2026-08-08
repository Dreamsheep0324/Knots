package com.tang.prm.ui.theme.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.tang.prm.ui.theme.IntimacyColors

/**
 * 颜色令牌（皮肤 × 明暗）。
 *
 * 每套皮肤提供：
 * - [lightScheme] / [darkScheme]：Material3 ColorScheme
 * - [semanticsLight] / [semanticsDark]：语义色（文本/状态/语义背景/磁带 UI）
 * - [intimacyLight] / [intimacyDark]：亲密度色板
 * - 品牌信号色（SignalCoral 等）：跨皮肤可差异化
 * - [chartPalette]：图表调色板
 *
 * 明暗切换由 [com.tang.prm.ui.theme.TangTheme] 根据 darkTheme 选择 semantics/intimacy，
 * ColorScheme 也由 TangTheme 选择 light/dark。
 */
data class ColorToken(
    val lightScheme: ColorScheme,
    val darkScheme: ColorScheme,
    val semanticsLight: SemanticColors,
    val semanticsDark: SemanticColors,
    val intimacyLight: IntimacyColors,
    val intimacyDark: IntimacyColors,
    // ── 品牌信号色（跨皮肤可差异化） ───────────────────
    val signalCoral: Color,
    val signalSky: Color,
    val signalAmber: Color,
    val signalGreen: Color,
    val signalPurple: Color,
    val signalGold: Color,
    val signalElectric: Color,
    val favoriteGold: Color,
    val anniversaryBirthday: Color,
    val anniversaryDate: Color,
    val anniversaryHoliday: Color,
    val insightPink: Color,
    val deleteRed: Color,
    val sceneOrange: Color,
    // ── 图表调色板 ─────────────────────────────────────
    val chartPalette: List<Color>
)

/**
 * 语义色集合（收编原 Color.kt 的 isSystemInDarkTheme() 判断）。
 *
 * 新增语义色时：
 * 1. 在此 data class 添加字段
 * 2. 在每个 ColorToken 实例的 semanticsLight/semanticsDark 提供色值
 * 3. 在 Color.kt 添加兼容 getter
 */
data class SemanticColors(
    // 文本/背景
    val onBackground: Color,
    val onSurface: Color,
    val textGray: Color,
    val lightGray: Color,
    val divider: Color,
    val cardBorder: Color,
    val gridLine: Color,
    val dividerLight: Color,
    val textSlate: Color,
    // 状态色
    val success: Color,
    val warning: Color,
    // 语义背景色
    val semanticAmberBg: Color,
    val semanticBlueBg: Color,
    val semanticPurpleBg: Color,
    val semanticCoralBg: Color,
    val semanticCoralText: Color,
    val semanticGreenBg: Color,
    val semanticIndigoBg: Color,
    // 磁带/卡带 UI
    val tapeWindow: Color,
    val tapeGearColor: Color,
    val tapeGearDarkColor: Color
)

val LocalColorToken = staticCompositionLocalOf<ColorToken> {
    error("ColorToken 未提供，请在 TangTheme 内包装")
}
