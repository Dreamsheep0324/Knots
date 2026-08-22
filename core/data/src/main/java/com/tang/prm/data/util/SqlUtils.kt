package com.tang.prm.data.util

/** ARCH-1 修复：自游离的 com.tang.prm.util 包迁入 data/util，消除模块包结构破格点。 */
fun String.escapeSqlWildcards(): String =
    replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
