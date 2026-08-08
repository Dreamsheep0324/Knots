package com.tang.prm.feature.recipes

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/**
 * 根据菜系返回对应的食物 emoji（#7/#20 修复：原 `cuisineEmoji` 与 `FoodEmoji` 重复，合并为单一实现）。
 *
 * 同一映射在原 `RecipesScreen.kt`（`cuisineEmoji`）与 `RecipeDetailComponents.kt`（`FoodEmoji`）
 * 中各维护一份，现已统一为本函数。命名遵循 Kotlin 规范：非 `@Composable` 函数用 camelCase。
 */
fun foodEmoji(cuisine: String?): String {
    if (cuisine == null) return "🍽️"
    return when {
        cuisine.contains("中") || cuisine.contains("川") ||
            cuisine.contains("粤") || cuisine.contains("鲁") -> "🍚"
        cuisine.contains("日") || cuisine.contains("和") -> "🍣"
        cuisine.contains("韩") -> "🍲"
        cuisine.contains("意") || cuisine.contains("西") -> "🍝"
        cuisine.contains("烤") || cuisine.contains("烧") -> "🥩"
        cuisine.contains("面") || cuisine.contains("汤") -> "🍜"
        cuisine.contains("甜") || cuisine.contains("烘焙") || cuisine.contains("蛋糕") -> "🍰"
        else -> "🍽️"
    }
}

/**
 * 把秒数格式化为「X分Y秒」字符串（#33 修复：合并原 `formatTimer` 与 `formatMinutes` 重复逻辑）。
 *
 * - 60 秒以下：「X秒」
 * - 整分钟：「X分钟」
 * - 含秒部分：「X分Y秒」
 */
fun formatDuration(seconds: Int): String {
    if (seconds <= 0) return "0秒"
    val minutes = seconds / 60
    val secs = seconds % 60
    return when {
        minutes <= 0 -> "${secs}秒"
        secs <= 0 -> "${minutes}分钟"
        else -> "${minutes}分${secs}秒"
    }
}

/**
 * 把搜索关键字在 [text] 中匹配的部分高亮（#N16 修复：抽取为纯函数，便于测试与 `remember`）。
 */
fun highlightSearchMatches(
    text: String,
    query: String,
    highlightBackgroundColor: androidx.compose.ui.graphics.Color,
    highlightTextColor: androidx.compose.ui.graphics.Color
): AnnotatedString = buildAnnotatedString {
    if (query.isBlank() || text.isEmpty()) {
        append(text)
        return@buildAnnotatedString
    }
    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()
    var startIndex = 0
    while (startIndex < text.length) {
        val matchIndex = lowerText.indexOf(lowerQuery, startIndex)
        if (matchIndex == -1) {
            append(text.substring(startIndex))
            break
        }
        if (matchIndex > startIndex) {
            append(text.substring(startIndex, matchIndex))
        }
        withStyle(
            SpanStyle(
                background = highlightBackgroundColor,
                color = highlightTextColor,
                fontWeight = FontWeight.SemiBold // Phase3-Skip: 非 Composable 纯函数，无法读 CompositionLocal
            )
        ) {
            append(text.substring(matchIndex, matchIndex + query.length))
        }
        startIndex = matchIndex + query.length
    }
}
