package com.tang.prm.feature.people.contacts

import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.PersonRelation

/**
 * 新建/编辑联系人界面的完整 UI 状态。
 *
 * Q-13 修复：将原 30+ 扁平字段重构为 8 个语义分组的子状态。
 *
 * **设计权衡**：
 * - 采用嵌套 data class（单 StateFlow + 子 state），而非多 StateFlow 合并：
 *   - 保留原子快照语义（一次 update 看到一致视图）
 *   - 测试可针对子 state 单独断言
 *   - Compose 重组粒度更细（读取 `uiState.basicInfo` 的组件仅在该子 state 变化时重组）
 *
 * **职责分组**：
 * - [BasicInfoState]：身份与编辑模式标记
 * - [ContactInfoState]：联系方式
 * - [LocationState]：地理位置
 * - [ImportantDatesState]：生日 / 相识日期
 * - [relationship]：单值关系标签（顶层扁平，仅一个字段不值得单独成组）
 * - [PersonalFeaturesState]：教育 / 爱好 / 习惯 / 饮食 / 技能
 * - [PersonRelationsState]：人物关系列表 + 可选联系人
 * - [ReferenceDataState]：只读选项数据
 * - [notes]：自由备注
 * - [intimacyScore]：亲密度（顶层扁平）
 * - [FormStatusState]：表单生命周期状态（保存中 / 已保存 / 错误 / 未保存变更标记）
 */
data class AddContactUiState(
    val basicInfo: BasicInfoState = BasicInfoState(),
    val contactInfo: ContactInfoState = ContactInfoState(),
    val location: LocationState = LocationState(),
    val importantDates: ImportantDatesState = ImportantDatesState(),
    val relationship: String? = null,
    val personalFeatures: PersonalFeaturesState = PersonalFeaturesState(),
    val personRelations: PersonRelationsState = PersonRelationsState(),
    val referenceData: ReferenceDataState = ReferenceDataState(),
    val notes: String? = null,
    val intimacyScore: Int = 50,
    val formStatus: FormStatusState = FormStatusState()
)

/** 身份与编辑模式标记。 */
data class BasicInfoState(
    val id: Long = 0,
    val name: String = "",
    val nickname: String? = null,
    val avatar: String? = null,
    val groupId: Long? = null,
    val isEditing: Boolean = false,
    val createdAt: Long = 0
)

/** 联系方式：电话 / 邮箱 / 公司 / 职务。 */
data class ContactInfoState(
    val phone: String = "",
    val email: String = "",
    val company: String? = null,
    val jobTitle: String? = null
)

/** 地理位置：城市 / 详细地址。 */
data class LocationState(
    val city: String? = null,
    val address: String? = null
)

/**
 * 重要日期：生日 / 相识日期。
 *
 * 时间戳（millis），与 [com.tang.prm.domain.model.Contact.birthday] / AppDatePicker 回调类型一致，
 * 消除"Long → String → Long"的三层往返转换。
 * UI 层显示由 [DatePickerField] 内部用 [com.tang.prm.domain.util.DateUtils.formatDate] 格式化。
 */
data class ImportantDatesState(
    val birthday: Long? = null,
    val knowingDate: Long? = null
)

/** 个人特征：教育（单值）+ 爱好 / 习惯 / 饮食 / 技能（多值列表）。 */
data class PersonalFeaturesState(
    val education: String? = null,
    val hobbies: List<String> = emptyList(),
    val habits: List<String> = emptyList(),
    val diets: List<String> = emptyList(),
    val skills: List<String> = emptyList()
)

/**
 * 人物关系列表 + 可选联系人（用于关系编辑的 picker）。
 *
 * 内部字段命名为 [relations] 而非 `personRelations`，避免
 * `uiState.personRelations.personRelations` 这种"主语.主语"的 stutter；
 * 外层 [AddContactUiState.personRelations] 已限定语义域，内层只需"列表"。
 */
data class PersonRelationsState(
    val relations: List<PersonRelation> = emptyList(),
    val availableContacts: List<Contact> = emptyList()
)

/** 只读参照数据：所有自定义类型选项。 */
data class ReferenceDataState(
    val relationships: List<CustomType> = emptyList(),
    val educations: List<CustomType> = emptyList(),
    val hobbyOptions: List<CustomType> = emptyList(),
    val habitOptions: List<CustomType> = emptyList(),
    val dietOptions: List<CustomType> = emptyList(),
    val skillOptions: List<CustomType> = emptyList(),
    val personRelationTypes: List<CustomType> = emptyList()
)

/** 表单生命周期状态。 */
data class FormStatusState(
    val hasUnsavedChanges: Boolean = false,
    val isSaved: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: String? = null
)
