package com.tang.prm.feature.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.ui.components.ContactAvatar

/**
 * 对话气泡共享组件 — 统一 "对方/我" 两种气泡的结构实现（DRY）。
 *
 * 平板 [com.tang.prm.feature.chat.ChatTabletScreen] 与手机
 * [com.tang.prm.feature.chat.ChatDetailComponents] 共用此组件，
 * 视觉差异通过 [bubbleShape]/[bubbleColor]/[speakerLabelColor] 等参数注入。
 *
 * @param useFixedImageHeight true 时图片使用固定高度（平板剧本风格），false 时使用 heightIn(max)（手机自适应）
 */
@Composable
internal fun DialogueBubble(
    speaker: String,
    isMe: Boolean,
    avatar: String?,
    content: String,
    imageUri: String?,
    accentColor: Color,
    modifier: Modifier = Modifier,
    bubbleShape: RoundedCornerShape = defaultBubbleShape(isMe),
    bubbleColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    // 默认值是简单的恒等映射：调用方按需在 isMe=true 时显式传入 onSurfaceVariant（N5 简化）
    speakerLabelColor: Color = accentColor,
    speakerLabelStyle: TextStyle = MaterialTheme.typography.labelSmall,
    speakerLabelSize: TextUnit = 11.sp,
    contentFontSize: TextUnit = MaterialTheme.typography.bodyMedium.fontSize,
    imageMaxHeight: Dp = 180.dp,
    useFixedImageHeight: Boolean = false,
    avatarSize: Dp = 36.dp,
    avatarBg: Color = MaterialTheme.colorScheme.surfaceVariant,
    avatarTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    spacing: Dp = 10.dp
) {
    val rowArrangement = if (isMe) Arrangement.End else Arrangement.spacedBy(spacing)
    Row(
        modifier = if (isMe) modifier.fillMaxWidth() else modifier,
        horizontalArrangement = rowArrangement
    ) {
        if (isMe) {
            // Me 气泡内容（需在 RowScope 内使用 weight）
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                SpeakerLabel(speaker, speakerLabelColor, speakerLabelStyle, speakerLabelSize)
                Spacer(Modifier.height(4.dp))
                BubbleSurface(
                    content = content,
                    imageUri = imageUri,
                    bubbleShape = bubbleShape,
                    bubbleColor = bubbleColor,
                    contentFontSize = contentFontSize,
                    imageMaxHeight = imageMaxHeight,
                    useFixedImageHeight = useFixedImageHeight
                )
            }
            Spacer(Modifier.width(spacing))
            MeAvatar(avatarSize, avatarBg, avatarTint)
        } else {
            ContactAvatar(avatar = avatar, name = speaker, size = avatarSize)
            // Their 气泡内容（需在 RowScope 内使用 weight）
            Column(modifier = Modifier.weight(1f)) {
                SpeakerLabel(speaker, speakerLabelColor, speakerLabelStyle, speakerLabelSize)
                Spacer(Modifier.height(4.dp))
                BubbleSurface(
                    content = content,
                    imageUri = imageUri,
                    bubbleShape = bubbleShape,
                    bubbleColor = bubbleColor,
                    contentFontSize = contentFontSize,
                    imageMaxHeight = imageMaxHeight,
                    useFixedImageHeight = useFixedImageHeight
                )
            }
        }
    }
}

@Composable
private fun BubbleSurface(
    content: String,
    imageUri: String?,
    bubbleShape: RoundedCornerShape,
    bubbleColor: Color,
    contentFontSize: TextUnit,
    imageMaxHeight: Dp,
    useFixedImageHeight: Boolean
) {
    Surface(shape = bubbleShape, color = bubbleColor) {
        Column {
            if (imageUri != null) {
                val imageModifier = if (useFixedImageHeight) {
                    Modifier.fillMaxWidth(0.7f).height(imageMaxHeight).padding(8.dp)
                } else {
                    Modifier
                        .fillMaxWidth(0.7f)
                        .heightIn(max = imageMaxHeight)
                        .padding(start = 8.dp, top = 8.dp, end = 8.dp)
                }
                AsyncImage(
                    model = imageUri,
                    contentDescription = null,
                    modifier = imageModifier.clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            if (content.isNotBlank()) {
                Text(
                    text = content,
                    fontSize = contentFontSize,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            } else if (imageUri != null) {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SpeakerLabel(speaker: String, color: Color, style: TextStyle, fontSize: TextUnit) {
    Text(
        text = speaker,
        style = style,
        color = color,
        fontWeight = FontWeight.SemiBold,
        fontSize = fontSize
    )
}

@Composable
private fun MeAvatar(size: Dp, bg: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(size)
            .background(bg, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Person, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

private fun defaultBubbleShape(isMe: Boolean): RoundedCornerShape =
    if (isMe) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    }
