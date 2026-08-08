package com.tang.prm.feature.events

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.FavoriteGold
import com.tang.prm.ui.theme.InsightPink
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.getEmotionIcon
import com.tang.prm.ui.theme.getWeatherIcon
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

/** 事件创建者显示名（单用户日记应用，创建者固定为"我"）。 */
private const val EVENT_AUTHOR_NAME = "我"

@Composable
internal fun RemarkSection(remarks: String, onEdit: () -> Unit) {
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(InsightPink.copy(alpha = motion.alphaFaint)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = InsightPink, modifier = Modifier.size(14.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "个人感悟",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = typography.weightBold
                )
            }
            TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "编辑",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(remarks, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 22.sp)
    }
}

@Composable
internal fun EventHeader(event: Event) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val shapes = LocalShapeToken.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = EVENT_AUTHOR_NAME,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = typography.weightBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = DateUtils.formatRelativeTime(event.time),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        if (event.type != EventType.OTHER || event.customTypeName != null) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaFaint),
                shape = shapes.md
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text(
                        text = event.typeDisplayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = typography.weightSemiBold
                    )
                }
            }
        }
    }
}

@Composable
internal fun EventMainContent(event: Event) {
    val description = event.description
    if (description != null && description.isNotBlank()) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 22.sp
        )
    }
}

@Composable
internal fun PolaroidPhotosRow(
    photos: List<String>,
    onPhotoClick: (Int) -> Unit
) {
    when (photos.size) {
        1 -> {
            PolaroidPhoto(
                photoUri = photos[0],
                rotation = 0f,
                photoSize = PhotoSize.LARGE,
                onClick = { onPhotoClick(0) }
            )
        }
        2 -> {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                photos.forEachIndexed { index, photo ->
                    PolaroidPhoto(
                        photoUri = photo,
                        rotation = if (index == 0) -1f else 1f,
                        photoSize = PhotoSize.MEDIUM,
                        modifier = Modifier.weight(1f),
                        onClick = { onPhotoClick(index) }
                    )
                }
            }
        }
        else -> {
            val rows = photos.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEachIndexed { rowIndex, row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEachIndexed { indexInRow, photo ->
                            val globalIndex = rowIndex * 3 + indexInRow
                            PolaroidPhoto(
                                photoUri = photo,
                                rotation = if (indexInRow == 0) -1f else if (indexInRow == 2) 1f else 0f,
                                photoSize = PhotoSize.SMALL,
                                modifier = Modifier.weight(1f),
                                onClick = { onPhotoClick(globalIndex) }
                            )
                        }
                        if (row.size < 3) {
                            repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

internal enum class PhotoSize(val imageHeight: Dp, val paddingValues: PaddingValues, val cornerRadius: Dp) {
    LARGE(200.dp, PaddingValues(6.dp, 6.dp, 6.dp, 16.dp), 4.dp),
    MEDIUM(160.dp, PaddingValues(5.dp, 5.dp, 5.dp, 14.dp), 4.dp),
    SMALL(120.dp, PaddingValues(4.dp, 4.dp, 4.dp, 12.dp), 3.dp)
}

@Composable
internal fun PolaroidPhoto(
    photoUri: String,
    rotation: Float,
    photoSize: PhotoSize,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    PolaroidCard(
        rotation = rotation,
        modifier = modifier.clickable(onClick = onClick),
        shadowElevation = 2.dp // Phase3-Custom: 2dp 非标准阴影档位（card=3, raised=6）
    ) {
        Column(modifier = Modifier.padding(photoSize.paddingValues)) {
            AsyncImage(
                model = photoUri,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(photoSize.imageHeight)
                    .clip(RoundedCornerShape(photoSize.cornerRadius)), // Phase3-Skip: 动态 cornerRadius（PhotoSize 枚举）
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
internal fun ParticipantsSection(
    participants: List<com.tang.prm.domain.model.Contact>,
    onParticipantClick: (com.tang.prm.domain.model.Contact) -> Unit
) {
    val typography = LocalTypographyToken.current
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.People,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = participants.joinToString("、") { it.name } + " 等${participants.size}人参与",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = typography.weightMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(participants.take(9), key = { it.id }) { participant ->
                ParticipantAvatar(participant = participant, onClick = { onParticipantClick(participant) })
            }
        }
    }
}

@Composable
internal fun ParticipantAvatar(
    participant: com.tang.prm.domain.model.Contact,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(48.dp)) {
        AvatarOrInitial(
            avatarUrl = participant.avatar,
            name = participant.name,
            modifier = Modifier.size(40.dp).clickable(onClick = onClick),
            initialColor = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = participant.name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun StatsRow(event: Event, modifier: Modifier = Modifier) {
    val motion = LocalMotionToken.current
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = DateUtils.formatDateTime(event.time),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            event.location?.let { location ->
                if (location.isNotBlank()) {
                    MetaTag(
                        icon = Icons.Default.LocationOn,
                        text = location,
                        bgColor = SignalSky.copy(alpha = motion.alphaFaint),
                        textColor = SignalSky
                    )
                }
            }

            event.weather?.let { weather ->
                if (weather.isNotBlank()) {
                    val wColor = resolveWeatherColor(weather)
                    val wIcon = getWeatherIcon(weather)
                    MetaTag(
                        icon = wIcon,
                        text = weather,
                        bgColor = wColor.copy(alpha = motion.alphaFaint),
                        textColor = wColor
                    )
                }
            }

            event.emotion?.let { emotion ->
                if (emotion.isNotBlank()) {
                    val eColor = resolveEmotionColor(emotion)
                    val eIcon = getEmotionIcon(emotion)
                    MetaTag(
                        icon = eIcon,
                        text = emotion,
                        bgColor = eColor.copy(alpha = motion.alphaFaint),
                        textColor = eColor
                    )
                }
            }
        }
    }
}

@Composable
internal fun InteractionRow(
    isFavorite: Boolean = false,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onFavoriteClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        InteractionButton(icon = Icons.Default.ChatBubbleOutline, text = "评论", onClick = onCommentClick)
        InteractionButton(icon = Icons.Default.Repeat, text = "转发", onClick = onShareClick)
        InteractionButton(icon = Icons.Default.FavoriteBorder, text = "喜欢", onClick = {})
        InteractionButton(
            icon = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            text = "收藏",
            onClick = onFavoriteClick,
            tint = if (isFavorite) FavoriteGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
        InteractionButton(icon = Icons.Default.Share, text = "分享", onClick = onShareClick)
    }
}

@Composable
internal fun InteractionButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
) {
    Column(
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = tint, fontSize = Dimens.fontSizeMicro)
    }
}

/**
 * 事件未找到或已被删除时的错误兜底界面。
 * 参照 feature/people 的 ContactNotFoundState 风格。
 */
@Composable
internal fun EventNotFoundState(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Event,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = "未找到该事件",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "可能已被删除或加载失败",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onBack) {
                Text("返回")
            }
        }
    }
}
