package com.tang.prm.domain.usecase

import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.repository.ContactRepository
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

class CleanCustomTypeUseCase @Inject constructor(
    private val contactRepository: ContactRepository
) {
    /**
     * 从所有联系人的指定列表字段中移除某个自定义类型值。
     *
     * [field] 必须是 [CustomCategory.HOBBY]/[CustomCategory.HABIT]/
     * [CustomCategory.DIET]/[CustomCategory.SKILL] 之一，仅清理该字段，不污染其他字段。
     *
     * Q-9 修复：参数类型从 `String` 改为 [CustomCategory] 枚举，`when` 现在是 exhaustive，
     * 新增列表字段 category 时编译报错提示补全分支，消除 `else -> return` 静默兜底。
     *
     * P-5 修复：先收集所有需要变更的联系人，最后调用 [ContactRepository.updateContacts]
     * 批量事务化提交，替代 N 次独立 updateContact。
     */
    suspend fun removeFromListFieldAll(field: CustomCategory, value: String) {
        val targetAccessor: (Contact) -> String? = when (field) {
            CustomCategory.HOBBY -> Contact::hobby
            CustomCategory.HABIT -> Contact::habit
            CustomCategory.DIET -> Contact::diet
            CustomCategory.SKILL -> Contact::skill
            // 非列表字段分类：明确拒绝，避免误清理
            CustomCategory.EVENT_TYPE,
            CustomCategory.EMOTION,
            CustomCategory.WEATHER,
            CustomCategory.RELATIONSHIP,
            CustomCategory.PERSON_RELATION,
            CustomCategory.ANNIVERSARY_TYPE,
            CustomCategory.EDUCATION,
            CustomCategory.SUBSCRIPTION_CATEGORY -> return
        }
        val now = System.currentTimeMillis()
        val toUpdate = mutableListOf<Contact>()
        val contacts = contactRepository.getAllContacts().first()
        for (c in contacts) {
            val original = targetAccessor(c)
            if (original == null) continue
            val updated = original.removeFromJsonArray(value)
            if (updated != original) {
                val updatedContact = when (field) {
                    CustomCategory.HOBBY -> c.copy(hobby = updated, updatedAt = now)
                    CustomCategory.HABIT -> c.copy(habit = updated, updatedAt = now)
                    CustomCategory.DIET -> c.copy(diet = updated, updatedAt = now)
                    CustomCategory.SKILL -> c.copy(skill = updated, updatedAt = now)
                    // exhaustive：编译器强制覆盖所有枚举值，未来新增列表字段必须在此补全
                    CustomCategory.EVENT_TYPE,
                    CustomCategory.EMOTION,
                    CustomCategory.WEATHER,
                    CustomCategory.RELATIONSHIP,
                    CustomCategory.PERSON_RELATION,
                    CustomCategory.ANNIVERSARY_TYPE,
                    CustomCategory.EDUCATION,
                    CustomCategory.SUBSCRIPTION_CATEGORY -> c
                }
                toUpdate.add(updatedContact)
            }
        }
        if (toUpdate.isNotEmpty()) {
            contactRepository.updateContacts(toUpdate)
        }
    }

    private fun String.removeFromJsonArray(value: String): String? {
        return try {
            val arr = kotlinx.serialization.json.Json.parseToJsonElement(this).jsonArray
            val newArr = arr.filter { it.jsonPrimitive.content != value }
            if (newArr.size == arr.size) this
            else if (newArr.isEmpty()) null
            else JsonArray(newArr).toString()
        } catch (e: kotlinx.serialization.SerializationException) {
            // L-3 修复：原捕获过宽 Exception，现仅捕获 SerializationException，
            // 降级到逗号分隔解析路径（兼容历史脏数据）。
            val items = split(",").map { it.trim() }.filter { it.isNotEmpty() && it != value }
            if (items.isEmpty()) null
            else JsonArray(items.map { JsonPrimitive(it) }).toString()
        } catch (e: IllegalArgumentException) {
            // parseToJsonElement 对非法 JSON 抛 IllegalArgumentException，同样降级。
            val items = split(",").map { it.trim() }.filter { it.isNotEmpty() && it != value }
            if (items.isEmpty()) null
            else JsonArray(items.map { JsonPrimitive(it) }).toString()
        }
    }
}
