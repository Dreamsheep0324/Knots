package com.tang.prm.feature.events.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.events.AvatarOrInitial
import com.tang.prm.feature.events.resolveWeatherColor
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.FavoriteGold
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.getWeatherIcon
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 平板事件详情 - 右侧信息侧栏（44%）。
 *
 * 包含顶部标题区、可滚动内容（时间/地点天气/参与者/感悟）、底部交互栏（评论/转发/收藏/分享）。
 * 从 EventDetailTabletScreen.kt 拆分而来（PR3 #4）。
 */
@Composable
internal fun TabletInfoRight(
    event: Event,
    isFavorite: Boolean,
    onRemarkEdit: () -> Unit,
    onShareClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onParticipantClick: (Contact) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        InfoSidebarHeader(event = event)
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
            modifier = Modifier.padding(horizontal = 28.dp)
        )
        InfoSidebarScrollContent(
            event = event,
            onRemarkEdit = onRemarkEdit,
            onParticipantClick = onParticipantClick,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp)
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        InfoSidebarBottomBar(
            isFavorite = isFavorite,
            onRemarkEdit = onRemarkEdit,
            onShareClick = onShareClick,
            onFavoriteClick = onFavoriteClick
        )
    }
}

/**
 * 侧栏顶部标题区：事件详情 + 创建时间。
 */
@Composable
private fun InfoSidebarHeader(event: Event) {
    val typography = LocalTypographyToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 20.dp)
    ) {
        Text(
            text = "事件详情",
            fontSize = typography.h4.fontSize,
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${DateUtils.formatRelativeTime(event.createdAt)}创建",
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 侧栏可滚动内容区：时间、地点与天气、参与者、个人感悟。
 */
@Composable
private fun InfoSidebarScrollContent(
    event: Event,
    onRemarkEdit: () -> Unit,
    onParticipantClick: (Contact) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        InfoSection(label = "时间", barColor = SignalGreen) {
            TimeCard(event = event)
        }

        val hasLocation = !event.location.isNullOrBlank()
        val hasWeather = !event.weather.isNullOrBlank()
        if (hasLocation || hasWeather) {
            InfoSection(label = "地点与天气", barColor = SignalSky) {
                LocationWeatherRow(
                    event = event,
                    hasLocation = hasLocation,
                    hasWeather = hasWeather
                )
            }
        }

        if (event.participants.isNotEmpty()) {
            InfoSection(
                label = "参与者",
                barColor = SignalPurple,
                count = "${event.participants.size}人"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    event.participants.take(8).forEach { participant ->
                        ParticipantAvatarItem(
                            participant = participant,
                            onClick = { onParticipantClick(participant) }
                        )
                    }
                }
            }
        }

        val remarks = event.remarks
        if (!remarks.isNullOrBlank()) {
            InfoSection(label = "个人感悟", barColor = SignalAmber) {
                RemarkCard(remarks = remarks, onEdit = onRemarkEdit)
            }
        } else {
            InfoSection(label = "个人感悟", barColor = SignalAmber) {
                AddRemarkCard(onAdd = onRemarkEdit)
            }
        }
    }
}

/**
 * 地点与天气行：根据事件数据展示地点和天气网格项。
 */
@Composable
private fun LocationWeatherRow(
    event: Event,
    hasLocation: Boolean,
    hasWeather: Boolean
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val location = event.location
        if (hasLocation && location != null) {
            InfoGridItem(
                icon = Icons.Default.LocationOn,
                iconBg = SignalSky.copy(alpha = 0.1f),
                text = location,
                subText = "地点",
                iconTint = SignalSky,
                modifier = Modifier.weight(1f)
            )
        }
        val weather = event.weather
        if (hasWeather && weather != null) {
            val wColor = resolveWeatherColor(weather)
            val wIcon = getWeatherIcon(weather) ?: Icons.Default.WbSunny
            InfoGridItem(
                icon = wIcon,
                iconBg = wColor.copy(alpha = 0.1f),
                text = weather,
                subText = "天气",
                iconTint = wColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * 侧栏底部交互栏：评论 / 转发 / 收藏 / 分享。
 */
@Composable
private fun InfoSidebarBottomBar(
    isFavorite: Boolean,
    onRemarkEdit: () -> Unit,
    onShareClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        InteractionButtonItem(
            icon = Icons.Default.ChatBubbleOutline,
            label = "评论",
            onClick = onRemarkEdit
        )
        InteractionButtonItem(
            icon = Icons.Default.Repeat,
            label = "转发",
            onClick = onShareClick
        )
        InteractionButtonItem(
            icon = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            label = if (isFavorite) "已收藏" else "收藏",
            onClick = onFavoriteClick,
            tint = if (isFavorite) FavoriteGold else MaterialTheme.colorScheme.onSurfaceVariant
        )
        InteractionButtonItem(
            icon = Icons.Default.Share,
            label = "分享",
            onClick = onShareClick
        )
    }
}

@Composable
private fun InfoSection(
    label: String,
    barColor: Color,
    count: String? = null,
    content: @Composable () -> Unit
) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val shapes = LocalShapeToken.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 非标准圆角档位
                    .background(barColor)
            )
            Text(
                text = label,
                fontSize = Dimens.fontSizeSubtitle,
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.5.sp
            )
            if (count != null) {
                Text(
                    text = count,
                    fontSize = Dimens.fontSizeCaption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
                    modifier = Modifier
                        .clip(shapes.entryBg)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        content()
    }
}

@Composable
private fun TimeCard(event: Event) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp, 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(shapes.md)
                .background(SignalGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(
                text = DateUtils.formatDateTime(event.time),
                fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = DateUtils.formatRelativeTime(event.time),
                    fontSize = Dimens.fontSizeSubtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                event.endTime?.let { endTime ->
                    if (endTime > event.time) {
                        Dot()
                        Text(
                            text = "持续 ${DateUtils.formatDuration(event.time, endTime)}",
                            fontSize = Dimens.fontSizeSubtitle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Dot() {
    Box(
        modifier = Modifier
            .size(3.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
    )
}

@Composable
private fun InfoGridItem(
    icon: ImageVector,
    iconBg: Color,
    text: String,
    subText: String,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp)) // Phase3-Custom: 14dp 非标准圆角档位
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp, 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(shapes.entryBg)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        }
        Column {
            Text(
                text = text,
                fontSize = Dimens.fontSizeBody,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subText,
                fontSize = Dimens.fontSizeCaption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ParticipantAvatarItem(participant: Contact, onClick: () -> Unit) {
    val motion = LocalMotionToken.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(52.dp).clickable(onClick = onClick)
    ) {
        AvatarOrInitial(
            avatarUrl = participant.avatar,
            name = participant.name,
            modifier = Modifier.size(46.dp),
            bgColor = SignalPurple.copy(alpha = motion.alphaFaint),
            initialColor = SignalPurple,
            initialFontSize = 17.sp // Phase3-Custom: 17sp 非标准字号档位
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = participant.name,
            fontSize = Dimens.fontSizeCaption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RemarkCard(remarks: String, onEdit: () -> Unit) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(20.dp, 22.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SignalAmber, modifier = Modifier.size(14.dp))
                Text(
                    text = "感悟",
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.5.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = remarks,
                fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 26.sp,
                fontStyle = FontStyle.Italic
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.clickable(onClick = onEdit),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "编辑感悟",
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightSemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddRemarkCard(onAdd: () -> Unit) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onAdd)
            .padding(20.dp, 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "添加感悟",
                fontSize = Dimens.fontSizeBody,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InteractionButtonItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Column(
        modifier = Modifier
            .clip(shapes.md)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontSize = Dimens.fontSizeSubtitle,
            color = tint,
            fontWeight = if (tint == FavoriteGold) typography.weightSemiBold else typography.weightRegular
        )
    }
}
