package com.tang.prm.ui.theme

import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.ui.theme.skins.ClassicBorderToken
import com.tang.prm.ui.theme.skins.ClassicColorToken
import com.tang.prm.ui.theme.skins.ClassicElevationToken
import com.tang.prm.ui.theme.skins.ClassicMotionToken
import com.tang.prm.ui.theme.skins.ClassicShapeToken
import com.tang.prm.ui.theme.skins.ClassicSpacingToken
import com.tang.prm.ui.theme.skins.ClassicTypographyToken
import com.tang.prm.ui.theme.skins.GalleryDesignToken
import com.tang.prm.ui.theme.tokens.BorderToken
import com.tang.prm.ui.theme.tokens.ColorToken
import com.tang.prm.ui.theme.tokens.ElevationToken
import com.tang.prm.ui.theme.tokens.MotionToken
import com.tang.prm.ui.theme.tokens.ShapeToken
import com.tang.prm.ui.theme.tokens.SpacingToken
import com.tang.prm.ui.theme.tokens.TypographyToken

/**
 * 完整设计令牌聚合（7 维度）。
 *
 * 每套皮肤提供此 data class 的一个实例。
 * 新增维度时在此添加字段 + CompositionLocal。
 */
data class DesignToken(
    val colors: ColorToken,
    val shapes: ShapeToken,
    val typography: TypographyToken,
    val motion: MotionToken,
    val elevation: ElevationToken,
    val borders: BorderToken,
    val spacing: SpacingToken
)

/**
 * Classic 皮肤完整 DesignToken（聚合 7 维度，零视觉回归基准）。
 *
 * 各维度 Token 定义在 [skins/ClassicTokens.kt]，此处仅做聚合。
 */
val ClassicDesignToken = DesignToken(
    colors = ClassicColorToken,
    shapes = ClassicShapeToken,
    typography = ClassicTypographyToken,
    motion = ClassicMotionToken,
    elevation = ClassicElevationToken,
    borders = ClassicBorderToken,
    spacing = ClassicSpacingToken
)

/**
 * 皮肤到 DesignToken 的映射（SSOT）。
 *
 * when 穷举保证新增皮肤时编译器强制覆盖。
 */
fun AppearanceSkin.toDesignToken(): DesignToken = when (this) {
    AppearanceSkin.CLASSIC -> ClassicDesignToken
    AppearanceSkin.GALLERY -> GalleryDesignToken
}
