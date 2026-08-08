package com.tang.prm.feature.reflect.footprints

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Immutable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.EventType
import com.tang.prm.ui.theme.CardBorder
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.getEventTypeStyle
import com.tang.prm.ui.theme.getGenericIcon
import com.tang.prm.ui.theme.toComposeColor
import com.tang.prm.domain.model.FootprintItem
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun ListCard(
    footprint: FootprintItem,
    dayFormat: (Long) -> String,
    eventTypes: List<CustomType>,
    onClick: () -> Unit = {}
) {
    val style = resolveEventTypeStyle(footprint.eventType, eventTypes)
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val spacing = LocalSpacingToken.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = shapes.lg,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.card,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(spacing.lg)) {
            ListCardHeader(
                footprint = footprint,
                dayFormat = dayFormat,
                style = style
            )

            val hasMeta = !footprint.weather.isNullOrBlank() || !footprint.emotion.isNullOrBlank()
            if (hasMeta) {
                Spacer(modifier = Modifier.height(12.dp))
                ListCardMetaRow(footprint = footprint)
            }
        }
    }
}

@Composable
private fun ListCardHeader(
    footprint: FootprintItem,
    dayFormat: (Long) -> String,
    style: EventTypeStyle
) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(style.lightColor, RoundedCornerShape(14.dp)), // Phase3-Custom: 14dp 事件图标圆角
            contentAlignment = Alignment.Center
        ) {
            Icon(
                style.icon,
                contentDescription = null,
                tint = style.accentColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            ListCardTitleRow(footprint = footprint, style = style)
            ListCardTimeLocationRow(footprint = footprint, dayFormat = dayFormat)
        }
    }
}

@Composable
private fun ListCardTitleRow(footprint: FootprintItem, style: EventTypeStyle) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = footprint.eventTitle,
            fontSize = 16.sp, // Phase3-Custom: 硬编码字号（= typography.body 档位值，语义未收编）
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Surface(
            shape = RoundedCornerShape(20.dp), // Phase3-Custom: 20dp 类型徽章胶囊圆角
            color = style.lightColor
        ) {
            Text(
                text = style.displayName,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                fontWeight = typography.weightSemiBold,
                color = style.accentColor
            )
        }
    }
}

@Composable
private fun ListCardTimeLocationRow(
    footprint: FootprintItem,
    dayFormat: (Long) -> String
) {
    val motion = LocalMotionToken.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            Icons.Default.Schedule,
            contentDescription = null,
            tint = TextGray.copy(alpha = 0.4f),
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = dayFormat(footprint.date),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
            color = TextGray.copy(alpha = motion.alphaVisible)
        )

        Icon(
            Icons.Default.Place,
            contentDescription = null,
            tint = SignalSky,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = footprint.location,
            fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
            color = SignalSky,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun ListCardMetaRow(footprint: FootprintItem) {
    val motion = LocalMotionToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            footprint.weather?.takeIf { it.isNotBlank() }?.let { weather ->
                // 缓存天气颜色，避免同 Composable 内重复解析
                val weatherColor = weatherColorForFootprint(weather)
                FootprintMetaTag(
                    icon = weatherIconForFootprint(weather),
                    text = weather,
                    bgColor = weatherColor.copy(alpha = motion.alphaFaint),
                    textColor = weatherColor
                )
            }
            footprint.emotion?.takeIf { it.isNotBlank() }?.let { emotion ->
                val eIcon = emotionIconForFootprint(emotion) ?: Icons.Default.Favorite
                val eColor = emotionColorForFootprint(emotion) ?: SignalPurple
                FootprintMetaTag(
                    icon = eIcon,
                    text = emotion,
                    bgColor = eColor.copy(alpha = motion.alphaFaint),
                    textColor = eColor
                )
            }
        }
    }
}

internal fun LazyListScope.listItems(
    footprints: List<FootprintItem>,
    eventTypes: List<CustomType>,
    onFootprintClick: (FootprintItem) -> Unit = {}
) {
    items(items = footprints, key = { it.id }) { footprint ->
        ListCard(
            footprint = footprint,
            dayFormat = { DateUtils.formatMonthDayChineseFull(it) },
            eventTypes = eventTypes,
            onClick = { onFootprintClick(footprint) }
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
internal fun FootprintMetaTag(
    icon: ImageVector,
    text: String,
    bgColor: Color,
    textColor: Color
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    Surface(shape = shapes.sm, color = bgColor) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(11.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = text,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                color = textColor,
                fontWeight = typography.weightMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Immutable
internal data class EventTypeStyle(
    val accentColor: Color,
    val lightColor: Color,
    val icon: ImageVector,
    val displayName: String
)

@Composable
internal fun resolveEventTypeStyle(eventType: String, eventTypes: List<CustomType>): EventTypeStyle {
    val motion = LocalMotionToken.current
    val customType = if (eventType.isNotBlank()) {
        eventTypes.find { it.key == eventType } ?: eventTypes.find { it.name == eventType }
    } else {
        null
    }
    return if (customType != null) {
        val baseColor = customType.color?.let { it.toComposeColor(SignalPurple) } ?: SignalPurple
        EventTypeStyle(
            accentColor = baseColor,
            lightColor = baseColor.copy(alpha = motion.alphaSubtle),
            icon = customType.icon?.let { getGenericIcon(it) } ?: Icons.Default.Event,
            displayName = customType.name
        )
    } else {
        val resolved = EventType.entries.find { it.name == eventType } ?: EventType.OTHER
        val style = getEventTypeStyle(resolved)
        EventTypeStyle(
            accentColor = style.accentColor,
            lightColor = style.lightColor,
            icon = style.icon,
            displayName = resolved.displayName
        )
    }
}

internal fun weatherIconForFootprint(weather: String?): ImageVector {
    if (weather.isNullOrBlank()) return Icons.Default.WbSunny
    return com.tang.prm.ui.theme.getWeatherIcon(weather) ?: Icons.Default.WbSunny
}

@Composable
internal fun weatherColorForFootprint(weather: String?): Color {
    if (weather.isNullOrBlank()) return TextGray
    val colorStr = com.tang.prm.ui.theme.getWeatherColor(weather)
    return colorStr?.let { it.toComposeColor(SignalAmber) } ?: SignalAmber
}

internal fun emotionIconForFootprint(emotion: String?): ImageVector? {
    if (emotion.isNullOrBlank()) return null
    return com.tang.prm.ui.theme.getEmotionIcon(emotion)
}

internal fun emotionColorForFootprint(emotion: String?): Color? {
    if (emotion.isNullOrBlank()) return null
    val colorStr = com.tang.prm.ui.theme.getEmotionColor(emotion)
    return colorStr?.let { it.toComposeColor(SignalPurple) }
}
