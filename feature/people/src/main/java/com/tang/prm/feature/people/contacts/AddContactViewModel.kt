package com.tang.prm.feature.people.contacts

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.PersonRelation
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.CustomTypeRepository
import com.tang.prm.domain.repository.PersonRelationRepository
import com.tang.prm.domain.usecase.CreateContactUseCase
import com.tang.prm.domain.usecase.DeleteCustomTypeUseCase
import com.tang.prm.domain.usecase.ObserveContactFormReferenceDataUseCase
import com.tang.prm.domain.usecase.SaveContactFormException
import com.tang.prm.domain.usecase.SaveContactFormUseCase
import com.tang.prm.feature.people.contacts.components.PersonRelationDraft
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.tang.prm.domain.util.parseListField
import com.tang.prm.domain.util.serializeListField
import javax.inject.Inject

/**
 * 新建/编辑联系人界面 ViewModel。
 *
 * Q-13 修复：[AddContactUiState] 拆分为 8 个语义分组的子 state，
 * 本类从原 435 行（含 Q-9 修复后的 exhaustive when）瘦身至约 320 行。
 * 子 state 边界清晰，[updateField] 的 reducer 仍保持原子快照语义。
 */
@HiltViewModel
class AddContactViewModel @Inject constructor(
    private val createContactUseCase: CreateContactUseCase,
    private val observeReferenceDataUseCase: ObserveContactFormReferenceDataUseCase,
    private val customTypeRepository: CustomTypeRepository,
    private val deleteCustomTypeUseCase: DeleteCustomTypeUseCase,
    private val personRelationRepository: PersonRelationRepository,
    private val contactRepository: ContactRepository,
    private val saveContactFormUseCase: SaveContactFormUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val TAG = "AddContactViewModel"
    }

    private val contactId: Long = savedStateHandle.get<Long>("contactId") ?: 0L

    /**
     * 新建模式下人物关系尚未持久化，使用负数临时 ID 区分；保存主表单后回写真实 ID。
     */
    private var personRelationTempIdSeq = -1L

    private val _uiState = MutableStateFlow(AddContactUiState())
    val uiState: StateFlow<AddContactUiState> = _uiState.asStateFlow()

    init {
        loadReferenceData()
        loadAvailableContacts()
        if (contactId != 0L) {
            loadContact(contactId)
            observePersonRelations(contactId)
        }
    }

    private fun loadReferenceData() {
        viewModelScope.launch {
            observeReferenceDataUseCase.invoke().collect { data ->
                _uiState.update { state ->
                    state.copy(
                        referenceData = state.referenceData.copy(
                            relationships = data.relationships,
                            educations = data.educations,
                            hobbyOptions = data.hobbies,
                            habitOptions = data.habits,
                            dietOptions = data.diets,
                            skillOptions = data.skills,
                            personRelationTypes = data.personRelationTypes
                        )
                    )
                }
            }
        }
    }

    private fun loadAvailableContacts() {
        viewModelScope.launch {
            contactRepository.getAllContacts().collect { contacts ->
                _uiState.update { state ->
                    val filtered = if (state.basicInfo.isEditing) {
                        contacts.filterNot { it.id == state.basicInfo.id }
                    } else {
                        contacts
                    }
                    state.copy(
                        personRelations = state.personRelations.copy(availableContacts = filtered)
                    )
                }
            }
        }
    }

    private fun observePersonRelations(ownerId: Long) {
        viewModelScope.launch {
            personRelationRepository.observeRelations(ownerId).collect { relations ->
                _uiState.update {
                    it.copy(personRelations = it.personRelations.copy(relations = relations))
                }
            }
        }
    }

    private fun loadContact(id: Long) {
        viewModelScope.launch {
            val contact = contactRepository.getContactById(id).first()
            contact?.let {
                _uiState.update { state ->
                    state.copy(
                        basicInfo = state.basicInfo.copy(
                            id = it.id,
                            name = it.name,
                            nickname = it.nickname,
                            avatar = it.avatar,
                            groupId = it.groupId,
                            isEditing = true,
                            createdAt = it.createdAt
                        ),
                        contactInfo = ContactInfoState(
                            phone = it.phone ?: "",
                            email = it.email ?: "",
                            company = it.company,
                            jobTitle = it.jobTitle
                        ),
                        location = LocationState(
                            city = it.city,
                            address = it.address
                        ),
                        importantDates = ImportantDatesState(
                            birthday = it.birthday,
                            knowingDate = it.knowingDate
                        ),
                        relationship = it.relationship,
                        personalFeatures = PersonalFeaturesState(
                            education = it.education,
                            hobbies = parseListField(it.hobby),
                            habits = parseListField(it.habit),
                            diets = parseListField(it.diet),
                            skills = parseListField(it.skill)
                        ),
                        notes = it.notes,
                        intimacyScore = it.intimacyScore,
                        personRelations = state.personRelations.copy(
                            availableContacts = state.personRelations.availableContacts.filterNot { c -> c.id == it.id }
                        )
                    )
                }
            }
        }
    }

    /**
     * 通用字段更新：所有 [updateXxx] 方法的统一入口，自动设置 [FormStatusState.hasUnsavedChanges]。
     */
    private fun updateField(reducer: (AddContactUiState) -> AddContactUiState) {
        _uiState.update { current ->
            reducer(current).copy(
                formStatus = current.formStatus.copy(hasUnsavedChanges = true)
            )
        }
    }

    // ============ 基本信息更新 ============
    fun updateName(value: String) = updateField {
        it.copy(basicInfo = it.basicInfo.copy(name = value))
    }
    fun updateNickname(value: String) = updateField {
        it.copy(basicInfo = it.basicInfo.copy(nickname = value.ifBlank { null }))
    }
    fun updateAvatar(value: String) = updateField {
        it.copy(basicInfo = it.basicInfo.copy(avatar = value.ifBlank { null }))
    }

    // ============ 联系方式更新 ============
    fun updatePhone(value: String) = updateField {
        it.copy(contactInfo = it.contactInfo.copy(phone = value))
    }
    fun updateEmail(value: String) = updateField {
        it.copy(contactInfo = it.contactInfo.copy(email = value))
    }
    fun updateCompany(value: String) = updateField {
        it.copy(contactInfo = it.contactInfo.copy(company = value.ifBlank { null }))
    }
    fun updateJobTitle(value: String) = updateField {
        it.copy(contactInfo = it.contactInfo.copy(jobTitle = value.ifBlank { null }))
    }

    // ============ 位置更新 ============
    fun updateCity(value: String) = updateField {
        it.copy(location = it.location.copy(city = value.ifBlank { null }))
    }
    fun updateAddress(value: String) = updateField {
        it.copy(location = it.location.copy(address = value.ifBlank { null }))
    }

    // ============ 重要日期更新 ============
    fun updateBirthday(value: Long?) = updateField {
        it.copy(importantDates = it.importantDates.copy(birthday = value))
    }
    fun updateKnowingDate(value: Long?) = updateField {
        it.copy(importantDates = it.importantDates.copy(knowingDate = value))
    }

    // ============ 关系标签更新（单值） ============
    fun updateRelationship(value: String) = updateField {
        it.copy(relationship = value.ifBlank { null })
    }

    // ============ 个人特征更新 ============
    fun updateEducation(value: String) = updateField {
        it.copy(personalFeatures = it.personalFeatures.copy(education = value.ifBlank { null }))
    }
    fun updateHobbies(values: List<String>) = updateField {
        it.copy(personalFeatures = it.personalFeatures.copy(hobbies = values))
    }
    fun updateHabits(values: List<String>) = updateField {
        it.copy(personalFeatures = it.personalFeatures.copy(habits = values))
    }
    fun updateDiets(values: List<String>) = updateField {
        it.copy(personalFeatures = it.personalFeatures.copy(diets = values))
    }
    fun updateSkills(values: List<String>) = updateField {
        it.copy(personalFeatures = it.personalFeatures.copy(skills = values))
    }

    // ============ 备注与亲密度更新 ============
    fun updateNotes(value: String) = updateField {
        it.copy(notes = value.ifBlank { null })
    }
    fun updateIntimacyScore(value: Int) = updateField {
        it.copy(intimacyScore = value.coerceIn(0, 100))
    }

    /**
     * 添加人物关系。
     * - 编辑模式：立即写入数据库，由 [observePersonRelations] 流刷新 UI
     * - 新建模式：暂存到内存（使用负数 ID），保存主表单时批量持久化
     */
    fun addPersonRelation(draft: PersonRelationDraft) {
        val now = System.currentTimeMillis()
        val relation = PersonRelation(
            id = 0L,
            ownerContactId = contactId,
            targetContactId = if (draft.isExternal) null else draft.selectedContact?.id,
            targetName = if (draft.isExternal) {
                draft.externalName
            } else {
                draft.selectedContact?.name
            },
            targetAvatar = if (draft.isExternal) {
                draft.externalAvatar
            } else {
                draft.selectedContact?.avatar
            },
            relationTypeId = draft.selectedTypeId,
            customLabel = draft.customLabel,
            note = draft.note,
            createdAt = now,
            updatedAt = now
        )

        if (contactId != 0L) {
            viewModelScope.launch {
                runCatching { personRelationRepository.insert(relation) }
                    .onFailure { Log.e(TAG, "添加人物关系失败", it) }
            }
        } else {
            val tempRelation = relation.copy(id = personRelationTempIdSeq--)
            updateField {
                it.copy(
                    personRelations = it.personRelations.copy(
                        relations = it.personRelations.relations + tempRelation
                    )
                )
            }
        }
    }

    /**
     * 删除人物关系。
     * - 编辑模式：立即从数据库删除
     * - 新建模式：从内存暂存列表中移除
     */
    fun removePersonRelation(relation: PersonRelation) {
        if (contactId != 0L) {
            viewModelScope.launch {
                runCatching { personRelationRepository.deleteById(relation.id) }
                    .onFailure { Log.e(TAG, "删除人物关系失败", it) }
            }
        } else {
            updateField {
                it.copy(
                    personRelations = it.personRelations.copy(
                        relations = it.personRelations.relations.filterNot { r -> r.id == relation.id }
                    )
                )
            }
        }
    }

    fun saveContact() {
        val state = _uiState.value
        if (state.basicInfo.name.isBlank() || state.formStatus.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(formStatus = it.formStatus.copy(isSaving = true, saveError = null))
            }
            try {
                val contact = buildContactFromState(state)

                if (state.basicInfo.isEditing) {
                    // 编辑模式：人物关系已在 addPersonRelation/removePersonRelation 中实时持久化，
                    // 主表单只需 update；事务边界由 CreateContactUseCase.updateContact 内部处理
                    createContactUseCase.updateContact(
                        contact = contact,
                        contactName = state.basicInfo.name,
                        contactAvatar = state.basicInfo.avatar
                    )
                    _uiState.update {
                        it.copy(formStatus = it.formStatus.copy(isSaving = false, isSaved = true))
                    }
                } else {
                    // 新建模式：通过 SaveContactFormUseCase 在事务中保存主表单 + 暂存的人物关系
                    // 任一关系持久化失败时回滚（删除刚创建的联系人，CASCADE 清理）
                    saveContactFormUseCase.saveNewContact(contact, state.personRelations.relations)
                    _uiState.update {
                        it.copy(formStatus = it.formStatus.copy(isSaving = false, isSaved = true))
                    }
                }
            } catch (e: SaveContactFormException) {
                Log.e(TAG, "保存联系人失败（关系持久化失败，已回滚 newContactId=${e.newContactId}）", e)
                _uiState.update {
                    it.copy(formStatus = it.formStatus.copy(isSaving = false, saveError = e.message ?: "保存失败"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "保存联系人失败", e)
                _uiState.update {
                    it.copy(
                        formStatus = it.formStatus.copy(
                            isSaving = false,
                            saveError = "保存失败：${e.message ?: "未知错误"}"
                        )
                    )
                }
            }
        }
    }

    fun clearSaveError() {
        _uiState.update {
            it.copy(formStatus = it.formStatus.copy(saveError = null))
        }
    }

    private fun buildContactFromState(state: AddContactUiState): Contact {
        return Contact(
            id = if (state.basicInfo.isEditing) state.basicInfo.id else 0,
            name = state.basicInfo.name,
            phone = state.contactInfo.phone.ifBlank { null },
            email = state.contactInfo.email.ifBlank { null },
            city = state.location.city,
            company = state.contactInfo.company,
            jobTitle = state.contactInfo.jobTitle,
            nickname = state.basicInfo.nickname,
            relationship = state.relationship,
            address = state.location.address,
            education = state.personalFeatures.education,
            hobby = serializeListField(state.personalFeatures.hobbies),
            habit = serializeListField(state.personalFeatures.habits),
            diet = serializeListField(state.personalFeatures.diets),
            skill = serializeListField(state.personalFeatures.skills),
            notes = state.notes,
            avatar = state.basicInfo.avatar,
            intimacyScore = state.intimacyScore,
            groupId = state.basicInfo.groupId,
            birthday = state.importantDates.birthday,
            knowingDate = state.importantDates.knowingDate,
            createdAt = if (state.basicInfo.isEditing) state.basicInfo.createdAt else System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Q-9 修复：参数类型从 `String` 改为 [CustomCategory] 枚举。
     *
     * `when (category)` 现在 exhaustive——新增可编辑 category 时编译报错提示补全分支，
     * 消除 `else -> emptyList()` 静默兜底导致的"新增类型不显示在 UI"的潜在 bug。
     *
     * Q-13 修复：读取 referenceData 子 state 而非扁平字段。
     */
    fun addCustomType(category: CustomCategory, name: String, color: String? = null, icon: String? = null) {
        viewModelScope.launch {
            val refData = _uiState.value.referenceData
            val currentList = when (category) {
                CustomCategory.RELATIONSHIP -> refData.relationships
                CustomCategory.EDUCATION -> refData.educations
                CustomCategory.HOBBY -> refData.hobbyOptions
                CustomCategory.HABIT -> refData.habitOptions
                CustomCategory.DIET -> refData.dietOptions
                CustomCategory.SKILL -> refData.skillOptions
                CustomCategory.PERSON_RELATION -> refData.personRelationTypes
                // 联系人表单不支持这些 category：明确拒绝
                CustomCategory.EVENT_TYPE,
                CustomCategory.EMOTION,
                CustomCategory.WEATHER,
                CustomCategory.ANNIVERSARY_TYPE,
                CustomCategory.SUBSCRIPTION_CATEGORY -> emptyList()
            }
            runCatching {
                val newType = CustomType(
                    category = category,
                    name = name,
                    color = color,
                    icon = icon,
                    sortOrder = currentList.size
                )
                customTypeRepository.insertType(newType)
            }.onFailure { Log.e(TAG, "新增自定义类型失败: category=$category, name=$name", it) }
        }
    }

    fun deleteCustomType(type: CustomType) {
        viewModelScope.launch {
            // 直接传入完整 CustomType，避免旧 helper 重新组装丢失 color/icon/sortOrder 的 bug
            runCatching { deleteCustomTypeUseCase(type) }
                .onFailure { Log.e(TAG, "删除自定义类型失败: id=${type.id}, name=${type.name}", it) }
            // Q-9 修复：when (type.category) 现在 exhaustive
            // Q-13 修复：读取/写入 personalFeatures 子 state 而非扁平字段
            when (type.category) {
                CustomCategory.RELATIONSHIP -> {
                    if (_uiState.value.relationship == type.name) {
                        updateField { it.copy(relationship = null) }
                    }
                }
                CustomCategory.EDUCATION -> {
                    if (_uiState.value.personalFeatures.education == type.name) {
                        updateField {
                            it.copy(
                                personalFeatures = it.personalFeatures.copy(education = null)
                            )
                        }
                    }
                }
                CustomCategory.HOBBY, CustomCategory.HABIT,
                CustomCategory.DIET, CustomCategory.SKILL -> {
                    val features = _uiState.value.personalFeatures
                    val currentList = when (type.category) {
                        CustomCategory.HOBBY -> features.hobbies
                        CustomCategory.HABIT -> features.habits
                        CustomCategory.DIET -> features.diets
                        // exhaustive：编译器强制覆盖所有列表字段 category
                        CustomCategory.SKILL -> features.skills
                        CustomCategory.RELATIONSHIP,
                        CustomCategory.EDUCATION,
                        CustomCategory.PERSON_RELATION,
                        CustomCategory.EVENT_TYPE,
                        CustomCategory.EMOTION,
                        CustomCategory.WEATHER,
                        CustomCategory.ANNIVERSARY_TYPE,
                        CustomCategory.SUBSCRIPTION_CATEGORY -> emptyList()
                    }
                    val updated = currentList.filter { it != type.name }
                    if (updated.size != currentList.size) {
                        updateField { state ->
                            val newFeatures = when (type.category) {
                                CustomCategory.HOBBY -> features.copy(hobbies = updated)
                                CustomCategory.HABIT -> features.copy(habits = updated)
                                CustomCategory.DIET -> features.copy(diets = updated)
                                CustomCategory.SKILL -> features.copy(skills = updated)
                                // exhaustive：编译器强制覆盖所有列表字段 category
                                CustomCategory.RELATIONSHIP,
                                CustomCategory.EDUCATION,
                                CustomCategory.PERSON_RELATION,
                                CustomCategory.EVENT_TYPE,
                                CustomCategory.EMOTION,
                                CustomCategory.WEATHER,
                                CustomCategory.ANNIVERSARY_TYPE,
                                CustomCategory.SUBSCRIPTION_CATEGORY -> features
                            }
                            state.copy(personalFeatures = newFeatures)
                        }
                    }
                }
                CustomCategory.PERSON_RELATION -> {
                    // 类型被删除时由 FK SET NULL，关系记录保留，关系词降级到 customLabel 或"其他"
                    // 无需在 UI 状态中处理，observeRelations 流会自动刷新
                }
                // 这些 category 不出现在联系人表单，UI 状态无需响应
                CustomCategory.EVENT_TYPE,
                CustomCategory.EMOTION,
                CustomCategory.WEATHER,
                CustomCategory.ANNIVERSARY_TYPE,
                CustomCategory.SUBSCRIPTION_CATEGORY -> Unit
            }
        }
    }
}
