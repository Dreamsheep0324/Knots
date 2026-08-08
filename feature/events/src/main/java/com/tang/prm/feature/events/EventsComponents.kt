package com.tang.prm.feature.events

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SemanticIndigoBg
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.getEmotionIcon
import com.tang.prm.ui.theme.getEventTypeStyle
import com.tang.prm.ui.theme.getGenericIcon
import com.tang.prm.ui.theme.getWeatherIcon
import com.tang.prm.ui.theme.toComposeColor
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils
import java.util.Calendar

/**
 * 事件卡片视觉数据：颜色、浅色背景、图标。供 [EventCard] 与子组件共享。
 */
private data class EventCardVisual(
    val accentColor: Color,
    val lightColor: Color,
    val icon: ImageVector
)

/**
 * 根据事件的自定义类型或默认样式解析视觉数据。
 */
@Composable
private fun resolveEventCardVisual(event: Event, eventTypes: List<CustomType>): EventCardVisual {
    val motion = LocalMotionToken.current
    val customType = resolveEventCustomType(event, eventTypes)
    return if (customType != null) {
        val baseColor = customType.color?.let { it.toComposeColor(SignalPurple) } ?: SignalPurple
        val icon = customType.icon?.let { getGenericIcon(it) } ?: Icons.Default.Event
        EventCardVisual(
            accentColor = baseColor,
            lightColor = baseColor.copy(alpha = motion.alphaSubtle),
            icon = icon
        )
    } else {
        val style = getEventTypeStyle(event.type)
        EventCardVisual(
            accentColor = style.accentColor,
            lightColor = style.lightColor,
            icon = style.icon
        )
    }
}

@Composable
internal fun EventCard(
    event: Event,
    eventTypes: List<CustomType>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = resolveEventCardVisual(event, eventTypes)

    AppCard(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(Dimens.paddingCard)) {
            EventCardHeader(event = event, visual = visual)
            EventCardDescription(description = event.description)
            EventCardMetadataRow(event = event)
        }
    }
}

@Composable
private fun EventCardHeader(event: Event, visual: EventCardVisual) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(visual.lightColor, RoundedCornerShape(14.dp)), // Phase3-Custom: 14dp 非标准圆角档位
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = null,
                tint = visual.accentColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            EventCardTitleRow(event = event, visual = visual)
            EventCardTimeLocationRow(event = event)
        }
    }
}

@Composable
private fun EventCardTitleRow(event: Event, visual: EventCardVisual) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = event.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (event.type != EventType.OTHER || event.customTypeName != null) {
            Surface(shape = shapes.xl, color = visual.lightColor) {
                Text(
                    text = event.typeDisplayName,
                    modifier = Modifier.padding(10.dp, 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = visual.accentColor,
                    fontWeight = typography.weightSemiBold,
                    fontSize = Dimens.fontSizeCaption
                )
            }
        }
    }
}

@Composable
private fun EventCardTimeLocationRow(event: Event) {
    val motion = LocalMotionToken.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = DateUtils.formatRelativeTime(event.time),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = Dimens.fontSizeSubtitle
        )

        event.location?.let { location ->
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = SignalSky,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = location,
                style = MaterialTheme.typography.bodySmall,
                color = SignalSky,
                fontSize = Dimens.fontSizeSubtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

@Composable
private fun EventCardDescription(description: String?) {
    description?.let { desc ->
        if (desc.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun EventCardMetadataRow(event: Event) {
    val motion = LocalMotionToken.current
    val hasMetadata = event.photos.isNotEmpty() ||
        event.weather != null ||
        event.emotion != null
    if (!hasMetadata) return

    Spacer(modifier = Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (event.photos.isNotEmpty()) {
            MetaTag(
                icon = Icons.Default.PhotoCamera,
                text = "${event.photos.size}",
                bgColor = SemanticIndigoBg,
                textColor = SignalPurple
            )
        }

        event.weather?.let { weather ->
            if (weather.isNotBlank()) {
                val wColor = resolveWeatherColor(weather)
                val wIcon = getWeatherIcon(weather) ?: Icons.Default.WbSunny
                MetaTag(
                    icon = wIcon,
                    text = weather,
                    bgColor = wColor.copy(alpha = motion.alphaFaint),
                    textColor = wColor
                )
            }
        }

        event.emotion?.let { emotion ->
            if (emotion.isNotBlank()) {
                val eColor = resolveEmotionColor(emotion)
                val eIcon = getEmotionIcon(emotion) ?: Icons.Default.Favorite
                MetaTag(
                    icon = eIcon,
                    text = emotion,
                    bgColor = eColor.copy(alpha = motion.alphaFaint),
                    textColor = eColor
                )
            }
        }
    }
}

@Composable
internal fun MetaTag(icon: ImageVector?, text: String, bgColor: Color, textColor: Color) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Surface(shape = shapes.entryBg, color = bgColor) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = typography.weightMedium,
                fontSize = Dimens.fontSizeCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun EventsTimelineView(
    events: List<Event>,
    onEventClick: (Event) -> Unit
) {
    val eventsByDate = remember(events) { groupEventsByDate(events) }
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        eventsByDate.forEach { (date, dateEvents) ->
            item {
                val cal = Calendar.getInstance().apply { set(date.first, date.second, date.third) }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 10.dp)
                ) {
                    Text(
                        text = DateUtils.formatMonthDayWeekday(cal.timeInMillis),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = typography.weightBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${dateEvents.size}件事",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = motion.alphaVisible
                        )
                    )
                }
            }

            items(dateEvents.size, key = { dateEvents[it].id }) { index ->
                val event = dateEvents[index]
                val isLast = index == dateEvents.size - 1

                TimelineRow(
                    event = event,
                    isLast = isLast,
                    onEventClick = onEventClick
                )
            }
        }
        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
private fun TimelineRow(
    event: Event,
    isLast: Boolean,
    onEventClick: (Event) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TimelineIndicator(isLast = isLast)
        TimelineEventCard(
            event = event,
            isLast = isLast,
            onEventClick = onEventClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TimelineIndicator(isLast: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(24.dp)
    ) {
        Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
        if (!isLast) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(72.dp)
                    .background(MaterialTheme.colorScheme.outline)
            )
        }
    }
}

@Composable
private fun TimelineEventCard(
    event: Event,
    isLast: Boolean,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    AppCard(
        modifier = modifier
            .padding(bottom = if (isLast) 0.dp else 8.dp)
            .clickable { onEventClick(event) }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TimelineMetaTime(event = event)
                TimelineMetaLocation(event = event)
                TimelineMetaPhotos(event = event)
            }
        }
    }
}

@Composable
private fun TimelineMetaTime(event: Event) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = DateUtils.formatRelativeTime(event.time),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            fontSize = Dimens.fontSizeCaption
        )
    }
}

@Composable
private fun TimelineMetaLocation(event: Event) {
    event.location?.let { location ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = SignalSky,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = location,
                style = MaterialTheme.typography.labelSmall,
                color = SignalSky,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(80.dp),
                fontSize = Dimens.fontSizeCaption
            )
        }
    }
}

@Composable
private fun TimelineMetaPhotos(event: Event) {
    if (event.photos.isNotEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = null,
                tint = SignalPurple,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "${event.photos.size}张",
                style = MaterialTheme.typography.labelSmall,
                color = SignalPurple,
                fontSize = Dimens.fontSizeCaption
            )
        }
    }
}
