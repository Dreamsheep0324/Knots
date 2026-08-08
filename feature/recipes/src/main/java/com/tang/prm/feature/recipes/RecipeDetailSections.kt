@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BreakfastDining
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CookingStep
import com.tang.prm.domain.model.Ingredient
import com.tang.prm.domain.model.IngredientGroupType
import com.tang.prm.domain.model.Recipe
import com.tang.prm.domain.model.RecipeDifficulty
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalElectric
import com.tang.prm.ui.theme.SignalGold
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun HeroSection(
    recipe: Recipe,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit
) {
    val coverPhoto = recipe.photos.firstOrNull()
    val shapes = LocalShapeToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 12.dp)
    ) {
        // 操作栏放在照片上方，让图片与状态栏拉开距离
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                onClick = onBack,
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassIconButton(
                    onClick = onToggleFavorite,
                    icon = if (recipe.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = "收藏",
                    tint = if (recipe.isFavorite) SignalGold else MaterialTheme.colorScheme.onSurface,
                    backgroundColor = if (recipe.isFavorite) Color(0xFFFFF8E1).copy(alpha = 0.95f)
                    else Color.White.copy(alpha = 0.88f)
                )
                GlassIconButton(
                    onClick = onEdit,
                    icon = Icons.Filled.Edit,
                    contentDescription = "编辑"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .shadow(8.dp, shapes.xxl) // Phase3-Custom: 8dp Hero 照片大阴影
                .clip(shapes.xxl)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (coverPhoto != null) {
                AsyncImage(
                    model = coverPhoto,
                    contentDescription = recipe.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                ) {
                    Text(
                        text = foodEmoji(recipe.cuisine),
                        fontSize = 80.sp, // Phase3-Custom: 80sp Hero 大字号
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            // 底部渐变遮罩，托起左下角信息胶囊
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .align(Alignment.BottomStart)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.45f)
                            )
                        )
                    )
            )

            // 左下角菜系与耗时胶囊
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.BottomStart),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recipe.cuisine?.takeIf { it.isNotEmpty() }?.let { cuisine ->
                    InfoCapsule(text = cuisine, tint = SignalElectric)
                }
                recipe.cookingTime?.let { time ->
                    InfoCapsule(
                        text = "$time 分钟",
                        tint = SignalGreen,
                        leadingIcon = Icons.Default.Schedule
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    backgroundColor: Color = Color.White.copy(alpha = 0.88f),
    size: Int = 38
) {
    Surface(
        modifier = modifier.size(size.dp),
        shape = CircleShape,
        color = backgroundColor,
        shadowElevation = 2.dp // Phase3-Custom: 2dp 玻璃按钮阴影
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(size.dp)) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size((size / 2).dp)
            )
        }
    }
}

@Composable
private fun InfoCapsule(
    text: String,
    tint: Color,
    leadingIcon: ImageVector? = null
) {
    val typography = LocalTypographyToken.current
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 1.dp // Phase3-Custom: 1dp 胶囊阴影
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon?.let {
                Icon(
                    it,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                fontWeight = typography.weightSemiBold,
                color = tint
            )
        }
    }
}

@Composable
internal fun TitleRow(recipe: Recipe) {
    val typography = LocalTypographyToken.current
    Column {
        Text(
            text = recipe.title,
            fontSize = 28.sp, // Phase3-Custom: 28sp Hero 标题大字号
            fontWeight = FontWeight.ExtraBold, // Phase3-Custom: ExtraBold 字重少数派
            color = MaterialTheme.colorScheme.onSurface,
            letterSpacing = (-0.4).sp,
            lineHeight = 36.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = DateUtils.formatYearMonthDayDot(recipe.createdAt),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (recipe.rating > 0) {
                Spacer(modifier = Modifier.width(10.dp))
                RatingBadge(rating = recipe.rating)
            }
        }
    }
}

@Composable
private fun RatingBadge(rating: Int) {
    val typography = LocalTypographyToken.current
    Surface(
        shape = CircleShape,
        color = SignalGold.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = SignalGold,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "$rating",
                style = MaterialTheme.typography.labelMedium,
                fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = SignalAmber
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 基本信息：玻璃质感横向统计卡
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun BasicInfoCard(
    recipe: Recipe,
    currentServings: Int,
    onAdjustServings: (Int) -> Unit
) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    // #13 修复：使用共享 AppCard 组件替代手写 Surface，保留 20dp 圆角与半透明边框的设计意图。
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RecipeDimens.cornerCardLg),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shadowElevation = 2.dp // Phase3-Custom: 2dp 卡片阴影
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfoStat(
                icon = Icons.Default.Schedule,
                iconTint = SignalGreen,
                label = "时间",
                value = recipe.cookingTime?.let { "${it}分钟" } ?: "—",
                modifier = Modifier.weight(1f)
            )
            StatDivider()
            InfoStat(
                icon = Icons.Default.Whatshot,
                iconTint = when (recipe.difficulty) {
                    RecipeDifficulty.EASY -> SignalGreen
                    RecipeDifficulty.MEDIUM -> SignalAmber
                    RecipeDifficulty.HARD -> MaterialTheme.colorScheme.error
                },
                label = "难度",
                value = recipe.difficulty.displayName,
                modifier = Modifier.weight(1f)
            )
            StatDivider()
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "份数",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                PortionScaler(
                    currentServings = currentServings,
                    onAdjust = onAdjustServings
                )
            }
        }
    }
}

@Composable
private fun InfoStat(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 14.sp, // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(44.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    )
}

// ─────────────────────────────────────────────────────────────────
// 标签
// ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TagsSection(tags: List<String>) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tags.forEach { tag ->
            Surface(
                shape = CircleShape,
                color = SignalPurple.copy(alpha = 0.08f),
                border = BorderStroke(borders.thin, SignalPurple.copy(alpha = 0.22f))
            ) {
                Text(
                    text = tag,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                    color = SignalPurple,
                    fontWeight = typography.weightMedium
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 关联人物
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun RelatedPeopleSection(contacts: List<Contact>) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    DetailSectionLabel("关联人物", icon = Icons.Default.Group, iconTint = SignalGreen)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(contacts, key = { it.id }) { contact ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(60.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(borders.medium, SignalGreen.copy(alpha = 0.3f)),
                    shadowElevation = 1.dp // Phase3-Custom: 1dp 头像阴影
                ) {
                    ContactAvatar(
                        avatar = contact.avatar,
                        name = contact.name,
                        size = 52.dp,
                        modifier = Modifier.padding(2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 食材清单
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun IngredientsSection(
    ingredients: List<Ingredient>,
    currentServings: Int,
    originalServings: Int
) {
    val isScaled = originalServings > 0 && currentServings != originalServings
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    DetailSectionLabel(
        text = "食材清单",
        icon = Icons.Default.BreakfastDining,
        iconTint = SignalAmber
    ) {
        if (isScaled) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "已按 $currentServings 人份换算",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = typography.weightSemiBold
                )
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        IngredientGroupType.entries.forEach { groupType ->
            val groupIngredients = ingredients.filter { it.groupType == groupType }
            if (groupIngredients.isNotEmpty()) {
                IngredientGroupSection(
                    groupName = groupType.displayName,
                    groupType = groupType,
                    ingredients = groupIngredients,
                    isScaled = isScaled
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 烹饪步骤
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun StepsSection(steps: List<CookingStep>) {
    DetailSectionLabel("烹饪步骤", icon = Icons.Default.RestaurantMenu, iconTint = SignalAmber)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        steps.forEach { step ->
            StepCardItem(step = step)
        }
    }
}

/**
 * 嵌入式编号卡片：编号区与内容区一体化。
 * 左侧 56dp 编号区（琥珀色渐变底，左圆角）承载大号数字 + STEP 小标；
 * 1dp 竖向分隔线；右侧内容区承载步骤描述 + 计时器。
 */
@Suppress("FunctionNaming")
@Composable
private fun StepCardItem(step: CookingStep) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    // #13 修复：使用共享 AppCard 组件替代手写 Surface，保留 14dp 圆角与琥珀色边框。
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RecipeDimens.cornerGroup),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, SignalAmber.copy(alpha = 0.14f)),
        shadowElevation = 1.dp // Phase3-Custom: 1dp 步骤卡阴影
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // 左侧编号区
            StepNumberBadge(step = step)
            // 竖向分隔线
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(SignalAmber.copy(alpha = 0.12f))
            )
            // 右侧内容区
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 14.5.sp, // Phase3-Custom: 14.5sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 21.sp
                )
                step.timerSeconds?.takeIf { it > 0 }?.let { seconds ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp)) // Phase3-Custom: 7dp 非标准圆角档位
                            .border(borders.thin, SignalAmber.copy(alpha = 0.3f), RoundedCornerShape(7.dp)) // Phase3-Custom: 7dp 非标准圆角档位
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Timer,
                            contentDescription = null,
                            tint = SignalAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatDuration(seconds),
                            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                            color = SignalAmber,
                            fontWeight = typography.weightBold,
                            letterSpacing = 0.3.sp
                        )
                    }
                }
            }
        }
    }
}

@Suppress("FunctionNaming")
@Composable
private fun StepNumberBadge(step: CookingStep) {
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier
            .width(56.dp)
            .fillMaxHeight()
            .background(
                Brush.horizontalGradient(
                    listOf(
                        SignalAmber.copy(alpha = 0.14f),
                        SignalAmber.copy(alpha = 0.05f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = step.order.toString(),
                fontSize = 26.sp, // Phase3-Custom: 26sp Hero 编号大字号
                fontWeight = FontWeight.Black, // Phase3-Custom: Black 字重少数派
                color = SignalAmber
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "STEP",
                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = SignalAmber.copy(alpha = 0.6f),
                letterSpacing = 1.5.sp
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 成品照片画廊
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun PhotosGallerySection(photos: List<String>) {
    val shapes = LocalShapeToken.current
    DetailSectionLabel("成品照片", icon = Icons.Default.Image, iconTint = SignalAmber)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(photos, key = { it }) { photo ->
            Surface(
                shape = shapes.lg,
                shadowElevation = 2.dp // Phase3-Custom: 2dp 照片卡阴影
            ) {
                AsyncImage(
                    model = photo,
                    contentDescription = "成品照片",
                    modifier = Modifier
                        .size(112.dp)
                        .clip(shapes.lg),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 备忘笔记
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun NotesSection(notes: String) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    DetailSectionLabel("备忘笔记", icon = Icons.AutoMirrored.Filled.Notes, iconTint = SignalPurple)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp), // Phase3-Custom: 18dp 非标准圆角档位
        color = SignalPurple.copy(alpha = 0.05f),
        border = BorderStroke(borders.thin, SignalPurple.copy(alpha = 0.18f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(SignalPurple.copy(alpha = 0.5f))
            )
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp, // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 简介
// ─────────────────────────────────────────────────────────────────

@Composable
internal fun DescriptionSection(description: String) {
    val borders = LocalBorderToken.current
    DetailSectionLabel("简介", icon = Icons.Default.AutoAwesome, iconTint = SignalElectric)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp), // Phase3-Custom: 18dp 非标准圆角档位
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shadowElevation = 1.dp // Phase3-Custom: 1dp 简介卡阴影
    ) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 14.sp, // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
internal fun DeleteButton(onDelete: () -> Unit) {
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Spacer(modifier = Modifier.height(28.dp))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RecipeDimens.cornerGroup),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
    ) {
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Filled.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                "删除菜谱",
                color = MaterialTheme.colorScheme.error,
                fontWeight = typography.weightSemiBold,
                fontSize = 14.sp // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
            )
        }
    }
}
