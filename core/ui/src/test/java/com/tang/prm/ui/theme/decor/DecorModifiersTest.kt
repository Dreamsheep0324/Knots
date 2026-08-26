package com.tang.prm.ui.theme.decor

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class DecorModifiersTest {

    private val tint = Color(0xFF000000)

    @Test
    fun `applyDecor returns same instance when decor is Off`() {
        // 适应度函数「Off 零开销」：=== 同一实例
        val m: Modifier = Modifier
        assertThat(m.applyDecor(SkinDecor.Off, tint)).isSameInstanceAs(m)
    }

    @Test
    fun `applyDecor returns same instance for default-constructed decor`() {
        // 无参构造 ≡ Off（强度全 0）——同样走零开销快路径
        val m: Modifier = Modifier
        assertThat(m.applyDecor(SkinDecor(), tint)).isSameInstanceAs(m)
    }

    @Test
    fun `applyDecor returns new modifier when capability on`() {
        assertThat(Modifier.applyDecor(SkinDecor(screentone = 0.2f), tint))
            .isNotSameInstanceAs(Modifier)
    }

    @Test
    fun `texture only and screentone only compose independently`() {
        val m = Modifier
        val t = m.applyDecor(SkinDecor(texture = 0.3f), tint)
        val s = m.applyDecor(SkinDecor(screentone = 0.3f), tint)
        val both = m.applyDecor(SkinDecor(texture = 0.3f, screentone = 0.3f), tint)
        assertThat(t).isNotSameInstanceAs(s)   // 不同能力路径产出不同链
        assertThat(both).isNotSameInstanceAs(t)
    }
}
