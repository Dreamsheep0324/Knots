package com.tang.prm.data.local.database

import android.content.Context
import java.io.File

/**
 * 备份/恢复涉及的存储路径单一真相源（DUP-2 修复）。
 *
 * 此前 DataStore 文件名 `"settings"` 在 [com.tang.prm.data.di.DatabaseModule] 与
 * BackupRepositoryImpl 各写一份、无编译期关联——重命名一处即导致备份静默不再包含用户设置；
 * 同一路径构造式在 BackupRepositoryImpl 内重复 7 次。现统一收口到本对象。
 *
 * 路径口径与 DatabaseModule 的 Room/DataStore 实例化配置严格一致。
 */
object BackupPaths {

    /** 必须与 DatabaseModule 中 preferencesDataStore(name = ...) 保持一致 */
    const val DATASTORE_NAME = "settings"

    fun dbFile(context: Context): File = context.getDatabasePath(TangDatabase.DB_NAME)

    fun walFile(context: Context): File = File(dbFile(context).parent, "${TangDatabase.DB_NAME}-wal")

    fun shmFile(context: Context): File = File(dbFile(context).parent, "${TangDatabase.DB_NAME}-shm")

    fun datastoreFile(context: Context): File =
        File(File(context.filesDir.parent, "datastore"), "$DATASTORE_NAME.preferences_pb")

    fun imagesDir(context: Context): File = File(context.filesDir, "app_images")

    fun giftPhotosDir(context: Context): File = File(context.filesDir, "gift_photos")
}
