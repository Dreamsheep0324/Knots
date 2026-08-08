@file:Suppress("MatchingDeclarationName")

package com.tang.prm.feature.remember.anniversary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.AnniversaryType
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.theme.AnniversaryBirthday
import com.tang.prm.ui.theme.AnniversaryDate
import com.tang.prm.ui.theme.AnniversaryHoliday
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.OnPrimary
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.commonAnniversaryIcons
import com.tang.prm.ui.theme.getAnniversaryIcon
import com.tang.prm.ui.theme.getAnniversaryIconBackground
import com.tang.prm.ui.theme.getAnniversaryIconTint
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

data class AnniversaryTypeOption(
    val type: AnniversaryType,
    val icon: ImageVector,
    val iconTint: Color,
    val lightBg: Color,
    val selectedBg: Color,
    val description: String
)

internal val anniversaryTypeOptions = listOf(
    AnniversaryTypeOption(
        type = AnniversaryType.BIRTHDAY,
        icon = Icons.Default.Cake,
        iconTint = AnniversaryBirthday,
        lightBg = AnniversaryBirthday.copy(alpha = 0.08f),
        selectedBg = AnniversaryBirthday.copy(alpha = 0.15f),
        description = AppStrings.Remember.Form.TYPE_DESC_BIRTHDAY
    ),
    AnniversaryTypeOption(
        type = AnniversaryType.ANNIVERSARY,
        icon = Icons.Default.Favorite,
        iconTint = AnniversaryDate,
        lightBg = AnniversaryDate.copy(alpha = 0.08f),
        selectedBg = AnniversaryDate.copy(alpha = 0.15f),
        description = AppStrings.Remember.Form.TYPE_DESC_ANNIVERSARY
    ),
    AnniversaryTypeOption(
        type = AnniversaryType.HOLIDAY,
        icon = Icons.Default.HolidayVillage,
        iconTint = AnniversaryHoliday,
        lightBg = AnniversaryHoliday.copy(alpha = 0.08f),
        selectedBg = AnniversaryHoliday.copy(alpha = 0.15f),
        description = AppStrings.Remember.Form.TYPE_DESC_HOLIDAY
    )
)

@Composable
internal fun IconPickerDialog(
    selectedIcon: String,
    onIconSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DialogDefaults.containerColor,
        title = {
            Text(AppStrings.Remember.Form.ICON_PICKER_TITLE, fontWeight = typography.weightBold)
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.heightIn(max = 400.dp)
            ) {
                items(commonAnniversaryIcons, key = { it.key }) { iconDef ->
                    val isSelected = selectedIcon == iconDef.key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            onIconSelected(iconDef.key)
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(shapes.full)
                                .background(iconDef.backgroundColor)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            2.5.dp, // Phase3-Custom: 2.5dp 非标准边框档位（图标选中描边）
                                            iconDef.iconTint,
                                            shapes.full
                                        )
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                iconDef.icon,
                                contentDescription = null,
                                tint = iconDef.iconTint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = iconDef.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) iconDef.iconTint else TextGray,
                            fontWeight = if (isSelected) typography.weightBold else typography.weightRegular,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = Dimens.fontSizeCaption
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.Remember.Form.ICON_PICKER_CLOSE) }
        }
    )
}

@Composable
internal fun AnniversaryNameSection(
    selectedIcon: String,
    name: String,
    onNameChange: (String) -> Unit,
    onIconClick: () -> Unit,
    nameFocusRequester: FocusRequester
) {
    val shapes = LocalShapeToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(shapes.full)
                        .background(getAnniversaryIconBackground(selectedIcon))
                        .clickable { onIconClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        getAnniversaryIcon(selectedIcon),
                        contentDescription = null,
                        tint = getAnniversaryIconTint(selectedIcon),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = AppStrings.Remember.Form.CHANGE_ICON_HINT,
                style = MaterialTheme.typography.labelMedium,
                color = TextGray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth().focusRequester(nameFocusRequester),
                label = { Text(AppStrings.Remember.Form.NAME_LABEL) },
                placeholder = { Text(AppStrings.Remember.Form.NAME_PLACEHOLDER) },
                singleLine = true,
                shape = shapes.lg
            )
        }
    }
}

@Composable
internal fun AnniversaryTypeSection(
    selectedType: AnniversaryType,
    onTypeSelected: (AnniversaryType) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val elevations = LocalElevationToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.xl,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = elevations.nav
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                AppStrings.Remember.Form.TYPE_SECTION_LABEL,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                anniversaryTypeOptions.forEachIndexed { index, option ->
                    val isSelected = selectedType == option.type
                    val shape = when (index) {
                        // Phase3-Custom: 分段控件部分圆角（非标准档位）
                        0 -> RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp) // Phase3-Custom: 仅左侧圆角
                        anniversaryTypeOptions.lastIndex -> RoundedCornerShape(
                            topEnd = 10.dp, bottomEnd = 10.dp // Phase3-Custom: 仅右侧圆角
                        )
                        else -> shapes.none
                    }
                    val unselectedTint = MaterialTheme.colorScheme.onSurfaceVariant
                        .copy(alpha = motion.alphaVisible)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSelected) option.iconTint else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = shape
                            )
                            .clickable { onTypeSelected(option.type) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                option.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else unselectedTint,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = option.type.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) typography.weightBold else typography.weightMedium,
                                color = if (isSelected) Color.White else unselectedTint
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AnniversaryContactSection(
    contactName: String?,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                AppStrings.Remember.Form.CONTACT_LABEL,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = contactName ?: "",
                onValueChange = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() },
                readOnly = true,
                enabled = false,
                placeholder = { Text(AppStrings.Remember.Form.CONTACT_PLACEHOLDER) },
                trailingIcon = {
                    Icon(Icons.Default.Person, contentDescription = AppStrings.Remember.Form.CONTACT_PICK_HINT, tint = TextGray)
                },
                shape = shapes.lg
            )
        }
    }
}

@Composable
internal fun AnniversaryDateSection(
    dateText: String,
    isRepeat: Boolean,
    onDateClick: () -> Unit,
    onRepeatChange: (Boolean) -> Unit
) {
    val shapes = LocalShapeToken.current
    val elevations = LocalElevationToken.current
    val borders = LocalBorderToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.xl,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = elevations.nav
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                AppStrings.Remember.Form.DATE_LABEL,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dateText,
                onValueChange = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDateClick() },
                readOnly = true,
                enabled = false,
                trailingIcon = {
                    Icon(Icons.Default.CalendarToday, contentDescription = AppStrings.Remember.Form.DATE_PICK_HINT, tint = TextGray)
                },
                shape = shapes.lg
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(AppStrings.Remember.Form.REPEAT_LABEL, style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = isRepeat,
                    onCheckedChange = onRepeatChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurface,
                        uncheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        uncheckedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )
            }
        }
    }
}

@Composable
internal fun AnniversaryRemarksSection(
    remarks: String,
    onRemarksChange: (String) -> Unit
) {
    val shapes = LocalShapeToken.current
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            OutlinedTextField(
                value = remarks,
                onValueChange = onRemarksChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(AppStrings.Remember.Form.REMARKS_LABEL) },
                placeholder = { Text(AppStrings.Remember.Form.REMARKS_PLACEHOLDER) },
                minLines = 3,
                shape = shapes.lg
            )
        }
    }
}
