package com.tang.prm.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.GridLine
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalElectric
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun OrbitalCalendarEventList(
    isCurrentMonth: Boolean,
    todayEvents: List<String>,
    upcomingEvents: List<Pair<String, String>>,
    nextEventCountdown: Pair<String, Pair<Int, Int>>?
) {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current

    if (isCurrentMonth && todayEvents.isNotEmpty()) {
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(1.dp).background(GridLine.copy(alpha = motion.alphaHalf))
        ) {}
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(modifier = Modifier.size(4.dp).clip(shapes.full).background(SignalElectric))
            // Phase3-Custom: 9sp 非标准字号档位（caption=11, label=10）
            Text(
                "今日",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        todayEvents.take(3).forEach { title ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                Box(modifier = Modifier.size(4.dp).clip(shapes.full).background(SignalElectric.copy(alpha = 0.5f)))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    title,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (upcomingEvents.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(modifier = Modifier.size(4.dp).clip(shapes.full).background(SignalAmber))
            // Phase3-Custom: 9sp 非标准字号档位（caption=11, label=10）
            Text(
                "即将到来",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        upcomingEvents.forEach { (title, date) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                Box(modifier = Modifier.size(4.dp).clip(shapes.full).background(SignalAmber.copy(alpha = 0.5f)))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    title,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                // Phase3-Custom: 9sp 非标准字号档位（caption=11, label=10）
                Text(
                    date,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp, // Phase3-Custom: 9.sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }

    if (nextEventCountdown != null) {
        val (title, daysHours) = nextEventCountdown
        val (days, hours) = daysHours
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(modifier = Modifier.size(4.dp).clip(shapes.full).background(SignalPurple))
            // Phase3-Custom: 9sp 非标准字号档位（caption=11, label=10）
            Text(
                "NEXT",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9.sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = SignalElectric
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
            Box(modifier = Modifier.size(4.dp).clip(shapes.full).background(SignalPurple.copy(alpha = motion.alphaHalf)))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                title,
                fontSize = Dimens.fontSizeCaption,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                if (days > 0) "${days}D ${hours}H" else "${hours}H",
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeMicro,
                fontWeight = typography.weightBold,
                color = SignalElectric
            )
        }
    }
}

@Composable
internal fun OrbitalCalendarLegend() {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current

    Spacer(modifier = Modifier.height(6.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(modifier = Modifier.size(5.dp).clip(shapes.full).background(SignalElectric))
            // Phase3-Custom: 7sp 非标准字号档位（label=10）
            Text(
                "今天",
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp, // Phase3-Custom: 7.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(modifier = Modifier.size(4.dp).clip(shapes.full).background(SignalElectric.copy(alpha = 0.6f)))
            // Phase3-Custom: 7sp 非标准字号档位（label=10）
            Text(
                "事件",
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp, // Phase3-Custom: 7.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(modifier = Modifier.size(3.dp).clip(shapes.full).background(SignalCoral.copy(alpha = 0.6f)))
            // Phase3-Custom: 7sp 非标准字号档位（label=10）
            Text(
                "周末",
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp, // Phase3-Custom: 7.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(modifier = Modifier.size(3.dp).clip(shapes.full).background(SignalPurple.copy(alpha = 0.6f)))
            // Phase3-Custom: 7sp 非标准字号档位（label=10）
            Text(
                "古历",
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp, // Phase3-Custom: 7.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(modifier = Modifier.size(3.dp).clip(shapes.full).background(SignalSky.copy(alpha = motion.alphaVisible)))
            // Phase3-Custom: 7sp 非标准字号档位（label=10）
            Text(
                "生肖",
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp, // Phase3-Custom: 7.sp 非标准字号档位
                color = SignalSky.copy(alpha = 0.7f)
            )
        }
    }
}
