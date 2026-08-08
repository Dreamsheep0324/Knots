package com.tang.prm.feature.events.eventlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.events.groupEventsByDate
import com.tang.prm.feature.events.resolveEventAccentColor
import com.tang.prm.feature.events.resolveWeatherColor
import com.tang.prm.feature.events.typeDisplayName
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import java.util.Calendar

/**
 * 日期分组事件列表（右面板）。
 *
 * 从 EventsCalendarComponents.kt 拆分而来（PR3 #5）。
 */

@Composable
internal fun DateGroupedEventList(
    events: List<Event>,
    eventTypes: List<CustomType>,
    onEventClick: (Event) -> Unit
) {
    val groupedEvents = remember(events) { groupEventsByDate(events) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        groupedEvents.forEach { (date, dateEvents) ->
            item(key = "header_${date.first}_${date.second}_${date.third}") {
                val cal = Calendar.getInstance().apply {
                    set(date.first, date.second, date.third)
                }
                DateGroupHeader(
                    dateLabel = DateUtils.formatMonthDayWeekday(cal.timeInMillis),
                    eventCount = dateEvents.size
                )
            }

            items(dateEvents.sortedBy { it.time }, key = { it.id }) { event ->
                CalendarEventCard(
                    event = event,
                    eventTypes = eventTypes,
                    onClick = { onEventClick(event) }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun DateGroupHeader(dateLabel: String, eventCount: Int) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = Dimens.fontSizeBody
        )
        Text(
            text = "$eventCount 件",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
            fontSize = Dimens.fontSizeSubtitle
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        )
    }
}

@Composable
private fun CalendarEventCard(
    event: Event,
    eventTypes: List<CustomType>,
    onClick: () -> Unit
) {
    val accentColor = resolveEventAccentColor(event, eventTypes)
    val motion = LocalMotionToken.current
    val lightColor = accentColor.copy(alpha = motion.alphaSubtle)

    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 左侧彩色圆点
            Box(
                modifier = Modifier
                    .padding(top = 7.dp)
                    .size(10.dp)
                    .background(accentColor, CircleShape)
            )

            // 右侧内容
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EventCardHeader(event = event)
                EventCardLocation(location = event.location)
                EventCardTagsRow(event = event, accentColor = accentColor, lightColor = lightColor)
                EventCardParticipants(participants = event.participants)
            }
        }
    }
}

/** 事件卡片标题行：标题 + 时间。 */
@Composable
private fun EventCardHeader(event: Event) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = event.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = typography.weightSemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            fontSize = Dimens.fontSizeTitle
        )
        Text(
            text = DateUtils.formatTime(event.time),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
            fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
        )
    }
}

/** 事件卡片地点行（地点为空时不显示）。 */
@Composable
private fun EventCardLocation(location: String?) {
    location?.let { loc ->
        if (loc.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Default.Place,
                    contentDescription = null,
                    tint = SignalSky,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = loc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
                )
            }
        }
    }
}

/** 事件卡片标签行：类型 / 天气 / 照片数量。 */
@Composable
private fun EventCardTagsRow(
    event: Event,
    accentColor: Color,
    lightColor: Color
) {
    val motion = LocalMotionToken.current
    val tags = buildList {
        if (event.type != EventType.OTHER || event.customTypeName != null) {
            add(EventTagData(event.typeDisplayName, accentColor, lightColor))
        }
        event.weather?.let { weather ->
            if (weather.isNotBlank()) {
                val wColor = resolveWeatherColor(weather)
                add(EventTagData(weather, wColor, wColor.copy(alpha = motion.alphaFaint)))
            }
        }
        if (event.photos.isNotEmpty()) {
            add(EventTagData("${event.photos.size}张", SignalPurple, SignalPurple.copy(alpha = motion.alphaFaint)))
        }
    }

    if (tags.isNotEmpty()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            tags.forEach { tag ->
                EventTagChip(tag = tag)
            }
        }
    }
}

/** 事件卡片参与者头像行（无参与者时不显示）。 */
@Composable
private fun EventCardParticipants(participants: List<Contact>) {
    val typography = LocalTypographyToken.current
    if (participants.isEmpty()) return
    Row(
        modifier = Modifier.padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy((-8).dp)
    ) {
        participants.take(5).forEach { participant ->
            ContactAvatar(
                avatar = participant.avatar,
                name = participant.name,
                size = 26.dp,
                modifier = Modifier.size(26.dp).clip(CircleShape)
            )
        }
        if (participants.size > 5) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+${participants.size - 5}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = Dimens.fontSizeCaption,
                    fontWeight = typography.weightBold
                )
            }
        }
    }
}

private data class EventTagData(
    val text: String,
    val textColor: Color,
    val bgColor: Color
)

@Composable
private fun EventTagChip(tag: EventTagData) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Surface(
        shape = shapes.chip,
        color = tag.bgColor
    ) {
        Text(
            text = tag.text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = tag.textColor,
            fontWeight = typography.weightSemiBold,
            fontSize = Dimens.fontSizeSubtitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
