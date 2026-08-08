package com.tang.prm.feature.reflect.thoughts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Thought
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.domain.util.DateUtils

@Composable
internal fun ThoughtFeedCard(
    thought: Thought,
    contactName: String?,
    contactAvatar: String?,
    isFavorite: Boolean,
    exp: Int,
    onToggleTodo: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCardClick: () -> Unit = {}
) {
    val style = thought.style()
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            ThoughtCardHeader(
                style = style,
                createdAt = thought.createdAt,
                isPrivate = thought.isPrivate,
                isTodo = thought.isTodo,
                dueDate = thought.dueDate,
                onEdit = onEdit,
                onDelete = onDelete
            )
            Spacer(modifier = Modifier.height(10.dp))
            ThoughtCardContent(
                content = thought.content,
                isTodo = thought.isTodo,
                isDone = thought.isDone
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ThoughtCardActions(
                contactName = contactName,
                contactAvatar = contactAvatar,
                isFavorite = isFavorite,
                exp = exp,
                isTodo = thought.isTodo,
                isDone = thought.isDone,
                onToggleFavorite = onToggleFavorite,
                onToggleTodo = onToggleTodo
            )
        }
    }
}

@Composable
private fun ThoughtCardHeader(
    style: ThoughtStyle,
    createdAt: Long,
    isPrivate: Boolean,
    isTodo: Boolean,
    dueDate: Long?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = style.bg,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    style.icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = style.color
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                style.label,
                fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            ThoughtCardMeta(createdAt, isPrivate, isTodo, dueDate)
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Default.Edit,
                contentDescription = "编辑",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "删除",
                modifier = Modifier.size(16.dp),
                tint = SignalCoral.copy(alpha = motion.alphaHalf)
            )
        }
    }
}

@Composable
private fun ThoughtCardMeta(
    createdAt: Long,
    isPrivate: Boolean,
    isTodo: Boolean,
    dueDate: Long?
) {
    val motion = LocalMotionToken.current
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
            Box(
                modifier = Modifier
                    .size(3.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                Icons.Default.Lock,
                contentDescription = "私密",
                modifier = Modifier.size(10.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
            )
        }
        if (isTodo) {
            dueDate?.let { d ->
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outline)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "截止 ${DateUtils.formatMonthDayChinese(d)}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp, // Phase3-Custom: 硬编码字号（= typography.label 档位值，语义未收编）
                    color = SignalGreen
                )
            }
        }
    }
}

@Composable
private fun ThoughtCardContent(
    content: String,
    isTodo: Boolean,
    isDone: Boolean
) {
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    // 用 TextLayoutResult 检测实际截断，替代基于字符数的误判
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        content,
        style = MaterialTheme.typography.bodyMedium,
        color = if (isTodo && isDone) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        lineHeight = 24.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { layoutResult = it }
    )
    if (layoutResult?.hasVisualOverflow == true) {
        Text(
            "查看详情",
            fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
            fontFamily = FontFamily.Monospace,
            color = SignalAmber,
            fontWeight = typography.weightMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun ThoughtCardActions(
    contactName: String?,
    contactAvatar: String?,
    isFavorite: Boolean,
    exp: Int,
    isTodo: Boolean,
    isDone: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleTodo: () -> Unit
) {
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (contactName != null) {
            ContactNameChip(
                name = contactName,
                avatar = contactAvatar,
                avatarSize = 18
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
            Icon(
                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isFavorite) "取消收藏" else "收藏",
                tint = if (isFavorite) SignalCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
        if (isTodo) {
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onToggleTodo, modifier = Modifier.size(32.dp)) {
                Icon(
                    if (isDone) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = if (isDone) "已完成" else "待办",
                    tint = if (isDone) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Surface(
            shape = RoundedCornerShape(6.dp), // Phase3-Custom: 6dp EXP 徽章小圆角
            color = SignalAmber.copy(alpha = motion.alphaFaint)
        ) {
            Text(
                "+$exp EXP",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                fontWeight = typography.weightSemiBold,
                color = SignalAmber,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
