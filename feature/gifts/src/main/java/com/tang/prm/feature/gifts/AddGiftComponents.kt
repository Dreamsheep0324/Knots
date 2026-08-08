package com.tang.prm.feature.gifts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.GiftType
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.components.FormSectionLabel
import com.tang.prm.ui.theme.*
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

@Composable
internal fun ContactSelectionCard(
    selectedContact: Contact?,
    isSent: Boolean,
    onSelectClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.Person, label = AppStrings.Gift.Form.CONTACT_LABEL, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.md)
                    .clickable(onClick = onSelectClick),
                shape = shapes.md,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedContact != null) {
                        ContactAvatar(avatar = selectedContact.avatar, name = selectedContact.name, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSent) AppStrings.Gift.Form.CONTACT_DIRECTION_SENT else AppStrings.Gift.Form.CONTACT_DIRECTION_RECEIVED,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = selectedContact.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = typography.weightBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaFaint), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                AppStrings.Gift.Form.CONTACT_PICKER_TITLE,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = typography.weightMedium
                            )
                            Text(AppStrings.Gift.Form.CONTACT_HINT, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun DirectionToggleCard(isSent: Boolean, onToggle: (Boolean) -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.SwapHoriz, label = AppStrings.Gift.Form.DIRECTION_LABEL, color = if (isSent) SignalAmber else SignalGreen)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DirectionButton(
                    modifier = Modifier.weight(1f),
                    label = AppStrings.Gift.Form.DIRECTION_SENT,
                    icon = Icons.AutoMirrored.Filled.Send,
                    color = SignalAmber,
                    isSelected = isSent,
                    onClick = { onToggle(true) }
                )
                DirectionButton(
                    modifier = Modifier.weight(1f),
                    label = AppStrings.Gift.Form.DIRECTION_RECEIVED,
                    icon = Icons.Default.Download,
                    color = SignalGreen,
                    isSelected = !isSent,
                    onClick = { onToggle(false) }
                )
            }
        }
    }
}

@Composable
internal fun DirectionButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier.clip(shapes.md).clickable(onClick = onClick),
        color = if (isSelected) color.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = shapes.md,
        border = if (isSelected) {
            BorderStroke(borders.medium, color.copy(alpha = motion.alphaHalf))
        } else {
            BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
        }
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                label,
                color = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) typography.weightBold else typography.weightMedium,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
internal fun GiftNameCard(giftName: String, onNameChange: (String) -> Unit, focusRequester: FocusRequester? = null) {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.CardGiftcard, label = AppStrings.Gift.Form.NAME_LABEL, color = SignalCoral)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = giftName,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth().then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                placeholder = {
                    Text(
                        AppStrings.Gift.Form.NAME_PLACEHOLDER,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                    )
                },
                singleLine = true,
                shape = shapes.md,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaVisible),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
internal fun GiftTypeCard(selectedType: GiftType, onTypeSelect: (GiftType) -> Unit) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.Category, label = AppStrings.Gift.Form.CATEGORY_LABEL, color = SignalPurple)
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GiftType.entries, key = { it }) { type ->
                    val isSelected = selectedType == type
                    val style = type.toStyle()
                    Surface(
                        modifier = Modifier.clip(shapes.entryBg).clickable { onTypeSelect(type) },
                        color = if (isSelected) style.color.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = shapes.entryBg,
                        border = if (isSelected) {
                            BorderStroke(borders.medium, style.color.copy(alpha = motion.alphaHalf))
                        } else {
                            BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = if (isSelected) style.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = type.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) style.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isSelected) typography.weightBold else typography.weightRegular
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DateSelectionCard(selectedDate: Long, onClick: () -> Unit) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.CalendarToday, label = AppStrings.Gift.Form.DATE_LABEL, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.md)
                    .clickable(onClick = onClick),
                shape = shapes.md,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaFaint), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(AppStrings.Gift.Form.DATE_PICK_HINT, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = DateUtils.formatYearMonthDayChineseFull(selectedDate),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = typography.weightMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun OccasionFieldCard(occasion: String, onOccasionChange: (String) -> Unit) {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.Event, label = AppStrings.Gift.Form.OCCASION_LABEL, color = SignalAmber)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = occasion,
                onValueChange = onOccasionChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        AppStrings.Gift.Form.OCCASION_PLACEHOLDER,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                    )
                },
                singleLine = true,
                shape = shapes.md,
                leadingIcon = { Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaVisible),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
internal fun DescriptionFieldCard(description: String, onDescriptionChange: (String) -> Unit) {
    val shapes = LocalShapeToken.current
    val motion = LocalMotionToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.EditNote, label = AppStrings.Gift.Form.NOTES_LABEL, color = TextSlate)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                placeholder = {
                    Text(
                        AppStrings.Gift.Form.NOTES_PLACEHOLDER,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                    )
                },
                maxLines = 4,
                shape = shapes.md,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaVisible),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
internal fun PhotoSelectionCard(
    photos: List<String>,
    onAddPhoto: () -> Unit,
    onRemovePhoto: (Int) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = Icons.Default.AddPhotoAlternate, label = AppStrings.Gift.Form.PHOTOS_LABEL, color = SignalSky)
            Spacer(modifier = Modifier.height(12.dp))
            if (photos.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(photos.size, key = { photos[it] }) { idx ->
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(shapes.sm)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            AsyncImage(
                                model = photos[idx],
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { onRemovePhoto(idx) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = AppStrings.Gift.Form.PHOTO_DELETE,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    item {
                        Surface(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(shapes.sm)
                                .clickable(onClick = onAddPhoto),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = shapes.sm,
                            border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Add, contentDescription = AppStrings.Gift.Form.PHOTO_ADD, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(shapes.md)
                        .clickable(onClick = onAddPhoto),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = shapes.md,
                    border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(AppStrings.Gift.Form.PHOTO_ADD_TITLE, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
