package com.tang.prm.feature.graph.graph.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.graph.graph.GraphTokens
import com.tang.prm.feature.graph.graph.SelectedEventInfo
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.getEventTypeStyle
import com.tang.prm.ui.theme.resolveEventAccentColor
import com.tang.prm.ui.theme.resolveEventIcon
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 选中事件节点的底部信息卡。
 *
 * 视觉设计（清透卡片风格）：
 * - 白色卡片背景 + 左侧类型色条 + 轻阴影
 * - 头部：图标徽章 + 标题 + 类型胶囊/时间/地点 + 关闭按钮
 * - 内容区：描述摘要 + 照片缩略图 + 参与者标签
 * - 底部：描边查看详情按钮
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventInfoCard(
    info: SelectedEventInfo?,
    eventTypes: List<CustomType> = emptyList(),
    onNavigateDetail: (Long) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = info != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        if (info == null) return@AnimatedVisibility
        val shapes = LocalShapeToken.current
        val elevations = LocalElevationToken.current
        val eventStyle = getEventTypeStyle(info.type)
        val typeColor = resolveEventAccentColor(info.type, info.customTypeName, eventTypes)
        val lightColor = eventStyle.lightColor
        val eventIcon = resolveEventIcon(info.type, info.customTypeName, info.title, eventTypes)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            // Phase3-Custom: 22dp 非标准档位
            shape = RoundedCornerShape(22.dp), // Phase3-Custom: 22.dp 非标准圆角档位
            color = Color.White,
            // Phase3-Rounded: 10dp→dialog(12dp) 就近映射
            shadowElevation = elevations.dialog,
            tonalElevation = 0.dp
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // 左侧类型色条
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .background(typeColor.copy(alpha = 0.8f))
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    EventInfoHeader(
                        info = info,
                        eventIcon = eventIcon,
                        typeColor = typeColor,
                        lightColor = lightColor,
                        onDismiss = onDismiss
                    )
                    EventDescriptionSection(description = info.description)
                    EventPhotoGrid(photos = info.photos)
                    EventParticipantsSection(participants = info.participants)
                    EventInfoActions(
                        typeColor = typeColor,
                        onNavigateDetail = { onNavigateDetail(info.eventId) }
                    )
                }
            }
        }
    }
}

/**
 * 头部：事件图标徽章 + 标题 + 类型胶囊/时间/地点 + 关闭按钮。
 */
@Composable
private fun EventInfoHeader(
    info: SelectedEventInfo,
    eventIcon: androidx.compose.ui.graphics.vector.ImageVector,
    typeColor: Color,
    lightColor: Color,
    onDismiss: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 事件类型图标徽章（轻色背景 + 彩色图标）
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(shapes.full)
                .background(lightColor.copy(alpha = 0.4f))
                .border(borders.thin, typeColor.copy(alpha = 0.2f), shapes.full),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = eventIcon,
                contentDescription = null,
                tint = typeColor,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = info.title,
                fontSize = Dimens.fontSizeTitle,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TypeCapsule(
                    text = info.type.displayName,
                    color = typeColor
                )
                MetaInfo(
                    icon = Icons.Default.CalendarMonth,
                    text = DateUtils.formatMonthDayWeekday(info.time)
                )
            }
            if (!info.location.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                MetaInfo(
                    icon = Icons.Default.LocationOn,
                    text = info.location
                )
            }
        }

        // 关闭按钮
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(shapes.full)
                .background(GraphTokens.CardSurface)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "关闭",
                tint = TextGray,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

/**
 * 描述摘要：浅灰卡片展示事件描述（仅当 description 非空时显示）。
 */
@Composable
private fun EventDescriptionSection(description: String?) {
    if (description.isNullOrBlank()) return
    val shapes = LocalShapeToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(shapes.md)
            .background(GraphTokens.CardBackground)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = description,
            // Phase3-Custom: 13sp 非标准档位
            fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 19.sp
        )
    }
}

/**
 * 照片缩略图行：最多展示 [MAX_PHOTOS] 张，超出显示 "+N"。
 */
@Composable
private fun EventPhotoGrid(photos: List<String>) {
    if (photos.isEmpty()) return
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        photos.take(MAX_PHOTOS).forEach { uri ->
            AsyncImage(
                model = uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(58.dp)
                    .clip(shapes.entryBg)
                    .background(GraphTokens.CardSurface)
            )
        }
        if (photos.size > MAX_PHOTOS) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(shapes.entryBg)
                    .background(GraphTokens.CardSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+${photos.size - MAX_PHOTOS}",
                    // Phase3-Custom: 13sp 非标准档位
                    fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                    fontWeight = typography.weightSemiBold,
                    color = TextGray
                )
            }
        }
    }
}

/**
 * 参与者标签：人员图标 + FlowRow 展示参与者 chip。
 */
@Composable
private fun EventParticipantsSection(participants: List<String>) {
    if (participants.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.People,
            contentDescription = null,
            tint = TextGray.copy(alpha = 0.7f),
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            participants.forEach { name ->
                ParticipantChip(name = name)
            }
        }
    }
}

/**
 * 底部：查看详情按钮（描边样式）。
 */
@Composable
private fun EventInfoActions(
    typeColor: Color,
    onNavigateDetail: () -> Unit
) {
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            // Phase3-Custom: percentage
            .clip(RoundedCornerShape(50)) // Phase3-Custom: 50 非标准圆角档位
            .background(Color.White)
            .border(borders.thin, typeColor.copy(alpha = 0.4f), RoundedCornerShape(50)) // Phase3-Custom: 50 非标准圆角档位
            .clickable(onClick = onNavigateDetail)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "查看事件详情",
                fontSize = Dimens.fontSizeBody,
                fontWeight = typography.weightSemiBold,
                color = typeColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = typeColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** 照片缩略图上限（超出显示 "+N"）。 */
private const val MAX_PHOTOS = 4

@Composable
private fun TypeCapsule(
    text: String,
    color: Color
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            // Phase3-Custom: percentage
            .clip(RoundedCornerShape(50)) // Phase3-Custom: 50 非标准圆角档位
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(shapes.full)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = Dimens.fontSizeCaption,
            fontWeight = typography.weightMedium,
            color = color
        )
    }
}

@Composable
private fun MetaInfo(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextGray.copy(alpha = 0.7f),
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            fontSize = Dimens.fontSizeCaption,
            color = TextGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ParticipantChip(name: String) {
    Text(
        text = name,
        fontSize = Dimens.fontSizeCaption,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        modifier = Modifier
            // Phase3-Custom: percentage
            .clip(RoundedCornerShape(50)) // Phase3-Custom: 50 非标准圆角档位
            .background(GraphTokens.CardSurface)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
