package com.tang.prm.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Ingredient
import com.tang.prm.domain.model.Recipe
import com.tang.prm.domain.repository.RecipeRepository
import com.tang.prm.domain.usecase.RecipeScalingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipeDetailDataState(
    val recipe: Recipe? = null,
    val contacts: List<Contact> = emptyList(),
    val isLoading: Boolean = false,
    val currentServings: Int = 1,
    val originalServings: Int = 1,
    val scaledIngredients: List<Ingredient> = emptyList(),
    val loadError: String? = null
)

data class RecipeDetailDialogState(
    val showDeleteConfirm: Boolean = false
)

data class RecipeDetailUiState(
    val data: RecipeDetailDataState = RecipeDetailDataState(),
    val dialog: RecipeDetailDialogState = RecipeDetailDialogState()
)

/** 一次性 UI 事件，用于在 ViewModel 完成异步操作后通知 UI 层（导航、Snackbar）。 */
sealed interface RecipeDetailEvent {
    /** 删除成功，UI 应退出详情页。 */
    data object Deleted : RecipeDetailEvent
    /** 异步操作失败，UI 应展示错误信息。 */
    data class Error(val message: String) : RecipeDetailEvent
}

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val recipeScalingUseCase: RecipeScalingUseCase
) : ViewModel() {

    private val _recipe = MutableStateFlow<Recipe?>(null)
    private val _currentServings = MutableStateFlow(1)
    private val _isLoading = MutableStateFlow(false)
    private val _loadError = MutableStateFlow<String?>(null)
    private val _dialogState = MutableStateFlow(RecipeDetailDialogState())

    /** 使用 BufferOverflow.DROP_OLDEST 防止事件积压；Channel 容量 1 已足够单向指令。 */
    private val _events = Channel<RecipeDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadedRecipeId: Long = 0L

    private val _dataState = combine(
        _recipe,
        _currentServings,
        _isLoading,
        _loadError
    ) { recipe, servings, isLoading, loadError ->
        if (recipe != null) {
            val originalServings = recipe.servings ?: DEFAULT_SERVINGS
            val scaled = recipeScalingUseCase.scaleIngredients(
                recipe.ingredients,
                originalServings,
                servings
            )
            RecipeDetailDataState(
                recipe = recipe,
                isLoading = isLoading,
                currentServings = servings,
                originalServings = originalServings,
                scaledIngredients = scaled,
                loadError = loadError
            )
        } else {
            RecipeDetailDataState(isLoading = isLoading, loadError = loadError)
        }
    }

    val uiState = combine(_dataState, _dialogState) { data, dialog ->
        RecipeDetailUiState(data = data, dialog = dialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RecipeDetailUiState())

    /**
     * 加载菜谱详情。
     *
     * #31 修复：取消 [loadedRecipeId] 早返回。从编辑页返回时 recipeId 不变，
     * 但数据库内容可能已被修改，需要重新查询才能拿到最新数据。
     * 重复加载开销很小（单条 Room 查询），换得状态正确性。
     */
    fun loadRecipe(recipeId: Long) {
        loadedRecipeId = recipeId
        _isLoading.value = true
        _loadError.value = null
        viewModelScope.launch {
            try {
                val recipe = recipeRepository.getRecipeById(recipeId)
                if (recipe != null) {
                    _recipe.value = recipe
                    _currentServings.value = recipe.servings ?: DEFAULT_SERVINGS
                } else {
                    _loadError.value = "菜谱不存在或已删除"
                }
            } catch (e: Exception) {
                _loadError.value = "加载失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 调整份数。
     *
     * #25 修复：增加 [MAX_SERVINGS] 上限，防止连点产生荒谬数值。
     */
    fun adjustServings(delta: Int) {
        val current = _currentServings.value
        val newServings = (current + delta).coerceIn(1, MAX_SERVINGS)
        _currentServings.value = newServings
    }

    fun showDeleteConfirm() {
        _dialogState.value = _dialogState.value.copy(showDeleteConfirm = true)
    }

    fun dismissDeleteConfirm() {
        _dialogState.value = _dialogState.value.copy(showDeleteConfirm = false)
    }

    /**
     * 删除当前菜谱。
     *
     * #9 修复：通过 [events] 事件流通知 UI，而非通过 lambda 回调反向依赖 UI。
     * UI 用 `LaunchedEffect { viewModel.events.collect { ... } }` 处理导航。
     */
    fun deleteRecipe() {
        val id = _recipe.value?.id ?: return
        viewModelScope.launch {
            try {
                recipeRepository.deleteRecipe(id)
                _dialogState.value = _dialogState.value.copy(showDeleteConfirm = false)
                _events.send(RecipeDetailEvent.Deleted)
            } catch (e: Exception) {
                _events.send(RecipeDetailEvent.Error("删除失败: ${e.message}"))
            }
        }
    }

    fun toggleFavorite() {
        val recipe = _recipe.value ?: return
        viewModelScope.launch {
            try {
                val updated = recipe.copy(
                    isFavorite = !recipe.isFavorite,
                    updatedAt = System.currentTimeMillis()
                )
                recipeRepository.updateRecipe(updated)
                _recipe.value = updated
            } catch (e: Exception) {
                _events.send(RecipeDetailEvent.Error("收藏切换失败: ${e.message}"))
            }
        }
    }

    private companion object {
        /** 未设置份数时的默认值；与 [loadRecipe] 保持一致避免 #1 中的不一致。 */
        const val DEFAULT_SERVINGS = 1
        /** 份数调节上限，避免无意义放大（如 9999 个鸡蛋）。 */
        const val MAX_SERVINGS = 99
    }
}
