package com.tang.prm.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CookingStep
import com.tang.prm.domain.model.Ingredient
import com.tang.prm.domain.model.IngredientGroupType
import com.tang.prm.domain.model.RecipeDifficulty
import com.tang.prm.domain.model.RecipeTag
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.RecipeRepository
import com.tang.prm.domain.repository.RecipeTagRepository
import com.tang.prm.domain.usecase.CreateRecipeUseCase
import com.tang.prm.domain.usecase.RecipeDraft
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 表单数据状态：所有持久化的用户输入（标题、描述、食材、步骤、照片、关联、标签等）。
 *
 * #14 拆分：从原 `AddRecipeUiState`（22 字段单 state）抽出瞬态字段到 [AddRecipeDialogState]。
 */
data class AddRecipeDataState(
    val title: String = "",
    val description: String = "",
    val cuisine: String = "",
    val difficulty: RecipeDifficulty = RecipeDifficulty.EASY,
    val cookingTime: Int? = null,
    val servings: Int? = null,
    val mainIngredients: List<Ingredient> = listOf(Ingredient("", "", "", IngredientGroupType.MAIN)),
    val subIngredients: List<Ingredient> = listOf(Ingredient("", "", "", IngredientGroupType.SUB)),
    val seasoningIngredients: List<Ingredient> = emptyList(),
    val steps: List<CookingStep> = listOf(CookingStep(1, "")),
    val photos: List<String> = emptyList(),
    val notes: String = "",
    val rating: Int = 0,
    val selectedContactIds: Set<Long> = emptySet(),
    val availableContacts: List<Contact> = emptyList(),
    val selectedTagNames: List<String> = emptyList(),
    val availableTags: List<RecipeTag> = emptyList(),
    val isEditing: Boolean = false,
    val editingRecipeId: Long = 0L
)

/**
 * 瞬态 UI 状态：弹窗开关、表单错误提示等一次性或短暂显示的状态。
 *
 * #14 拆分：从 [AddRecipeDataState] 分离以降低单 state 字段数（B3 Large Class）。
 * `titleError` 是临时校验提示，`showContactPicker`/`showTagAddDialog` 是弹窗开关，
 * 都不应混入持久数据 state。
 */
data class AddRecipeDialogState(
    val titleError: String? = null,
    val showContactPicker: Boolean = false,
    val showTagAddDialog: Boolean = false
)

data class AddRecipeUiState(
    val data: AddRecipeDataState = AddRecipeDataState(),
    val dialog: AddRecipeDialogState = AddRecipeDialogState()
)

/** 一次性 UI 事件，替代原 `save(onSuccess, onError)` lambda 回调（#9 修复）。 */
sealed interface AddRecipeEvent {
    /** 保存成功，UI 应退出编辑页。 */
    data object Saved : AddRecipeEvent
    /** 保存或异步操作失败，UI 应展示错误 Snackbar。 */
    data class Error(val message: String) : AddRecipeEvent
    /** 标签操作完成（可附带刷新信号）。 */
    data object TagChanged : AddRecipeEvent
}

@HiltViewModel
class AddRecipeViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val recipeTagRepository: RecipeTagRepository,
    private val contactRepository: ContactRepository,
    private val createRecipeUseCase: CreateRecipeUseCase
) : ViewModel() {

    companion object {
        const val MAX_PHOTOS = 9
        /** #25/#26 与详情页保持一致的份数上限。 */
        const val MAX_SERVINGS = 99
        const val MAX_COOKING_TIME_MINUTES = 9999
    }

    private val _data = MutableStateFlow(AddRecipeDataState())
    private val _dialog = MutableStateFlow(AddRecipeDialogState())

    private val _events = Channel<AddRecipeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /**
     * 直接 combine 三个上游 Flow（表单状态 + 联系人列表 + 标签列表）。
     *
     * #18 修复：取消原 `_availableContacts`/`_availableTags` 中间 StateFlow。
     * 原方案在 `init` 里启动两个永不停止的 collector 把 Flow 转 StateFlow，
     * 再 combine 表单 state，相当于三重订阅；现在直接 combine 一次性完成，
     * 减少一层中间状态、避免 init 协程、消除潜在的 init 异常未处理（#N7）。
     */
    val uiState = combine(
        _data,
        contactRepository.getAllContacts(),
        recipeTagRepository.getAllTags(),
        _dialog
    ) { data, contacts, tags, dialog ->
        AddRecipeUiState(
            data = data.copy(availableContacts = contacts, availableTags = tags),
            dialog = dialog
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AddRecipeUiState())

    fun loadForEdit(recipeId: Long) {
        if (recipeId == 0L) return
        viewModelScope.launch {
            try {
                val recipe = recipeRepository.getRecipeById(recipeId)
                if (recipe == null) {
                    _events.send(AddRecipeEvent.Error("菜谱不存在或已删除"))
                    return@launch
                }
                _data.value = AddRecipeDataState(
                    title = recipe.title,
                    description = recipe.description ?: "",
                    cuisine = recipe.cuisine ?: "",
                    difficulty = recipe.difficulty,
                    cookingTime = recipe.cookingTime,
                    servings = recipe.servings,
                    mainIngredients = recipe.ingredients.filter { it.groupType == IngredientGroupType.MAIN }
                        .ifEmpty { listOf(Ingredient("", "", "", IngredientGroupType.MAIN)) },
                    subIngredients = recipe.ingredients.filter { it.groupType == IngredientGroupType.SUB }
                        .ifEmpty { listOf(Ingredient("", "", "", IngredientGroupType.SUB)) },
                    seasoningIngredients = recipe.ingredients.filter { it.groupType == IngredientGroupType.SEASONING },
                    steps = recipe.steps.ifEmpty { listOf(CookingStep(1, "")) },
                    photos = recipe.photos,
                    notes = recipe.notes ?: "",
                    rating = recipe.rating,
                    selectedContactIds = recipe.likedByContactIds.toSet(),
                    selectedTagNames = recipe.tags,
                    isEditing = true,
                    editingRecipeId = recipeId
                )
            } catch (e: Exception) {
                _events.send(AddRecipeEvent.Error("加载菜谱失败: ${e.message}"))
            }
        }
    }

    fun updateTitle(value: String) {
        _data.value = _data.value.copy(title = value)
        _dialog.value = _dialog.value.copy(titleError = null)
    }

    fun updateDescription(value: String) {
        _data.value = _data.value.copy(description = value)
    }

    fun updateCuisine(value: String) {
        _data.value = _data.value.copy(cuisine = value)
    }

    fun updateDifficulty(value: RecipeDifficulty) {
        _data.value = _data.value.copy(difficulty = value)
    }

    /**
     * #26 修复：`cookingTime` 改为 `Int?`，UI 层做 `value?.toString() ?: ""`。
     * 上限 [MAX_COOKING_TIME_MINUTES] 防止输入荒谬数值。
     */
    fun updateCookingTime(value: String) {
        val filtered = value.filter { it.isDigit() }.take(4).toIntOrNull() ?: return
        _data.value = _data.value.copy(cookingTime = filtered.coerceAtMost(MAX_COOKING_TIME_MINUTES))
    }

    /** #26 修复：`servings` 改为 `Int?`，与详情页 [RecipeDetailViewModel] 保持一致的上限。 */
    fun updateServings(value: String) {
        val filtered = value.filter { it.isDigit() }.take(2).toIntOrNull() ?: return
        _data.value = _data.value.copy(servings = filtered.coerceIn(1, MAX_SERVINGS))
    }

    fun updateNotes(value: String) {
        _data.value = _data.value.copy(notes = value)
    }

    fun updateRating(value: Int) {
        _data.value = _data.value.copy(rating = value)
    }

    fun updatePhotos(photos: List<String>) {
        _data.value = _data.value.copy(photos = photos)
    }

    /**
     * 追加新照片（限制上限 [MAX_PHOTOS]），不依赖 UI 层传入当前列表，避免回调捕获旧 state。
     */
    fun addPhotos(newPaths: List<String>) {
        val merged = (_data.value.photos + newPaths).take(MAX_PHOTOS)
        _data.value = _data.value.copy(photos = merged)
    }

    fun removePhotoAt(index: Int) {
        val photos = _data.value.photos.toMutableList()
        if (index !in photos.indices) return
        photos.removeAt(index)
        _data.value = _data.value.copy(photos = photos)
    }

    // 食材分组编辑
    fun addIngredient(groupType: IngredientGroupType) {
        val newIngredient = Ingredient("", "", "", groupType)
        _data.value = when (groupType) {
            IngredientGroupType.MAIN -> _data.value.copy(
                mainIngredients = _data.value.mainIngredients + newIngredient
            )
            IngredientGroupType.SUB -> _data.value.copy(
                subIngredients = _data.value.subIngredients + newIngredient
            )
            IngredientGroupType.SEASONING -> _data.value.copy(
                seasoningIngredients = _data.value.seasoningIngredients + newIngredient
            )
        }
    }

    fun updateIngredient(groupType: IngredientGroupType, index: Int, ingredient: Ingredient) {
        val current = currentIngredientList(groupType)
        if (index !in current.indices) return
        val updated = current.toMutableList().apply { this[index] = ingredient }
        _data.value = replaceIngredientList(groupType, updated)
    }

    fun removeIngredient(groupType: IngredientGroupType, index: Int) {
        val current = currentIngredientList(groupType)
        if (index !in current.indices) return
        val updated = current.toMutableList().apply { removeAt(index) }
        _data.value = replaceIngredientList(groupType, updated)
    }

    private fun currentIngredientList(groupType: IngredientGroupType): List<Ingredient> = when (groupType) {
        IngredientGroupType.MAIN -> _data.value.mainIngredients
        IngredientGroupType.SUB -> _data.value.subIngredients
        IngredientGroupType.SEASONING -> _data.value.seasoningIngredients
    }

    private fun replaceIngredientList(groupType: IngredientGroupType, list: List<Ingredient>): AddRecipeDataState =
        when (groupType) {
            IngredientGroupType.MAIN -> _data.value.copy(mainIngredients = list)
            IngredientGroupType.SUB -> _data.value.copy(subIngredients = list)
            IngredientGroupType.SEASONING -> _data.value.copy(seasoningIngredients = list)
        }

    // 步骤编辑
    fun addStep() {
        val newOrder = _data.value.steps.size + 1
        _data.value = _data.value.copy(
            steps = _data.value.steps + CookingStep(newOrder, "")
        )
    }

    fun updateStep(index: Int, description: String) {
        val steps = _data.value.steps
        if (index !in steps.indices) return
        _data.value = _data.value.copy(
            steps = steps.toMutableList().apply {
                this[index] = this[index].copy(description = description)
            }
        )
    }

    fun updateStepTimer(index: Int, timerSeconds: Int?) {
        val steps = _data.value.steps
        if (index !in steps.indices) return
        _data.value = _data.value.copy(
            steps = steps.toMutableList().apply {
                this[index] = this[index].copy(timerSeconds = timerSeconds)
            }
        )
    }

    fun removeStep(index: Int) {
        val steps = _data.value.steps
        if (index !in steps.indices) return
        val newSteps = steps.toMutableList().apply { removeAt(index) }
        // 重新分配序号
        _data.value = _data.value.copy(
            steps = newSteps.mapIndexed { i, step -> step.copy(order = i + 1) }
        )
    }

    fun moveStep(fromIndex: Int, toIndex: Int) {
        val steps = _data.value.steps.toMutableList()
        if (fromIndex !in steps.indices || toIndex !in steps.indices) return
        val moved = steps.removeAt(fromIndex)
        steps.add(toIndex, moved)
        _data.value = _data.value.copy(
            steps = steps.mapIndexed { i, step -> step.copy(order = i + 1) }
        )
    }

    // 联系人选择
    fun toggleContact(contactId: Long) {
        val current = _data.value.selectedContactIds
        _data.value = _data.value.copy(
            selectedContactIds = if (current.contains(contactId)) {
                current - contactId
            } else {
                current + contactId
            }
        )
    }

    fun showContactPicker() {
        _dialog.value = _dialog.value.copy(showContactPicker = true)
    }

    fun dismissContactPicker() {
        _dialog.value = _dialog.value.copy(showContactPicker = false)
    }

    // 标签
    fun toggleTag(tagName: String) {
        val current = _data.value.selectedTagNames
        _data.value = _data.value.copy(
            selectedTagNames = if (current.contains(tagName)) {
                current - tagName
            } else {
                current + tagName
            }
        )
    }

    fun showTagAddDialog() {
        _dialog.value = _dialog.value.copy(showTagAddDialog = true)
    }

    fun dismissTagAddDialog() {
        _dialog.value = _dialog.value.copy(showTagAddDialog = false)
    }

    /**
     * 新建标签。
     *
     * #3 修复：将"写库 + 状态更新"放在同一协程内并 `try/catch`，
     * 失败时通过 [events] 通知 UI 展示 Snackbar，避免 UI 已显示选中但库里不存在。
     */
    fun addNewTag(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            try {
                recipeTagRepository.insertTag(RecipeTag(name = trimmed))
                _data.value = _data.value.copy(
                    selectedTagNames = _data.value.selectedTagNames + trimmed
                )
                _events.send(AddRecipeEvent.TagChanged)
            } catch (e: Exception) {
                _events.send(AddRecipeEvent.Error("添加标签失败: ${e.message}"))
            }
        }
    }

    /**
     * 删除标签。
     *
     * #3 修复：与 [addNewTag] 一致，加 `try/catch` 并通过事件流通知 UI。
     */
    fun deleteTag(tag: RecipeTag) {
        viewModelScope.launch {
            try {
                recipeTagRepository.deleteTag(tag.id)
                _data.value = _data.value.copy(
                    selectedTagNames = _data.value.selectedTagNames - tag.name
                )
                _events.send(AddRecipeEvent.TagChanged)
            } catch (e: Exception) {
                _events.send(AddRecipeEvent.Error("删除标签失败: ${e.message}"))
            }
        }
    }

    /**
     * 保存菜谱。
     *
     * #3 修复：增加 `try/catch`，失败时通过 [events] 通知 UI。
     * #9 修复：移除 `onSuccess`/`onError` lambda 回调，改为事件流。
     */
    fun save() {
        val state = _data.value
        if (state.title.isBlank()) {
            _dialog.value = _dialog.value.copy(titleError = "请填写菜品名称")
            _events.trySend(AddRecipeEvent.Error("请填写菜品名称"))
            return
        }

        val draft = RecipeDraft(
            id = if (state.isEditing) state.editingRecipeId else 0,
            title = state.title,
            description = state.description,
            cuisine = state.cuisine,
            difficulty = state.difficulty,
            cookingTime = state.cookingTime?.toString() ?: "",
            servings = state.servings?.toString() ?: "",
            mainIngredients = state.mainIngredients,
            subIngredients = state.subIngredients,
            seasoningIngredients = state.seasoningIngredients,
            steps = state.steps,
            photos = state.photos,
            notes = state.notes,
            rating = state.rating,
            selectedContactIds = state.selectedContactIds,
            selectedTagNames = state.selectedTagNames
        )

        viewModelScope.launch {
            try {
                createRecipeUseCase.save(draft)
                _events.send(AddRecipeEvent.Saved)
            } catch (e: Exception) {
                _events.send(AddRecipeEvent.Error("保存失败: ${e.message}"))
            }
        }
    }
}
