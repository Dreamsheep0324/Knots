@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.RecipeDifficulty
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGold
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ─────────────────────────────────────────────────────────────────
// 3. 评分星标
// ─────────────────────────────────────────────────────────────────

/**
 * 5 颗星评分选择器。点击星标设置评分 1-5，再次点击同一颗星可清零。
 */
@Composable
fun StarRating(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            val filled = i <= rating
            IconButton(
                onClick = { onRatingChange(if (rating == i) 0 else i) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (filled) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = "$i 星",
                    tint = if (filled) SignalGold else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 4. 菜系快捷选择 / 难度选择器
// ─────────────────────────────────────────────────────────────────

// COMMON_CUISINES 已移到 RecipeDefaults.COMMON_CUISINES（#30 修复）。

/**
 * 常见菜系快捷选择：点击 chip 快速填入菜系。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CuisineQuickSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        RecipeDefaults.COMMON_CUISINES.forEach { cuisine ->
            val isSelected = cuisine == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(cuisine) },
                label = { Text(cuisine, fontSize = 12.sp) }, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                    enabled = true,
                    selected = isSelected
                )
            )
        }
    }
}

/**
 * 难度分段选择器：三段式等宽卡片，选中态用对应颜色（简单=绿、中等=琥珀、困难=红）+ 色点指示。
 */
@Composable
fun DifficultySelector(
    selected: RecipeDifficulty,
    onSelect: (RecipeDifficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RecipeDifficulty.entries.forEach { difficulty ->
            val isSelected = difficulty == selected
            val accentColor = when (difficulty) {
                RecipeDifficulty.EASY -> SignalGreen
                RecipeDifficulty.MEDIUM -> SignalAmber
                RecipeDifficulty.HARD -> MaterialTheme.colorScheme.error
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(RecipeDimens.cornerField))
                    .background(
                        if (isSelected) accentColor.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                    .border(
                        1.dp,
                        if (isSelected) accentColor
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        RoundedCornerShape(RecipeDimens.cornerField)
                    )
                    .clickable { onSelect(difficulty) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = difficulty.displayName,
                    fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                    fontWeight = if (isSelected) typography.weightSemiBold else typography.weightRegular,
                    color = if (isSelected) accentColor
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// 5. 关联人物头像选择器
// ─────────────────────────────────────────────────────────────────

/**
 * 已选人物行：横向滚动展示已选人物 chip（头像 + 姓名 + 删除按钮），末尾「+」按钮触发选择。
 * 空态显示带 PersonAdd 图标的可点击卡片。
 */
@Composable
fun PersonAvatarSelector(
    contacts: List<Contact>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedContacts = contacts.filter { it.id in selectedIds }
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current

    if (selectedContacts.isEmpty()) {
        // 空态：可点击的添加卡片
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RecipeDimens.cornerField))
                .clickable(onClick = onAdd),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(RecipeDimens.cornerField),
            border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "添加关联人物",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = typography.weightMedium
                )
            }
        }
    } else {
        LazyRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(selectedContacts, key = { it.id }) { contact ->
                SelectedContactChip(
                    contact = contact,
                    onRemove = { onToggle(contact.id) }
                )
            }
            item {
                AddContactButton(onClick = onAdd)
            }
        }
    }
}

/**
 * 已选人物 chip：拍立得风格白底卡片（头像 + 姓名），右上角黑色半透明删除按钮。
 */
@Composable
private fun SelectedContactChip(
    contact: Contact,
    onRemove: () -> Unit
) {
    val borders = LocalBorderToken.current
    Surface(
        modifier = Modifier
            .padding(top = 6.dp)
            .width(64.dp),
        shape = RoundedCornerShape(8.dp), // Phase3-Custom: 8dp 拍立得卡圆角
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = 3.dp // Phase3-Custom: 3dp 拍立得卡阴影
    ) {
        Column(
            modifier = Modifier.padding(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(50.dp)) {
                ContactAvatar(
                    avatar = contact.avatar,
                    name = contact.name,
                    size = 50.dp
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "移除${contact.name}",
                        tint = Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = contact.name,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 添加人物按钮：拍立得风格白底卡片，PersonAdd 图标 + "添加"文字。
 */
@Composable
private fun AddContactButton(onClick: () -> Unit) {
    val borders = LocalBorderToken.current
    Surface(
        modifier = Modifier
            .padding(top = 6.dp)
            .width(64.dp),
        shape = RoundedCornerShape(8.dp), // Phase3-Custom: 8dp 拍立得卡圆角
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = 3.dp // Phase3-Custom: 3dp 拍立得卡阴影
    ) {
        Column(
            modifier = Modifier
                .padding(5.dp)
                .clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(50.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PersonAdd,
                    contentDescription = "添加关联人物",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "添加",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
