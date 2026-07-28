package com.tang.prm.feature.chat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.util.DateUtils

/**
 * 事件元数据标签组合：日期 + 天气 + 情绪（N7 抽取共享组件）。
 *
 * 平板 [com.tang.prm.feature.chat.tablet.ScriptStagePane] 与手机
 * [com.tang.prm.feature.chat.ChatDetailComponents] 共用此组件，
 * 视觉差异通过 [iconSize]/[spacing]/[fontSize] 参数注入。
 *
 * @param modifier Row 的 modifier
 * @param iconSize 图标尺寸（平板 14dp / 手机 11dp）
 * @param spacing 单个标签内图标与文字的间距（平板 4dp / 手机 3dp）
 * @param tagSpacing 标签之间的横向间距（平板 16dp / 手机 12dp）
 * @param fontSize 文字字号（平板 12sp / 手机 11sp）
 */
@Composable
internal fun EventMetaTags(
    event: Event,
    modifier: Modifier = Modifier,
    iconSize: Dp = 14.dp,
    spacing: Dp = 4.dp,
    tagSpacing: Dp = 16.dp,
    fontSize: TextUnit = 12.sp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(tagSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MetaTag(
            icon = Icons.Default.CalendarToday,
            text = DateUtils.formatMonthDayTimeChineseFull(event.time),
            iconSize = iconSize,
            spacing = spacing,
            fontSize = fontSize
        )
        event.weather?.takeIf { it.isNotBlank() }?.let { weather ->
            MetaTag(
                icon = Icons.Default.WbSunny,
                text = weather,
                iconSize = iconSize,
                spacing = spacing,
                fontSize = fontSize
            )
        }
        event.emotion?.takeIf { it.isNotBlank() }?.let { emotion ->
            MetaTag(
                icon = Icons.Default.EmojiEmotions,
                text = emotion,
                iconSize = iconSize,
                spacing = spacing,
                fontSize = fontSize
            )
        }
    }
}

/**
 * 单个事件元数据标签：图标 + 文字。
 *
 * 暴露为 internal 供 [EventMetaTags] 与手机端 [com.tang.prm.feature.chat.ChatDetailComponents]
 * 在不同布局上下文中复用，避免重复 Icon+Text 结构（N7）。
 */
@Composable
internal fun MetaTag(
    icon: ImageVector,
    text: String,
    iconSize: Dp = 14.dp,
    spacing: Dp = 4.dp,
    fontSize: TextUnit = 12.sp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(iconSize)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = fontSize
        )
    }
}
