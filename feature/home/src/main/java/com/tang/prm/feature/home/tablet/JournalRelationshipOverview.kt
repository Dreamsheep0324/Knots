@file:Suppress("MatchingDeclarationName")
package com.tang.prm.feature.home.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.LocalIntimacyColors
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 亲密度分层信息：标签 / 颜色 / 数量。
 */
internal data class TierInfo(
    val label: String,
    val color: Color,
    val count: Int
)

/**
 * 关系概览：按亲密度分层展示联系人数量的横向条形图。
 */
@Composable
internal fun JournalRelationshipOverview(
    tierDistribution: Map<IntimacyTier, Int>,
    totalContactCount: Int,
    modifier: Modifier = Modifier
) {
    // B-1 修复：颜色统一走 LocalIntimacyColors.current.forTier，与人物卡片/终端卡等所有模块保持一致
    // 顺序从高到低：FAMILY→CLOSE→FRIEND→ACQUAINTANCE→NEW（enum 声明顺序 reversed）
    val intimacyColors = LocalIntimacyColors.current
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val tierData = remember(tierDistribution, intimacyColors) {
        IntimacyTier.values().reversed().map { tier ->
            TierInfo(tier.label, intimacyColors.forTier(tier), tierDistribution[tier] ?: 0)
        }
    }

    val maxCount = remember(tierData) { tierData.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1 }

    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(shapes.full).background(SignalPurple))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "关系概览",
                    // Phase3-Custom: 15sp 非标准字号档位（body=16, bodySmall=14）
                    fontSize = 15.sp, // Phase3-Custom: 15.sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            tierData.forEach { tier ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(8.dp).clip(shapes.full).background(tier.color)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tier.label,
                        // Phase3-Custom: 13sp 非标准字号档位（body=14, bodySmall=14）
                        fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(36.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(20.dp)
                            // Phase3-Custom: 6dp 非标准圆角档位（xs=4, sm=8）
                            .clip(RoundedCornerShape(6.dp)) // Phase3-Custom: 6.dp 非标准圆角档位
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        val progress = if (maxCount > 0) tier.count.toFloat() / maxCount else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                // Phase3-Custom: 6dp 非标准圆角档位（xs=4, sm=8）
                                .clip(RoundedCornerShape(6.dp)) // Phase3-Custom: 6.dp 非标准圆角档位
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            tier.color.copy(alpha = 0.8f),
                                            tier.color.copy(alpha = 0.4f)
                                        )
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${tier.count}人",
                        fontSize = Dimens.fontSizeSubtitle,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${totalContactCount}位伙伴",
                // Phase3-Custom: 13sp 非标准字号档位（body=14, bodySmall=14）
                fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}
