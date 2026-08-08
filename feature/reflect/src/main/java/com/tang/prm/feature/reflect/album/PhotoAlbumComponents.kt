package com.tang.prm.feature.reflect.album

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tang.prm.domain.model.AlbumPhoto
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Contact
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.theme.*
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

internal fun groupPhotosByDate(photos: List<AlbumPhoto>): List<PhotoGroup> {
    val grouped = photos.groupBy { DateUtils.formatYearMonthDayChineseFull(it.date) }
    return grouped.map { (dateLabel, datePhotos) ->
        val firstPhoto = datePhotos.first()
        val contacts = datePhotos.flatMap { photo ->
            photo.allContactNames.zip(photo.allContactAvatars).map { (name, avatar) -> Pair(avatar, name) }
        }.distinctBy { it.second }
        PhotoGroup(
            groupType = "daily",
            groupKey = dateLabel,
            groupTitle = dateLabel,
            subtitle = "${datePhotos.size}张照片",
            contactName = firstPhoto.contactName,
            contactAvatar = firstPhoto.contactAvatar,
            contacts = contacts,
            date = firstPhoto.date,
            location = firstPhoto.location,
            photos = datePhotos
        )
    }.sortedByDescending { it.date }
}

internal fun groupPhotosBySource(photos: List<AlbumPhoto>): List<PhotoGroup> {
    val grouped = photos.groupBy { "${it.sourceType}_${it.sourceId}" }
    return grouped.map { (key, groupPhotos) ->
        val firstPhoto = groupPhotos.first()
        val sourceKind = AlbumSourceKind.from(firstPhoto.sourceType)
        val contacts = groupPhotos.flatMap { photo ->
            photo.allContactNames.zip(photo.allContactAvatars).map { (name, avatar) -> Pair(avatar, name) }
        }.distinctBy { it.second }
        PhotoGroup(
            groupType = "event",
            groupKey = key,
            groupTitle = firstPhoto.sourceTitle,
            subtitle = sourceKind.label,
            contactName = firstPhoto.contactName,
            contactAvatar = firstPhoto.contactAvatar,
            contacts = contacts,
            date = firstPhoto.date,
            location = firstPhoto.location,
            photos = groupPhotos,
            sourceKind = sourceKind
        )
    }.sortedByDescending { it.date }
}

@Composable
internal fun FilterTabsSection(
    viewMode: String,
    onViewModeChange: (String) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val tabs = listOf(
        "daily" to "每日",
        "event" to "事件",
        "grid" to "网格"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp, 8.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)), // Phase3-Custom: 14dp 筛选栏圆角
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEach { (key, label) ->
            val selected = viewMode == key
            Surface(
                modifier = Modifier.weight(1f),
                shape = shapes.entryBg,
                color = if (selected) SignalPurple else Color.Transparent,
                onClick = { onViewModeChange(key) }
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontWeight = if (selected) typography.weightSemiBold else typography.weightMedium,
                        color = if (selected) Color.White else TextGray,
                        fontSize = 14.sp // Phase3-Custom: 硬编码字号（= typography.bodySmall 档位值，语义未收编）
                    )
                }
            }
        }
    }
}

@Composable
internal fun PhotoStatsSection(
    photoCount: Int,
    contactCount: Int,
    locationCount: Int,
    isTabletLayout: Boolean = false
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val spacing = LocalSpacingToken.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp, 16.dp, 16.dp, 8.dp),
        shape = shapes.lg,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, CardBorder),
        shadowElevation = elevations.card
    ) {
        Column(modifier = Modifier.padding(spacing.lg)) {
            PhotoStatsHeader(photoCount = photoCount)
            Spacer(modifier = Modifier.height(14.dp))
            if (isTabletLayout) {
                PhotoStatsTabletRow(
                    photoCount = photoCount,
                    contactCount = contactCount,
                    locationCount = locationCount
                )
            } else {
                PhotoStatsPhoneRow(
                    photoCount = photoCount,
                    contactCount = contactCount,
                    locationCount = locationCount
                )
            }
        }
    }
}

@Composable
private fun PhotoStatsHeader(photoCount: Int) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "照片统计",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = typography.weightBold
        )
        Text(
            text = "共 $photoCount 张",
            style = MaterialTheme.typography.bodySmall,
            color = TextGray
        )
    }
}

@Composable
private fun PhotoStatsTabletRow(
    photoCount: Int,
    contactCount: Int,
    locationCount: Int
) {
    // 平板：3列横排
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PhotoStatCardItem(
            modifier = Modifier.weight(1f),
            title = "照片",
            value = photoCount.toString(),
            icon = Icons.Default.Image,
            color = SignalPurple
        )
        PhotoStatCardItem(
            modifier = Modifier.weight(1f),
            title = "人物",
            value = contactCount.toString(),
            icon = Icons.Default.People,
            color = SignalGreen
        )
        PhotoStatCardItem(
            modifier = Modifier.weight(1f),
            title = "地点",
            value = locationCount.toString(),
            icon = Icons.Default.Place,
            color = SignalAmber
        )
    }
}

@Composable
private fun PhotoStatsPhoneRow(
    photoCount: Int,
    contactCount: Int,
    locationCount: Int
) {
    // 手机：2列 + 1行
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PhotoStatCardItem(
            modifier = Modifier.weight(1f),
            title = "照片",
            value = photoCount.toString(),
            icon = Icons.Default.Image,
            color = SignalPurple
        )
        PhotoStatCardItem(
            modifier = Modifier.weight(1f),
            title = "人物",
            value = contactCount.toString(),
            icon = Icons.Default.People,
            color = SignalGreen
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    PhotoStatCardItem(
        modifier = Modifier.fillMaxWidth(),
        title = "地点",
        value = locationCount.toString(),
        icon = Icons.Default.Place,
        color = SignalAmber
    )
}

@Composable
internal fun PhotoStatCardItem(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier,
        shape = shapes.md,
        color = color.copy(alpha = 0.06f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(color.copy(alpha = motion.alphaSubtle), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(17.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGray
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
internal fun PhotoFilterDialog(
    contacts: List<Contact>,
    selectedContactId: Long?,
    filterSourceType: String?,
    onContactSelect: (Long?) -> Unit,
    onSourceTypeSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            FilterDialogScrim(onDismiss = onDismiss)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = 0.75f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), // Phase3-Custom: 24dp 底部抽屉顶部圆角
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp // Phase3-Custom: 8dp 底部抽屉阴影
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    FilterDialogHeader(onDismiss = onDismiss)
                    Spacer(modifier = Modifier.height(16.dp))
                    FilterDialogContent(
                        contacts = contacts,
                        selectedContactId = selectedContactId,
                        filterSourceType = filterSourceType,
                        onContactSelect = onContactSelect,
                        onSourceTypeSelect = onSourceTypeSelect
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterDialogScrim(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onDismiss)
    )
}

@Composable
private fun FilterDialogHeader(onDismiss: () -> Unit) {
    val typography = LocalTypographyToken.current
    val spacing = LocalSpacingToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp)) // Phase3-Custom: 2dp 抽屉把手圆角
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "筛选照片",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = typography.weightBold
        )
        TextButton(onClick = onDismiss) {
            Text(AppStrings.Reflect.Common.DONE)
        }
    }
}

@Composable
private fun FilterDialogContent(
    contacts: List<Contact>,
    selectedContactId: Long?,
    filterSourceType: String?,
    onContactSelect: (Long?) -> Unit,
    onSourceTypeSelect: (String?) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { FilterSourceTypeSection(filterSourceType, onSourceTypeSelect) }
        item { FilterContactSectionHeader() }
        item { FilterAllContactsItem(selectedContactId, onContactSelect) }
        items(contacts, key = { it.id }) { contact ->
            FilterContactItem(contact, selectedContactId, onContactSelect)
        }
    }
}

// 遍历 AlbumSourceKind.entries（排除 OTHER）从枚举读取 label/color/icon，消除重复映射
@Composable
private fun FilterSourceTypeSection(filterSourceType: String?, onSourceTypeSelect: (String?) -> Unit) {
    Text(
        text = "按来源类型",
        style = MaterialTheme.typography.labelMedium,
        color = TextGray
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            selected = filterSourceType == null,
            onClick = { onSourceTypeSelect(null) },
            label = { Text(AppStrings.Reflect.Common.ALL) },
            leadingIcon = {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = SignalPurple,
                selectedLabelColor = Color.White,
                selectedLeadingIconColor = Color.White
            ),
            modifier = Modifier.weight(1f)
        )
        AlbumSourceKind.entries.filter { it != AlbumSourceKind.OTHER }.forEach { kind ->
            FilterChip(
                selected = filterSourceType == kind.sourceType,
                onClick = { onSourceTypeSelect(kind.sourceType) },
                label = { Text(kind.label) },
                leadingIcon = {
                    Icon(kind.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = kind.color,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FilterContactSectionHeader() {
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "按人物筛选",
        style = MaterialTheme.typography.labelMedium,
        color = TextGray
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun FilterAllContactsItem(selectedContactId: Long?, onContactSelect: (Long?) -> Unit) {
    val shapes = LocalShapeToken.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.md)
            .clickable { onContactSelect(null) },
        color = if (selectedContactId == null) SignalPurple.copy(alpha = 0.1f) else Color.Transparent,
        shape = shapes.md
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.AllInclusive,
                contentDescription = null,
                tint = if (selectedContactId == null) SignalPurple else TextGray
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "全部人物",
                color = if (selectedContactId == null) SignalPurple else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FilterContactItem(
    contact: Contact,
    selectedContactId: Long?,
    onContactSelect: (Long?) -> Unit
) {
    val isSelected = selectedContactId == contact.id
    val shapes = LocalShapeToken.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(shapes.md)
            .clickable { onContactSelect(contact.id) },
        color = if (isSelected) SignalPurple.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = shapes.md
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(avatar = contact.avatar, name = contact.name, size = 32.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = contact.name,
                color = if (isSelected) SignalPurple else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
