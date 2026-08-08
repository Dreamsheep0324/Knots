package com.tang.prm.feature.events.eventlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.events.resolveEventAccentColor
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 今日事件列表（左面板下半部分）。
 *
 * 从 EventsCalendarComponents.kt 拆分而来（PR3 #5）。
 */

@Composable
internal fun SelectedDateEventsSection(
    events: List<Event>,
    eventTypes: List<CustomType>,
    onEventClick: (Event) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val shapes = LocalShapeToken.current
    val visibleEvents = if (expanded) events else events.take(5)

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "当日事件",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
            )
            Text(
                text = "${events.size}件",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
                fontSize = Dimens.fontSizeSubtitle
            )
        }

        if (events.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "当天没有事件",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
                    fontSize = Dimens.fontSizeBody
                )
            }
        } else {
            visibleEvents.forEach { event ->
                CompactEventCard(
                    event = event,
                    eventTypes = eventTypes,
                    onClick = { onEventClick(event) }
                )
            }
            if (events.size > 5) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.entryBg)
                        .clickable { expanded = !expanded }
                        .padding(vertical = 6.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expanded) "收起" else "还有 ${events.size - 5} 件事件",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = Dimens.fontSizeSubtitle,
                        fontWeight = typography.weightMedium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactEventCard(
    event: Event,
    eventTypes: List<CustomType>,
    onClick: () -> Unit
) {
    val accentColor = resolveEventAccentColor(event, eventTypes)
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)) // Phase3-Custom: 14dp 非标准圆角档位
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(accentColor, CircleShape)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = Dimens.fontSizeTitle
            )
            Text(
                text = DateUtils.formatTime(event.time),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
                fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
            )
        }
    }
}
