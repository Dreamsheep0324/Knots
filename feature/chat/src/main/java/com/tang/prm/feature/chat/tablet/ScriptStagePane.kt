package com.tang.prm.feature.chat.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.feature.chat.ChatDetailUiState
import com.tang.prm.feature.chat.components.DialogueBubble
import com.tang.prm.feature.chat.components.EventMetaTags
import com.tang.prm.feature.chat.components.defaultDialogueBubbleStyle
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.FavoriteGold
import com.tang.prm.ui.theme.intimacyColorFor
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 中央栏：剧本舞台 — 展示对话详情与对话气泡
 */
@Composable
internal fun ScriptStagePane(
    uiState: ChatDetailUiState,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.background
    ) {
        val event = uiState.data.event
        if (event != null) {
            val contact = event.participants?.firstOrNull()
            val intimacyColor = contact?.let { intimacyColorFor(it.intimacyScore) }
                ?: MaterialTheme.colorScheme.onSurfaceVariant
            val dialogueInputs = uiState.data.dialogueLines

            Column(
                modifier = Modifier.fillMaxSize().padding(ChatTabletDimens.StagePadding)
            ) {
                // ── 顶部：剧本头 ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONVERSATION · 对话剧本",
                            fontSize = Dimens.fontSizeCaption,
                            fontWeight = typography.weightBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 4.sp
                        )
                        // Phase3-Custom: 36sp 非标准字号（h1=28sp 不够大）
                        Text(
                            text = event.title ?: "与${contact?.name ?: "对方"}的对话",
                            fontSize = 36.sp, // Phase3-Custom: 36sp 非标准字号档位
                            fontWeight = FontWeight.Black, // Phase3-Custom: Black 字重少数派
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        // 日期 + 天气 + 情绪 元数据组合（N7 抽取共享组件 EventMetaTags）
                        EventMetaTags(
                            event = event,
                            modifier = Modifier.padding(top = 12.dp),
                            iconSize = 14.dp,
                            spacing = 4.dp,
                            tagSpacing = 16.dp,
                            fontSize = Dimens.fontSizeSubtitle
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionButton(icon = Icons.Default.Edit, contentDescription = "编辑", onClick = onEdit)
                        ActionButton(
                            icon = if (uiState.data.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "收藏",
                            onClick = onToggleFavorite,
                            tint = if (uiState.data.isFavorite) {
                                FavoriteGold
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        ActionButton(
                            icon = Icons.Default.Delete,
                            contentDescription = "删除",
                            onClick = onDelete,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(top = 24.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // ── 中间：剧本对话区 ──
                if (dialogueInputs.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).padding(top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(dialogueInputs, key = { it.id }) { line ->
                            // 平板剧本风格：固定图片高度 + 14dp 气泡圆角 + 15sp 字号
                            DialogueBubble(
                                speaker = if (line.isMe) "我" else (contact?.name ?: "对方"),
                                isMe = line.isMe,
                                avatar = if (line.isMe) null else contact?.avatar,
                                content = line.content,
                                imageUri = line.imageUri,
                                style = defaultDialogueBubbleStyle(isMe = line.isMe, accentColor = intimacyColor).copy(
                                    bubbleShape = tabletBubbleShape(line.isMe),
                                    bubbleColor = MaterialTheme.colorScheme.surfaceVariant,
                                    speakerLabelColor = if (line.isMe) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        intimacyColor
                                    },
                                    contentFontSize = ChatTabletDimens.BubbleContentFontSize,
                                    imageMaxHeight = ChatTabletDimens.BubbleImageHeight,
                                    useFixedImageHeight = true,
                                    avatarSize = ChatTabletDimens.BubbleAvatarSize,
                                    spacing = 12.dp
                                )
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                // ── 底部：备注 ──
                event.remarks?.takeIf { it.isNotBlank() }?.let { remarks ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        shape = shapes.entryBg,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        tonalElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp, 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 3.dp, height = 14.dp)
                                        .background(intimacyColor)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "备注",
                                    fontSize = Dimens.fontSizeSubtitle,
                                    fontWeight = typography.weightBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 2.sp
                                )
                            }
                            Text(
                                text = remarks,
                                fontSize = Dimens.fontSizeBody,
                                color = MaterialTheme.colorScheme.onSurface,
                                // Phase3-Custom: 22sp 非标准行高
                                lineHeight = 22.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        } else if (uiState.data.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    strokeWidth = 3.dp
                )
            }
        }
    }
}

@Composable
internal fun ActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    Box(
        modifier = Modifier
            .size(ChatTabletDimens.ActionButtonSize)
            .background(MaterialTheme.colorScheme.surface, shapes.md)
            .border(borders.thin, MaterialTheme.colorScheme.outlineVariant, shapes.md)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(ChatTabletDimens.ActionButtonIconSize)
        )
    }
}

// Phase3-Custom: 平板非对称气泡形状（14dp 主圆角 + 4dp 指向角）
private fun tabletBubbleShape(isMe: Boolean): RoundedCornerShape =
    if (isMe) {
        RoundedCornerShape(
            topStart = ChatTabletDimens.BubbleCornerRadius,
            topEnd = 4.dp, // Phase3-Custom: 非对称气泡指向角
            bottomStart = ChatTabletDimens.BubbleCornerRadius,
            bottomEnd = ChatTabletDimens.BubbleCornerRadius
        )
    } else {
        RoundedCornerShape(
            topStart = 4.dp, // Phase3-Custom: 非对称气泡指向角
            topEnd = ChatTabletDimens.BubbleCornerRadius,
            bottomStart = ChatTabletDimens.BubbleCornerRadius,
            bottomEnd = ChatTabletDimens.BubbleCornerRadius
        )
    }
