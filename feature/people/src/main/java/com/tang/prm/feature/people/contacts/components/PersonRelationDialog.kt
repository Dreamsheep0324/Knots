package com.tang.prm.feature.people.contacts.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomType
import com.tang.prm.ui.components.AddTypeDialog
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 添加/编辑人物关系 Dialog。
 *
 * 关键交互：
 * - SegmentedToggle 切换"联系人 / 外部人物"
 * - 联系人模式：姓名栏为"选择联系人"按钮，点击打开 [ContactPickerDialog]
 * - 外部人物模式：姓名栏为输入框 + 头像选择（可选）
 * - 关系类型 chip 单选 + 自定义关系输入框（customLabel 优先）
 * - 备注输入框（可选）
 *
 * 视觉规范：[DialogDefaults.containerColor] 背景，标题用 titleLarge + SemiBold。
 *
 * 子组件拆分：
 * - [RelationContactPicker]：联系人选择器（field + 二级 dialog）
 * - [RelationTypeSelector]：模式切换 + 关系类型 chip
 * - [RelationDialogDefaults]：共用样式
 * - [PersonRelationDialogContent]：text 区块内容（由 #5 LongMethod 拆分而来）
 */
@Composable
fun PersonRelationDialog(
    onDismiss: () -> Unit,
    onConfirm: (PersonRelationDraft) -> Unit,
    relationTypes: List<CustomType>,
    availableContacts: List<Contact>,
    onAddType: (String, String?, String?) -> Unit,
    initial: PersonRelationDraft? = null,
    ownerId: Long = 0L
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    var isExternal by remember { mutableStateOf(initial?.isExternal ?: false) }
    var selectedContact by remember { mutableStateOf(initial?.selectedContact) }
    var externalName by remember { mutableStateOf(initial?.externalName ?: "") }
    var externalAvatar by remember { mutableStateOf(initial?.externalAvatar ?: "") }
    var selectedTypeId by remember { mutableStateOf(initial?.selectedTypeId) }
    var customLabel by remember { mutableStateOf(initial?.customLabel ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var showContactPicker by remember { mutableStateOf(false) }
    var showAddTypeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isExternal) {
        // 切换模式时清空对方模式的状态
        if (isExternal) {
            selectedContact = null
        } else {
            externalName = ""
            externalAvatar = ""
        }
    }

    if (showAddTypeDialog) {
        AddTypeDialog(
            title = "新增关系类型",
            onDismiss = { showAddTypeDialog = false },
            onConfirm = { name, color, icon ->
                onAddType(name, color, icon)
                showAddTypeDialog = false
            },
            showIconPicker = true
        )
    }

    if (showContactPicker) {
        ContactPickerDialog(
            availableContacts = availableContacts,
            onContactSelected = { selectedContact = it },
            onDismiss = { showContactPicker = false }
        )
    }

    val canSave = if (isExternal) externalName.isNotBlank() else selectedContact != null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DialogDefaults.containerColor,
        shape = shapes.xl,
        title = { DialogTitle(initial) },
        text = {
            PersonRelationDialogContent(
                isExternal = isExternal,
                selectedContact = selectedContact,
                externalName = externalName,
                selectedTypeId = selectedTypeId,
                customLabel = customLabel,
                note = note,
                relationTypes = relationTypes,
                onExternalChange = { isExternal = it },
                onExternalNameChange = { externalName = it },
                onContactPickerClick = { showContactPicker = true },
                onTypeSelected = { typeId ->
                    selectedTypeId = typeId
                    customLabel = ""
                },
                onCustomLabelChange = { newLabel ->
                    customLabel = newLabel
                    if (newLabel.isNotBlank()) selectedTypeId = null
                },
                onNoteChange = { note = it },
                onAddType = { showAddTypeDialog = true }
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val draft = PersonRelationDraft(
                        ownerId = ownerId,
                        isExternal = isExternal,
                        selectedContact = selectedContact,
                        externalName = externalName.ifBlank { null },
                        externalAvatar = externalAvatar.ifBlank { null },
                        selectedTypeId = selectedTypeId,
                        customLabel = customLabel.ifBlank { null },
                        note = note.ifBlank { null }
                    )
                    onConfirm(draft)
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("保存关系", fontWeight = typography.weightSemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

/** Dialog 标题区：主标题 + 副标题。 */
@Composable
private fun DialogTitle(initial: PersonRelationDraft?) {
    val typography = LocalTypographyToken.current
    Column {
        Text(
            if (initial == null) "添加人物关系" else "编辑人物关系",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = typography.weightSemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "记录 TA 与其他人物之间的关系",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Dialog 的 text 区块：对方选择 + 关系类型 + 自由描述 + 备注。
 *
 * 由 #5 LongMethod 拆分而来，将原 100+ 行的内联内容提取为独立 Composable，
 * 让 [PersonRelationDialog] 主函数仅保留状态编排与 AlertDialog 骨架。
 */
@Composable
private fun PersonRelationDialogContent(
    isExternal: Boolean,
    selectedContact: Contact?,
    externalName: String,
    selectedTypeId: Long?,
    customLabel: String,
    note: String,
    relationTypes: List<CustomType>,
    onExternalChange: (Boolean) -> Unit,
    onExternalNameChange: (String) -> Unit,
    onContactPickerClick: () -> Unit,
    onTypeSelected: (Long?) -> Unit,
    onCustomLabelChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onAddType: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TargetSection(
            isExternal = isExternal,
            externalName = externalName,
            selectedContact = selectedContact,
            onExternalNameChange = onExternalNameChange,
            onContactPickerClick = onContactPickerClick,
            onExternalChange = onExternalChange
        )

        Spacer(Modifier.height(16.dp))

        RelationTypeSection(
            relationTypes = relationTypes,
            selectedTypeId = selectedTypeId,
            customLabel = customLabel,
            onTypeSelected = onTypeSelected,
            onCustomLabelChange = onCustomLabelChange,
            onAddType = onAddType
        )

        Spacer(Modifier.height(16.dp))

        NoteSection(note = note, onNoteChange = onNoteChange)
    }
}

/** "对方是谁" 区块：SegmentedToggle + 姓名/联系人选择。 */
@Composable
private fun TargetSection(
    isExternal: Boolean,
    externalName: String,
    selectedContact: Contact?,
    onExternalNameChange: (String) -> Unit,
    onContactPickerClick: () -> Unit,
    onExternalChange: (Boolean) -> Unit
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    Text(
        "对方是谁",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = typography.weightMedium
    )
    Spacer(Modifier.height(8.dp))
    SegmentedToggle(isExternal = isExternal, onChange = onExternalChange)

    Spacer(Modifier.height(16.dp))

    Text(
        if (isExternal) "姓名" else "选择联系人",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = typography.weightMedium
    )
    Spacer(Modifier.height(6.dp))
    if (isExternal) {
        OutlinedTextField(
            value = externalName,
            onValueChange = onExternalNameChange,
            placeholder = { Text("请输入对方姓名") },
            singleLine = true,
            shape = shapes.md,
            modifier = Modifier.fillMaxWidth(),
            colors = outlinedTextFieldColors()
        )
    } else {
        ContactPickerField(contact = selectedContact, onClick = onContactPickerClick)
    }
}

/** "关系类型" 区块：chip 单选 + 自由描述输入框。 */
@Composable
private fun RelationTypeSection(
    relationTypes: List<CustomType>,
    selectedTypeId: Long?,
    customLabel: String,
    onTypeSelected: (Long?) -> Unit,
    onCustomLabelChange: (String) -> Unit,
    onAddType: () -> Unit
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    Text(
        "关系类型",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = typography.weightMedium
    )
    Spacer(Modifier.height(8.dp))
    RelationTypeChips(
        types = relationTypes,
        selectedTypeId = selectedTypeId,
        onTypeSelected = onTypeSelected,
        onAddType = onAddType
    )

    Spacer(Modifier.height(8.dp))
    Text(
        "或填入自由描述：",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(4.dp))
    OutlinedTextField(
        value = customLabel,
        onValueChange = onCustomLabelChange,
        placeholder = { Text("如：朋友的妻子") },
        singleLine = true,
        shape = shapes.md,
        modifier = Modifier.fillMaxWidth(),
        colors = outlinedTextFieldColors()
    )
}

/** "备注" 区块。 */
@Composable
private fun NoteSection(note: String, onNoteChange: (String) -> Unit) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    Text(
        "备注（可选）",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = typography.weightMedium
    )
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = note,
        onValueChange = onNoteChange,
        placeholder = { Text("补充信息") },
        singleLine = true,
        shape = shapes.md,
        modifier = Modifier.fillMaxWidth(),
        colors = outlinedTextFieldColors()
    )
}

/** Dialog 的中间状态：用户尚未确认时的草稿。 */
data class PersonRelationDraft(
    val ownerId: Long,
    val isExternal: Boolean,
    val selectedContact: Contact?,
    val externalName: String?,
    val externalAvatar: String?,
    val selectedTypeId: Long?,
    val customLabel: String?,
    val note: String?
)
