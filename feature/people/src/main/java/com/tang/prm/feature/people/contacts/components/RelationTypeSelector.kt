package com.tang.prm.feature.people.contacts.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.CustomType
import com.tang.prm.ui.animation.core.AnimationTokens
import com.tang.prm.ui.theme.toComposeColor

/**
 * 关系类型选择器组件集合。
 *
 * 包含：
 * - [SegmentedToggle]：联系人 / 外部人物 模式切换
 * - [RelationTypeChips]：关系类型 chip 单选 + "+ 新增" 入口
 */

@Composable
internal fun SegmentedToggle(
    isExternal: Boolean,
    onChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            SegmentOption(
                text = "联系人",
                isSelected = !isExternal,
                onClick = { onChange(false) },
                modifier = Modifier.weight(1f)
            )
            SegmentOption(
                text = "外部人物",
                isSelected = isExternal,
                onClick = { onChange(true) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SegmentOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(7.dp),
        color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RelationTypeChips(
    types: List<CustomType>,
    selectedTypeId: Long?,
    onTypeSelected: (Long) -> Unit,
    onAddType: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        types.forEach { type ->
            RelationTypeChip(
                type = type,
                isSelected = type.id == selectedTypeId,
                onClick = { onTypeSelected(type.id) }
            )
        }
        AddTypeChip(onClick = onAddType)
    }
}

@Composable
private fun RelationTypeChip(
    type: CustomType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val typeColor = type.color?.toComposeColor(MaterialTheme.colorScheme.primary)
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        color = if (isSelected) {
            typeColor?.copy(alpha = AnimationTokens.Alpha.subtle)
                ?: MaterialTheme.colorScheme.primary.copy(alpha = AnimationTokens.Alpha.subtle)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        border = BorderStroke(
            1.dp,
            if (isSelected) typeColor ?: MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = AnimationTokens.Alpha.half)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (typeColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(typeColor, CircleShape)
                )
            }
            Text(
                type.name,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) typeColor ?: MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun AddTypeChip(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = AnimationTokens.Alpha.faint),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = AnimationTokens.Alpha.half)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "+",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "新增",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
