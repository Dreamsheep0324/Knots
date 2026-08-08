@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import androidx.compose.ui.unit.sp

// ─────────────────────────────────────────────────────────────────
// 公共：添加行按钮（#27 修复：与「添加步骤」按钮统一实现）
// ─────────────────────────────────────────────────────────────────

/**
 * 统一的「添加行」按钮：圆角浅色背景 + Add 图标 + 文本，被食材分组、步骤列表等复用。
 *
 * 原 `AddRecipeScreen.kt` 中的 `AddStepButton` 与本函数视觉与尺寸完全一致，
 * 已合并为单一实现（#27 修复）。
 */
@Composable
internal fun AddRowButton(text: String, onClick: () -> Unit) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(RecipeDimens.cornerField))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            color = MaterialTheme.colorScheme.primary,
            fontWeight = typography.weightSemiBold
        )
    }
}

// ─────────────────────────────────────────────────────────────────
// 公共：表单字段颜色
// ─────────────────────────────────────────────────────────────────

// recipeFieldColors() 已合并到 RecipeFormDefaults.kt 的 RecipeFieldColors()（#8/#21 修复）。
// DEFAULT_STEP_TIMER_SECONDS 已移到 RecipeDefaults.DEFAULT_STEP_TIMER_SECONDS（#29 修复）。
