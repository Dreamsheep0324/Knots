package com.tang.prm.feature.recipes

/**
 * 菜谱列表视图模式（#11 修复：取代原魔法字符串 "list"/"grid"/"gallery"）。
 *
 * - [LIST]：单列卡片清单，信息密度最高，默认模式。
 * - [GRID]：双列画报式大卡片，照片为主。
 * - [GALLERY]：单列相册式卡片，照片缩略图 + 信息块。
 */
enum class RecipeViewMode(val key: String) {
    LIST("list"),
    GRID("grid"),
    GALLERY("gallery");

    companion object {
        fun fromKey(key: String): RecipeViewMode =
            entries.firstOrNull { it.key == key } ?: LIST
    }
}
