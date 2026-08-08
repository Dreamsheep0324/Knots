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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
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

/*
 * 详情 Tab 内容（终端风格 cat favorites 视图）。
 *
 * 改为 [LazyListScope] 扩展，由调用方用 `LazyColumn { tabDetailItems(...) }` 承载，
 * 避免大量收藏时一次性组合渲染。
 */
internal fun LazyListScope.tabDetailItems(
    favorites: List<Favorite>,
    viewModel: FavoritesViewModel,
    uiState: FavoritesUiState,
    onFavoriteClick: (Favorite) -> Unit
) {
    item(key = "pathBar") { TermPathBar(segments = listOf("~", "favorites", "all")) }
    item(key = "filterRow") {
        TermFilterRow(
            filters = viewModel.filterLabels,
            selectedIndex = uiState.filter.selectedFilter,
            onFilterClick = { viewModel.setFilter(it) }
        )
    }
    item(key = "comment") { TermCommentLine("# 总计 ${favorites.size} 项收藏 · 逐项展开") }
    item(key = "prompt") { TermPromptLine("cat favorites/*") }
    item(key = "thickSeparator") { TermThickSeparator() }

    itemsIndexed(favorites, key = { _, favorite -> favorite.id }) { index, favorite ->
        FavoriteDetailCard(favorite = favorite, onClick = { onFavoriteClick(favorite) })
        if (index < favorites.size - 1) {
            TermSeparator()
        }
    }
}

@Composable
private fun FavoriteDetailCard(
    favorite: Favorite,
    onClick: () -> Unit
) {
    val type = FavoriteType.fromCode(favorite.sourceType)
    val relativeTime = getRelativeTime(favorite.createdAt)
    val shortDate = DateUtils.formatMonthDayDotTime(favorite.createdAt)

    val cardInteractionSource = remember { MutableInteractionSource() }
    val cardPressed by cardInteractionSource.collectIsPressedAsState()
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val cardScale by animateFloatAsState(
        targetValue = if (cardPressed) 0.97f else 1f,
        animationSpec = tween(100), // Phase3-Custom: 100ms 无对应档位，保留
        label = "cardScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .scale(cardScale)
            .background(MaterialTheme.colorScheme.surface, shapes.md)
            .border(borders.hairline, TermDetailBorder, shapes.md)
            .clickable(
                interactionSource = cardInteractionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        FavoriteCardTitleRow(favorite = favorite, type = type)

        Spacer(modifier = Modifier.height(4.dp))

        FavoriteCardMetaRow(
            shortDate = shortDate,
            source = type.source,
            relativeTime = relativeTime
        )

        favorite.description?.let { desc ->
            Spacer(modifier = Modifier.height(4.dp))
            FavoriteCardDescription(description = desc)
        }
    }
}

// 标题行：类型色条 + 标题 + 类型标签
@Composable
private fun FavoriteCardTitleRow(
    favorite: Favorite,
    type: FavoriteType
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(28.dp)
                .background(type.borderColor, RoundedCornerShape(1.dp)) // Phase3-Custom: 1dp 色条小圆角
        )
        Spacer(modifier = Modifier.width(8.dp))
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
        Box(
            modifier = Modifier
                .background(TermTagBg, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 终端徽章小圆角
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                type.label,
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp, // Phase3-Custom: 7sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = Color.White
            )
        }
    }
}

// 元信息行：日期 + 来源 + 相对时间
@Composable
private fun FavoriteCardMetaRow(
    shortDate: String,
    source: String,
    relativeTime: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(shortDate, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermMuted) // Phase3-Custom: 9sp 非标准字号档位
        Text(source, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermMuted) // Phase3-Custom: 9sp 非标准字号档位
        Text(relativeTime, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = TermMuted) // Phase3-Custom: 9sp 非标准字号档位
    }
}

// 描述行：箭头 + 描述文本（单行省略）
@Composable
private fun FavoriteCardDescription(description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 11.dp)
    ) {
        Text(
            "↳ ",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = TermComment
        )
        Text(
            description,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = TermComment,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
