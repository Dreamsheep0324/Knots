package com.tang.prm.ui.theme

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.ui.theme.decor.SkinDecor
import com.tang.prm.ui.theme.skins.GALLERY_KEY_DEMO_SCREENTONE
import org.junit.jupiter.api.Test

/**
 * 失效半径适应度函数：
 * 单旋钮变更只允许影响其声明的维度，其余维度实例引用（===）必须不变——
 * staticCompositionLocalOf 的读取方据此只在受影响维度上重组。
 */
class DesignTokenKnobsTest {

    private val base = AppearanceSkin.GALLERY.toDesignToken(SkinKnobs(mapOf(GALLERY_KEY_DEMO_SCREENTONE to "false")))
    private val toggled = AppearanceSkin.GALLERY.toDesignToken(SkinKnobs(mapOf(GALLERY_KEY_DEMO_SCREENTONE to "true")))

    @Test
    fun `demo knob toggles decor only`() {
        assertThat(base.decor.screentone).isEqualTo(0f)
        assertThat(toggled.decor.screentone).isGreaterThan(0f)
    }

    @Test
    fun `seven visual dimensions keep identity when only decor knob changes`() {
        // === 引用相等：copy 纪律的直接断言（深结构相等由 data class equals 兜底，性能靠引用短路）
        assertThat(toggled.colors).isSameInstanceAs(base.colors)
        assertThat(toggled.shapes).isSameInstanceAs(base.shapes)
        assertThat(toggled.typography).isSameInstanceAs(base.typography)
        assertThat(toggled.motion).isSameInstanceAs(base.motion)
        assertThat(toggled.elevation).isSameInstanceAs(base.elevation)
        assertThat(toggled.borders).isSameInstanceAs(base.borders)
        assertThat(toggled.spacing).isSameInstanceAs(base.spacing)
    }

    @Test
    fun `CLASSIC ignores knobs entirely`() {
        val withKnobs = AppearanceSkin.CLASSIC.toDesignToken(SkinKnobs(mapOf(GALLERY_KEY_DEMO_SCREENTONE to "true")))
        assertThat(withKnobs).isSameInstanceAs(ClassicDesignToken) // 不读旋钮，聚合直返
        assertThat(withKnobs.decor).isEqualTo(SkinDecor.Off)
    }

    @Test
    fun `empty knobs render carrier at classic baseline`() {
        // 冷启动空窗契约：DataStore 未发射 → Empty → decor 全关（视觉 = Classic）
        assertThat(AppearanceSkin.GALLERY.toDesignToken(SkinKnobs.Empty).decor)
            .isEqualTo(SkinDecor.Off)
    }
}
