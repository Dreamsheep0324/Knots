package com.tang.prm.feature.home

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

/**
 * [Greeting] enum 单元测试（#3 修复补充）。
 *
 * 覆盖 [Greeting.forHour] 的时段边界：
 * - 0-11 → MORNING
 * - 12-17 → AFTERNOON
 * - 18-23 → EVENING
 */
class GreetingTest {

    @Test
    fun forHour_morningBoundaries() {
        assertThat(Greeting.forHour(0)).isEqualTo(Greeting.MORNING)
        assertThat(Greeting.forHour(6)).isEqualTo(Greeting.MORNING)
        assertThat(Greeting.forHour(11)).isEqualTo(Greeting.MORNING)
    }

    @Test
    fun forHour_afternoonBoundaries() {
        assertThat(Greeting.forHour(12)).isEqualTo(Greeting.AFTERNOON)
        assertThat(Greeting.forHour(15)).isEqualTo(Greeting.AFTERNOON)
        assertThat(Greeting.forHour(17)).isEqualTo(Greeting.AFTERNOON)
    }

    @Test
    fun forHour_eveningBoundaries() {
        assertThat(Greeting.forHour(18)).isEqualTo(Greeting.EVENING)
        assertThat(Greeting.forHour(22)).isEqualTo(Greeting.EVENING)
        assertThat(Greeting.forHour(23)).isEqualTo(Greeting.EVENING)
    }

    @Test
    fun forHour_invalidNegative_returnsMorning() {
        // 负数小时：所有 maxHour 都 > 负数，first { hour < maxHour } 命中 MORNING
        // 仅为防御性测试，正常场景不会传入负数
        assertThat(Greeting.forHour(-1)).isEqualTo(Greeting.MORNING)
    }

    @Test
    fun greetingText_isNonEmpty() {
        // 确保每个时段都有可显示的文案
        Greeting.entries.forEach { greeting ->
            assertThat(greeting.text).isNotEmpty()
        }
    }
}
