package com.tang.prm.feature.chat.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.feature.chat.DialogueLineInput
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.DeleteRed
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * [DialogueInputCard] 的回调集合 — 集中传递避免 LongParameterList（#10）。
 */
internal data class DialogueInputActions(
    val onAddMyLine: () -> Unit,
    val onAddTheirLine: () -> Unit,
    val onUpdateLine: (Long, String) -> Unit,
    val onRemoveLineImage: (Long, String?) -> Unit,
    val onRequestImage: (Long) -> Unit,
    val onToggleSpeaker: (Long) -> Unit,
    val onRemoveLine: (Long) -> Unit,
    val onMoveLine: (Long, Int) -> Unit
)

/**
 * [DialogueLineEditor] 的状态集合 — 数据部分集中传递。
 */
internal data class DialogueLineEditorState(
    val line: DialogueLineInput,
    val contactName: String,
    val contactAvatar: String?,
    val isFirst: Boolean,
    val isLast: Boolean
)

/**
 * [DialogueLineEditor] 的回调集合。
 */
internal data class DialogueLineEditorActions(
    val onUpdate: (String) -> Unit,
    val onRemoveImage: () -> Unit,
    val onRequestImage: () -> Unit,
    val onToggleSpeaker: () -> Unit,
    val onRemove: () -> Unit,
    val onMoveUp: () -> Unit,
    val onMoveDown: () -> Unit
)

@Composable
internal fun DialogueInputCard(
    dialogueLines: List<DialogueLineInput>,
    contactName: String,
    contactAvatar: String?,
    actions: DialogueInputActions,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    AppCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(Dimens.paddingCard)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Phase3-Custom: 2dp 装饰条非标准圆角档位（hairline=0.5, thin=1）
                Box(
                    modifier = Modifier.width(3.dp).height(16.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
                )
                // Phase3-Custom: 2.dp 非标准圆角档位
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    Icons.Default.TheaterComedy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "对话剧本",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                if (dialogueLines.isNotEmpty()) {
                    Text(
                        "${dialogueLines.size}条",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (dialogueLines.isEmpty()) {
                EmptyDialogueHint()
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    dialogueLines.forEachIndexed { index, line ->
                        DialogueLineEditor(
                            state = DialogueLineEditorState(
                                line = line,
                                contactName = contactName,
                                contactAvatar = contactAvatar,
                                isFirst = index == 0,
                                isLast = index == dialogueLines.size - 1
                            ),
                            actions = DialogueLineEditorActions(
                                onUpdate = { actions.onUpdateLine(line.id, it) },
                                onRemoveImage = { actions.onRemoveLineImage(line.id, null) },
                                onRequestImage = { actions.onRequestImage(line.id) },
                                onToggleSpeaker = { actions.onToggleSpeaker(line.id) },
                                onRemove = { actions.onRemoveLine(line.id) },
                                onMoveUp = { actions.onMoveLine(line.id, -1) },
                                onMoveDown = { actions.onMoveLine(line.id, 1) }
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = actions.onAddTheirLine,
                    modifier = Modifier.weight(1f),
                    shape = shapes.md,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                    border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    // Phase3-Custom: 13sp 非标准字号档位（bodySmall=14, caption=12）
                    Text("${contactName}说了", fontSize = 13.sp) // Phase3-Custom: 13sp 非标准字号档位
                }

                Button(
                    onClick = actions.onAddMyLine,
                    modifier = Modifier.weight(1f),
                    shape = shapes.md,
                    // accentColor 直接使用 primary（#25 简化：删除原 MyBubbleColor 别名）
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    // Phase3-Custom: 13sp 非标准字号档位（bodySmall=14, caption=12）
                    Text("我说了", fontSize = 13.sp, color = Color.White) // Phase3-Custom: 13sp 非标准字号档位
                }
            }
        }
    }
}

@Composable
internal fun EmptyDialogueHint() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.AutoMirrored.Filled.Chat,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            "还没有对话内容",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "点击下方按钮添加对话",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
internal fun DialogueLineEditor(
    state: DialogueLineEditorState,
    actions: DialogueLineEditorActions
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    // 直接访问 state 字段而非解构，避免 DestructuringDeclarationWithTooManyEntries（默认阈值 3）
    val line = state.line
    val contactName = state.contactName
    val contactAvatar = state.contactAvatar
    val isFirst = state.isFirst
    val isLast = state.isLast
    val bubbleBg = if (line.isMe) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    // accentColor 统一为 primary（#25 简化：原 MyBubbleColor 即 primary，无需分支）
    val accentColor = MaterialTheme.colorScheme.primary
    val speakerLabel = if (line.isMe) "我" else contactName

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (line.isMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            if (!line.isMe) {
                ContactAvatar(avatar = contactAvatar, name = contactName, size = 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = if (line.isMe) Alignment.End else Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        speakerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = typography.weightSemiBold,
                        fontSize = Dimens.fontSizeCaption
                    )
                    Icon(
                        Icons.Default.SwapHoriz,
                        contentDescription = "切换说话人",
                        modifier = Modifier
                            .size(14.dp)
                            .clickable(onClick = actions.onToggleSpeaker),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    // Phase3-Custom: 非对称气泡形状（14dp 主圆角 + 4dp 指向角）
                    shape = if (line.isMe) {
                        RoundedCornerShape(
                            topStart = 14.dp, topEnd = 4.dp, // Phase3-Custom: 非对称气泡指向角
                            bottomStart = 14.dp, bottomEnd = 14.dp // Phase3-Custom
                        )
                    } else {
                        RoundedCornerShape(
                            topStart = 4.dp, topEnd = 14.dp, // Phase3-Custom: 非对称气泡指向角
                            bottomStart = 14.dp, bottomEnd = 14.dp // Phase3-Custom
                        )
                    },
                    color = bubbleBg
                ) {
                    Column {
                        if (line.imageUri != null) {
                            Box(modifier = Modifier.padding(8.dp)) {
                                AsyncImage(
                                    model = line.imageUri,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .heightIn(max = 200.dp)
                                        .clip(shapes.entryBg),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                        .background(Color.Black.copy(alpha = 0.4f), shapes.full)
                                        .clickable { actions.onRemoveImage() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "删除图片",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = line.content,
                            onValueChange = actions.onUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            placeholder = {
                                Text(
                                    if (line.isMe) "我说了什么..." else "${contactName}说了什么...",
                                    color = if (line.isMe) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = motion.alphaHalf)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                                    },
                                    fontSize = Dimens.fontSizeBody
                                )
                            },
                            shape = shapes.md,
                            minLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = accentColor.copy(alpha = 0.3f),
                                unfocusedContainerColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = if (line.isMe) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                // Phase3-Custom: 20sp 非标准行高
                                lineHeight = 20.sp
                            ),
                            trailingIcon = {
                                if (line.imageUri == null) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(26.dp)
                                            .background(accentColor.copy(alpha = motion.alphaFaint), shapes.full)
                                            .clickable { actions.onRequestImage() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Image,
                                            contentDescription = "添加图片",
                                            tint = accentColor.copy(alpha = motion.alphaHalf),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }

            if (line.isMe) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shapes.full),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = if (line.isMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val offsetModifier = if (!line.isMe) Modifier.padding(start = 36.dp) else Modifier.padding(end = 36.dp)

            Row(offsetModifier, horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!isFirst) {
                    IconButton(onClick = actions.onMoveUp, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Default.KeyboardArrowUp,
                            contentDescription = "上移",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (!isLast) {
                    IconButton(onClick = actions.onMoveDown, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "下移",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                IconButton(onClick = actions.onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "删除",
                        tint = DeleteRed.copy(alpha = motion.alphaVisible),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
