package com.tang.prm.feature.home.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.feature.home.ChannelDef
import com.tang.prm.feature.home.ChannelIcon
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 快捷入口：2 列网格的频道导航卡片。
 */
@Composable
internal fun JournalQuickAccess(
    channels: List<ChannelDef>,
    onChannelClick: (Any) -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp)
        ) {
            // 标题
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(shapes.full).background(SignalAmber))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "快捷入口",
                    // Phase3-Custom: 15sp 非标准字号档位（body=16, bodySmall=14）
                    fontSize = 15.sp, // Phase3-Custom: 15.sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2列网格，行均分高度
            // #2 修复：动态计算最后一行，避免硬编码 3 导致第 4-5 行无间距
            val rows = channels.chunked(2)
            rows.forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { channel ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(shapes.md)
                                .background(channel.color.copy(alpha = 0.06f))
                                .border(
                                    width = borders.thin,
                                    color = channel.color.copy(alpha = 0.1f),
                                    shape = shapes.md
                                )
                                .clickable { onChannelClick(channel.route) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // C-5 修复：频道图标圆委托 ChannelIcon 共享组件
                            ChannelIcon(channel = channel, diameter = 34.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = channel.name,
                                fontSize = Dimens.fontSizeSubtitle,
                                fontWeight = typography.weightMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (row.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                if (rowIndex < rows.lastIndex) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
