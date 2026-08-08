@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.usecase.RecipeListItem
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SignalGold
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ─────────────────────────────────────────────────────────────────
// 相册视图（gallery）：菜谱卡风格，照片为主，下方信息块
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun RecipeGalleryView(
    items: List<RecipeListItem>,
    onItemClick: (Long) -> Unit,
    onItemDelete: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(
            items = items,
            key = { it.id }
        ) { item ->
            RecipeGalleryCard(
                item = item,
                onClick = { onItemClick(item.id) },
                onDelete = { onItemDelete(item.id) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun RecipeGalleryCard(
    item: RecipeListItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp) // Phase3-Custom: 16dp 相册卡圆角（与列表卡统一）
    val firstPhoto = item.photos.firstOrNull()
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current

    // #13 修复：使用共享 AppCard 组件替代手写 Surface，保留 16dp 圆角、1dp 阴影与半透明边框。
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        shadowElevation = 1.dp // Phase3-Custom: 1dp 相册卡阴影
    ) {
        Row(
            modifier = Modifier.height(120.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左：方形照片
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                if (firstPhoto != null) {
                    AsyncImage(
                        model = firstPhoto,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(text = foodEmoji(item.cuisine), fontSize = 40.sp) // Phase3-Custom: 40sp 大字号
                }
            }
            // 右：信息区
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 顶部行：菜系 + 评分 + 删除
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.cuisine?.takeIf { it.isNotEmpty() }?.let {
                        Surface(
                            shape = RoundedCornerShape(6.dp), // Phase3-Custom: 6dp 菜系徽章小圆角
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = it,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = typography.weightSemiBold
                            )
                        }
                    }
                    if (item.rating > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.StarRate,
                                contentDescription = null,
                                tint = SignalGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = item.rating.toString(),
                                fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                                fontWeight = typography.weightBold,
                                color = SignalGold,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    // #N10 修复：删除图标加 role = Role.Button。
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(role = Role.Button, onClick = onDelete)
                    )
                }
                // 标题
                Text(
                    text = item.title,
                    fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // 底部 meta
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item.cookingTime?.let {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${it}分",
                                fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 3.dp)
                            )
                        }
                    }
                    if (item.cookingTime != null && item.servings != null) {
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                    }
                    item.servings?.let {
                        Text(
                            text = "${it}人份",
                            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // 底部：喜欢人数
                if (item.contactNames.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = item.contactNames.joinToString("、").takeIf { it.isNotEmpty() }
                                ?: "${item.contactNames.size}人喜欢",
                            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
