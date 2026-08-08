package com.tang.prm.feature.events.tablet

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.events.resolveEventAccentColor
import com.tang.prm.feature.events.typeDisplayName
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.getEmotionIcon
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * 平板事件详情 - Hero 区（左侧 56%）。
 *
 * 包含背景（照片墙/渐变兜底）、顶部操作栏（返回/编辑/删除）、底部内容（标签/标题/描述/缩略图/时间）。
 * 从 EventDetailTabletScreen.kt 拆分而来（PR3 #4）。
 */
@Composable
internal fun TabletHeroLeft(
    event: Event,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPhotoClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = resolveEventAccentColor(event)
    val photos = event.photos
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { photos.size })
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = modifier.background(MaterialTheme.colorScheme.surface)) {
        HeroBackground(
            photos = photos,
            accentColor = accentColor,
            pagerState = pagerState,
            onPhotoClick = onPhotoClick
        )
        HeroTopActionBar(
            onBack = onBack,
            onEdit = onEdit,
            onDelete = onDelete
        )
        HeroBottomContent(
            event = event,
            accentColor = accentColor,
            photos = photos,
            pagerState = pagerState,
            coroutineScope = coroutineScope,
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(32.dp)
        )
    }
}

/**
 * Hero 区背景：有照片时为可滑动图片 + 渐变遮罩；无照片时为强调色渐变兜底。
 */
@Composable
private fun HeroBackground(
    photos: List<String>,
    accentColor: Color,
    pagerState: PagerState,
    onPhotoClick: (Int) -> Unit
) {
    if (photos.isNotEmpty()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            AsyncImage(
                model = photos[page],
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onPhotoClick(page) },
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.3f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.5f),
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(accentColor, accentColor.copy(alpha = 0.7f))
                    )
                )
        )
    }
}

/**
 * Hero 区顶部操作栏：返回 / 编辑 / 删除。
 */
@Composable
private fun HeroTopActionBar(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeroIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, onClick = onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeroIconButton(icon = Icons.Default.Edit, onClick = onEdit)
            HeroIconButton(icon = Icons.Default.Delete, onClick = onDelete, tint = Color.White)
        }
    }
}

/**
 * Hero 区底部内容：标签、标题、描述、照片缩略图、时间信息。
 */
@Composable
private fun HeroBottomContent(
    event: Event,
    accentColor: Color,
    photos: List<String>,
    pagerState: PagerState,
    coroutineScope: CoroutineScope,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroTypeBadge(event = event, accentColor = accentColor)
            event.emotion?.let { emotion ->
                if (emotion.isNotBlank()) {
                    HeroEmotionBadge(emotion = emotion)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = event.title,
            fontSize = 30.sp, // Phase3-Custom: 30sp 非标准字号档位（Hero 大标题）
            fontWeight = FontWeight.ExtraBold, // Phase3-Custom: ExtraBold 非标准字重档位
            color = Color.White,
            lineHeight = 38.sp
        )

        event.description?.let { desc ->
            if (desc.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = desc,
                    fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
                    color = Color.White.copy(alpha = 0.88f),
                    lineHeight = 26.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (photos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            HeroPhotoThumbnails(
                photos = photos,
                pagerState = pagerState,
                coroutineScope = coroutineScope
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroTimeItem(icon = Icons.Default.CalendarToday, text = DateUtils.formatMonthDayWeekday(event.time))
            HeroTimeItem(icon = Icons.Default.Schedule, text = DateUtils.formatTime(event.time))
            event.location?.let { loc ->
                if (loc.isNotBlank()) {
                    HeroTimeItem(icon = Icons.Default.Place, text = loc)
                }
            }
        }
    }
}

/**
 * Hero 区底部照片缩略图行 + 页码指示器。
 */
@Composable
private fun HeroPhotoThumbnails(
    photos: List<String>,
    pagerState: PagerState,
    coroutineScope: CoroutineScope
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(photos.size, key = { photos[it] }) { index ->
                val isSelected = pagerState.currentPage == index
                val shapes = LocalShapeToken.current
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(shapes.entryBg)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(
                            width = if (isSelected) 2.dp else 0.dp, // Phase3-Custom: 2dp 非标准边框档位（动态条件）
                            color = Color.White,
                            shape = shapes.entryBg
                        )
                        .clickable {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                ) {
                    AsyncImage(
                        model = photos[index],
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                    }
                }
            }
        }
        if (photos.size > 1) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "${pagerState.currentPage + 1}/${photos.size}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = Dimens.fontSizeSubtitle,
                fontWeight = typography.weightSemiBold
            )
        }
    }
}

@Composable
private fun HeroIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = Color.White
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp)) // Phase3-Custom: 14dp 非标准圆角档位
            .background(Color.White.copy(alpha = 0.15f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun HeroTypeBadge(event: Event, accentColor: Color) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp)) // Phase3-Custom: 22dp 非标准圆角档位
            .background(Color.White.copy(alpha = 0.2f))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(accentColor, CircleShape)
        )
        Text(
            text = event.typeDisplayName,
            color = Color.White,
            fontSize = Dimens.fontSizeBody,
            fontWeight = typography.weightSemiBold
        )
    }
}

@Composable
private fun HeroEmotionBadge(emotion: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp)) // Phase3-Custom: 22dp 非标准圆角档位
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val eIcon = getEmotionIcon(emotion)
        if (eIcon != null) {
            Icon(eIcon, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
        }
        Text(
            text = emotion,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
        )
    }
}

@Composable
private fun HeroTimeItem(icon: ImageVector, text: String) {
    val shapes = LocalShapeToken.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(shapes.sm)
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
        }
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
