@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.reflect.thoughts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Thought
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.domain.util.DateUtils

@Composable
internal fun ThoughtDetailDialog(
    thought: Thought,
    contactName: String?,
    contactAvatar: String?,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleTodo: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val style = thought.style()

    // 含可滚动长文本，关闭点击外部关闭以避免误触丢失内容
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp), // Phase3-Custom: 20dp 详情对话框圆角
            color = DialogDefaults.containerColor,
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ThoughtDetailHeader(
                    style = style,
                    createdAt = thought.createdAt,
                    isPrivate = thought.isPrivate,
                    onDismiss = onDismiss
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                ThoughtDetailBody(thought = thought)

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                ThoughtDetailActions(
                    typeColor = style.color,
                    onDelete = onDelete,
                    onEdit = onEdit,
                    leadingContent = {
                        ThoughtDetailLeadingActions(
                            thought = thought,
                            isFavorite = isFavorite,
                            contactName = contactName,
                            contactAvatar = contactAvatar,
                            onToggleFavorite = onToggleFavorite,
                            onToggleTodo = onToggleTodo
                        )
                    }
                )
            }
        }
    }
}

// 顶部类型徽标、标题、时间与关闭按钮
@Composable
private fun ThoughtDetailHeader(
    style: ThoughtStyle,
    createdAt: Long,
    isPrivate: Boolean,
    onDismiss: () -> Unit
) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = style.bg,
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    style.icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = style.color
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                style.label,
                fontSize = 14.sp, // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 1.dp)
            ) {
                Text(
                    DateUtils.formatRelativeTime(createdAt),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isPrivate) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "私密",
                        modifier = Modifier.size(10.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                    )
                }
            }
        }

        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "关闭",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// 正文内容（可滚动）与待办状态
@Composable
private fun ThoughtDetailBody(thought: Thought) {
    val motion = LocalMotionToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 320.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Text(
            thought.content,
            style = MaterialTheme.typography.bodyMedium,
            color = if (thought.isTodo && thought.isDone) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            lineHeight = 22.sp
        )

        if (thought.isTodo) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (thought.isDone) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = if (thought.isDone) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (thought.isDone) "已完成" else "待办中",
                    fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                    color = if (thought.isDone) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                thought.dueDate?.let { dueDate ->
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "· 截止 ${DateUtils.formatMonthDayChinese(dueDate)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                        color = SignalGreen
                    )
                }
            }
        }
    }
}

// 底部操作按钮组：前置内容 + 删除/编辑
@Composable
private fun ThoughtDetailActions(
    typeColor: Color,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    leadingContent: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leadingContent()

        Spacer(modifier = Modifier.weight(1f))

        TextButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = SignalCoral)
            Spacer(modifier = Modifier.width(3.dp))
            Text(AppStrings.Reflect.Common.DELETE, color = SignalCoral, fontSize = 12.sp) // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
        }

        Spacer(modifier = Modifier.width(4.dp))

        TextButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = typeColor)
            Spacer(modifier = Modifier.width(3.dp))
            Text(AppStrings.Reflect.Common.EDIT, color = typeColor, fontSize = 12.sp) // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
        }
    }
}

// 收藏/待办/联系人等前置操作
@Composable
private fun ThoughtDetailLeadingActions(
    thought: Thought,
    isFavorite: Boolean,
    contactName: String?,
    contactAvatar: String?,
    onToggleFavorite: () -> Unit,
    onToggleTodo: () -> Unit
) {
    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
        Icon(
            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (isFavorite) "取消收藏" else "收藏",
            tint = if (isFavorite) SignalCoral else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }

    if (thought.isTodo) {
        IconButton(onClick = onToggleTodo, modifier = Modifier.size(36.dp)) {
            Icon(
                if (thought.isDone) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = if (thought.isDone) "已完成" else "待办",
                tint = if (thought.isDone) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (contactName != null) {
        ContactNameChip(
            name = contactName,
            avatar = contactAvatar,
            avatarSize = 20
        )
    }
}
