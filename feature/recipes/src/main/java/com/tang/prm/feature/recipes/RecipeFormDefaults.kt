package com.tang.prm.feature.recipes

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable

/**
 * 表单字段颜色统一来源（#8/#21 修复）。
 *
 * 原 `recipeFieldColors()` 在 `AddRecipeScreen.kt` 与 `AddRecipeComponents.kt`
 * 中各维护一份，仅 `errorBorderColor` 一处差异，已出现"修一处忘另一处"的隐患。
 * 现合并为单一实现，遵循 `@Composable` 工厂函数 PascalCase 命名约定。
 *
 * 用于所有 OutlinedTextField，保持表单视觉一致性。
 */
@Composable
internal fun RecipeFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    errorBorderColor = MaterialTheme.colorScheme.error
)
