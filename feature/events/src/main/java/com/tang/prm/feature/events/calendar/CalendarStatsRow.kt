package com.tang.prm.feature.events.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.feature.events.CalendarStats
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 日历组件 - 统计行。
 *
 * 从 EventsCalendarComponents.kt 拆分而来（PR3 #5）。
 */

@Composable
internal fun CalendarStatsRow(stats: CalendarStats) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CalendarStatItem(
            value = stats.eventCount.toString(),
            label = "事件",
            color = SignalGreen,
            modifier = Modifier.weight(1f)
        )
        CalendarStatItem(
            value = stats.participantCount.toString(),
            label = "参与人",
            color = SignalSky,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CalendarStatItem(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Column(
        modifier = modifier
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(vertical = 16.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = typography.weightBold,
            color = color,
            fontSize = 22.sp // Phase3-Custom: 22sp 非标准字号档位
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = Dimens.fontSizeSubtitle
        )
    }
}
