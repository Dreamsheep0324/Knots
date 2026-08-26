package com.tang.prm.ui.theme

import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.ui.theme.decor.SkinDecor
import com.tang.prm.ui.theme.skins.ClassicBorderToken
import com.tang.prm.ui.theme.skins.ClassicColorToken
import com.tang.prm.ui.theme.skins.ClassicElevationToken
import com.tang.prm.ui.theme.skins.ClassicMotionToken
import com.tang.prm.ui.theme.skins.ClassicShapeToken
import com.tang.prm.ui.theme.skins.ClassicSpacingToken
import com.tang.prm.ui.theme.skins.ClassicTypographyToken
import com.tang.prm.ui.theme.skins.galleryDesignToken
import com.tang.prm.ui.theme.tokens.BorderToken
import com.tang.prm.ui.theme.tokens.ColorToken
import com.tang.prm.ui.theme.tokens.ElevationToken
import com.tang.prm.ui.theme.tokens.MotionToken
import com.tang.prm.ui.theme.tokens.ShapeToken
import com.tang.prm.ui.theme.tokens.SpacingToken
import com.tang.prm.ui.theme.tokens.TypographyToken

/**
 * 完整设计令牌聚合（8 维度：7 个视觉维度 + 1 个装饰能力契约）。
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
    val spacing: SpacingToken,
    /** 装饰能力契约（第 8 维）——皮肤声明装饰能力，共享组件经 applyDecor 消费。 */
    val decor: SkinDecor = SkinDecor.Off
)

/**
 * Classic 皮肤完整 DesignToken（7 视觉维度聚合 + decor 默认 Off，零视觉回归基准）。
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
 * [knobs] 为皮肤旋钮的类型化视图：CLASSIC 忽略旋钮（无参聚合直返）；
 * 其余皮肤经各自工厂消化旋钮（**唯一消化点**）。
 *
 * ## 工厂纪律（失效半径）
 * 皮肤工厂必须以基座聚合 `copy(受影响维度 = ...)` 构造返回值——保留未受影响
 * 维度的原实例引用（===），令单旋钮变更仅失效对应维度的 Local 读取方。
 * DesignTokenKnobsTest 对此常驻断言。
 */
fun AppearanceSkin.toDesignToken(knobs: SkinKnobs = SkinKnobs.Empty): DesignToken = when (this) {
    AppearanceSkin.CLASSIC -> ClassicDesignToken
    AppearanceSkin.GALLERY -> galleryDesignToken(knobs)
}
