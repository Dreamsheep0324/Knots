package com.tang.prm.ui.theme.skins

import com.tang.prm.ui.theme.ClassicDesignToken
import com.tang.prm.ui.theme.DesignToken
import com.tang.prm.ui.theme.SkinKnobs
import com.tang.prm.ui.theme.skin.KnobDef

/** 演示旋钮键（载具专用，真实皮肤替换时随本文件清除）。 */
const val GALLERY_KEY_DEMO_SCREENTONE = "gallery.demo_screentone"

/** 演示网点强度（极低——载具视觉影响可忽略，仅验证链路）。 */
private const val DEMO_SCREENTONE_INTENSITY = 0.1f

/** 载具演示 Schema：1 个 Flag（真实皮肤替换时整体清除）。 */
val GalleryKnobSchema: List<KnobDef> = listOf(
    KnobDef.Flag(
        key = GALLERY_KEY_DEMO_SCREENTONE,
        title = "演示装饰",
        subtitle = "验证皮肤旋钮链路（占位）",
    )
)

/**
 * Gallery 皮肤 Token 工厂（框架载具）。
 *
 * 载具期 Token 值仍 = Classic（不变量：GALLERY 视觉零差异）；本工厂仅演示
 * 「旋钮 → SkinDecor 能力」的解析路径——demo_screentone 开 → 网点能力开。
 *
 * ## copy 纪律示范（失效半径）
 * 返回值由 [ClassicDesignToken.copy] 构造：colors/shapes/typography/motion/
 * elevation/borders/spacing 七维引用原样保留（=== 不变），仅 decor 维度可能
 * 变化——单旋钮变更的失效半径收敛到 LocalSkinDecor 读取方。
 */
fun galleryDesignToken(knobs: SkinKnobs): DesignToken = ClassicDesignToken.copy(
    decor = ClassicDesignToken.decor.copy(
        screentone = if (knobs.flag(GALLERY_KEY_DEMO_SCREENTONE)) DEMO_SCREENTONE_INTENSITY else 0f,
    )
)
