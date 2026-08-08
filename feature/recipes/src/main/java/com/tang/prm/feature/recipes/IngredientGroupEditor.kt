@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Ingredient
import com.tang.prm.domain.model.IngredientGroupType
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

// ─────────────────────────────────────────────────────────────────
// 1. 食材分组编辑器
// ─────────────────────────────────────────────────────────────────

/**
 * 食材分组编辑器：圆角容器内展示分组标题（带色点）、食材行（名称/用量/单位/删除）和「+ 添加」按钮。
 */
@Composable
fun IngredientGroupEditor(
    groupType: IngredientGroupType,
    ingredients: List<Ingredient>,
    onAdd: () -> Unit,
    onUpdate: (Int, Ingredient) -> Unit,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val dotColor = when (groupType) {
        IngredientGroupType.MAIN -> SignalAmber
        IngredientGroupType.SUB -> SignalGreen
        IngredientGroupType.SEASONING -> SignalPurple
    }
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RecipeDimens.cornerGroup),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = groupType.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${ingredients.size} 项",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp, // Phase3-Custom: 11sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            if (ingredients.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
            }
            ingredients.forEachIndexed { index, ingredient ->
                IngredientEditorRow(
                    ingredient = ingredient,
                    onUpdate = { onUpdate(index, it) },
                    onRemove = { onRemove(index) }
                )
                if (index < ingredients.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            AddRowButton(text = "添加${groupType.displayName}", onClick = onAdd)
        }
    }
}

@Composable
private fun IngredientEditorRow(
    ingredient: Ingredient,
    onUpdate: (Ingredient) -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = ingredient.name,
            onValueChange = { onUpdate(ingredient.copy(name = it)) },
            modifier = Modifier.weight(1.4f),
            placeholder = {
                Text(
                    "名称",
                    fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )

                // Phase3-Custom: 13sp 非标准字号档位
            },
            singleLine = true,
            shape = RoundedCornerShape(RecipeDimens.cornerField),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            colors = RecipeFieldColors()
        )
        OutlinedTextField(
            value = ingredient.amount,
            onValueChange = { onUpdate(ingredient.copy(amount = it)) },
            modifier = Modifier.weight(0.8f),
            placeholder = {
                Text(
                    "用量",
                    fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                // Phase3-Custom: 13sp 非标准字号档位
            },
            singleLine = true,
            shape = RoundedCornerShape(RecipeDimens.cornerField),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = RecipeFieldColors()
        )
        OutlinedTextField(
            value = ingredient.unit,
            onValueChange = { onUpdate(ingredient.copy(unit = it)) },
            modifier = Modifier.weight(0.6f),
            placeholder = {
                Text(
                    "单位",
                    fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                // Phase3-Custom: 13sp 非标准字号档位
            },
            singleLine = true,
            shape = RoundedCornerShape(RecipeDimens.cornerField),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            colors = RecipeFieldColors()
        )
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "删除食材",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
