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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.home.HOME_TAGLINE
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import java.util.Calendar

/**
 * 日期横幅：大号日期 + 月份/星期 + 问候语 + 待办/纪念临近指示。
 */
@Composable
internal fun JournalDateBanner(
    greeting: String,
    pendingTodoCount: Int,
    upcomingAnniversaryCount: Int,
    modifier: Modifier = Modifier
) {
    val today = Calendar.getInstance()
    val day = today.get(Calendar.DAY_OF_MONTH)
    // Q-5/C-6 修复：用 DateUtils.formatMonthName/formatWeekdayShortName 替代硬编码中文数组，
    // 消除与 DateUtils 的重复，且天然支持 i18n
    val monthName = remember(today) { DateUtils.formatMonthName(today.timeInMillis) }
    val weekName = remember(today) { DateUtils.formatWeekdayShortName(today.timeInMillis) }

    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val accentGradient = Brush.verticalGradient(colors = listOf(SignalGreen, SignalSky))

    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = day.toString(),
                    // Phase3-Custom: 64sp 非标准字号档位（h1=28）
                    fontSize = 64.sp, // Phase3-Custom: 64.sp 非标准字号档位
                    // Phase3-Custom: ExtraLight 非标准字重档位（Regular/Medium/SemiBold/Bold）
                    fontWeight = FontWeight.ExtraLight, // Phase3-Custom: ExtraLight 字重少数派
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 64.sp
                )
                Column {
                    Text(
                        text = monthName,
                        fontSize = Dimens.fontSizeTitle,
                        fontWeight = typography.weightMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = weekName,
                        // Phase3-Custom: 13sp 非标准字号档位（body=14, bodySmall=14）
                        fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(56.dp)
                    // Phase3-Custom: 2dp 非标准圆角档位（hairline 边框档非圆角，none=0）
                    .clip(RoundedCornerShape(2.dp)) // Phase3-Custom: 2.dp 非标准圆角档位
                    .background(accentGradient)
                // N-9 修复：删除 .padding(start = 20.dp)——在 3dp 宽的 Box 上加 20dp start padding 是死代码，
                // 内容区被压缩到 0，无视觉效果；下方 Spacer(20.dp) 已提供右侧间距
            )

            Spacer(modifier = Modifier.width(20.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = greeting.ifBlank { "你好" },
                    // Phase3-Custom: 22sp 非标准字号档位（h3=20, h2=24）
                    fontSize = 22.sp, // Phase3-Custom: 22.sp 非标准字号档位
                    fontWeight = typography.weightMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    // Q-6/C-1 修复：品牌文案统一引用 HOME_TAGLINE 常量
                    text = "「$HOME_TAGLINE」",
                    // Phase3-Custom: 13sp 非标准字号档位（body=14, bodySmall=14）
                    fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(shapes.full)
                            .background(SignalGreen)
                    )
                    Text(
                        text = "${pendingTodoCount}项待办 · ${upcomingAnniversaryCount}个纪念临近",
                        fontSize = Dimens.fontSizeSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
