package com.tang.prm.feature.recipes

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Recipe
import com.tang.prm.domain.model.RecipeDifficulty
import com.tang.prm.domain.model.RecipeTag
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.RecipeRepository
import com.tang.prm.domain.repository.RecipeTagRepository
import com.tang.prm.domain.usecase.CreateRecipeUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

/**
 * [AddRecipeViewModel] 单元测试。
 *
 * 重点覆盖 P0/P1 修复点：
 * - #3 标签新增/删除竞态条件（写库失败时 UI 状态不应回滚不一致）
 * - #9 ViewModel 通过事件流而非 lambda 回调通知 UI
 * - #14 AddRecipeDataState + AddRecipeDialogState 拆分
 * - #25/#26 servings/cookingTime 输入校验与上限
 *
 * 注意：[AddRecipeViewModel.uiState] 使用 `stateIn(WhileSubscribed)`，必须在测试中
 * 主动订阅才能让上游 combine 运行、`uiState.value` 反映最新状态。此处用
 * `backgroundScope.launch { viewModel.uiState.collect { } }` 保持订阅活跃。
 */
@ExtendWith(MockKExtension::class)
class AddRecipeViewModelTest {

    @MockK
    private lateinit var recipeRepository: RecipeRepository

    @MockK
    private lateinit var recipeTagRepository: RecipeTagRepository

    @MockK
    private lateinit var contactRepository: ContactRepository

    private lateinit var createRecipeUseCase: CreateRecipeUseCase
    private lateinit var viewModel: AddRecipeViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { recipeTagRepository.getAllTags() } returns flowOf(emptyList())
        coEvery { contactRepository.getAllContacts() } returns flowOf(emptyList())
        createRecipeUseCase = CreateRecipeUseCase(recipeRepository)
        viewModel = AddRecipeViewModel(
            recipeRepository = recipeRepository,
            recipeTagRepository = recipeTagRepository,
            contactRepository = contactRepository,
            createRecipeUseCase = createRecipeUseCase
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * 启动一个后台收集器保持 uiState 订阅活跃，使 `viewModel.uiState.value` 反映最新状态。
     * 配合 [UnconfinedTestDispatcher] 与 [advanceUntilIdle]，初始状态会立即传播。
     *
     * 使用 [TestScope.backgroundScope] 而非 [TestScope] 本身：backgroundScope 中的协程
     * 在测试结束时自动取消且不会触发 [kotlinx.coroutines.test.UncompletedCoroutinesError]，
     * 适合 `uiState.collect { }` 这类永不完成的订阅。
     */
    private fun TestScope.keepUiStateActive() = backgroundScope.launch { viewModel.uiState.collect { } }

    // ─────────────────────────────────────────────────────────────
    // addNewTag（#3 竞态条件修复）
    // ─────────────────────────────────────────────────────────────

    @Test
    fun addNewTag_success_insertsTagAndUpdatesSelection() = runTest {
        coEvery { recipeTagRepository.insertTag(any()) } returns 1L
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.addNewTag("川菜")
            advanceUntilIdle()
            assertThat(awaitItem()).isEqualTo(AddRecipeEvent.TagChanged)
        }

        assertThat(viewModel.uiState.value.data.selectedTagNames).contains("川菜")
        coVerify(exactly = 1) { recipeTagRepository.insertTag(match { it.name == "川菜" }) }
    }

    @Test
    fun addNewTag_repositoryThrows_doesNotUpdateSelectedTagNames() = runTest {
        // #3 修复：写库失败时 UI 状态不应回滚不一致——selectedTagNames 不应包含未真正写入的标签
        coEvery { recipeTagRepository.insertTag(any()) } throws RuntimeException("unique constraint")
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.addNewTag("失败标签")
            advanceUntilIdle()
            assertThat(awaitItem()).isInstanceOf(AddRecipeEvent.Error::class.java)
        }

        // 关键：失败时 selectedTagNames 不应包含该标签
        assertThat(viewModel.uiState.value.data.selectedTagNames).doesNotContain("失败标签")
    }

    @Test
    fun addNewTag_blankOrWhitespaceName_doesNothing() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.addNewTag("")
        viewModel.addNewTag("   ")
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.data.selectedTagNames).isEmpty()
        coVerify(exactly = 0) { recipeTagRepository.insertTag(any()) }
    }

    @Test
    fun addNewTag_trimsNameBeforeInsert() = runTest {
        coEvery { recipeTagRepository.insertTag(any()) } returns 1L
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.addNewTag("  川菜  ")
        advanceUntilIdle()

        coVerify { recipeTagRepository.insertTag(match { it.name == "川菜" }) }
        assertThat(viewModel.uiState.value.data.selectedTagNames).contains("川菜")
        assertThat(viewModel.uiState.value.data.selectedTagNames).doesNotContain("  川菜  ")
    }

    // ─────────────────────────────────────────────────────────────
    // deleteTag（#3 竞态条件修复）
    // ─────────────────────────────────────────────────────────────

    @Test
    fun deleteTag_success_removesFromSelection() = runTest {
        coEvery { recipeTagRepository.insertTag(any()) } returns 1L
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.addNewTag("川菜")
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.data.selectedTagNames).contains("川菜")

        coEvery { recipeTagRepository.deleteTag(any()) } returns Unit
        viewModel.deleteTag(RecipeTag(id = 1L, name = "川菜"))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.data.selectedTagNames).doesNotContain("川菜")
    }

    @Test
    fun deleteTag_repositoryThrows_keepsSelectionAndEmitsError() = runTest {
        coEvery { recipeTagRepository.insertTag(any()) } returns 1L
        keepUiStateActive()
        advanceUntilIdle()

        // 从 addNewTag 阶段就订阅 events：Channel.BUFFERED 会缓存 addNewTag 发出的 TagChanged，
        // 若延后订阅，awaitItem() 会先取到 TagChanged 而非 deleteTag 的 Error。
        viewModel.events.test {
            viewModel.addNewTag("川菜")
            advanceUntilIdle()
            // 消费 addNewTag 的 TagChanged 事件
            assertThat(awaitItem()).isEqualTo(AddRecipeEvent.TagChanged)

            coEvery { recipeTagRepository.deleteTag(any()) } throws RuntimeException("fail")
            viewModel.deleteTag(RecipeTag(id = 1L, name = "川菜"))
            advanceUntilIdle()
            assertThat(awaitItem()).isInstanceOf(AddRecipeEvent.Error::class.java)
        }

        // 失败时不应从 selectedTagNames 移除
        assertThat(viewModel.uiState.value.data.selectedTagNames).contains("川菜")
    }

    // ─────────────────────────────────────────────────────────────
    // save（#3/#9 修复）
    // ─────────────────────────────────────────────────────────────

    @Test
    fun save_blankTitle_emitsErrorAndSetsTitleError() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.save()
            advanceUntilIdle()
            val event = awaitItem()
            assertThat(event).isInstanceOf(AddRecipeEvent.Error::class.java)
            assertThat((event as AddRecipeEvent.Error).message).contains("名称")
        }

        // titleError 应同步设置到 DialogState（#14 拆分后的瞬态字段）
        assertThat(viewModel.uiState.value.dialog.titleError).isNotNull()
        coVerify(exactly = 0) { recipeRepository.saveRecipeWithPhotos(any(), any()) }
    }

    @Test
    fun save_success_emitsSavedEvent() = runTest {
        coEvery { recipeRepository.saveRecipeWithPhotos(any(), any()) } returns
            com.tang.prm.domain.model.SaveResult(id = 1L, failedPhotoCount = 0)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.updateTitle("番茄炒蛋")

        viewModel.events.test {
            viewModel.save()
            advanceUntilIdle()
            assertThat(awaitItem()).isEqualTo(AddRecipeEvent.Saved)
        }
    }

    @Test
    fun save_repositoryThrows_emitsErrorEvent() = runTest {
        coEvery { recipeRepository.saveRecipeWithPhotos(any(), any()) } throws RuntimeException("DB full")
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.updateTitle("番茄炒蛋")

        viewModel.events.test {
            viewModel.save()
            advanceUntilIdle()
            val event = awaitItem()
            assertThat(event).isInstanceOf(AddRecipeEvent.Error::class.java)
            assertThat((event as AddRecipeEvent.Error).message).contains("保存失败")
        }
    }

    @Test
    fun save_editingWithExistingId_callsUpdateRecipe() = runTest {
        // 编辑模式下应调用 updateRecipe 而非 saveRecipeWithPhotos
        val existingRecipe = Recipe(id = 5L, title = "番茄炒蛋", servings = 2)
        coEvery { recipeRepository.getRecipeById(5L) } returns existingRecipe
        coEvery { recipeRepository.updateRecipe(any()) } returns Unit
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadForEdit(5L)
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.save()
            advanceUntilIdle()
            assertThat(awaitItem()).isEqualTo(AddRecipeEvent.Saved)
        }

        coVerify(exactly = 1) { recipeRepository.updateRecipe(any()) }
        coVerify(exactly = 0) { recipeRepository.saveRecipeWithPhotos(any(), any()) }
    }

    // ─────────────────────────────────────────────────────────────
    // updateCookingTime / updateServings（#25/#26 修复）
    // ─────────────────────────────────────────────────────────────

    @Test
    fun updateCookingTime_validDigits_updatesValue() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.updateCookingTime("30")
        assertThat(viewModel.uiState.value.data.cookingTime).isEqualTo(30)

        viewModel.updateCookingTime("120")
        assertThat(viewModel.uiState.value.data.cookingTime).isEqualTo(120)
    }

    @Test
    fun updateCookingTime_nonDigits_ignored() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        // #26 修复：非数字输入应被忽略，不写入 null 或异常值
        viewModel.updateCookingTime("abc")
        assertThat(viewModel.uiState.value.data.cookingTime).isNull()

        // "3.5" 过滤小数点后得 "35"
        viewModel.updateCookingTime("3.5")
        assertThat(viewModel.uiState.value.data.cookingTime).isEqualTo(35)
    }

    @Test
    fun updateCookingTime_capsAtMax9999() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.updateCookingTime("99999")
        assertThat(viewModel.uiState.value.data.cookingTime)
            .isEqualTo(AddRecipeViewModel.MAX_COOKING_TIME_MINUTES)
    }

    @Test
    fun updateServings_capsAtMax99() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        // #25/#26 修复：份数上限 99
        viewModel.updateServings("999")
        assertThat(viewModel.uiState.value.data.servings).isEqualTo(AddRecipeViewModel.MAX_SERVINGS)
    }

    @Test
    fun updateServings_zeroOrNegative_keepsMinAtOne() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        // 下限为 1，不允许 0
        viewModel.updateServings("0")
        // "0".toIntOrNull() = 0，coerceIn(1, 99) → 1
        assertThat(viewModel.uiState.value.data.servings).isEqualTo(1)
    }

    // ─────────────────────────────────────────────────────────────
    // toggleContact
    // ─────────────────────────────────────────────────────────────

    @Test
    fun toggleContact_addsWhenAbsent_removesWhenPresent() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.toggleContact(10L)
        assertThat(viewModel.uiState.value.data.selectedContactIds).contains(10L)

        viewModel.toggleContact(10L)
        assertThat(viewModel.uiState.value.data.selectedContactIds).doesNotContain(10L)
    }

    @Test
    fun toggleContact_supportsMultipleContacts() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.toggleContact(1L)
        viewModel.toggleContact(2L)
        viewModel.toggleContact(3L)

        assertThat(viewModel.uiState.value.data.selectedContactIds).containsExactly(1L, 2L, 3L)

        viewModel.toggleContact(2L)
        assertThat(viewModel.uiState.value.data.selectedContactIds).containsExactly(1L, 3L)
    }

    // ─────────────────────────────────────────────────────────────
    // toggleTag
    // ─────────────────────────────────────────────────────────────

    @Test
    fun toggleTag_addsWhenAbsent_removesWhenPresent() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.toggleTag("家常")
        assertThat(viewModel.uiState.value.data.selectedTagNames).contains("家常")

        viewModel.toggleTag("家常")
        assertThat(viewModel.uiState.value.data.selectedTagNames).doesNotContain("家常")
    }

    // ─────────────────────────────────────────────────────────────
    // loadForEdit
    // ─────────────────────────────────────────────────────────────

    @Test
    fun loadForEdit_recipeNotFound_emitsErrorEvent() = runTest {
        coEvery { recipeRepository.getRecipeById(99L) } returns null
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.loadForEdit(99L)
            advanceUntilIdle()
            assertThat(awaitItem()).isInstanceOf(AddRecipeEvent.Error::class.java)
        }
        assertThat(viewModel.uiState.value.data.isEditing).isFalse()
    }

    @Test
    fun loadForEdit_recipeFound_populatesFormState() = runTest {
        val recipe = Recipe(
            id = 5L, title = "番茄炒蛋", description = "简单家常", cuisine = "中式",
            difficulty = RecipeDifficulty.MEDIUM, servings = 4, cookingTime = 20,
            tags = listOf("家常"), rating = 4
        )
        coEvery { recipeRepository.getRecipeById(5L) } returns recipe
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadForEdit(5L)
        advanceUntilIdle()

        val data = viewModel.uiState.value.data
        assertThat(data.isEditing).isTrue()
        assertThat(data.editingRecipeId).isEqualTo(5L)
        assertThat(data.title).isEqualTo("番茄炒蛋")
        assertThat(data.description).isEqualTo("简单家常")
        assertThat(data.cuisine).isEqualTo("中式")
        assertThat(data.difficulty).isEqualTo(RecipeDifficulty.MEDIUM)
        assertThat(data.servings).isEqualTo(4)
        assertThat(data.cookingTime).isEqualTo(20)
        assertThat(data.rating).isEqualTo(4)
        assertThat(data.selectedTagNames).contains("家常")
    }

    @Test
    fun loadForEdit_zeroId_doesNothing() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadForEdit(0L)
        advanceUntilIdle()

        coVerify(exactly = 0) { recipeRepository.getRecipeById(any()) }
        assertThat(viewModel.uiState.value.data.isEditing).isFalse()
    }

    @Test
    fun updateTitle_clearsTitleError() = runTest {
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.save() // title 为空，触发 titleError
        viewModel.updateTitle("番茄炒蛋")
        assertThat(viewModel.uiState.value.dialog.titleError).isNull()
    }
}
