@file:Suppress("MatchingDeclarationName")
package com.tang.prm.feature.home.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.usecase.HomeStats
import com.tang.prm.feature.home.HomeStatDef
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.SignalProgress
import com.tang.prm.ui.components.SignalProgressStyle
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 统计项：标签 / 数量 / 颜色 / 图标 / 最大值。
 */
@Immutable
internal data class StatItem(
    val label: String,
    val count: Int,
    val color: Color,
    val icon: ImageVector,
    val max: Int
)

/**
 * 数据一览：按 [HomeStatDef] 顺序展示各统计项的数值与进度条。
 */
@Composable
internal fun JournalStatsOverview(
    stats: HomeStats,
    modifier: Modifier = Modifier
) {
    // C-2 修复：用 HomeStatDef.entries 构造显示列表，label/color/icon/max 全部来自单一来源
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val statItems = remember(stats) {
        HomeStatDef.entries.map { def ->
            StatItem(def.label, def.statProvider(stats), def.color, def.icon, def.max)
        }
    }

    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp)
        ) {
            // 标题
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(shapes.full).background(SignalSky))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "数据一览",
                    // Phase3-Custom: 15sp 非标准字号档位（body=16, bodySmall=14）
                    fontSize = 15.sp, // Phase3-Custom: 15.sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 每行均分高度
            statItems.forEachIndexed { index, stat ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(shapes.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 左侧彩色竖线
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            // Phase3-Custom: 2dp 非标准圆角档位（none=0）
                            .clip(RoundedCornerShape(2.dp)) // Phase3-Custom: 2.dp 非标准圆角档位
                            .background(stat.color)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // 图标
                    Icon(
                        stat.icon,
                        contentDescription = stat.label,
                        tint = stat.color,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    // 标签
                    Text(
                        text = stat.label,
                        // Phase3-Custom: 13sp 非标准字号档位（body=14, bodySmall=14）
                        fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(44.dp)
                    )

                    // 数字
                    Text(
                        text = stat.count.toString(),
                        fontSize = typography.h3.fontSize,
                        fontWeight = typography.weightBold,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    // C-3 修复：渐变进度条委托 SignalProgress Linear 样式，消除与 HomeChannelList 的重复
                    SignalProgress(
                        value = stat.count,
                        maxValue = stat.max,
                        color = stat.color,
                        modifier = Modifier.weight(1f).height(4.dp),
                        style = SignalProgressStyle.Linear
                    )
                }

                if (index < statItems.size - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 15.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.08f))
                    )
                }
            }
        }
    }
}
