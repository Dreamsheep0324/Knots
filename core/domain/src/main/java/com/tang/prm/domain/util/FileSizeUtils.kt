package com.tang.prm.domain.util

/**
 * 文件大小格式化工具 — 在备份/同步等模块间共享。
 *
 * 统一替代 `:feature:profile/BackupComponents.formatBackupFileSize` 与
 * `:feature:profile/webdav/CloudBackupList.formatFileSize` 两份重复实现。
 */
object FileSizeUtils {

    private const val KB = 1024.0
    private const val MB = 1024.0 * 1024
    private const val GB = 1024.0 * 1024 * 1024

    /**
     * 将字节数格式化为带单位的人类可读字符串，最多保留 1 位小数。
     *
     * 例：`512` -> `"512 B"`，`1536` -> `"1.5 KB"`，`2_097_152` -> `"2.0 MB"`。
     */
    fun formatFileSize(size: Long): String = when {
        size <= 0 -> "0 B"
        size < KB -> "$size B"
        size < MB -> "%.1f KB".format(size / KB)
        size < GB -> "%.1f MB".format(size / MB)
        else -> "%.1f GB".format(size / GB)
    }
}
