package com.tang.prm.feature.chat.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.IntimacyTier
import com.tang.prm.domain.usecase.ConversationItem
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.chat.ChatDetailUiState
import com.tang.prm.ui.theme.FavoriteGold
import com.tang.prm.ui.theme.intimacyColorFor

/**
 * 右栏：角色信息 — 展示联系人详情与对话统计
 */
@Composable
internal fun CharacterPane(
    uiState: ChatDetailUiState,
    conversations: List<ConversationItem>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface
    ) {
        val event = uiState.data.event
        val contact = event?.participants?.firstOrNull()
        val intimacyColor = contact?.let { intimacyColorFor(it.intimacyScore) }
            ?: MaterialTheme.colorScheme.onSurfaceVariant
        val intimacyTier = contact?.let { IntimacyTier.of(it.intimacyScore) }

        Column(modifier = Modifier.fillMaxSize().padding(ChatTabletDimens.PanePadding)) {
            if (contact == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "无角色信息",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                return@Surface
            }

            // ── 顶部：双层画框头像 ──
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(intimacyColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(108.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, intimacyColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (contact.avatar != null) {
                            AsyncImage(
                                model = contact.avatar,
                                contentDescription = contact.name,
                                modifier = Modifier.fillMaxSize().padding(4.dp),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = contact.name.firstOrNull()?.toString() ?: "?",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Serif,
                                color = intimacyColor
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = contact.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.onSurface
                )

                contact.relationship?.takeIf { it.isNotBlank() }?.let { rel ->
                    Text(
                        text = rel,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (intimacyTier != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { i ->
                            val filled = i < intimacyTier.stars
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) intimacyColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    )
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .background(intimacyColor.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(intimacyColor, CircleShape)
                        )
                        Text(
                            text = "${intimacyTier.cardRarity} · ${intimacyTier.label}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = intimacyColor
                        )
                    }
                }
            }

            // ── 章节标题色条 ──
            SectionDivider("CONVERSATION STATS · 对话统计")

            // ── 统计项 ──
            val contactConversations = remember(conversations, contact.id) {
                conversations.filter { it.contactId == contact.id }
            }
            CharacterStatRow(label = "对话总数", value = "${contactConversations.size}", unit = "段")
            CharacterStatRow(
                label = "最近对话",
                value = event?.let { DateUtils.formatShortDate(it.time) } ?: "—",
                unit = ""
            )
            CharacterStatRow(label = "关系亲密度", value = "${contact.intimacyScore}", unit = "/ 100")
            CharacterStatRow(
                label = "收藏状态",
                value = if (uiState.data.isFavorite) "已收藏" else "未收藏",
                valueColor = if (uiState.data.isFavorite) {
                    FavoriteGold
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                unit = ""
            )

            // ── 其他信息 ──
            if (contact.phone?.isNotBlank() == true ||
                contact.email?.isNotBlank() == true ||
                contact.address?.isNotBlank() == true
            ) {
                SectionDivider("CONTACT · 联系方式")
                contact.phone?.takeIf { it.isNotBlank() }?.let {
                    ContactInfoRow(icon = Icons.Default.Phone, label = "电话", value = it)
                }
                contact.email?.takeIf { it.isNotBlank() }?.let {
                    ContactInfoRow(icon = Icons.Default.Email, label = "邮箱", value = it)
                }
                contact.address?.takeIf { it.isNotBlank() }?.let {
                    ContactInfoRow(icon = Icons.Default.LocationOn, label = "地址", value = it)
                }
            }
        }
    }
}

@Composable
private fun SectionDivider(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 12.dp)
                .background(MaterialTheme.colorScheme.primary)
        )
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 2.sp
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun CharacterStatRow(
    label: String,
    value: String,
    unit: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = valueColor
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = " $unit",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 2.dp, bottom = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun ContactInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}
