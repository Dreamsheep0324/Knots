package com.tang.prm.feature.people.contacts

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.feature.people.contacts.components.PersonRelationDialog
import com.tang.prm.feature.people.contacts.components.PersonRelationDraft
import com.tang.prm.feature.people.contacts.components.PersonRelationTypeInfo
import com.tang.prm.feature.people.contacts.components.PersonRelationsMode
import com.tang.prm.feature.people.contacts.components.PersonRelationsSection
import com.tang.prm.ui.components.TagSelector
import com.tang.prm.ui.components.TagSelectorCallbacks
import com.tang.prm.ui.components.TagSelectorConfig
import com.tang.prm.ui.components.TagSelectorMode
import com.tang.prm.ui.theme.toComposeColor

/**
 * #18 拆分：AddContactScreen 主 Composable 内的 9 个 [FormSection] 块抽取为独立函数。
 *
 * 设计原则：
 * - 每个 section 只接收它需要的数据 + viewModel（viewModel 提供全部回调，避免长参数列表）
 * - 局部对话框状态（如 showAddRelationshipDialog）封装在 section 内部，主 Screen 不再持有
 * - [ImportantDatesSection] 需要 DatePicker 弹窗的触发回调，由主 Screen 透传（因为 AppDatePicker 是顶层对话框）
 * - [BasicInfoSection] 需要 [nameFocusRequester] 以便主 Screen 在 LaunchedEffect 中请求焦点
 */

@Composable
internal fun BasicInfoSection(
    uiState: AddContactUiState,
    viewModel: AddContactViewModel,
    nameFocusRequester: FocusRequester
) {
    val basicInfo = uiState.basicInfo
    val referenceData = uiState.referenceData
    val personalFeatures = uiState.personalFeatures
    FormSection(FormSectionType.BASIC_INFO, "基本信息") {
        FormField("姓名", basicInfo.name, viewModel::updateName, placeholder = "请输入姓名", required = true, focusRequester = nameFocusRequester)
        Spacer(modifier = Modifier.height(12.dp))
        FormField("昵称", basicInfo.nickname ?: "", viewModel::updateNickname, placeholder = "请输入昵称")
        Spacer(modifier = Modifier.height(12.dp))
        TagSelector(
            config = TagSelectorConfig(mode = TagSelectorMode.SINGLE, title = "学校"),
            availableItems = referenceData.educations, selectedItems = listOfNotNull(personalFeatures.education),
            callbacks = TagSelectorCallbacks(
                onSelectionChange = { viewModel.updateEducation(it.firstOrNull() ?: "") },
                onAddItem = { name, _, _ -> viewModel.addCustomType(CustomCategory.EDUCATION, name) },
                onDeleteItem = { viewModel.deleteCustomType(it) }
            )
        )
    }
}

@Composable
internal fun RelationshipSection(uiState: AddContactUiState, viewModel: AddContactViewModel) {
    var showAddRelationshipDialog by remember { mutableStateOf(false) }
    FormSection(
        type = FormSectionType.RELATIONSHIP,
        title = "关系",
        action = {
            TextButton(onClick = { showAddRelationshipDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text("新增", style = MaterialTheme.typography.labelMedium)
            }
        }
    ) {
        TagSelector(
            config = TagSelectorConfig(
                mode = TagSelectorMode.SINGLE,
                emptyText = "暂无关系标签，点击新增添加",
                showHeader = false
            ),
            availableItems = uiState.referenceData.relationships,
            selectedItems = listOfNotNull(uiState.relationship),
            callbacks = TagSelectorCallbacks(
                onSelectionChange = { viewModel.updateRelationship(it.firstOrNull() ?: "") },
                onAddItem = { name, color, icon -> viewModel.addCustomType(CustomCategory.RELATIONSHIP, name, color, icon) },
                onDeleteItem = { viewModel.deleteCustomType(it) },
                onAddDialogDismiss = { showAddRelationshipDialog = false }
            ),
            showAddDialog = showAddRelationshipDialog
        )
    }
}

@Composable
internal fun PersonRelationSection(uiState: AddContactUiState, viewModel: AddContactViewModel) {
    var showAddPersonRelationDialog by remember { mutableStateOf(false) }
    val relationsState = uiState.personRelations
    val referenceData = uiState.referenceData
    FormSection(
        type = FormSectionType.PERSON_RELATION,
        title = "人物关系",
        action = {
            TextButton(
                onClick = { showAddPersonRelationDialog = true },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text("新增", style = MaterialTheme.typography.labelMedium)
            }
        }
    ) {
        val fallbackColor = MaterialTheme.colorScheme.primary
        val typeInfoMap = remember(referenceData.personRelationTypes, fallbackColor) {
            referenceData.personRelationTypes.associate { type ->
                type.id to PersonRelationTypeInfo(
                    name = type.name,
                    color = type.color?.toComposeColor(fallbackColor)
                )
            }
        }
        PersonRelationsSection(
            relations = relationsState.relations,
            typeInfoMap = typeInfoMap,
            mode = PersonRelationsMode.EDITOR,
            onRelationClick = {},
            onRelationDelete = { viewModel.removePersonRelation(it) }
        )
    }

    if (showAddPersonRelationDialog) {
        PersonRelationDialog(
            onDismiss = { showAddPersonRelationDialog = false },
            onConfirm = { draft: PersonRelationDraft ->
                viewModel.addPersonRelation(draft)
                showAddPersonRelationDialog = false
            },
            relationTypes = referenceData.personRelationTypes,
            availableContacts = relationsState.availableContacts,
            onAddType = { name, color, icon ->
                viewModel.addCustomType(CustomCategory.PERSON_RELATION, name, color, icon)
            },
            ownerId = uiState.basicInfo.id.toLong()
        )
    }
}

@Composable
internal fun ImportantDatesSection(
    uiState: AddContactUiState,
    onPickBirthday: () -> Unit,
    onPickKnowingDate: () -> Unit
) {
    val importantDates = uiState.importantDates
    FormSection(FormSectionType.IMPORTANT_DATES, "重要日期") {
        DatePickerField("生日", importantDates.birthday, onPickBirthday)
        Spacer(modifier = Modifier.height(12.dp))
        DatePickerField("相识日期", importantDates.knowingDate, onPickKnowingDate)
    }
}

@Composable
internal fun ContactInfoSection(uiState: AddContactUiState, viewModel: AddContactViewModel) {
    val contactInfo = uiState.contactInfo
    FormSection(FormSectionType.CONTACT_INFO, "联系方式") {
        FormField("电话", contactInfo.phone, viewModel::updatePhone, placeholder = "请输入电话")
        Spacer(modifier = Modifier.height(12.dp))
        FormField("其他", contactInfo.email, viewModel::updateEmail, placeholder = "请输入其他联系方式")
    }
}

@Composable
internal fun LocationSection(uiState: AddContactUiState, viewModel: AddContactViewModel) {
    val location = uiState.location
    val contactInfo = uiState.contactInfo
    FormSection(FormSectionType.LOCATION, "位置信息") {
        FormField("城市", location.city ?: "", viewModel::updateCity, placeholder = "请输入城市")
        Spacer(modifier = Modifier.height(12.dp))
        FormField("详细地址", location.address ?: "", viewModel::updateAddress, placeholder = "请输入详细地址", maxLines = 2)
        Spacer(modifier = Modifier.height(12.dp))
        FormField("公司", contactInfo.company ?: "", viewModel::updateCompany, placeholder = "请输入公司")
        Spacer(modifier = Modifier.height(12.dp))
        FormField("职务", contactInfo.jobTitle ?: "", viewModel::updateJobTitle, placeholder = "请输入职务")
    }
}

@Composable
internal fun PersonalFeaturesSection(uiState: AddContactUiState, viewModel: AddContactViewModel) {
    val personalFeatures = uiState.personalFeatures
    val referenceData = uiState.referenceData
    FormSection(FormSectionType.PERSONAL_FEATURES, "个人特征") {
        TagSelector(
            config = TagSelectorConfig(mode = TagSelectorMode.MULTI, title = "爱好"),
            availableItems = referenceData.hobbyOptions, selectedItems = personalFeatures.hobbies,
            callbacks = TagSelectorCallbacks(
                onSelectionChange = { viewModel.updateHobbies(it) },
                onAddItem = { name, color, _ -> viewModel.addCustomType(CustomCategory.HOBBY, name, color) },
                onDeleteItem = { viewModel.deleteCustomType(it) }
            )
        )
        Spacer(modifier = Modifier.height(14.dp))
        TagSelector(
            config = TagSelectorConfig(mode = TagSelectorMode.MULTI, title = "习惯"),
            availableItems = referenceData.habitOptions, selectedItems = personalFeatures.habits,
            callbacks = TagSelectorCallbacks(
                onSelectionChange = { viewModel.updateHabits(it) },
                onAddItem = { name, color, _ -> viewModel.addCustomType(CustomCategory.HABIT, name, color) },
                onDeleteItem = { viewModel.deleteCustomType(it) }
            )
        )
        Spacer(modifier = Modifier.height(14.dp))
        TagSelector(
            config = TagSelectorConfig(mode = TagSelectorMode.MULTI, title = "饮食"),
            availableItems = referenceData.dietOptions, selectedItems = personalFeatures.diets,
            callbacks = TagSelectorCallbacks(
                onSelectionChange = { viewModel.updateDiets(it) },
                onAddItem = { name, color, _ -> viewModel.addCustomType(CustomCategory.DIET, name, color) },
                onDeleteItem = { viewModel.deleteCustomType(it) }
            )
        )
        Spacer(modifier = Modifier.height(14.dp))
        TagSelector(
            config = TagSelectorConfig(mode = TagSelectorMode.MULTI, title = "技能"),
            availableItems = referenceData.skillOptions, selectedItems = personalFeatures.skills,
            callbacks = TagSelectorCallbacks(
                onSelectionChange = { viewModel.updateSkills(it) },
                onAddItem = { name, color, _ -> viewModel.addCustomType(CustomCategory.SKILL, name, color) },
                onDeleteItem = { viewModel.deleteCustomType(it) }
            )
        )
    }
}

@Composable
internal fun NotesSection(uiState: AddContactUiState, viewModel: AddContactViewModel) {
    FormSection(FormSectionType.NOTES, "简介") {
        NotesField(value = uiState.notes ?: "", onValueChange = { viewModel.updateNotes(it) })
    }
}

@Composable
internal fun IntimacySection(uiState: AddContactUiState, viewModel: AddContactViewModel) {
    FormSection(FormSectionType.INTIMACY, "亲密度") {
        IntimacySlider(value = uiState.intimacyScore, onValueChange = { viewModel.updateIntimacyScore(it) })
    }
}
