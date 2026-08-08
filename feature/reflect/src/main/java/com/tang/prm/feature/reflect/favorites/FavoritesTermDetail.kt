package com.tang.prm.feature.reflect.favorites

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Favorite
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun TermDetailPanel(
    favorite: Favorite?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (favorite == null) {
        TermDetailEmptyState(modifier)
        return
    }

    val type = FavoriteType.fromCode(favorite.sourceType)
    val relativeTime = getRelativeTime(favorite.createdAt)
    val fullDate = DateUtils.formatDateTimeHyphen(favorite.createdAt)

    val panelInteractionSource = remember { MutableInteractionSource() }
    val panelPressed by panelInteractionSource.collectIsPressedAsState()
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val panelScale by animateFloatAsState(
        targetValue = if (panelPressed) 0.98f else 1f,
        animationSpec = tween(100), // Phase3-Custom: 100ms 无对应档位，保留
        label = "panelScale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .scale(panelScale)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(MaterialTheme.colorScheme.surface, shapes.md)
            .border(borders.thin, TermDetailBorder, shapes.md)
            .clickable(
                interactionSource = panelInteractionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        TermDetailHeader(favorite = favorite)

        Spacer(modifier = Modifier.height(5.dp))

        TermDetailMeta(type = type, relativeTime = relativeTime, fullDate = fullDate)

        favorite.description?.let { desc ->
            Spacer(modifier = Modifier.height(4.dp))
            TermDetailDescription(description = desc)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(TermTableBorder.copy(alpha = 0.3f))
        )
        Spacer(modifier = Modifier.height(3.dp))
        TermDetailFooter(type = type)
    }
}

// 空态：未选中收藏
@Composable
private fun TermDetailEmptyState(modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 24.dp)
        ) {
            Text(
                "▸",
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp, // Phase3-Custom: 20sp 终端空态大字号
                color = TermComment.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "选择一项收藏查看详情",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                color = TermComment
            )
        }
    }
}

// 顶部类型标题与源 ID
@Composable
private fun TermDetailHeader(favorite: Favorite) {
    val typography = LocalTypographyToken.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            "▸ ",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            fontWeight = typography.weightBold,
            color = TermText
        )
        Text(
            favorite.title,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            fontWeight = typography.weightBold,
            color = TermText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            "#${favorite.sourceId}",
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
            color = TermDim
        )
    }
}

// 元数据：类型标签、来源、相对时间与完整日期
@Composable
private fun TermDetailMeta(
    type: FavoriteType,
    relativeTime: String,
    fullDate: String
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .background(TermTagBg, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 终端徽章小圆角
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    type.label,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = Color.White
                )
            }
            Text(type.source, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermMuted) // Phase3-Custom: 9sp 非标准字号档位
        }
        Text(relativeTime, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermMuted) // Phase3-Custom: 9sp 非标准字号档位
    }

    Spacer(modifier = Modifier.height(4.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("date:", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermComment) // Phase3-Custom: 9sp 非标准字号档位
        Text(fullDate, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermText) // Phase3-Custom: 9sp 非标准字号档位
    }
}

// 描述区域：分隔线 + 描述文本
@Composable
private fun TermDetailDescription(description: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .background(TermTableBorder.copy(alpha = 0.3f))
    )
    Spacer(modifier = Modifier.height(3.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        Text("↳ ", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermComment) // Phase3-Custom: 9sp 非标准字号档位
        Text(
            description,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = TermHighlight,
            lineHeight = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

// 底部跳转按钮：查看原始项
@Composable
private fun TermDetailFooter(type: FavoriteType) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "→ 查看原始${type.label}",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = TermMuted
        )
        Text(
            type.code,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
            color = TermComment
        )
    }
}
