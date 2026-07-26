package com.tang.prm.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.lang.reflect.Modifier

class EventTypesAndCustomCategoriesTest {

    @Test
    fun `eventType has 8 entries`() {
        assertThat(EventType.entries).hasSize(8)
    }

    @Test
    fun `eventType names are unique`() {
        val names = EventType.entries.map { it.name }
        assertThat(names).hasSize(names.toSet().size)
    }

    @Test
    fun `sourceTypes has 8 constants`() {
        val fields = SourceTypes::class.java.declaredFields
            .filter { Modifier.isPublic(it.modifiers) && Modifier.isStatic(it.modifiers) && Modifier.isFinal(it.modifiers) && it.type == String::class.java }
        assertThat(fields).hasSize(8)
    }

    @Test
    fun `sourceTypes values are unique`() {
        val fields = SourceTypes::class.java.declaredFields
            .filter { Modifier.isPublic(it.modifiers) && Modifier.isStatic(it.modifiers) && Modifier.isFinal(it.modifiers) && it.type == String::class.java }
        val values = fields.map { it.get(null) as String }
        assertThat(values).hasSize(values.toSet().size)
    }

    // Q-9 修复：CustomCategory 从 object + const val String 常量改为 enum class。
    // 枚举值数量与名称唯一性由编译器保证，反射测试不再需要。
    // 保留 12 个枚举值的断言，作为"新增 category 需更新文档与依赖方"的提醒。
    @Test
    fun `customCategory has 12 enum entries`() {
        assertThat(CustomCategory.entries).hasSize(12)
    }

    @Test
    fun `customCategory names match DB storage strings`() {
        // Q-9 兼容性保障：枚举名必须与 DB 历史存储值一致，否则旧数据无法读取
        val expectedNames = setOf(
            "EVENT_TYPE", "EMOTION", "WEATHER", "RELATIONSHIP", "PERSON_RELATION",
            "ANNIVERSARY_TYPE", "EDUCATION", "HOBBY", "HABIT", "DIET", "SKILL",
            "SUBSCRIPTION_CATEGORY"
        )
        val actualNames = CustomCategory.entries.map { it.name }.toSet()
        assertThat(actualNames).isEqualTo(expectedNames)
    }

    @Test
    fun `customCategory fromNameOrNull round-trips all entries`() {
        // Q-9 兜底转换测试：每个枚举值的 name 都能被 fromNameOrNull 正确解析回自身
        CustomCategory.entries.forEach { category ->
            assertThat(CustomCategory.fromNameOrNull(category.name)).isEqualTo(category)
        }
    }

    @Test
    fun `customCategory fromNameOrNull returns null for unknown`() {
        assertThat(CustomCategory.fromNameOrNull("UNKNOWN_CATEGORY")).isNull()
        assertThat(CustomCategory.fromNameOrNull(null)).isNull()
        assertThat(CustomCategory.fromNameOrNull("")).isNull()
    }

    @Test
    fun `customCategory displayName is non-blank for all entries`() {
        // 每个枚举值必须携带非空中文显示名（UI 展示与日志可读性）
        CustomCategory.entries.forEach { category ->
            assertThat(category.displayName).isNotEmpty()
        }
    }
}
