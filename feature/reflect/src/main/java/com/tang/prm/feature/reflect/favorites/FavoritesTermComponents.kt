package com.tang.prm.feature.reflect.favorites

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Favorite
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.animation.primitives.rememberBreathingPulse
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun TermStatusBar(totalItems: Int, isLive: Boolean = false) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    val spacing = LocalSpacingToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, TermBorder)
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (isLive) {
            val pulseAlpha by rememberBreathingPulse(minAlpha = 0.3f, maxAlpha = 1f, cycleDuration = 3000)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(SignalGreen.copy(alpha = pulseAlpha))
                )
                Text(
                    "LIVE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                    fontWeight = typography.weightBold,
                    color = SignalGreen,
                    letterSpacing = 1.sp
                )
            }
        } else {
            Text(
                "UTF-8 · LF",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                color = TermMuted
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "${FavoriteType.entries.size} types",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                color = TermMuted
            )
            Text(
                "$totalItems items",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                color = TermMuted
            )
        }
    }
}

@Composable
internal fun TermPathBar(segments: List<String>) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.hairline, TermBorder)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        segments.forEachIndexed { index, seg ->
            if (index > 0) {
                Text("/", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = TermDim) // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
            }
            Text(
                seg,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                fontWeight = if (index == segments.lastIndex) typography.weightBold else typography.weightRegular,
                color = if (index == 0) TermMuted else TermText
            )
        }
    }
}

@Composable
internal fun TermFilterRow(
    filters: List<String>,
    selectedIndex: Int,
    onFilterClick: (Int) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(filters.size, key = { filters[it] }) { index ->
            val isSelected = index == selectedIndex
            val filterInteractionSource = remember { MutableInteractionSource() }
            val filterPressed by filterInteractionSource.collectIsPressedAsState()
            val filterScale by animateFloatAsState(
                targetValue = if (filterPressed) 0.95f else 1f,
                animationSpec = tween(100), // Phase3-Custom: 100ms 无对应档位，保留
                label = "filterScale"
            )
            Box(
                modifier = Modifier
                    .scale(filterScale)
                    .background(
                        if (isSelected) TermTagBg else MaterialTheme.colorScheme.surface,
                        shapes.sm
                    )
                    .border(
                        BorderStroke(borders.hairline, if (isSelected) TermTagBg else TermBorder),
                        shapes.sm
                    )
                    .clickable(
                        interactionSource = filterInteractionSource,
                        indication = null,
                        onClick = { onFilterClick(index) }
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    filters[index],
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                    fontWeight = if (isSelected) typography.weightBold else typography.weightMedium,
                    color = if (isSelected) Color.White else TermMuted
                )
            }
        }
    }
}

@Composable
internal fun TermCommentLine(text: String) {
    Text(
        text,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
        color = TermComment
    )
}

@Composable
internal fun TermPromptLine(cmd: String) {
    val typography = LocalTypographyToken.current
    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)) {
        Text(
            "$ ",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
            fontWeight = typography.weightBold,
            color = TermText
        )
        Text(
            cmd,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
            color = TermText
        )
    }
}

@Composable
internal fun TermSeparator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .height(1.dp)
            .background(TermBorder)
    )
}

@Composable
internal fun TermThickSeparator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .height(2.dp)
            .background(TermBorder)
    )
}

@Composable
internal fun TermTableHeader() {
    val typography = LocalTypographyToken.current
    val spacing = LocalSpacingToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            AppStrings.Reflect.Favorites.HEADER_TYPE,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            fontWeight = typography.weightBold,
            color = TermMuted
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            AppStrings.Reflect.Favorites.HEADER_NAME,
            modifier = Modifier.weight(1f),
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            fontWeight = typography.weightBold,
            color = TermMuted
        )
        Text(
            AppStrings.Reflect.Favorites.HEADER_DATE,
            modifier = Modifier.width(44.dp),
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            fontWeight = typography.weightBold,
            color = TermMuted
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg)
            .height(0.5.dp)
            .background(TermTableBorder.copy(alpha = 0.6f))
    )
}

@Composable
internal fun TermTableRow(
    favorite: Favorite,
    dateFormat: (Long) -> String,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val spacing = LocalSpacingToken.current
    val type = FavoriteType.fromCode(favorite.sourceType)
    val rowInteractionSource = remember { MutableInteractionSource() }
    val rowPressed by rowInteractionSource.collectIsPressedAsState()
    val rowScale by animateFloatAsState(
        targetValue = if (rowPressed) 0.98f else 1f,
        animationSpec = tween(80), // Phase3-Custom: 80ms 无对应档位，保留
        label = "rowScale"
    )
    val rowBg by animateColorAsState(
        targetValue = when {
            isSelected -> TermRowHover
            rowPressed -> TermRowHover.copy(alpha = 0.7f)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(200), // Phase3-Custom: 200ms 无对应档位，保留
        label = "rowBg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .scale(rowScale)
            .background(rowBg, shapes.sm)
            .clickable(
                interactionSource = rowInteractionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(if (isSelected) TermSelectedTagBg else TermTagBg, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 终端徽章小圆角
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                type.label,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                fontWeight = typography.weightBold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            favorite.title,
            modifier = Modifier.weight(1f),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
            fontWeight = if (isSelected) typography.weightBold else typography.weightMedium,
            color = if (isSelected) TermActiveTab else TermText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            dateFormat(favorite.createdAt),
            modifier = Modifier.width(44.dp),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
            color = if (isSelected) TermText else TermMuted
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg)
            .height(0.5.dp)
            .background(TermTableBorder.copy(alpha = 0.4f))
    )
}

@Composable
internal fun TermKvRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(key, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = TermComment) // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
        Text(
            value,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
            color = TermText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun TermStatItem(key: String, value: String) {
    val typography = LocalTypographyToken.current
    Row {
        Text(key, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = TermComment) // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
        Text(
            value,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
            fontWeight = typography.weightSemiBold,
            color = TermHighlight
        )
    }
}
