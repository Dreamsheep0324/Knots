package com.tang.prm.ui.components.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import kotlin.random.Random

/**
 * 统一的图片展示槽位
 *
 * @param mode 展示模式
 * @param photoUri 图片 URI/路径
 * @param onRemove 删除回调，null 则不显示删除按钮
 * @param onClick 点击回调，null 则不可点击
 */
@Composable
fun PhotoSlot(
    mode: PhotoSlotMode,
    photoUri: String,
    onRemove: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    when (mode) {
        PhotoSlotMode.AVATAR -> AvatarPhotoSlot(photoUri, onClick)
        PhotoSlotMode.THUMBNAIL -> ThumbnailPhotoSlot(photoUri, onRemove, onClick)
        PhotoSlotMode.POLAROID -> PolaroidPhotoSlot(photoUri, onRemove, onClick)
    }
}

/**
 * 统一的图片添加按钮
 *
 * @param mode 展示模式
 * @param label 按钮文字
 * @param onClick 点击回调
 */
@Composable
fun PhotoAddSlot(
    mode: PhotoSlotMode,
    label: String = "添加照片",
    onClick: () -> Unit
) {
    when (mode) {
        PhotoSlotMode.AVATAR -> AvatarAddSlot(label, onClick)
        PhotoSlotMode.THUMBNAIL -> ThumbnailAddSlot(label, onClick)
        PhotoSlotMode.POLAROID -> PolaroidAddSlot(label, onClick)
    }
}

/**
 * 统一的图片选择区域
 *
 * 自动处理空状态/已有照片的展示，支持 LazyRow 横向滚动。
 *
 * @param photos 已选照片路径列表
 * @param mode 展示模式
 * @param maxCount 最大数量
 * @param onAdd 添加回调
 * @param onRemove 删除回调（参数为索引）
 * @param onPhotoClick 照片点击回调（参数为索引）
 */
@Composable
fun PhotoSelectionArea(
    photos: List<String>,
    mode: PhotoSlotMode,
    maxCount: Int = Int.MAX_VALUE,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    onPhotoClick: ((Int) -> Unit)? = null
) {
    if (photos.isEmpty()) {
        PhotoAddSlot(
            mode = mode,
            label = when (mode) {
                PhotoSlotMode.AVATAR -> "点击上传头像"
                PhotoSlotMode.THUMBNAIL -> "添加照片"
                PhotoSlotMode.POLAROID -> "添加照片"
            },
            onClick = onAdd
        )
    } else {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // QUAL-2 修复：key 混入索引——重复路径会让纯 URI key 抛"Key was already used"崩溃
            //（备份恢复/同步场景可产生重复引用；删除回调本就以 index 为参数，位置是语义一部分）
            itemsIndexed(photos, key = { index, photo -> "$index-$photo" }) { index, photo ->
                PhotoSlot(
                    mode = mode,
                    photoUri = photo,
                    onRemove = { onRemove(index) },
                    onClick = { onPhotoClick?.invoke(index) }
                )
            }
            if (photos.size < maxCount) {
                item {
                    PhotoAddSlot(mode = mode, onClick = onAdd)
                }
            }
        }
    }
}

// --- 内部实现 ---

@Composable
private fun AvatarPhotoSlot(photoUri: String, onClick: (() -> Unit)?) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(photoUri)
                .crossfade(true)
                .build(),
            contentDescription = "头像",
            modifier = Modifier.size(100.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun AvatarAddSlot(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.AddAPhoto,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ThumbnailPhotoSlot(photoUri: String, onRemove: (() -> Unit)?, onClick: (() -> Unit)?) {
    val shapes = LocalShapeToken.current
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(shapes.xs)
            .background(MaterialTheme.colorScheme.surfaceVariant, shapes.xs)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(photoUri)
                .crossfade(true)
                .build(),
            contentDescription = "照片",
            modifier = Modifier.size(80.dp).clip(shapes.xs),
            contentScale = ContentScale.Crop
        )
        if (onRemove != null) {
            PhotoRemoveButton(
                onRemove = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .padding(2.dp)
            )
        }
    }
}

@Composable
private fun ThumbnailAddSlot(label: String, onClick: () -> Unit) {
    val shapes = LocalShapeToken.current
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(shapes.xs)
            .background(MaterialTheme.colorScheme.surfaceVariant, shapes.xs)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.AddPhotoAlternate,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PolaroidPhotoSlot(photoUri: String, onRemove: (() -> Unit)?, onClick: (() -> Unit)?) {
    val rotation = remember(photoUri) { Random.nextFloat() * 6f - 3f }

    Box(
        modifier = Modifier
            .width(80.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp)) // Phase3-Custom: 4dp 拍立得小圆角
                .background(MaterialTheme.colorScheme.surface)
                .rotate(rotation),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(photoUri)
                    .crossfade(true)
                    .build(),
                contentDescription = "照片",
                modifier = Modifier
                    .size(72.dp)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(2.dp)), // Phase3-Custom: 2dp 照片小圆角
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(3.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        RoundedCornerShape(1.dp) // Phase3-Custom: 1dp 拍立得底部条圆角
                    )
            )
        }

        if (onRemove != null) {
            PhotoRemoveButton(
                onRemove = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
            )
        }
    }
}

@Composable
private fun PolaroidAddSlot(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(4.dp)) // Phase3-Custom: 4dp 拍立得小圆角
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.AddPhotoAlternate,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 统一的图片删除按钮：圆形 IconButton + Close 图标。
 *
 * @param onRemove 删除回调
 * @param modifier 调用方负责传入定位与尺寸修饰符（如 align + size + padding）
 * @param iconSize 关闭图标尺寸
 */
@Composable
private fun PhotoRemoveButton(
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 14.dp
) {
    IconButton(
        onClick = onRemove,
        modifier = modifier
    ) {
        Icon(
            Icons.Default.Close,
            contentDescription = "删除",
            modifier = Modifier.size(iconSize),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}
