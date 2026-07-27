package com.tang.prm.feature.recipes

/**
 * 食谱详情页所有用户操作回调，封装为单一 data class 以缩短 Composable 参数列表，
 * 并通过 Stable 合约帮助子 Composable 跳过不必要的重组。
 *
 * #22 修复：从 `RecipeDetailScreen.kt` 移到独立文件，避免触发 `MatchingDeclarationName`。
 *
 * 注意：导航类回调（如 `onBack`）由 Screen 层从 [RecipeDetailViewModel.events] 中
 * 收集 [RecipeDetailEvent] 后构造，不直接传入 ViewModel。
 */
data class RecipeDetailActions(
    val onBack: () -> Unit,
    val onEdit: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onAdjustServings: (Int) -> Unit,
    val onDelete: () -> Unit
)
