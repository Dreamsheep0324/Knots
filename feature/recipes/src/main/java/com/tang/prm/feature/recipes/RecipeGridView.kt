@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tang.prm.feature.recipes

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.usecase.RecipeListItem
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SignalGold
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ─────────────────────────────────────────────────────────────────
// 画廊视图（grid）：美食画报风格大卡片，照片占满，底部信息浮层叠加
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun RecipeGridView(
    items: List<RecipeListItem>,
    onItemClick: (Long) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = items,
            key = { it.id }
        ) { item ->
            RecipeGridCard(
                item = item,
                onClick = { onItemClick(item.id) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun RecipeGridCard(
    item: RecipeListItem,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp) // Phase3-Custom: 16dp 网格卡圆角（与列表卡统一）
    val firstPhoto = item.photos.firstOrNull()
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current

    // #13 修复：使用共享 AppCard 组件替代手写 Surface，保留 16dp 圆角与 2dp 阴影。
    // 原版无 border；这里采用 AppCard 默认 1dp outline border 以统一三视图卡片视觉一致性。
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp // Phase3-Custom: 2dp 网格卡阴影
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            // 背景照片
            if (firstPhoto != null) {
                AsyncImage(
                    model = firstPhoto,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                // 无照片时：居中 emoji + 渐变底
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = foodEmoji(item.cuisine), fontSize = 52.sp) // Phase3-Custom: 52sp Hero 大字号
                }
            }
            // 底部渐变遮罩 + 信息浮层
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0f to Color.Transparent,
                                0.55f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            )
            // 顶部菜系角标
            item.cuisine?.takeIf { it.isNotEmpty() }?.let { cuisine ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = shapes.sm,
                    color = Color.White.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = cuisine,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = typography.weightSemiBold
                    )
                }
            }
            // 顶部评分角标
            if (item.rating > 0) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }
                }
            }
            // 底部信息
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Meta 行
                Row(
                    modifier = Modifier.padding(top = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item.cookingTime?.let {
                        Text(
                            text = "${it}分",
                            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    if (item.cookingTime != null && item.servings != null) {
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.5f))
                        )
                    }
                    item.servings?.let {
                        Text(
                            text = "${it}人份",
                            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    if (item.contactNames.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.5f))
                        )
                        Text(
                            text = "${item.contactNames.size}人喜欢",
                            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}
