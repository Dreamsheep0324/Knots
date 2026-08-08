package com.tang.prm.feature.reflect.thoughts

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.tang.prm.domain.model.Thought
import com.tang.prm.domain.model.ThoughtType
import com.tang.prm.ui.animation.core.AnimationTokens
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky

/**
 * 想法类型对应的颜色。使用 when 表达式获得枚举穷尽性检查。
 */
@Composable
@ReadOnlyComposable
internal fun ThoughtType.color(): Color = when (this) {
    ThoughtType.FRIEND -> SignalAmber
    ThoughtType.PLAN -> SignalSky
    ThoughtType.MURMUR -> SignalPurple
}

/**
 * 想法类型对应的背景色（主色调淡版）。
 */
@Composable
@ReadOnlyComposable
internal fun ThoughtType.bgColor(): Color = color().copy(alpha = AnimationTokens.Alpha.faint) // Phase3-Skip: 非 Composable 扩展无法读 Token

/**
 * 想法类型对应的图标。
 */
internal fun ThoughtType.icon(): ImageVector = when (this) {
    ThoughtType.FRIEND -> Icons.Default.Group
    ThoughtType.PLAN -> Icons.Default.TaskAlt
    ThoughtType.MURMUR -> Icons.Default.Lightbulb
}

/**
 * 想法类型对应的中文标签。
 */
internal fun ThoughtType.label(): String = when (this) {
    ThoughtType.FRIEND -> "伙伴"
    ThoughtType.PLAN -> "计划"
    ThoughtType.MURMUR -> "碎碎念"
}

/**
 * 想法类型的一次性聚合样式，替代各调用方重复的 4 行 fallback。
 *
 * 封装为 data class 比扩展为 4 个独立属性更优——避免 4 次独立查找，
 * 且 fallback 值（SignalAmber / Lightbulb / "想法"）在单一位置维护。
 */
internal data class ThoughtStyle(
    val color: Color,
    val bg: Color,
    val icon: ImageVector,
    val label: String
)

/**
 * [ThoughtType] 的聚合样式。集中维护颜色/背景/图标/标签。
 */
@Composable
@ReadOnlyComposable
internal fun ThoughtType.style(): ThoughtStyle = ThoughtStyle(
    color = color(),
    bg = bgColor(),
    icon = icon(),
    label = label()
)

/**
 * [Thought] 的聚合样式，委托到 [ThoughtType.style]。
 * 消除原先与 [ThoughtType.style] 完全重复的逻辑。
 */
@Composable
@ReadOnlyComposable
internal fun Thought.style(): ThoughtStyle = type.style()

@Immutable
internal data class FilterOption(val key: String, val label: String, val icon: ImageVector)

internal val filterOptions = listOf(
    FilterOption("all", "全部", Icons.Default.FilterList),
    FilterOption("friend", "伙伴", Icons.Default.Group),
    FilterOption("plan", "计划", Icons.Default.TaskAlt),
    FilterOption("murmur", "碎碎念", Icons.Default.Lightbulb),
    FilterOption("todo", "待办", Icons.Default.CheckBox)
)
