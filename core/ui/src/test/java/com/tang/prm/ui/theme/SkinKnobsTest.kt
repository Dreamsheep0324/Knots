package com.tang.prm.ui.theme

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class SkinKnobsTest {

    private enum class Demo { A, B, C }

    @Test
    fun `enum returns matching value by name`() {
        val knobs = SkinKnobs(mapOf("k" to "B"))
        assertThat(knobs.enum("k", Demo.A)).isEqualTo(Demo.B)
    }

    @Test
    fun `enum falls back to default for missing key and dirty values`() {
        val knobs = SkinKnobs(mapOf("dirty" to "NOT_AN_ENUM", "lower" to "b"))
        assertThat(knobs.enum("absent", Demo.A)).isEqualTo(Demo.A)
        assertThat(knobs.enum("dirty", Demo.C)).isEqualTo(Demo.C)
        assertThat(knobs.enum("lower", Demo.A)).isEqualTo(Demo.A) // name 精确匹配，大小写敏感
    }

    @Test
    fun `flag parses strict booleans only`() {
        val knobs = SkinKnobs(mapOf("on" to "true", "off" to "false", "dirty" to "TRUE", "empty" to ""))
        assertThat(knobs.flag("on")).isTrue()
        assertThat(knobs.flag("off")).isFalse()
        assertThat(knobs.flag("dirty", default = true)).isTrue()   // "TRUE" 不严格匹配 → 回默认
        assertThat(knobs.flag("empty")).isFalse()
        assertThat(knobs.flag("absent", default = true)).isTrue()
    }

    @Test
    fun `Empty exposes no values and falls back everywhere`() {
        assertThat(SkinKnobs.Empty.values).isEmpty()
        assertThat(SkinKnobs.Empty.enum("any", Demo.B)).isEqualTo(Demo.B)
        assertThat(SkinKnobs.Empty.flag("any", default = true)).isTrue()
    }
}
