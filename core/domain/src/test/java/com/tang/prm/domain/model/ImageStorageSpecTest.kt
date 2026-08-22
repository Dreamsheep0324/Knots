package com.tang.prm.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ImageStorageSpecTest {

    @Nested
    @DisplayName("extensionFor（BUG-1/UTIL-Q-1 回归：MIME → 扩展名）")
    inner class ExtensionForTest {

        @Test
        fun `png maps to png`() {
            assertThat(ImageStorageSpec.extensionFor("image/png")).isEqualTo("png")
        }

        @Test
        fun `webp maps to webp`() {
            assertThat(ImageStorageSpec.extensionFor("image/webp")).isEqualTo("webp")
        }

        @Test
        fun `gif maps to gif`() {
            assertThat(ImageStorageSpec.extensionFor("image/gif")).isEqualTo("gif")
        }

        @Test
        fun `heic and heif both map to heic`() {
            assertThat(ImageStorageSpec.extensionFor("image/heic")).isEqualTo("heic")
            assertThat(ImageStorageSpec.extensionFor("image/heif")).isEqualTo("heic")
        }

        @Test
        fun `jpeg and null fall back to jpg`() {
            assertThat(ImageStorageSpec.extensionFor("image/jpeg")).isEqualTo("jpg")
            assertThat(ImageStorageSpec.extensionFor(null)).isEqualTo("jpg")
        }

        @Test
        fun `unknown mime falls back to jpg`() {
            assertThat(ImageStorageSpec.extensionFor("video/mp4")).isEqualTo("jpg")
        }
    }

    @Test
    fun `images dir constant is stable`() {
        // 目录名是已落盘数据的物理路径组成，变更即断档——锁定语义
        assertThat(ImageStorageSpec.IMAGES_DIR).isEqualTo("app_images")
    }
}
