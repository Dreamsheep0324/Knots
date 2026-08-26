package com.tang.prm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken

/**
 * 分段切换按钮（用于视图模式切换等场景）。
 *
 * 统一了 EventsScreen / ContactsScreen / ChatScreen 中重复的
 * 36dp Box + 8dp RoundedCornerShape + primary/surfaceVariant 配色模式。
 *
 * 阶段 2 Token 化：
 * - [shape] 读 [LocalShapeToken] 的 chip 档位（皮肤可差异化圆角风格）。
 * - 项间距读 [LocalSpacingToken] 的 xs 档位（皮肤可差异化间距密度）。
 * - [boxSize] / [iconSize] 暴露为参数（默认保持原值，阶段 3 迁移到 Token）。
 *
 * @param options 选项列表，每项含图标、可选文字标签、唯一键
 * @param selectedKey 当前选中的键
 * @param onSelectionChange 选中项变更回调
 * @param modifier 修饰符
 * @param showLabel 是否显示文字标签（默认仅图标）
 * @param boxSize 单个按钮尺寸（默认 36dp）
 * @param iconSize 图标尺寸（默认 18dp）
 */
@Composable
fun <T> SegmentedToggleButton(
    options: List<SegmentedOption<T>>,
    selectedKey: T,
    onSelectionChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false,
    boxSize: Dp = 36.dp,
    iconSize: Dp = 18.dp
) {
    val shape = LocalShapeToken.current.chip
    val spacing = LocalSpacingToken.current.xs

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        options.forEach { option ->
            val selected = option.key == selectedKey
            // 单层 Box：彩色背景 = 点击区域
            // clip 确保涟漪不超出圆角方块边界
            Box(
                modifier = Modifier
                    .size(boxSize)
                    .clip(shape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { onSelectionChange(option.key) },
                contentAlignment = Alignment.Center
            ) {
                if (showLabel && option.label != null) {
                    Text(
                        text = option.label,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                } else if (option.icon != null) {
                    Icon(
                        option.icon,
                        contentDescription = option.label,
                        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

/** 分段切换选项（icon 可空——旋钮等纯文字场景无图标；现有调用传 icon 不受影响） */
data class SegmentedOption<T>(
    val key: T,
    val icon: ImageVector? = null,
    val label: String? = null
)
