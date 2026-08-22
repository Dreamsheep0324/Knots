package com.tang.prm.data.util

/**
 * 增量同步目录的本地/远端名称映射单一真相源（DUP-3 修复）。
 *
 * 本地目录名与远端子目录名并非处处一致（本地 `app_images` → 远端 `images`），
 * 此前以两个裸字符串参数隐式传递（如 `uploadFilesWithProgress(config, "app_images", "images", ...)`），
 * 调用方极易传错顺序。统一为枚举后由类型系统保证配对正确。
 */
enum class SyncDir(val localSubDir: String, val remoteSubDir: String) {
    APP_IMAGES("app_images", "images"),
    GIFT_PHOTOS("gift_photos", "gift_photos");

    companion object {
        /** WebDAV 远端数据库备份子目录 */
        const val REMOTE_DB_SUBDIR = "db"

        /** WebDAV 远端同步清单文件名 */
        const val MANIFEST_FILE_NAME = "manifest.json"
    }
}
