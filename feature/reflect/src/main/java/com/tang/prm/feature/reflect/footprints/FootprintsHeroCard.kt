package com.tang.prm.feature.reflect.footprints

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.CardBorder
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalElectric
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.domain.model.FootprintItem
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun HeroCard(
    footprint: FootprintItem,
    eventTypes: List<com.tang.prm.domain.model.CustomType> = emptyList(),
    label: String = "最新足迹",
    onClick: () -> Unit = {}
) {
    val dateFormat: (Long) -> String = { DateUtils.formatMonthDayChineseFull(it) }
    val style = resolveEventTypeStyle(footprint.eventType, eventTypes)
    val borders = LocalBorderToken.current
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current

    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        border = BorderStroke(borders.thin, CardBorder),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(style.lightColor, shapes.md),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    style.icon,
                    contentDescription = null,
                    tint = style.accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            HeroCardMainContent(footprint = footprint, label = label)

            Spacer(modifier = Modifier.width(12.dp))

            HeroCardDateColumn(footprint = footprint, dateFormat = dateFormat)
        }
    }
}

@Composable
private fun RowScope.HeroCardMainContent(footprint: FootprintItem, label: String) {
    val typography = LocalTypographyToken.current
    Column(modifier = Modifier.weight(1f)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(SignalGreen)
            )
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = SignalGreen
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = footprint.eventTitle,
            fontSize = 16.sp, // Phase3-Custom: 硬编码字号（= typography.body 档位值，语义未收编）
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(
                Icons.Default.Place,
                contentDescription = null,
                tint = SignalSky,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = footprint.location,
                fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                color = SignalSky,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroCardDateColumn(
    footprint: FootprintItem,
    dateFormat: (Long) -> String
) {
    val motion = LocalMotionToken.current
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = dateFormat(footprint.date),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            color = TextGray.copy(alpha = motion.alphaVisible)
        )
        footprint.weather?.takeIf { it.isNotBlank() }?.let { weather ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    weatherIconForFootprint(weather),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = weatherColorForFootprint(weather)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = weather,
                    fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                    color = TextGray.copy(alpha = motion.alphaVisible)
                )
            }
        }
    }
}

@Composable
internal fun StatsRow(
    footprintCount: Int,
    cityCount: Int,
    contactCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            value = footprintCount.toString(),
            label = "足迹",
            icon = Icons.Default.Place,
            iconBg = SignalElectric.copy(alpha = 0.1f),
            iconTint = SignalElectric
        )
        StatCard(
            modifier = Modifier.weight(1f),
            value = cityCount.toString(),
            label = "城市",
            icon = Icons.Default.LocationCity,
            iconBg = SignalGreen.copy(alpha = 0.1f),
            iconTint = SignalGreen
        )
        StatCard(
            modifier = Modifier.weight(1f),
            value = contactCount.toString(),
            label = "同行",
            icon = Icons.Default.People,
            iconBg = SignalAmber.copy(alpha = 0.1f),
            iconTint = SignalAmber
        )
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val motion = LocalMotionToken.current
    Surface(
        modifier = modifier,
        shape = shapes.md,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.card
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontSize = 16.sp, // Phase3-Custom: 硬编码字号（= typography.body 档位值，语义未收编）
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                color = TextGray.copy(alpha = motion.alphaVisible),
                letterSpacing = 0.5.sp
            )
        }
    }
}
