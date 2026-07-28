package com.tang.prm.feature.events

import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomType

/**
 * 表单数据状态：用户输入的事件字段 + 表单元数据（保存状态、未保存标记）。
 *
 * 与 [AddEventDialogState] 拆分，避免 Dialog 显隐触发整个表单重组与 equals 比较。
 * 与 :feature:chat / :feature:profile 的 DataState + DialogState 模式对齐。
 */
data class AddEventDataState(
    val title: String = "",
    val type: String = "",
    val description: String = "",
    val time: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val location: String = "",
    val emotion: String = "",
    val weather: String = "",
    val conversationSummary: String = "",
    val remarks: String = "",
    val photos: List<String> = emptyList(),
    val participants: List<Contact> = emptyList(),
    val availableContacts: List<Contact> = emptyList(),
    val eventTypes: List<CustomType> = emptyList(),
    val emotions: List<CustomType> = emptyList(),
    val weathers: List<CustomType> = emptyList(),
    val hasUnsavedChanges: Boolean = false,
    val isSaved: Boolean = false
)

/**
 * Dialog 状态：仅含 Dialog 显隐标志，独立于表单数据。
 */
data class AddEventDialogState(
    val showContactPicker: Boolean = false
)

data class AddEventUiState(
    val data: AddEventDataState = AddEventDataState(),
    val dialog: AddEventDialogState = AddEventDialogState()
)
