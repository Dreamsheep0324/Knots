@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.gifts

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.GiftType
import com.tang.prm.domain.usecase.GiftRecord
import com.tang.prm.ui.animation.primitives.rememberContinuousRotation
import com.tang.prm.ui.components.TapeReel
import com.tang.prm.ui.theme.*
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils


// ═══════════════════════════════════════════════════════════════
//  MODERN DETAIL CONTENT — 简洁现代化内容
// ═══════════════════════════════════════════════════════════════
@Composable
internal fun ModernDetailContent(
    gift: GiftRecord,
    giftTypeData: GiftType,
    modifier: Modifier = Modifier,
    onPhotoClick: (android.net.Uri) -> Unit
) {
    val dateFormat: (Long) -> String = { DateUtils.formatYearMonthDayDot(it) }
    val scrollState = rememberScrollState()

    val reelRotation by rememberContinuousRotation(cycleDuration = 10000)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // ═══════════════════════════════════════════════════════
        //  1. 主卡片（卷轴 + 名称 + 标签）
        // ═══════════════════════════════════════════════════════
        MainInfoCard(
            gift = gift,
            giftTypeData = giftTypeData,
            reelRotation = reelRotation
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ═══════════════════════════════════════════════════════
        //  2. 详细信息卡片
        // ═══════════════════════════════════════════════════════
        DetailInfoCard(gift = gift, giftTypeData = giftTypeData, dateFormat = dateFormat)

        Spacer(modifier = Modifier.height(16.dp))

        // ═══════════════════════════════════════════════════════
        //  3. 备注卡片
        // ═══════════════════════════════════════════════════════
        gift.description?.let { desc ->
            MemoCard(description = desc)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // ═══════════════════════════════════════════════════════
        //  4. 照片卡片
        // ═══════════════════════════════════════════════════════
        val photoUris = gift.gift.photos.map { android.net.Uri.parse(it) }
        if (photoUris.isNotEmpty()) {
            PhotosCard(photos = photoUris, onPhotoClick = onPhotoClick)
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ── 主信息卡片（卷轴 + 名称）──
@Composable
internal fun MainInfoCard(
    gift: GiftRecord,
    giftTypeData: GiftType,
    reelRotation: Float
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.xl,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.nav
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // ── 卷轴区 ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.paddingCard)
                    .clip(shapes.entryBg)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(borders.medium, TapeWindow, shapes.entryBg)
                    .padding(vertical = 20.dp, horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 左卷轴
                    TapeReel(color = giftTypeData.toStyle().color, rotation = reelRotation, size = 72.dp)

                    // 中间磁头
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(24.dp)
                                .clip(shapes.xs)
                                .background(TapeWindow)
                        .border(borders.thin, TapeGearColor, shapes.xs),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (gift.isSent) "REC" else "PLAY",
                                fontFamily = FontFamily.Monospace,
                                fontSize = Dimens.fontSizeMicro,
                                fontWeight = typography.weightBold,
                                color = if (gift.isSent) SignalCoral else SignalGreen
                            )
                        }
                    }

                    // 右卷轴
                    TapeReel(color = giftTypeData.toStyle().color, rotation = reelRotation + 180f, size = 72.dp)
                }
            }

            // ── 名称 + 标签 ──
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                // 标签行
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val motion = LocalMotionToken.current
                    Box(
                        modifier = Modifier
                            .clip(shapes.xs)
                            .background(if (gift.isSent) SignalAmber.copy(alpha = motion.alphaSubtle) else SignalGreen.copy(alpha = motion.alphaSubtle))
                            .border(borders.hairline, if (gift.isSent) SignalAmber.copy(alpha = 0.4f) else SignalGreen.copy(alpha = 0.4f), shapes.xs)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            if (gift.isSent) AppStrings.Gift.Common.SIDE_A_SENT else AppStrings.Gift.Common.SIDE_B_RECEIVED,
                            fontSize = Dimens.fontSizeCaption,
                            fontWeight = typography.weightBold,
                            color = if (gift.isSent) SignalAmber else SignalGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        giftTypeData.displayName,
                        fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                        color = giftTypeData.toStyle().color,
                        fontWeight = typography.weightMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 礼物名称
                Text(
                    text = gift.giftName,
                    fontSize = 24.sp, // Phase3-Custom: 硬编码字号（= typography.h2 档位值，语义未收编）
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 32.sp
                )
            }
        }
    }
}

// ── 详细信息卡片 ──
@Composable
internal fun DetailInfoCard(
    gift: GiftRecord,
    giftTypeData: GiftType,
    dateFormat: (Long) -> String
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.card
    ) {
        Column(modifier = Modifier.padding(Dimens.paddingCard)) {
            Text(
                AppStrings.Gift.Detail.INFO_TITLE,
                fontSize = Dimens.fontSizeSubtitle,
                fontWeight = typography.weightMedium,
                color = TextGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // 信息行
            DetailRow(label = AppStrings.Gift.Detail.CONTACT_LABEL, value = gift.contactName)
            DetailRow(label = AppStrings.Gift.Detail.DATE_LABEL, value = dateFormat(gift.date))
            DetailRow(label = AppStrings.Gift.Detail.CATEGORY_LABEL, value = giftTypeData.displayName)
            gift.occasion?.let { DetailRow(label = AppStrings.Gift.Detail.OCCASION_LABEL, value = it) }
            gift.location?.let { DetailRow(label = AppStrings.Gift.Detail.LOCATION_LABEL, value = it) }
        }
    }
}

// ── 备注卡片 ──
@Composable
internal fun MemoCard(description: String) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.xl,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.nav
    ) {
        Column(modifier = Modifier.padding(Dimens.paddingCard)) {
            Text(
                AppStrings.Gift.Detail.MEMO_TITLE,
                fontSize = Dimens.fontSizeSubtitle,
                fontWeight = typography.weightMedium,
                color = TextGray,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = description,
                fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
                color = OnSurface,
                lineHeight = 24.sp
            )
        }
    }
}

// ── 照片卡片 ──
@Composable
internal fun PhotosCard(
    photos: List<android.net.Uri>,
    onPhotoClick: (android.net.Uri) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.card
    ) {
        Column(modifier = Modifier.padding(Dimens.paddingCard)) {
            Text(
                AppStrings.Gift.Detail.PHOTOS_TITLE_TEMPLATE.format(photos.size),
                fontSize = Dimens.fontSizeSubtitle,
                fontWeight = typography.weightMedium,
                color = TextGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(photos, key = { it }) { photoUri ->
                    AsyncImage(
                        model = photoUri,
                        contentDescription = AppStrings.Gift.Detail.PHOTO_CONTENT_DESC,
                        modifier = Modifier
                            .size(90.dp)
                            .clip(shapes.sm)
                            .clickable { onPhotoClick(photoUri) },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

// ── 信息行（标签: 值）──
@Composable
internal fun DetailRow(label: String, value: String) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            color = TextGray,
            modifier = Modifier.width(72.dp)
        )
        Text(
            text = ":",
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            color = TextGray,
            modifier = Modifier.width(12.dp)
        )
        Text(
            text = value,
            fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
            fontWeight = typography.weightMedium,
            color = OnSurface
        )
    }
}

// ── 详情页卷轴：已迁移至 core/ui/components/TapeReel.kt（Q-4 修复）──

// ═══════════════════════════════════════════════════════════════
//  PHOTO VIEWER DIALOG — 照片查看弹窗
// ═══════════════════════════════════════════════════════════════
@Composable
internal fun PhotoViewerDialog(
    photoUri: android.net.Uri,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.5f, 4f)
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                }
        ) {
            AsyncImage(
                model = photoUri,
                contentDescription = AppStrings.Gift.Detail.PHOTO_VIEWER_OPEN,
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

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Dimens.paddingCard)
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = LocalMotionToken.current.alphaHalf), CircleShape)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = AppStrings.Gift.Detail.PHOTO_VIEWER_CLOSE,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        IconButton(onClick = { scale = (scale - 0.5f).coerceAtLeast(0.5f); offsetX = 0f; offsetY = 0f }) {
                            Icon(Icons.Default.ZoomOut, contentDescription = AppStrings.Gift.Detail.PHOTO_VIEWER_ZOOM_OUT, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        IconButton(onClick = { scale = (scale + 0.5f).coerceAtMost(4f); offsetX = 0f; offsetY = 0f }) {
                            Icon(Icons.Default.ZoomIn, contentDescription = AppStrings.Gift.Detail.PHOTO_VIEWER_ZOOM_IN, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }
}
