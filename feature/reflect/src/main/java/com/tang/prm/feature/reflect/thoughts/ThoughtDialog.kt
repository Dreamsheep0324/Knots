@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tang.prm.feature.reflect.thoughts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Thought
import com.tang.prm.domain.model.ThoughtType
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.components.AppDatePicker
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.components.ContactPickerConfig
import com.tang.prm.ui.components.ContactPickerDialog
import com.tang.prm.ui.components.FormSectionLabel
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.domain.util.DateUtils

@Composable
internal fun ThoughtDialog(
    thought: Thought?,
    dialogType: ThoughtType,
    contacts: List<Contact>,
    onDismiss: () -> Unit,
    onConfirm: (content: String, type: ThoughtType, contactId: Long?, isPrivate: Boolean, isTodo: Boolean, dueDate: Long?) -> Unit
) {
    var content by rememberSaveable(thought?.id) { mutableStateOf(thought?.content ?: "") }
    var selectedType by rememberSaveable(thought?.id) { mutableStateOf(thought?.type ?: dialogType) }
    var selectedContactId by rememberSaveable(thought?.id) { mutableStateOf(thought?.contactId) }
    var isPrivate by rememberSaveable(thought?.id) { mutableStateOf(thought?.isPrivate ?: false) }
    var isTodo by rememberSaveable(thought?.id) { mutableStateOf(thought?.isTodo ?: false) }
    var dueDate by rememberSaveable(thought?.id) { mutableStateOf(thought?.dueDate) }
    var showContactPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val selectedContact = contacts.find { it.id == selectedContactId }
    if (showContactPicker) {
        ContactPickerDialog(
            contacts = contacts,
            onDismiss = { showContactPicker = false },
            config = ContactPickerConfig(title = "关联人物"),
            onContactSelected = { selectedContactId = it.id; showContactPicker = false }
        )
    }
    if (showDatePicker) {
        AppDatePicker(
            show = showDatePicker,
            onDismiss = { showDatePicker = false },
            onDateSelected = { dueDate = it },
            initialDate = dueDate
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DialogDefaults.containerColor,
        title = { ThoughtDialogTitle(thought, selectedType) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ThoughtDialogContentField(content, onContentChange = { content = it })
                ThoughtTypeSelector(selectedType, onTypeSelect = { selectedType = it })
                ThoughtContactSelector(
                    selectedContact = selectedContact,
                    onPickContact = { showContactPicker = true },
                    onClearContact = { selectedContactId = null }
                )
                ThoughtToggleRow(
                    isPrivate = isPrivate,
                    onTogglePrivate = { isPrivate = !isPrivate },
                    isTodo = isTodo,
                    onToggleTodo = {
                        isTodo = !isTodo
                        // 关闭 isTodo 时清空 dueDate，避免脏数据入库
                        if (!isTodo) dueDate = null
                    }
                )
                // 由 AnimatedVisibility 自身控制可见性和动画
                ThoughtTodoDueDateSection(
                    isTodo = isTodo,
                    dueDate = dueDate,
                    onPickDate = { showDatePicker = true },
                    onClearDate = { dueDate = null }
                )
            }
        },
        confirmButton = {
            ThoughtDialogConfirmButton(
                isAdd = thought == null,
                canConfirm = content.isNotBlank(),
                onConfirm = {
                    if (content.isNotBlank()) {
                        onConfirm(content.trim(), selectedType, selectedContactId, isPrivate, isTodo, dueDate)
                    }
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(AppStrings.Reflect.Common.CANCEL) } }
    )
}

@Composable
private fun ThoughtDialogTitle(thought: Thought?, selectedType: ThoughtType) {
    val typography = LocalTypographyToken.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        val selectedStyle = selectedType.style()
        Surface(
            shape = CircleShape,
            color = selectedStyle.bg,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    selectedStyle.icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = selectedStyle.color
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            if (thought == null) AppStrings.Reflect.Thoughts.ADD_TITLE else AppStrings.Reflect.Thoughts.EDIT_TITLE,
            fontWeight = typography.weightBold
        )
    }
}

@Composable
private fun ThoughtDialogContentField(content: String, onContentChange: (String) -> Unit) {
    val shapes = LocalShapeToken.current
    OutlinedTextField(
        value = content,
        onValueChange = onContentChange,
        placeholder = { Text(AppStrings.Reflect.Thoughts.PLACEHOLDER) },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3,
        maxLines = 6,
        shape = shapes.md
    )
}

@Composable
private fun ThoughtTypeSelector(selectedType: ThoughtType, onTypeSelect: (ThoughtType) -> Unit) {
    val motion = LocalMotionToken.current
    val typeSectionStyle = selectedType.style()
    FormSectionLabel(
        icon = typeSectionStyle.icon,
        label = AppStrings.Reflect.Thoughts.TYPE_LABEL,
        color = typeSectionStyle.color
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ThoughtType.entries.forEach { type ->
            val typeStyle = type.style()
            FilterChip(
                selected = selectedType == type,
                onClick = { onTypeSelect(type) },
                label = { Text(typeStyle.label, fontSize = 12.sp) }, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                leadingIcon = {
                    Icon(
                        typeStyle.icon,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = typeStyle.color.copy(alpha = motion.alphaSubtle),
                    selectedLabelColor = typeStyle.color,
                    selectedLeadingIconColor = typeStyle.color
                )
            )
        }
    }
}

@Composable
private fun ThoughtContactSelector(
    selectedContact: Contact?,
    onPickContact: () -> Unit,
    onClearContact: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    FormSectionLabel(
        icon = Icons.Default.Person,
        label = AppStrings.Reflect.Thoughts.CONTACT_LABEL,
        color = SignalAmber
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.md)
            .clickable { onPickContact() },
        shape = shapes.md,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedContact != null) {
                ContactAvatar(avatar = selectedContact.avatar, name = selectedContact.name, size = 36.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        AppStrings.Reflect.Thoughts.CONTACT_LINKED,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        selectedContact.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = typography.weightSemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onClearContact, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = AppStrings.Reflect.Common.REMOVE,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(SignalAmber.copy(alpha = motion.alphaFaint), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = SignalAmber, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    AppStrings.Reflect.Thoughts.CONTACT_PICK,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SignalAmber,
                    fontWeight = typography.weightMedium
                )
            }
        }
    }
}

@Composable
private fun ThoughtToggleRow(
    isPrivate: Boolean,
    onTogglePrivate: () -> Unit,
    isTodo: Boolean,
    onToggleTodo: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TogglePill(
            selected = isPrivate,
            onToggle = onTogglePrivate,
            icon = Icons.Default.Lock,
            selectedLabel = AppStrings.Reflect.Thoughts.PRIVATE,
            unselectedLabel = AppStrings.Reflect.Thoughts.PUBLIC,
            selectedColor = SignalAmber,
            modifier = Modifier.weight(1f)
        )
        TogglePill(
            selected = isTodo,
            onToggle = onToggleTodo,
            icon = if (isTodo) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
            selectedLabel = AppStrings.Reflect.Thoughts.TODO,
            unselectedLabel = AppStrings.Reflect.Thoughts.NOT_TODO,
            selectedColor = SignalGreen,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ThoughtTodoDueDateSection(
    isTodo: Boolean,
    dueDate: Long?,
    onPickDate: () -> Unit,
    onClearDate: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    AnimatedVisibility(visible = isTodo) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shapes.md)
                .clickable { onPickDate() },
            shape = shapes.md,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = SignalGreen
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    dueDate?.let {
                        "${AppStrings.Reflect.Thoughts.DUE_DATE_PREFIX} ${DateUtils.formatMonthDayChinese(it)}"
                    } ?: AppStrings.Reflect.Thoughts.DUE_DATE_SET,
                    fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                    color = if (dueDate != null) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (dueDate != null) {
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onClearDate, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = AppStrings.Reflect.Common.CLEAR,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThoughtDialogConfirmButton(isAdd: Boolean, canConfirm: Boolean, onConfirm: () -> Unit) {
    TextButton(onClick = onConfirm, enabled = canConfirm) {
        Text(if (isAdd) AppStrings.Reflect.Thoughts.ADD_BUTTON else AppStrings.Reflect.Thoughts.SAVE_BUTTON)
    }
}

/**
 * C-4 提取：通用的切换胶囊组件，消除 isPrivate 和 isTodo 两处重复的 Surface 结构。
 * 差异通过参数注入：icon/selectedLabel/unselectedLabel/selectedColor。
 */
@Composable
private fun TogglePill(
    selected: Boolean,
    onToggle: () -> Unit,
    icon: ImageVector,
    selectedLabel: String,
    unselectedLabel: String,
    selectedColor: Color,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier
            .clip(shapes.md)
            .clickable { onToggle() },
        shape = shapes.md,
        color = if (selected) {
            selectedColor.copy(alpha = motion.alphaFaint)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        border = BorderStroke(
            borders.thin,
            if (selected) {
                selectedColor.copy(alpha = motion.alphaSubtle)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (selected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                if (selected) selectedLabel else unselectedLabel,
                fontSize = 12.sp, // Phase3-Custom: 硬编码字号（= typography.caption 档位值，语义未收编）
                fontWeight = if (selected) typography.weightSemiBold else typography.weightRegular,
                color = if (selected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
