@file:Suppress("MatchingDeclarationName")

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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 对话气泡共享组件 — 统一 "对方/我" 两种气泡的结构实现（DRY）。
 *
 * 平板 [com.tang.prm.feature.chat.ChatTabletScreen] 与手机
 * [com.tang.prm.feature.chat.ChatDetailComponents] 共用此组件，
 * 视觉差异通过 [style] 参数注入；默认值由 [defaultDialogueBubbleStyle] 提供（手机端自适应风格）。
 *
 * @param style 气泡样式配置。useFixedImageHeight=true 时图片使用固定高度（平板剧本风格），
 *             false 时使用 heightIn(max)（手机自适应）
 */
internal data class DialogueBubbleStyle(
    val bubbleShape: RoundedCornerShape,
    val bubbleColor: Color,
    val speakerLabelColor: Color,
    val speakerLabelStyle: TextStyle,
    val speakerLabelSize: TextUnit,
    val contentFontSize: TextUnit,
    val imageMaxHeight: Dp,
    val useFixedImageHeight: Boolean,
    val avatarSize: Dp,
    val avatarBg: Color,
    val avatarTint: Color,
    val spacing: Dp
)

/**
 * 构建默认气泡样式（手机端自适应风格）。
 */
@Composable
internal fun defaultDialogueBubbleStyle(
    isMe: Boolean,
    accentColor: Color
): DialogueBubbleStyle = DialogueBubbleStyle(
    // Phase3-Custom: 默认非对称气泡形状（手机端指向头像角的小圆角）
    bubbleShape = defaultBubbleShape(isMe),
    bubbleColor = MaterialTheme.colorScheme.surfaceVariant,
    speakerLabelColor = accentColor,
    speakerLabelStyle = MaterialTheme.typography.labelSmall,
    speakerLabelSize = Dimens.fontSizeCaption,
    contentFontSize = MaterialTheme.typography.bodyMedium.fontSize,
    imageMaxHeight = 180.dp,
    useFixedImageHeight = false,
    avatarSize = 36.dp,
    avatarBg = MaterialTheme.colorScheme.surfaceVariant,
    avatarTint = MaterialTheme.colorScheme.onSurfaceVariant,
    spacing = 10.dp
)

@Composable
internal fun DialogueBubble(
    speaker: String,
    isMe: Boolean,
    avatar: String?,
    content: String,
    imageUri: String?,
    modifier: Modifier = Modifier,
    style: DialogueBubbleStyle
) {
    val rowArrangement = if (isMe) Arrangement.End else Arrangement.spacedBy(style.spacing)
    Row(
        modifier = if (isMe) modifier.fillMaxWidth() else modifier,
        horizontalArrangement = rowArrangement
    ) {
        if (isMe) {
            // Me 气泡内容（需在 RowScope 内使用 weight）
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                SpeakerLabel(speaker, style.speakerLabelColor, style.speakerLabelStyle, style.speakerLabelSize)
                Spacer(Modifier.height(4.dp))
                BubbleSurface(
                    content = content,
                    imageUri = imageUri,
                    bubbleShape = style.bubbleShape,
                    bubbleColor = style.bubbleColor,
                    contentFontSize = style.contentFontSize,
                    imageMaxHeight = style.imageMaxHeight,
                    useFixedImageHeight = style.useFixedImageHeight
                )
            }
            Spacer(Modifier.width(style.spacing))
            MeAvatar(style.avatarSize, style.avatarBg, style.avatarTint)
        } else {
            ContactAvatar(avatar = avatar, name = speaker, size = style.avatarSize)
            // Their 气泡内容（需在 RowScope 内使用 weight）
            Column(modifier = Modifier.weight(1f)) {
                SpeakerLabel(speaker, style.speakerLabelColor, style.speakerLabelStyle, style.speakerLabelSize)
                Spacer(Modifier.height(4.dp))
                BubbleSurface(
                    content = content,
                    imageUri = imageUri,
                    bubbleShape = style.bubbleShape,
                    bubbleColor = style.bubbleColor,
                    contentFontSize = style.contentFontSize,
                    imageMaxHeight = style.imageMaxHeight,
                    useFixedImageHeight = style.useFixedImageHeight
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
    val shapes = LocalShapeToken.current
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
                    modifier = imageModifier.clip(shapes.entryBg),
                    contentScale = ContentScale.Crop
                )
            }
            if (content.isNotBlank()) {
                Text(
                    text = content,
                    fontSize = contentFontSize,
                    color = MaterialTheme.colorScheme.onSurface,
                    // Phase3-Custom: 22sp 非标准行高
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
    val typography = LocalTypographyToken.current
    Text(
        text = speaker,
        style = style,
        color = color,
        fontWeight = typography.weightSemiBold,
        fontSize = fontSize
    )
}

@Composable
private fun MeAvatar(size: Dp, bg: Color, tint: Color) {
    val shapes = LocalShapeToken.current
    Box(
        modifier = Modifier
            .size(size)
            .background(bg, shapes.full),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Person, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

private fun defaultBubbleShape(isMe: Boolean): RoundedCornerShape =
    if (isMe) {
        RoundedCornerShape(
            topStart = 16.dp, topEnd = 4.dp, // Phase3-Custom: 非对称气泡指向角
            bottomStart = 16.dp, bottomEnd = 16.dp // Phase3-Custom
        )
    } else {
        RoundedCornerShape(
            topStart = 4.dp, topEnd = 16.dp, // Phase3-Custom: 非对称气泡指向角
            bottomStart = 16.dp, bottomEnd = 16.dp // Phase3-Custom
        )
    }
