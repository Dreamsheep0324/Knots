@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Ingredient
import com.tang.prm.domain.model.Recipe
import com.tang.prm.ui.navigation.EditRecipeRoute
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun RecipeDetailScreen(
    recipeId: Long,
    navController: NavController,
    viewModel: RecipeDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val data = uiState.data
    val recipe = data.recipe

    LaunchedEffect(recipeId) {
        viewModel.loadRecipe(recipeId)
    }

    // #9 修复：通过事件流订阅 ViewModel 一次性事件，避免把 navController lambda 传进 ViewModel。
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RecipeDetailEvent.Deleted -> navController.popBackStack()
                is RecipeDetailEvent.Error -> { /* 错误已写入 data.loadError，ErrorState 会展示 */ }
            }
        }
    }

    if (uiState.dialog.showDeleteConfirm) {
        val typography = LocalTypographyToken.current
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteConfirm() },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("删除这道菜谱？", fontWeight = typography.weightBold) },
            text = {
                Text(
                    "删除后将无法恢复，关联的人物记录也会解除。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteRecipe() }) {
                    Text("删除", color = MaterialTheme.colorScheme.error, fontWeight = typography.weightBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDeleteConfirm() }) {
                    Text("取消")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        when {
            // #2 修复：增加加载失败/空数据分支，原代码在 !isLoading && recipe == null 时整页空白。
            data.isLoading && recipe == null -> LoadingState()
            recipe != null -> RecipeDetailContent(
                recipe = recipe,
                currentServings = data.currentServings,
                originalServings = data.originalServings,
                scaledIngredients = data.scaledIngredients,
                contacts = data.contacts,
                actions = RecipeDetailActions(
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(EditRecipeRoute(recipeId)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAdjustServings = viewModel::adjustServings,
                    onDelete = viewModel::showDeleteConfirm
                )
            )
            else -> ErrorState(
                message = data.loadError ?: "菜谱不存在或已删除",
                onRetry = { viewModel.loadRecipe(recipeId) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

/**
 * 加载失败/空菜谱状态：提供返回与重试入口，避免整页空白（#2 修复）。
 */
@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val typography = LocalTypographyToken.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Refresh,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onBack) {
                Text("返回")
            }
            TextButton(onClick = onRetry) {
                Text("重试", color = MaterialTheme.colorScheme.primary, fontWeight = typography.weightSemiBold)
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun RecipeDetailContent(
    recipe: Recipe,
    currentServings: Int,
    originalServings: Int,
    scaledIngredients: List<Ingredient>,
    contacts: List<Contact>,
    actions: RecipeDetailActions
) {
    // N4 修复：将原单个 `item(key = "body")` 中嵌套的 Column 拆分为多个独立 item，
    // 让 LazyColumn 可以按需复用与跳过重组，避免长内容卡在单个重组单元里。
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item(key = "hero") {
            HeroSection(
                recipe = recipe,
                onBack = actions.onBack,
                onToggleFavorite = actions.onToggleFavorite,
                onEdit = actions.onEdit
            )
        }
        item(key = "title") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                TitleRow(recipe = recipe)
            }
        }
        if (recipe.tags.isNotEmpty()) {
            detailItem(key = "tags", spacingTop = 14.dp) {
                TagsSection(tags = recipe.tags)
            }
        }
        detailItem(key = "basic_info", spacingTop = 16.dp) {
            BasicInfoCard(
                recipe = recipe,
                currentServings = currentServings,
                onAdjustServings = actions.onAdjustServings
            )
        }
        if (contacts.isNotEmpty()) {
            detailItem(key = "people") { RelatedPeopleSection(contacts = contacts) }
        }
        if (scaledIngredients.isNotEmpty()) {
            detailItem(key = "ingredients") {
                IngredientsSection(
                    ingredients = scaledIngredients,
                    currentServings = currentServings,
                    originalServings = originalServings
                )
            }
        }
        if (recipe.steps.isNotEmpty()) {
            detailItem(key = "steps") { StepsSection(steps = recipe.steps) }
        }
        if (recipe.photos.size > 1) {
            detailItem(key = "photos") { PhotosGallerySection(photos = recipe.photos) }
        }
        val notes = recipe.notes
        if (!notes.isNullOrBlank()) {
            detailItem(key = "notes") { NotesSection(notes = notes) }
        }
        val description = recipe.description
        if (!description.isNullOrBlank()) {
            detailItem(key = "description") { DescriptionSection(description = description) }
        }
        item(key = "delete") {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                DeleteButton(onDelete = actions.onDelete)
            }
        }
    }
}

/**
 * 详情页 LazyColumn item 的统一外壳：横向 20dp 内边距 + 顶部间距 + 内容。
 * 抽取自 [RecipeDetailContent] 以降低 LongMethod 复杂度，并保证各 section 视觉一致。
 */
private fun LazyListScope.detailItem(
    key: Any,
    spacingTop: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    item(key = key) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(spacingTop))
            content()
        }
    }
}
