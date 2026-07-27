package com.tang.prm.feature.recipes

import androidx.compose.ui.unit.dp

/**
 * 菜谱模块专用尺寸常量（#24 修复：提取散落的魔法 dp 值为命名常量）。
 *
 * 仅收录菜谱模块特有的、在 [com.tang.prm.ui.theme.Dimens] 中没有对应项的尺寸。
 * 通用尺寸（cornerSmall/cornerMedium/cornerLarge/cornerCard/elevationCard 等）
 * 仍应优先使用 `Dimens` 中的定义。
 *
 * 命名约定：
 * - `corner*`：圆角半径
 * - `size*`：固定尺寸（图标/缩略图等）
 */
internal object RecipeDimens {
    // ── 圆角半径 ──────────────────────────────────────────────
    /** 菜谱分组容器圆角（食材分组编辑器、步骤编辑器、步骤卡片、基础信息卡片等）。 */
    val cornerGroup = 14.dp

    /** 菜谱表单元素圆角（输入框、难度选择器、添加按钮等）。 */
    val cornerField = 10.dp

    /** 菜谱卡片圆角（清单视图卡片、详情页基本信息卡等显著卡片）。 */
    val cornerCardLg = 20.dp

    // ── 固定尺寸 ──────────────────────────────────────────────
    /** 列表卡片左侧缩略图尺寸。 */
    val sizeListThumbnail = 56.dp

    /** 网格视图卡片高度。 */
    val heightGridCard = 180.dp

    /** 画廊视图卡片高度与左侧方形照片尺寸。 */
    val sizeGalleryPhoto = 120.dp
}
