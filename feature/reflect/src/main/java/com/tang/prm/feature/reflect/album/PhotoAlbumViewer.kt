package com.tang.prm.feature.reflect.album

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.tang.prm.domain.model.AlbumPhoto
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.theme.FavoriteGold

/** 照片查看器手势缩放范围与平移阈值 */
private const val MIN_SCALE = 1f
private const val MAX_SCALE = 4f
private const val PAN_THRESHOLD = 1.01f

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SwipeablePhotoViewerDialog(
    photos: List<AlbumPhoto>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onToggleFavorite: (AlbumPhoto) -> Unit,
    favoritePhotoIds: Set<Long>
) {
    val pagerState = rememberPagerState(initialPage = initialIndex) { photos.size }
    val dateFormat: (Long) -> String = { DateUtils.formatYearMonthDayChineseFull(it) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            // 查看器含双指缩放、长按收藏等手势，禁用点击外部关闭以防误触
            dismissOnClickOutside = false
        )
    ) {
        PhotoViewerOverlay(
            photos = photos,
            pagerState = pagerState,
            dateFormat = dateFormat,
            favoritePhotoIds = favoritePhotoIds,
            onToggleFavorite = onToggleFavorite,
            onDismiss = onDismiss
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoViewerOverlay(
    photos: List<AlbumPhoto>,
    pagerState: PagerState,
    dateFormat: (Long) -> String,
    favoritePhotoIds: Set<Long>,
    onToggleFavorite: (AlbumPhoto) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
    ) {
        HorizontalPager(state = pagerState) { page ->
            PhotoViewerPage(
                photo = photos[page],
                dateFormat = dateFormat,
                currentPage = pagerState.currentPage,
                totalPages = photos.size
            )
        }
        PhotoViewerInfoBar(
            currentPhoto = photos[pagerState.currentPage],
            favoritePhotoIds = favoritePhotoIds,
            onToggleFavorite = onToggleFavorite,
            onDismiss = onDismiss,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
private fun PhotoViewerInfoBar(
    currentPhoto: AlbumPhoto,
    favoritePhotoIds: Set<Long>,
    onToggleFavorite: (AlbumPhoto) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = LocalSpacingToken.current
    val currentIsFavorite = favoritePhotoIds.contains(currentPhoto.stableId)
    Row(
        modifier = modifier.padding(spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = { onToggleFavorite(currentPhoto) },
            modifier = Modifier
                .size(44.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(
                if (currentIsFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = "收藏",
                tint = if (currentIsFavorite) FavoriteGold else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(44.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Default.Close, contentDescription = "关闭", tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoViewerPage(
    photo: AlbumPhoto,
    dateFormat: (Long) -> String,
    currentPage: Int,
    totalPages: Int
) {
    var scale by remember(photo.id) { mutableFloatStateOf(1f) }
    var offsetX by remember(photo.id) { mutableFloatStateOf(0f) }
    var offsetY by remember(photo.id) { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(photo.id) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(MIN_SCALE, MAX_SCALE)
                    scale = newScale
                    if (newScale > PAN_THRESHOLD) {
                        offsetX += pan.x
                        offsetY += pan.y
                    } else {
                        offsetX = 0f
                        offsetY = 0f
                    }
                }
            }
    ) {
        AsyncImage(
            model = photo.uri,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                ),
            contentScale = ContentScale.Fit
        )
        PhotoViewerPageInfo(
            photo = photo,
            dateFormat = dateFormat,
            currentPage = currentPage,
            totalPages = totalPages,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

@Composable
private fun PhotoViewerPageInfo(
    photo: AlbumPhoto,
    dateFormat: (Long) -> String,
    currentPage: Int,
    totalPages: Int,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    Column(modifier = modifier.padding(20.dp)) {
        if (photo.allContactNames.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                photo.allContactNames.zip(photo.allContactAvatars).forEach { (name, avatar) ->
                    ContactAvatar(avatar = avatar, name = name, size = 22.dp)
                }
                Text(
                    text = photo.allContactNames.joinToString("、"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = typography.weightMedium
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        Text(
            text = photo.sourceTitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        PhotoViewerMetaRow(photo = photo, dateFormat = dateFormat)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${currentPage + 1} / $totalPages",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun PhotoViewerMetaRow(
    photo: AlbumPhoto,
    dateFormat: (Long) -> String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Default.AccessTime,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = dateFormat(photo.date),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
        photo.location?.let { location ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.Place, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                Text(
                    text = location,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}
