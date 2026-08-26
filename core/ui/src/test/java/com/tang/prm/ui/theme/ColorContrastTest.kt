package com.tang.prm.ui.theme

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class ColorContrastTest {

    @Test
    fun `black on white contrast is 21`() =
        assertThat(contrastRatio(Color.Black, Color.White)).isWithin(0.01f).of(21f)

    @Test
    fun `same color contrast is 1`() =
        assertThat(contrastRatio(Color.Gray, Color.Gray)).isWithin(0.01f).of(1f)

    @Test
    fun `contrast is symmetric`() =
        assertThat(contrastRatio(Color.Black, Color.White))
            .isEqualTo(contrastRatio(Color.White, Color.Black))

    @Test
    fun `ensureContrast keeps passing color`() =
        assertThat(ensureContrast(Color.Black, Color.White, Color.Red)).isEqualTo(Color.Black)

    @Test
    fun `ensureContrast falls back when below threshold`() =
        assertThat(ensureContrast(Color.White, Color.White, Color.Black)).isEqualTo(Color.Black)

    @Test
    fun `ensureContrast honors custom ratio`() =
        assertThat(ensureContrast(Color(0xFF767676), Color.White, Color.Black, minRatio = 4.6f))
            .isEqualTo(Color.Black) // 4.54:1 过 4.5 不过 4.6——阈值语义断言
}
