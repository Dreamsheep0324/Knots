@file:Suppress("MatchingDeclarationName")
package com.tang.prm.feature.home.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import java.util.Calendar
import java.util.Locale

/**
 * 时间线条目：承载一条事件或纪念日的展示数据。
 */
internal data class TimelineEntry(
    val timeLabel: String,
    val title: String,
    val subtitle: String,
    val dotColor: Color,
    val badgeText: String,
    val badgeColor: Color
)

/**
 * 今日时光时间线：聚合最近事件与临近纪念日，按时间轴样式展示。
 */
@Composable
internal fun JournalTimelineCard(
    recentEvents: List<Event>,
    upcomingAnniversaries: List<Anniversary>,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val entries = remember(recentEvents, upcomingAnniversaries) {
        buildList {
            recentEvents.take(4).forEach { event ->
                val cal = Calendar.getInstance().apply { timeInMillis = event.time }
                val isToday = run {
                    val now = Calendar.getInstance()
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                        cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
                }
                val timeLabel = if (isToday) {
                    // B-6 修复：显式传 Locale.US，避免 ar/tr 等 Locale 下数字格式异常
                    String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
                } else {
                    // Q-8 修复：用 DateUtils.formatRelativeTime 替代魔法数字 86400000 与硬编码"X天前"，
                    // 自动处理未来时间、跨小时、跨天等边界
                    DateUtils.formatRelativeTime(event.time)
                }
                add(TimelineEntry(
                    timeLabel = timeLabel,
                    title = event.title.ifBlank { event.type.displayName },
                    // N-6 修复：非今日事件 subtitle 改为 event.type.displayName，避免与 timeLabel 重复显示"3天前"
                    subtitle = if (isToday) "今天" else event.type.displayName,
                    dotColor = SignalSky,
                    badgeText = "事件",
                    badgeColor = SignalGreen
                ))
            }
            upcomingAnniversaries.take(2).forEach { ann ->
                add(TimelineEntry(
                    timeLabel = "纪念",
                    title = ann.name,
                    subtitle = ann.type.displayName,
                    dotColor = SignalPurple,
                    badgeText = "纪念",
                    badgeColor = SignalPurple
                ))
            }
        }
    }

    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(8.dp).clip(shapes.full).background(SignalGreen)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "今日时光",
                    // Phase3-Custom: 15sp 非标准字号档位（title=16, body=14）
                    fontSize = 15.sp, // Phase3-Custom: 15.sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            entries.forEachIndexed { index, entry ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = entry.timeLabel,
                        fontSize = Dimens.fontSizeSubtitle,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.width(52.dp)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(24.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(10.dp).clip(shapes.full).background(entry.dotColor)
                        )
                        if (index < entries.size - 1) {
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(32.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title,
                            // Phase3-Custom: 15sp 非标准字号档位（title=16, body=14）
                            fontSize = 15.sp, // Phase3-Custom: 15.sp 非标准字号档位
                            fontWeight = typography.weightMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = entry.subtitle,
                                fontSize = Dimens.fontSizeSubtitle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            // Phase3-Custom: 6dp 非标准圆角档位（xs=4, sm=8）
                            Surface(
                                shape = RoundedCornerShape(6.dp), // Phase3-Custom: 6.dp 非标准圆角档位
                                color = entry.badgeColor.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = entry.badgeText,
                                    fontSize = Dimens.fontSizeMicro,
                                    fontWeight = typography.weightSemiBold,
                                    color = entry.badgeColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                if (index < entries.size - 1) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
