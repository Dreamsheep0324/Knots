package com.tang.prm.feature.recipes

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.NullAndEmptySource
import org.junit.jupiter.params.provider.ValueSource

/**
 * [RecipeUiUtils] 中纯函数的单元测试。
 *
 * 覆盖：
 * - [foodEmoji]：菜系 → emoji 映射（#7/#20 修复后合并的单一实现）。
 * - [formatDuration]：秒数 → 「X分Y秒」格式化（#33 修复后合并的统一实现）。
 * - [RecipeViewMode.fromKey]：枚举反序列化（#11 修复后取代魔法字符串）。
 * - [highlightSearchMatches]：关键字高亮纯函数。
 */
class RecipeUiUtilsTest {

    // ─────────────────────────────────────────────────────────────
    // foodEmoji
    // ─────────────────────────────────────────────────────────────

    @Test
    fun foodEmoji_nullCuisine_returnsDefaultPlate() {
        assertThat(foodEmoji(null)).isEqualTo("🍽️")
    }

    @NullAndEmptySource
    @ValueSource(strings = ["未知菜系", "火星菜", "  "])
    @ParameterizedTest
    fun foodEmoji_unknownOrNullCuisine_returnsDefault(value: String?) {
        assertThat(foodEmoji(value)).isEqualTo("🍽️")
    }

    @ParameterizedTest
    @CsvSource(
        "中式, 🍚",
        "川菜, 🍚",
        "粤菜, 🍚",
        "鲁菜, 🍚",
        "日式, 🍣",
        "和食, 🍣",
        "韩式, 🍲",
        "意式, 🍝",
        "西餐, 🍝",
        "烤鸭, 🥩",
        "烧肉, 🥩",
        "面条, 🍜",
        "汤品, 🍜",
        "甜点, 🍰",
        "烘焙, 🍰",
        "蛋糕, 🍰"
    )
    fun foodEmoji_knownCuisines_mapToExpectedEmoji(cuisine: String, expected: String) {
        assertThat(foodEmoji(cuisine)).isEqualTo(expected)
    }

    @Test
    fun foodEmoji_partialMatch_works() {
        // 包含关键字即匹配，不要求完全相等
        assertThat(foodEmoji("中式家常")).isEqualTo("🍚")
        assertThat(foodEmoji("日式拉面")).isEqualTo("🍣")
    }

    @Test
    fun foodEmoji_matchOrder_isStable() {
        // "中式烤鸭" 同时命中"中"和"烤"，应返回先匹配的"中"对应 emoji
        assertThat(foodEmoji("中式烤鸭")).isEqualTo("🍚")
    }

    // ─────────────────────────────────────────────────────────────
    // formatDuration
    // ─────────────────────────────────────────────────────────────

    @Test
    fun formatDuration_zeroOrNegative_returnsZeroSeconds() {
        assertThat(formatDuration(0)).isEqualTo("0秒")
        assertThat(formatDuration(-1)).isEqualTo("0秒")
        assertThat(formatDuration(-100)).isEqualTo("0秒")
    }

    @Test
    fun formatDuration_underOneMinute_returnsSecondsOnly() {
        assertThat(formatDuration(1)).isEqualTo("1秒")
        assertThat(formatDuration(30)).isEqualTo("30秒")
        assertThat(formatDuration(59)).isEqualTo("59秒")
    }

    @Test
    fun formatDuration_exactMinutes_returnsMinutesOnly() {
        assertThat(formatDuration(60)).isEqualTo("1分钟")
        assertThat(formatDuration(120)).isEqualTo("2分钟")
        assertThat(formatDuration(600)).isEqualTo("10分钟")
    }

    @Test
    fun formatDuration_minutesAndSeconds_returnsBothParts() {
        assertThat(formatDuration(61)).isEqualTo("1分1秒")
        assertThat(formatDuration(90)).isEqualTo("1分30秒")
        assertThat(formatDuration(125)).isEqualTo("2分5秒")
        assertThat(formatDuration(3599)).isEqualTo("59分59秒")
    }

    // ─────────────────────────────────────────────────────────────
    // RecipeViewMode.fromKey
    // ─────────────────────────────────────────────────────────────

    @Test
    fun fromKey_validKeys_returnCorrespondingEnum() {
        assertThat(RecipeViewMode.fromKey("list")).isEqualTo(RecipeViewMode.LIST)
        assertThat(RecipeViewMode.fromKey("grid")).isEqualTo(RecipeViewMode.GRID)
        assertThat(RecipeViewMode.fromKey("gallery")).isEqualTo(RecipeViewMode.GALLERY)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "LIST", "List", "listt", "gird", "unknown", "  ", "null"])
    fun fromKey_invalidOrMisspelledKey_fallsBackToList(key: String) {
        // #11 修复：原魔法字符串拼写错误会静默走 else 分支；现在枚举显式回退到 LIST。
        assertThat(RecipeViewMode.fromKey(key)).isEqualTo(RecipeViewMode.LIST)
    }

    @Test
    fun RecipeViewMode_keys_areStableStrings() {
        // key 用于 rememberSaveable 持久化，必须保持稳定，不能随意改动。
        assertThat(RecipeViewMode.LIST.key).isEqualTo("list")
        assertThat(RecipeViewMode.GRID.key).isEqualTo("grid")
        assertThat(RecipeViewMode.GALLERY.key).isEqualTo("gallery")
    }

    @Test
    fun RecipeViewMode_roundTrip_preservesValue() {
        // rememberSaveable 存的是 key，从 key 反解应得到原枚举。
        for (mode in RecipeViewMode.entries) {
            assertThat(RecipeViewMode.fromKey(mode.key)).isEqualTo(mode)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // highlightSearchMatches
    // ─────────────────────────────────────────────────────────────

    @Test
    fun highlightSearchMatches_blankQuery_returnsOriginalText() {
        val result = highlightSearchMatches("番茄炒蛋", "", Color.Yellow, Color.Black)
        assertThat(result.toString()).isEqualTo("番茄炒蛋")
    }

    @Test
    fun highlightSearchMatches_emptyText_returnsEmpty() {
        val result = highlightSearchMatches("", "番茄", Color.Yellow, Color.Black)
        assertThat(result.toString()).isEmpty()
    }

    @Test
    fun highlightSearchMatches_singleMatch_appendsHighlightedSpan() {
        val result = highlightSearchMatches("番茄炒蛋", "番茄", Color.Yellow, Color.Black)
        // AnnotatedString 的 toString() 返回纯文本，高亮信息保存在 spanStyles 中
        assertThat(result.toString()).isEqualTo("番茄炒蛋")
        assertThat(result.spanStyles).hasSize(1)
        assertThat(result.spanStyles[0].start).isEqualTo(0)
        assertThat(result.spanStyles[0].end).isEqualTo(2)
    }

    @Test
    fun highlightSearchMatches_multipleMatches_allHighlighted() {
        val result = highlightSearchMatches("番茄炒番茄", "番茄", Color.Yellow, Color.Black)
        assertThat(result.toString()).isEqualTo("番茄炒番茄")
        assertThat(result.spanStyles).hasSize(2)
        // 第一处 [0, 2)
        assertThat(result.spanStyles[0].start).isEqualTo(0)
        assertThat(result.spanStyles[0].end).isEqualTo(2)
        // 第二处 [3, 5)
        assertThat(result.spanStyles[1].start).isEqualTo(3)
        assertThat(result.spanStyles[1].end).isEqualTo(5)
    }

    @Test
    fun highlightSearchMatches_caseInsensitive_matchWorks() {
        val result = highlightSearchMatches("Tomato Soup", "tomato", Color.Yellow, Color.Black)
        assertThat(result.toString()).isEqualTo("Tomato Soup")
        assertThat(result.spanStyles).hasSize(1)
        assertThat(result.spanStyles[0].start).isEqualTo(0)
        assertThat(result.spanStyles[0].end).isEqualTo(6)
    }

    @Test
    fun highlightSearchMatches_noMatch_returnsOriginalTextWithoutSpans() {
        val result = highlightSearchMatches("番茄炒蛋", "土豆", Color.Yellow, Color.Black)
        assertThat(result.toString()).isEqualTo("番茄炒蛋")
        assertThat(result.spanStyles).isEmpty()
    }
}
