package com.tang.prm.feature.recipes

/**
 * 菜谱模块的默认值与常量集中存放点（#29/#30 修复）。
 *
 * - [DEFAULT_STEP_TIMER_SECONDS]：步骤默认定时器秒数，原散落在 `AddRecipeComponents.kt` 末尾。
 * - [COMMON_CUISINES]：常见菜系快捷选项，原硬编码在 `AddRecipeComponents.kt` 顶部。
 *
 * 集中后便于未来从用户历史菜系中动态生成 [COMMON_CUISINES]，
 * 也避免常量与使用点相距数百行难以追踪。
 */
internal object RecipeDefaults {
    /** 步骤默认定时器秒数（与「定时」按钮首次开启时的数值一致）。 */
    const val DEFAULT_STEP_TIMER_SECONDS = 60

    /** 常见菜系快捷选项；按热门口径排序，UI 以 FilterChip 形式展示。 */
    val COMMON_CUISINES: List<String> = listOf(
        "中式", "川菜", "粤菜", "湘菜", "鲁菜", "江浙菜", "日式", "韩式", "西式", "家常"
    )
}
