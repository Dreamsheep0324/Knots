package com.tang.prm.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class AppearanceSkinTest {

    // ── 枚举完整性（档位快照，防误删/误增皮肤） ──────────────────

    @Test
    fun `appearanceSkin entries has 2 skins`() {
        assertThat(AppearanceSkin.entries).hasSize(2)
    }

    @Test
    fun `appearanceSkin labels are 经典 and 画廊`() {
        assertThat(AppearanceSkin.CLASSIC.label).isEqualTo("经典")
        assertThat(AppearanceSkin.GALLERY.label).isEqualTo("画廊")
    }

    // ── fromName 一级解析：当前枚举名 ────────────────────────────

    @Test
    fun `fromName returns skin for exact enum name`() {
        assertThat(AppearanceSkin.fromName("CLASSIC")).isEqualTo(AppearanceSkin.CLASSIC)
        assertThat(AppearanceSkin.fromName("GALLERY")).isEqualTo(AppearanceSkin.GALLERY)
    }

    // ── fromName 兜底：null（未设置）与未知脏值 ─────────────────

    @Test
    fun `fromName returns CLASSIC for null`() {
        assertThat(AppearanceSkin.fromName(null)).isEqualTo(AppearanceSkin.CLASSIC)
    }

    @Test
    fun `fromName returns CLASSIC for unknown name`() {
        assertThat(AppearanceSkin.fromName("RETIRED_SKIN")).isEqualTo(AppearanceSkin.CLASSIC)
        assertThat(AppearanceSkin.fromName("")).isEqualTo(AppearanceSkin.CLASSIC)
        assertThat(AppearanceSkin.fromName("classic")).isEqualTo(AppearanceSkin.CLASSIC) // 大小写敏感
    }

    // ── fromName 二级解析：历史迁移映射（契约测试） ──────────────
    // LEGACY_MIGRATION 当前为空——本组用例固化「映射表为空时旧行为不变」的契约；
    // 首次追加真实映射（如 GALLERY 被替换）时，在下方追加对应用例并更新本组断言。

    @Test
    fun `fromName unmigrated legacy name falls back to CLASSIC while migration table is empty`() {
        // 机制占位：任何名字在映射表为空时只能命中枚举名或兜底
        assertThat(AppearanceSkin.fromName("SOME_RETIRED_NAME")).isEqualTo(AppearanceSkin.CLASSIC)
    }

    // ── 与持久化层的契约 ─────────────────────────────────────────

    @Test
    fun `fromName roundtrip with setAppearanceSkin persistence name`() {
        // data 层持久化写的是 name；解析必须能还原（往返闭环）
        AppearanceSkin.entries.forEach { skin ->
            assertThat(AppearanceSkin.fromName(skin.name)).isEqualTo(skin)
        }
    }

    @Test
    fun `fromName never throws for any input`() {
        // 唯一解析入口的健壮性契约：不抛异常（data 层无 runCatching 的前提）
        val hostile = listOf(null, "", " ", "CLASSIC ", "🎨", "CLASSIC\u0000")
        hostile.forEach { AppearanceSkin.fromName(it) } // 不崩即过
    }
}
