package com.tang.prm.ui.theme.skins

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.AnniversaryBirthday
import com.tang.prm.ui.theme.AnniversaryDate
import com.tang.prm.ui.theme.AnniversaryHoliday
import com.tang.prm.ui.theme.DarkBackground
import com.tang.prm.ui.theme.DarkDivider
import com.tang.prm.ui.theme.DarkError
import com.tang.prm.ui.theme.DarkIntimacyColors
import com.tang.prm.ui.theme.DarkOnBackground
import com.tang.prm.ui.theme.DarkOnPrimary
import com.tang.prm.ui.theme.DarkOnSecondary
import com.tang.prm.ui.theme.DarkOnSurface
import com.tang.prm.ui.theme.DarkOnSurfaceVariant
import com.tang.prm.ui.theme.DarkOutline
import com.tang.prm.ui.theme.DarkOutlineVariant
import com.tang.prm.ui.theme.DarkPrimary
import com.tang.prm.ui.theme.DarkSecondary
import com.tang.prm.ui.theme.DarkSurface
import com.tang.prm.ui.theme.DarkSurfaceVariant
import com.tang.prm.ui.theme.DarkTextGray
import com.tang.prm.ui.theme.DeleteRed
import com.tang.prm.ui.theme.Error
import com.tang.prm.ui.theme.FavoriteGold
import com.tang.prm.ui.theme.InsightPink
import com.tang.prm.ui.theme.LightIntimacyColors
import com.tang.prm.ui.theme.OnPrimary
import com.tang.prm.ui.theme.OnSecondary
import com.tang.prm.ui.theme.OutlineVariantLight
import com.tang.prm.ui.theme.Primary
import com.tang.prm.ui.theme.SceneOrange
import com.tang.prm.ui.theme.Secondary
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalElectric
import com.tang.prm.ui.theme.SignalGold
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.SubscriptionChartPalette
import com.tang.prm.ui.theme.tokens.BorderToken
import com.tang.prm.ui.theme.tokens.ColorToken
import com.tang.prm.ui.theme.tokens.ElevationToken
import com.tang.prm.ui.theme.tokens.MotionToken
import com.tang.prm.ui.theme.tokens.SemanticColors
import com.tang.prm.ui.theme.tokens.ShapeToken
import com.tang.prm.ui.theme.tokens.SpacingToken
import com.tang.prm.ui.theme.tokens.TypographyToken
import com.tang.prm.ui.theme.tokens.tokenTween

/**
 * Classic 皮肤：色值完全来自重构前的 Color.kt/Type.kt/Shapes.kt/AnimationTokens/Dimens。
 *
 * 确保零视觉回归 — 切换到 Classic 皮肤后，所有界面与重构前完全一致。
 * 引用 Color.kt 顶层 val（SSOT），避免色值重复定义。
 */
@Suppress("ObjectPropertyName", "TopLevelPropertyNaming")
val ClassicColorToken = ColorToken(
    lightScheme = lightColorScheme(
        primary = Primary,
        onPrimary = OnPrimary,
        primaryContainer = Color(0xFFEEEEEE),
        onPrimaryContainer = Color(0xFF212121),
        secondary = Secondary,
        onSecondary = OnSecondary,
        secondaryContainer = Color(0xFFEEEEEE),
        onSecondaryContainer = Color(0xFF212121),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF212121),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF212121),
        surfaceVariant = Color(0xFFF1F5F9),
        onSurfaceVariant = Color(0xFF64748B),
        outline = Color(0xFFD8DEE6),
        outlineVariant = OutlineVariantLight,
        error = Error,
        onError = OnPrimary
    ),
    darkScheme = darkColorScheme(
        primary = DarkPrimary,
        onPrimary = DarkOnPrimary,
        primaryContainer = DarkSurfaceVariant,
        onPrimaryContainer = DarkOnSurface,
        secondary = DarkSecondary,
        onSecondary = DarkOnSecondary,
        secondaryContainer = DarkSurfaceVariant,
        onSecondaryContainer = DarkOnSurface,
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        error = DarkError,
        onError = DarkOnPrimary
    ),
    semanticsLight = SemanticColors(
        onBackground = Color(0xFF212121),
        onSurface = Color(0xFF212121),
        textGray = Color(0xFF757575),
        lightGray = Color(0xFFE0E0E0),
        divider = Color(0xFFEEEEEE),
        cardBorder = Color(0xFFD8DEE6),
        gridLine = Color(0xFFE5E5E7),
        dividerLight = Color(0xFFF0F0F0),
        textSlate = Color(0xFF64748B),
        success = Color(0xFF4CAF50),
        warning = Color(0xFFFFC107),
        semanticAmberBg = Color(0xFFFEF3C7),
        semanticBlueBg = Color(0xFFDBEAFE),
        semanticPurpleBg = Color(0xFFEDE9FE),
        semanticCoralBg = Color(0xFFFEE2E2),
        semanticCoralText = Color(0xFFDC2626),
        semanticGreenBg = Color(0xFFD1FAE5),
        semanticIndigoBg = Color(0xFFEEF2FF),
        tapeWindow = Color(0xFFD1D5DB),
        tapeGearColor = Color(0xFF9CA3AF),
        tapeGearDarkColor = Color(0xFF6B7280)
    ),
    semanticsDark = SemanticColors(
        onBackground = DarkOnBackground,
        onSurface = DarkOnSurface,
        textGray = DarkTextGray,
        lightGray = DarkOutline,
        divider = DarkDivider,
        cardBorder = DarkOutline,
        gridLine = DarkOutline,
        dividerLight = DarkDivider,
        textSlate = DarkOnSurfaceVariant,
        success = Color(0xFF3FB950),
        warning = Color(0xFFD29922),
        semanticAmberBg = Color(0xFF3D2E1A),
        semanticBlueBg = Color(0xFF1A2E4A),
        semanticPurpleBg = Color(0xFF2A1E4A),
        semanticCoralBg = Color(0xFF3A1A1A),
        semanticCoralText = Color(0xFFF87171),
        semanticGreenBg = Color(0xFF1A3A2E),
        semanticIndigoBg = Color(0xFF1A2340),
        tapeWindow = Color(0xFF30363D),
        tapeGearColor = Color(0xFF484F58),
        tapeGearDarkColor = Color(0xFF6E7681)
    ),
    intimacyLight = LightIntimacyColors,
    intimacyDark = DarkIntimacyColors,
    signalCoral = SignalCoral,
    signalSky = SignalSky,
    signalAmber = SignalAmber,
    signalGreen = SignalGreen,
    signalPurple = SignalPurple,
    signalGold = SignalGold,
    signalElectric = SignalElectric,
    favoriteGold = FavoriteGold,
    anniversaryBirthday = AnniversaryBirthday,
    anniversaryDate = AnniversaryDate,
    anniversaryHoliday = AnniversaryHoliday,
    insightPink = InsightPink,
    deleteRed = DeleteRed,
    sceneOrange = SceneOrange,
    chartPalette = SubscriptionChartPalette
)

/** Classic 形状令牌（圆角档位，值来自重构前 Dimens.corner*） */
@Suppress("TopLevelPropertyNaming")
val ClassicShapeToken = ShapeToken(
    none = RoundedCornerShape(0.dp),
    xs = RoundedCornerShape(4.dp),
    sm = RoundedCornerShape(8.dp),
    md = RoundedCornerShape(12.dp),
    lg = RoundedCornerShape(16.dp),
    xl = RoundedCornerShape(20.dp),
    xxl = RoundedCornerShape(24.dp),
    xxxl = RoundedCornerShape(28.dp),
    full = CircleShape,
    card = RoundedCornerShape(16.dp),
    dialog = RoundedCornerShape(24.dp),
    chip = RoundedCornerShape(8.dp),
    button = RoundedCornerShape(12.dp),
    avatar = CircleShape,
    entryBg = RoundedCornerShape(10.dp),
    iconBg = RoundedCornerShape(4.dp),
    navRail = RoundedCornerShape(28.dp)
)

/** Classic 字体令牌（值来自重构前 Type.kt） */
@Suppress("TopLevelPropertyNaming")
val ClassicTypographyToken = TypographyToken(
    fontFamily = FontFamily.Default,
    h1 = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 36.sp),
    h2 = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 32.sp),
    h3 = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 28.sp),
    h4 = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 26.sp),
    body = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    caption = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    label = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp),
    weightRegular = FontWeight.Normal,
    weightMedium = FontWeight.Medium,
    weightSemiBold = FontWeight.SemiBold,
    weightBold = FontWeight.Bold
)

/** Classic 动效令牌（值来自重构前 AnimationTokens） */
@Suppress("TopLevelPropertyNaming")
val ClassicMotionToken = MotionToken(
    durationInstant = 150,
    durationFast = 300,
    durationMedium = 500,
    durationSlow = 800,
    durationXSlow = 1200,
    cycleFast = 600,
    cycleNormal = 1500,
    cycleSlow = 3000,
    cycleAmbient = 8000,
    easingStandard = FastOutSlowInEasing,
    easingExit = FastOutLinearInEasing,
    easingEmphasis = EaseInOutSine,
    easingLinear = LinearEasing,
    alphaFaint = 0.08f,
    alphaSubtle = 0.12f,
    alphaDim = 0.3f,
    alphaHalf = 0.5f,
    alphaVisible = 0.6f,
    alphaStrong = 0.8f,
    alphaFull = 1f,
    fast = tokenTween(300, FastOutSlowInEasing),
    medium = tokenTween(500, FastOutSlowInEasing),
    slow = tokenTween(800, FastOutSlowInEasing),
    springDefault = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    springBouncy = spring(dampingRatio = Spring.DampingRatioLowBouncy)
)

/** Classic 阴影令牌（值来自重构前 Dimens.elevationCard 等） */
@Suppress("TopLevelPropertyNaming")
val ClassicElevationToken = ElevationToken(
    none = 0.dp,
    card = 3.dp,
    raised = 6.dp,
    dialog = 12.dp,
    nav = 8.dp,
    dragged = 16.dp
)

/** Classic 边框令牌（值来自重构前 Dimens.hairline 等） */
@Suppress("TopLevelPropertyNaming")
val ClassicBorderToken = BorderToken(
    hairline = 0.5.dp,
    thin = 1.dp,
    medium = 1.5.dp,
    thick = 2.dp,
    heavy = 3.dp
)

/** Classic 间距令牌（值来自重构前 Dimens） */
@Suppress("TopLevelPropertyNaming")
val ClassicSpacingToken = SpacingToken(
    none = 0.dp,
    xs = 4.dp,
    sm = 8.dp,
    md = 12.dp,
    lg = 16.dp,
    xl = 20.dp,
    xxl = 24.dp,
    xxxl = 32.dp
)
