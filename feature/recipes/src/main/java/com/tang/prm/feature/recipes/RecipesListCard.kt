@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.usecase.RecipeListItem
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun RecipeCard(
    item: RecipeListItem,
    searchQuery: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(RecipeDimens.cornerCardLg)
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current

    // #13 修复：使用共享 AppCard 组件替代手写 Surface，保留原 20dp 圆角与 1dp 阴影的设计意图。
    // clickable 通过 modifier 传入以保留 Role.Button 语义；不使用 AppCard 的 onClick 参数
    // （其内部 clickable 不带 role，会丢失无障碍语义）。
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp // Phase3-Custom: 1dp 列表卡阴影
    ) {
        Box {
            Row(modifier = Modifier.padding(16.dp)) {
                // 左侧缩略图：有照片用照片，否则用 emoji 占位
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp)) // Phase3-Custom: 16dp 缩略图圆角（与列表卡 20dp 圆角区分）
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    val firstPhoto = item.photos.firstOrNull()
                    if (firstPhoto != null) {
                        AsyncImage(
                            model = firstPhoto,
                            contentDescription = item.title,
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)), // Phase3-Custom: 16dp 缩略图圆角
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = foodEmoji(item.cuisine),
                            fontSize = 28.sp // Phase3-Custom: 28sp emoji 大字号
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 右侧信息体
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rememberHighlightedText(
                            text = item.title,
                            query = searchQuery
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = typography.weightBold,
                        fontSize = 16.sp, // Phase3-Custom: 硬编码字号（= typography.body 档位值，语义未收编）
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Meta 行：时间 · dot · 份数
                    if (item.cookingTime != null || item.servings != null) {
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item.cookingTime?.let {
                                Text(
                                    text = "${it}分钟",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 描述（2 行，搜索高亮）
                    item.description?.takeIf { it.isNotEmpty() }?.let { desc ->
                        Text(
                            text = rememberHighlightedText(
                                text = desc,
                                query = searchQuery
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 14.sp, // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    // 标签行：分类标签 = 蓝色，人物标签 = 灰色
                    if (item.tags.isNotEmpty() || item.contactNames.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            item.tags.forEach { tag ->
                                CategoryTag(tag)
                            }
                            item.contactNames.forEach { name ->
                                PersonTag(name)
                            }
                        }
                    }
                }
            }

            // 右上角圆形菜单按钮（绝对定位）
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { showMenu = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "更多",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            showMenu = false
                            onDelete()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTag(text: String) {
    val typography = LocalTypographyToken.current
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            fontWeight = typography.weightSemiBold
        )
    }
}

@Composable
private fun PersonTag(text: String) {
    val typography = LocalTypographyToken.current
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            fontWeight = typography.weightSemiBold
        )
    }
}

@Composable
private fun rememberHighlightedText(
    text: String,
    query: String
): AnnotatedString {
    val highlightBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    val highlightTextColor = MaterialTheme.colorScheme.primary
    return remember(text, query, highlightBg, highlightTextColor) {
        highlightSearchMatches(text, query, highlightBg, highlightTextColor)
    }
}
