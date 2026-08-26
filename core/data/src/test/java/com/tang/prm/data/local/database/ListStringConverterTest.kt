package com.tang.prm.data.local.database

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ListStringConverterTest {

    private val converter = ListStringConverter()

    @Nested
    @DisplayName("fromList: List<String> -> JSON String")
    inner class FromListTest {

        @Test
        fun emptyList_returnsEmptyJsonArray() {
            assertThat(converter.fromList(emptyList())).isEqualTo("[]")
        }

        @Test
        fun singleItem_returnsJsonArray() {
            val result = converter.fromList(listOf("hello"))
            assertThat(result).isEqualTo("""["hello"]""")
        }

        @Test
        fun multipleItems_returnsJsonArray() {
            val result = converter.fromList(listOf("a", "b", "c"))
            assertThat(result).isEqualTo("""["a","b","c"]""")
        }

        @Test
        fun itemWithComma_preservedInJson() {
            val result = converter.fromList(listOf("a,b", "c"))
            assertThat(result).contains("a,b")
        }

        @Test
        fun emptyStringItem_preservedInJson() {
            val result = converter.fromList(listOf("", "b"))
            assertThat(result).isEqualTo("""["","b"]""")
        }
    }

    @Nested
    @DisplayName("fromString: String -> List<String>")
    inner class FromStringTest {

        @Test
        fun null_returnsEmptyList() {
            assertThat(converter.fromString(null)).isEmpty()
        }

        @Test
        fun blankString_returnsEmptyList() {
            assertThat(converter.fromString("")).isEmpty()
            assertThat(converter.fromString("   ")).isEmpty()
        }

        @Test
        fun jsonArray_returnsList() {
            val result = converter.fromString("""["a","b","c"]""")
            assertThat(result).containsExactly("a", "b", "c").inOrder()
        }

        @Test
        fun singleItemJsonArray_returnsSingleItemList() {
            val result = converter.fromString("""["hello"]""")
            assertThat(result).containsExactly("hello")
        }

        @Test
        fun emptyJsonArray_returnsEmptyList() {
            assertThat(converter.fromString("[]")).isEmpty()
        }

        // DB-Q-2：移除逗号回退（会静默拆分含逗号字符串）——非法 JSON 一律空列表，
        // 让数据损坏可见；历史数据已由 Migration 迁移为 JSON 格式
        @Test
        fun invalidJson_withCommas_returnsEmptyList() {
            assertThat(converter.fromString("a, b, c")).isEmpty()
        }

        @Test
        fun invalidJson_withTrailingComma_returnsEmptyList() {
            assertThat(converter.fromString("a, , b,")).isEmpty()
        }

        @Test
        fun plainString_returnsEmptyList() {
            assertThat(converter.fromString("hello")).isEmpty()
        }
    }

    @Nested
    @DisplayName("往返一致性")
    inner class RoundTripTest {

        @Test
        fun roundTrip_normalList() {
            val original = listOf("alpha", "beta", "gamma")
            val serialized = converter.fromList(original)
            val deserialized = converter.fromString(serialized)
            assertThat(deserialized).containsExactlyElementsIn(original).inOrder()
        }

        @Test
        fun roundTrip_emptyList() {
            val serialized = converter.fromList(emptyList())
            val deserialized = converter.fromString(serialized)
            assertThat(deserialized).isEmpty()
        }

        @Test
        fun roundTrip_listWithCommaInItem() {
            val original = listOf("a,b", "c")
            val serialized = converter.fromList(original)
            val deserialized = converter.fromString(serialized)
            assertThat(deserialized).containsExactlyElementsIn(original).inOrder()
        }
    }
}
