@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.RecipeTag
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ─────────────────────────────────────────────────────────────────
// 7. 标签选择器
// ─────────────────────────────────────────────────────────────────

/**
 * 统一的标签芯片（#28 修复：抽象 RecipeTagChip 统一标签样式）。
 *
 * 原 `SelectedTagChip` / `UnselectedTagChip` / `AddTagChip` 三个内部 Composable
 * 都是「圆角小芯片 + 文本 + 可选图标」的同一模式，仅选中态、图标位置、
 * 字重略有差异。本 Composable 通过参数统一表达，保证视觉一致性与调用简洁。
 *
 * - [selected] = true：填充主色（用于已选标签），文本加粗 SemiBold。
 * - [selected] = false 且存在 [leadingIcon]：用作「添加」类动作芯片，
 *   容器为 surface、文本与图标为主色、字重 Medium。
 * - [selected] = false 且无 [leadingIcon]：用作未选标签芯片，
 *   容器为 surfaceVariant@0.5、文本为 onSurfaceVariant、字重 Normal。
 *
 * [onTrailingClick] 非空时，尾部图标额外挂 `clickable`，用于「长按删除」入口。
 *
 * 视觉输出与原三处实现完全一致（AssistChip 与 FilterChip 在 selected=false 时
 * 外观等价；selected=true 时显式提供主色容器+无边框，避开 FilterChip 默认勾选图标）。
 */
@Composable
internal fun RecipeTagChip(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val isActionChip = leadingIcon != null && trailingIcon == null
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    val containerColor = when {
        selected -> MaterialTheme.colorScheme.primary
        isActionChip -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    val labelColor = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        isActionChip -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val iconTint = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        isActionChip -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val fontWeight = when {
        selected -> typography.weightSemiBold
        isActionChip -> typography.weightMedium
        else -> typography.weightRegular
    }
    val borderColor = when {
        selected -> null
        isActionChip -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.outline
    }

    AssistChip(
        modifier = modifier,
        onClick = onClick ?: {},
        label = { Text(text, fontWeight = fontWeight) },
        leadingIcon = leadingIcon?.let { icon ->
            {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }
        },
        trailingIcon = trailingIcon?.let { icon ->
            {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(14.dp)
                        .let { mod -> if (onTrailingClick != null) mod.clickable(onClick = onTrailingClick) else mod }
                )
            }
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = containerColor,
            labelColor = labelColor,
            leadingIconContentColor = iconTint,
            trailingIconContentColor = iconTint
        ),
        border = borderColor?.let { BorderStroke(borders.thin, it) }
    )
}

/**
 * 标签芯片行：可用标签为浅色 chip（长按删除），已选标签为蓝色 chip 带「×」可移除，末尾「+ 添加」用于新建。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagSelector(
    availableTags: List<RecipeTag>,
    selectedTags: List<String>,
    onToggle: (String) -> Unit,
    onAdd: (String) -> Unit,
    onDelete: (RecipeTag) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newTagName by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<RecipeTag?>(null) }

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        availableTags.forEach { tag ->
            if (tag.name in selectedTags) {
                RecipeTagChip(
                    text = tag.name,
                    selected = true,
                    trailingIcon = Icons.Default.Close,
                    onClick = { onToggle(tag.name) }
                )
            } else {
                RecipeTagChip(
                    text = tag.name,
                    selected = false,
                    trailingIcon = Icons.Default.Close,
                    onTrailingClick = { deleteTarget = tag },
                    onClick = { onToggle(tag.name) }
                )
            }
        }
        // 已选但不在 availableTags 中的自定义新标签
        selectedTags.filter { name -> availableTags.none { it.name == name } }.forEach { tag ->
            RecipeTagChip(
                text = tag,
                selected = true,
                trailingIcon = Icons.Default.Close,
                onClick = { onToggle(tag) }
            )
        }
        RecipeTagChip(
            text = "添加",
            selected = false,
            leadingIcon = Icons.Default.Add,
            onClick = { showAddDialog = true; newTagName = "" }
        )
    }

    if (showAddDialog) {
        RecipeTagAddDialog(
            name = newTagName,
            onNameChange = { newTagName = it },
            onConfirm = {
                if (newTagName.isNotBlank()) {
                    onAdd(newTagName.trim())
                    newTagName = ""
                    showAddDialog = false
                }
            },
            onDismiss = { showAddDialog = false }
        )
    }

    deleteTarget?.let { tag ->
        val typography = LocalTypographyToken.current
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除标签？", fontWeight = typography.weightBold) },
            text = {
                Text(
                    "「${tag.name}」将被永久删除。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(tag)
                    deleteTarget = null
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error, fontWeight = typography.weightBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun RecipeTagAddDialog(
    name: String,
    onNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp), // Phase3-Custom: 20dp 对话框圆角
        title = { Text("新建标签", fontWeight = typography.weightBold, color = MaterialTheme.colorScheme.onSurface) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("标签名称") },
                singleLine = true,
                shape = shapes.button,
                colors = RecipeFieldColors()
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = name.isNotBlank()) {
                Text("添加", color = MaterialTheme.colorScheme.primary, fontWeight = typography.weightSemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
