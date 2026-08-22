package com.tang.prm.domain.model

/**
 * 图片落盘规格单一真相源（core:ui 审查 ARCH-1/BUG-1）。
 *
 * core:ui（PhotoPickerLauncher）与 core:data（ImageFileManager）各自实现 IO
 * （分层所迫：core:ui 不能依赖 core:data），但目录名与扩展名规则必须一致——
 * 此前两份副本已规格漂移（data 侧 UTIL-Q-1 按 MIME 选扩展名的修复未传导到
 * ui 侧副本，PNG/WEBP 经 UI 选图仍被误存 .jpg）。统一引用本对象。
 *
 * 两个实现分别位于 core.ui.components.photo.PhotoPickerLauncher 与
 * core.data.util.ImageFileManager（跨模块不写 @see 链接）。
 */
object ImageStorageSpec {
    /** 事件/对话/头像等通用图片目录（filesDir 相对路径） */
    const val IMAGES_DIR = "app_images"

    /** 按 ContentResolver MIME 类型选择文件扩展名（UTIL-Q-1：防止 PNG/WEBP 被误存 .jpg） */
    fun extensionFor(mimeType: String?): String = when (mimeType) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        "image/gif" -> "gif"
        "image/heic", "image/heif" -> "heic"
        else -> "jpg"
    }
}
