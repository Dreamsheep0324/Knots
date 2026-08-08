@file:OptIn(ExperimentalMaterial3Api::class)
@file:Suppress("MatchingDeclarationName")

package com.tang.prm.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Event
import com.tang.prm.feature.chat.components.DialogueBubble
import com.tang.prm.feature.chat.components.MetaTag
import com.tang.prm.feature.chat.components.defaultDialogueBubbleStyle
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SemanticBlueBg
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

internal data class DialogueLine(
    val speaker: String,
    val content: String,
    val isMe: Boolean,
    val imageUri: String? = null
)

@Composable
internal fun ScriptHeader(event: Event, contact: Contact?, intimacyColor: Color) {
    val typography = LocalTypographyToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.paddingCard),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(avatar = contact?.avatar, name = contact?.name ?: "对话", size = 48.dp)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact?.name ?: com.tang.prm.domain.model.EventType.CONVERSATION.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    contact?.relationship?.let { relationship ->
                        Surface(
                            // Phase3-Custom: 6dp 非标准圆角档位（xs=4, sm=8）
                            shape = RoundedCornerShape(6.dp), // Phase3-Custom: 6.dp 非标准圆角档位
                            color = intimacyColor.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = relationship,
                                style = MaterialTheme.typography.labelSmall,
                                color = intimacyColor,
                                fontWeight = typography.weightSemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = Dimens.fontSizeCaption
                            )
                        }
                    }

                    // 复用共享 MetaTag 替代 3 段重复的 Row+Icon+Text 结构（N7）
                    MetaTag(
                        icon = Icons.Default.CalendarToday,
                        text = DateUtils.formatMonthDayTimeChineseFull(event.time),
                        iconSize = 11.dp,
                        spacing = 3.dp,
                        fontSize = Dimens.fontSizeCaption
                    )

                    event.weather?.takeIf { it.isNotBlank() }?.let { weather ->
                        MetaTag(
                            icon = Icons.Default.WbSunny,
                            text = weather,
                            iconSize = 11.dp,
                            spacing = 3.dp,
                            fontSize = Dimens.fontSizeCaption
                        )
                    }

                    event.emotion?.takeIf { it.isNotBlank() }?.let { emotion ->
                        MetaTag(
                            icon = Icons.Default.EmojiEmotions,
                            text = emotion,
                            iconSize = 11.dp,
                            spacing = 3.dp,
                            fontSize = Dimens.fontSizeCaption
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DialogueScriptCard(
    dialogues: List<DialogueLine>,
    contactAvatar: String?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    AppCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(accentColor.copy(alpha = 0.1f), shapes.full),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "对话内容",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${dialogues.size}条",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = Dimens.fontSizeCaption
                )
            }

            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.surfaceVariant)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(dialogues.size, key = { index -> "$index" }) { index ->
                    val line = dialogues[index]
                    if (line.isMe) {
                        MyDialogueLine(
                            content = line.content,
                            imageUri = line.imageUri
                        )
                    } else {
                        TheirDialogueLine(
                            name = line.speaker,
                            avatar = contactAvatar,
                            content = line.content,
                            imageUri = line.imageUri,
                            accentColor = accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TheirDialogueLine(
    name: String,
    avatar: String?,
    content: String,
    imageUri: String?,
    accentColor: Color
) {
    // 手机端对话气泡 — 委托共享组件，仅注入手机端视觉参数
    DialogueBubble(
        speaker = name,
        isMe = false,
        avatar = avatar,
        content = content,
        imageUri = imageUri,
        // Phase3-Custom: 非对称气泡形状（对方气泡右上角小圆角指向头像）
        style = defaultDialogueBubbleStyle(isMe = false, accentColor = accentColor).copy(
            bubbleShape = RoundedCornerShape(
                topStart = 4.dp, topEnd = 16.dp, // Phase3-Custom: 非对称气泡指向角
                bottomStart = 16.dp, bottomEnd = 16.dp // Phase3-Custom
            )
        )
    )
}

@Composable
internal fun MyDialogueLine(content: String, imageUri: String?) {
    // 手机端对话气泡 — 委托共享组件，使用 SemanticBlueBg 作为气泡背景色（与平板 surfaceVariant 区分）。
    // accentColor 直接使用 MaterialTheme.colorScheme.primary（#25 简化：删除原 MyBubbleColor 别名）。
    DialogueBubble(
        speaker = "我",
        isMe = true,
        avatar = null,
        content = content,
        imageUri = imageUri,
        // Phase3-Custom: 非对称气泡形状（我方气泡左上角小圆角指向头像）
        style = defaultDialogueBubbleStyle(isMe = true, accentColor = MaterialTheme.colorScheme.primary).copy(
            bubbleShape = RoundedCornerShape(
                topStart = 16.dp, topEnd = 4.dp, // Phase3-Custom: 非对称气泡指向角
                bottomStart = 16.dp, bottomEnd = 16.dp // Phase3-Custom
            ),
            bubbleColor = SemanticBlueBg,
            speakerLabelColor = MaterialTheme.colorScheme.primary,
            avatarBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            avatarTint = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
internal fun RemarksCard(remarks: String, accentColor: Color) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(Dimens.paddingCard)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(accentColor.copy(alpha = 0.1f), shapes.full),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "备注",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = remarks,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 24.sp
            )
        }
    }
}
