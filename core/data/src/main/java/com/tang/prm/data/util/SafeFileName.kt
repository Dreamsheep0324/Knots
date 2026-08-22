package com.tang.prm.data.util

/**
 * 远端/清单来源文件名消毒（B-13 修复，DUP-1 上提）。
 *
 * 防止恶意或被篡改的服务器通过 `../`、绝对路径等构造越界读写应用私有目录。
 * 原实现逐字重复于 WebDavRepositoryImpl 与 BackupRepositoryImpl 两处伴生对象，
 * 现统一为单一真相源。
 */
fun requireSafeEntryName(name: String) {
    require(name.isNotBlank() && !name.contains('/') && !name.contains('\\') && name != "." && name != "..") {
        "非法的远端文件名: $name"
    }
}
