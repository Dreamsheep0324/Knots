package com.tang.prm.ui.theme.decor

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class SkinDecorTest {

    // ── Off 单例与默认值契约 ─────────────────────────────────────

    @Test
    fun `Off has all capabilities disabled`() {
        assertThat(SkinDecor.Off.texture).isEqualTo(0f)
        assertThat(SkinDecor.Off.screentone).isEqualTo(0f)
        assertThat(SkinDecor.Off.accentMark).isFalse()
    }

    @Test
    fun `default constructor equals Off`() {
        // DesignToken.decor 的默认值走无参构造——必须与 Off 结构相等
        // （staticCompositionLocalOf 按 equals 判失效，两者应可互换）
        assertThat(SkinDecor()).isEqualTo(SkinDecor.Off)
    }

    // ── 相等性契约（失效半径的类型基础，设计文档 §4.11） ─────────

    @Test
    fun `structural equality holds for same capability values`() {
        assertThat(SkinDecor(texture = 0.5f)).isEqualTo(SkinDecor(texture = 0.5f))
        assertThat(SkinDecor(texture = 0.5f)).isNotEqualTo(SkinDecor(texture = 0.6f))
    }

    @Test
    fun `copy preserves unchanged capability fields`() {
        // 皮肤工厂的 copy 纪律在 decor 维度内的投影：
        // 修改单一能力不得影响其余能力值
        val base = SkinDecor(texture = 0.4f, screentone = 0.2f, accentMark = true)
        val modified = base.copy(screentone = 0.8f)
        assertThat(modified.texture).isEqualTo(0.4f)
        assertThat(modified.accentMark).isTrue()
        assertThat(modified.screentone).isEqualTo(0.8f)
    }

    // ── 强度语义（0 = 关闭的开关语义） ──────────────────────────

    @Test
    fun `zero intensity is the disabled state`() {
        // Float 强度兼作开关：0f 与未设置语义等同。
        // applyDecor 的零开销快路径依赖这一判等。
        assertThat(SkinDecor(texture = 0f).texture).isEqualTo(SkinDecor.Off.texture)
    }
}
