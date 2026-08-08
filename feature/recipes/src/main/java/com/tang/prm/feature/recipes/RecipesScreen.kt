@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tang.prm.feature.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.ui.components.EmptyState
import com.tang.prm.ui.components.SegmentedOption
import com.tang.prm.ui.components.SegmentedToggleButton
import com.tang.prm.ui.navigation.AddRecipeRoute
import com.tang.prm.ui.navigation.RecipeDetailRoute
import com.tang.prm.ui.theme.OnSurface
import com.tang.prm.ui.theme.SignalElectric
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun RecipesScreen(
    navController: NavController,
    viewModel: RecipesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val data = uiState.data
    val dialog = uiState.dialog
    // #11 修复：用枚举替代魔法字符串，并用 rememberSaveable 让旋转/切后台返回后保留选择。
    var viewModeKey by rememberSaveable { mutableStateOf(RecipeViewMode.LIST.key) }
    val viewMode = RecipeViewMode.fromKey(viewModeKey)
    val typography = LocalTypographyToken.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SignalElectric)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "菜谱",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = typography.weightBold,
                            fontSize = 20.sp, // Phase3-Custom: 20sp 标题字号
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = OnSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                actions = {
                    val viewModeOptions = listOf(
                        SegmentedOption(RecipeViewMode.LIST.key, Icons.AutoMirrored.Filled.ViewList, "清单"),
                        SegmentedOption(RecipeViewMode.GRID.key, Icons.Default.GridView, "画廊"),
                        SegmentedOption(RecipeViewMode.GALLERY.key, Icons.Default.PhotoLibrary, "相册")
                    )
                    SegmentedToggleButton(
                        options = viewModeOptions,
                        selectedKey = viewModeKey,
                        onSelectionChange = { viewModeKey = it }
                    )
                    IconButton(onClick = { navController.navigate(AddRecipeRoute) }) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "添加菜谱",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            RecipeSearchBar(
                query = searchState.query,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )

            if (data.availableTags.isNotEmpty()) {
                FilterChipRow(
                    availableTags = data.availableTags,
                    selectedTag = data.selectedTag,
                    onSelectTag = viewModel::selectTag,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (data.displayList.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Restaurant,
                    title = "还没有菜谱",
                    description = "记录下第一道想保存的菜，它可以关联重要的人。",
                    actionLabel = "添加菜谱",
                    onAction = { navController.navigate(AddRecipeRoute) }
                )
            } else {
                when (viewMode) {
                    RecipeViewMode.GRID -> RecipeGridView(
                        items = data.displayList,
                        onItemClick = { id -> navController.navigate(RecipeDetailRoute(id)) }
                    )
                    RecipeViewMode.GALLERY -> RecipeGalleryView(
                        items = data.displayList,
                        onItemClick = { id -> navController.navigate(RecipeDetailRoute(id)) },
                        onItemDelete = { id -> viewModel.showDeleteConfirm(id) }
                    )
                    RecipeViewMode.LIST -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = data.displayList,
                            key = { it.id }
                        ) { item ->
                            RecipeCard(
                                item = item,
                                searchQuery = searchState.query,
                                onClick = { navController.navigate(RecipeDetailRoute(item.id)) },
                                onDelete = { viewModel.showDeleteConfirm(item.id) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }

    if (dialog.showDeleteConfirm) {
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
}

// ─────────────────────────────────────────────────────────────────
// 搜索栏
// ─────────────────────────────────────────────────────────────────

@Composable
private fun RecipeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val bgColor = if (isFocused) MaterialTheme.colorScheme.surface
    else MaterialTheme.colorScheme.surfaceVariant
    val borderColor = if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
    else Color.Transparent
    val borders = LocalBorderToken.current

    Surface(
        modifier = modifier
            .height(46.dp)
            .then(
                if (isFocused) Modifier.shadow(
                    elevation = 1.dp, // Phase3-Custom: 1dp 搜索栏聚焦阴影
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                ) else Modifier
            )
            .border(borders.thick, borderColor, CircleShape),
        shape = CircleShape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = "搜索菜名、食材或人物",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    interactionSource = interactionSource,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = "清除",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipRow(
    availableTags: List<String>,
    selectedTag: String?,
    onSelectTag: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all") {
            RecipeFilterChip(
                text = "全部",
                selected = selectedTag == null,
                onClick = { onSelectTag(null) }
            )
        }
        items(
            items = availableTags,
            key = { it }
        ) { tag ->
            RecipeFilterChip(
                text = tag,
                selected = selectedTag == tag,
                onClick = { onSelectTag(if (selectedTag == tag) null else tag) }
            )
        }
    }
}

@Composable
private fun RecipeFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
    else MaterialTheme.colorScheme.onSurfaceVariant
    val typography = LocalTypographyToken.current
    // #N10 修复：clickable 加 role = Role.Button 供屏幕阅读器识别。
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .then(
                if (selected) Modifier.shadow(
                    elevation = 1.dp, // Phase3-Custom: 1dp 选中筛选阴影
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                ) else Modifier
            ),
        shape = CircleShape,
        color = containerColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            fontWeight = if (selected) typography.weightSemiBold else typography.weightMedium
        )
    }
}
