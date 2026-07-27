package com.tang.prm.feature.recipes

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Ingredient
import com.tang.prm.domain.model.IngredientGroupType
import com.tang.prm.domain.model.Recipe
import com.tang.prm.domain.model.RecipeDifficulty
import com.tang.prm.domain.repository.RecipeRepository
import com.tang.prm.domain.usecase.RecipeScalingUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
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
 * [RecipeDetailViewModel] 单元测试。
 *
 * 重点覆盖 P0/P1 修复点：
 * - #1 份数默认值一致性（`: 1` 而非 `: 0`）
 * - #2/#N1 详情页加载失败/空数据状态（loadError）
 * - #9 ViewModel 通过事件流而非回调通知 UI
 * - #25 adjustServings 上限校验
 * - #31 loadRecipe 移除早返回，确保从编辑页返回时刷新
 *
 * 注意：[RecipeDetailViewModel.uiState] 使用 `stateIn(WhileSubscribed)`，必须在测试中
 * 主动订阅才能让上游 combine 运行、`uiState.value` 反映最新状态。此处用
 * [keepUiStateActive] 在 backgroundScope 中保持订阅活跃。
 */
@ExtendWith(MockKExtension::class)
class RecipeDetailViewModelTest {

    @MockK
    private lateinit var recipeRepository: RecipeRepository

    private val recipeScalingUseCase = RecipeScalingUseCase()
    private lateinit var viewModel: RecipeDetailViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = RecipeDetailViewModel(recipeRepository, recipeScalingUseCase)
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

    private fun sampleRecipe(
        id: Long = 1L,
        servings: Int? = 4,
        isFavorite: Boolean = false,
        ingredients: List<Ingredient> = listOf(
            Ingredient("鸡蛋", "2", "个", IngredientGroupType.MAIN)
        )
    ) = Recipe(
        id = id,
        title = "番茄炒蛋",
        servings = servings,
        isFavorite = isFavorite,
        ingredients = ingredients,
        difficulty = RecipeDifficulty.EASY
    )

    // ─────────────────────────────────────────────────────────────
    // adjustServings
    // ─────────────────────────────────────────────────────────────

    @Test
    fun adjustServings_positiveDelta_incrementsByOne() = runTest {
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe(servings = 4)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.adjustServings(1)
        assertThat(viewModel.uiState.value.data.currentServings).isEqualTo(5)
    }

    @Test
    fun adjustServings_negativeDelta_decrementsButStopsAtOne() = runTest {
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe(servings = 2)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.adjustServings(-1)
        assertThat(viewModel.uiState.value.data.currentServings).isEqualTo(1)

        // 继续减不应低于 1
        viewModel.adjustServings(-5)
        assertThat(viewModel.uiState.value.data.currentServings).isEqualTo(1)
    }

    @Test
    fun adjustServings_capsAtMaxServings99() = runTest {
        // #25 修复：份数上限 99，防止连点产生荒谬数值
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe(servings = 98)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.adjustServings(1)
        assertThat(viewModel.uiState.value.data.currentServings).isEqualTo(99)
        // 已达上限，继续加不应突破
        viewModel.adjustServings(1)
        assertThat(viewModel.uiState.value.data.currentServings).isEqualTo(99)
    }

    @Test
    fun adjustServings_largePositiveDelta_capsAtMax() = runTest {
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe(servings = 1)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.adjustServings(1000)
        assertThat(viewModel.uiState.value.data.currentServings).isEqualTo(99)
    }

    // ─────────────────────────────────────────────────────────────
    // loadRecipe
    // ─────────────────────────────────────────────────────────────

    @Test
    fun loadRecipe_success_updatesRecipeAndServings() = runTest {
        val recipe = sampleRecipe(servings = 4)
        coEvery { recipeRepository.getRecipeById(1L) } returns recipe
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        val data = viewModel.uiState.value.data
        assertThat(data.recipe).isEqualTo(recipe)
        assertThat(data.currentServings).isEqualTo(4)
        assertThat(data.originalServings).isEqualTo(4)
        assertThat(data.isLoading).isFalse()
        assertThat(data.loadError).isNull()
    }

    @Test
    fun loadRecipe_nullServings_defaultsToOne() = runTest {
        // #1 修复：servings 为 null 时统一默认为 1，避免 originalServings=0 触发除零
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe(servings = null)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        val data = viewModel.uiState.value.data
        assertThat(data.currentServings).isEqualTo(1)
        assertThat(data.originalServings).isEqualTo(1)
    }

    @Test
    fun loadRecipe_recipeNotFound_setsLoadErrorAndNullRecipe() = runTest {
        // #2 修复：菜谱不存在时设置 loadError，UI 应展示 ErrorState 而非空白
        coEvery { recipeRepository.getRecipeById(99L) } returns null
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(99L)
        advanceUntilIdle()

        val data = viewModel.uiState.value.data
        assertThat(data.recipe).isNull()
        assertThat(data.loadError).isNotNull()
        assertThat(data.isLoading).isFalse()
    }

    @Test
    fun loadRecipe_repositoryThrows_setsLoadErrorAndResetsLoading() = runTest {
        // #N1 修复：仓库抛异常时必须有错误反馈，且 isLoading 必须复位
        coEvery { recipeRepository.getRecipeById(1L) } throws RuntimeException("DB connection lost")
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        val data = viewModel.uiState.value.data
        assertThat(data.recipe).isNull()
        assertThat(data.loadError).contains("加载失败")
        assertThat(data.isLoading).isFalse()
    }

    @Test
    fun loadRecipe_sameIdStillReloadsFromRepository() = runTest {
        // #31 修复：取消早返回。从编辑页返回时 recipeId 不变，但数据库内容可能已改。
        val original = sampleRecipe(id = 1L, servings = 4)
        val edited = original.copy(servings = 6, title = "修改后的菜名")

        coEvery { recipeRepository.getRecipeById(1L) } returnsMany listOf(original, edited)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.data.recipe?.title).isEqualTo("番茄炒蛋")

        // 再次加载同一 id，应从 DB 取最新数据
        viewModel.loadRecipe(1L)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.data.recipe?.title).isEqualTo("修改后的菜名")
        assertThat(viewModel.uiState.value.data.currentServings).isEqualTo(6)
    }

    @Test
    fun loadRecipe_clearsPreviousLoadErrorOnRetry() = runTest {
        // 重试时应清空上次的错误状态
        coEvery { recipeRepository.getRecipeById(1L) } throws RuntimeException("fail") andThen
            sampleRecipe(servings = 4)
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.data.loadError).isNotNull()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.data.loadError).isNull()
        assertThat(viewModel.uiState.value.data.recipe).isNotNull()
    }

    // ─────────────────────────────────────────────────────────────
    // scaledIngredients
    // ─────────────────────────────────────────────────────────────

    @Test
    fun scaledIngredients_doublesAmountWhenServingsDoubled() = runTest {
        val recipe = sampleRecipe(
            servings = 2,
            ingredients = listOf(Ingredient("鸡蛋", "2", "个", IngredientGroupType.MAIN))
        )
        coEvery { recipeRepository.getRecipeById(1L) } returns recipe
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.adjustServings(2) // 2 → 4
        val scaled = viewModel.uiState.value.data.scaledIngredients
        assertThat(scaled).hasSize(1)
        assertThat(scaled[0].amount).isEqualTo("4")
    }

    @Test
    fun scaledIngredients_keepsOriginalWhenServingsNull() = runTest {
        // originalServings=0/null 时不缩放，避免除零（#1 修复的下游保护）
        val recipe = sampleRecipe(
            servings = null,
            ingredients = listOf(Ingredient("鸡蛋", "2", "个", IngredientGroupType.MAIN))
        )
        coEvery { recipeRepository.getRecipeById(1L) } returns recipe
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        val scaled = viewModel.uiState.value.data.scaledIngredients
        assertThat(scaled).hasSize(1)
        assertThat(scaled[0].amount).isEqualTo("2")
    }

    // ─────────────────────────────────────────────────────────────
    // deleteRecipe（#9 事件流）
    // ─────────────────────────────────────────────────────────────

    @Test
    fun deleteRecipe_success_emitsDeletedEvent() = runTest {
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe()
        coEvery { recipeRepository.deleteRecipe(1L) } returns Unit
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.deleteRecipe()
            advanceUntilIdle()
            assertThat(awaitItem()).isEqualTo(RecipeDetailEvent.Deleted)
            expectNoEvents()
        }
    }

    @Test
    fun deleteRecipe_repositoryThrows_emitsErrorEvent() = runTest {
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe()
        coEvery { recipeRepository.deleteRecipe(1L) } throws RuntimeException("DB error")
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.deleteRecipe()
            advanceUntilIdle()
            val event = awaitItem()
            assertThat(event).isInstanceOf(RecipeDetailEvent.Error::class.java)
            assertThat((event as RecipeDetailEvent.Error).message).contains("删除失败")
        }
    }

    @Test
    fun deleteRecipe_success_closesDeleteConfirmDialog() = runTest {
        coEvery { recipeRepository.getRecipeById(1L) } returns sampleRecipe()
        coEvery { recipeRepository.deleteRecipe(1L) } returns Unit
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.showDeleteConfirm()
        assertThat(viewModel.uiState.value.dialog.showDeleteConfirm).isTrue()

        viewModel.deleteRecipe()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.dialog.showDeleteConfirm).isFalse()
    }

    @Test
    fun deleteRecipe_noRecipeLoaded_emitsNothing() = runTest {
        // 未加载菜谱时 deleteRecipe 应早返回，不调用仓库
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.deleteRecipe()
            advanceUntilIdle()
            expectNoEvents()
        }
        coVerify(exactly = 0) { recipeRepository.deleteRecipe(any()) }
    }

    // ─────────────────────────────────────────────────────────────
    // toggleFavorite
    // ─────────────────────────────────────────────────────────────

    @Test
    fun toggleFavorite_success_flipsFlagAndUpdatesRepository() = runTest {
        val recipe = sampleRecipe(isFavorite = false)
        coEvery { recipeRepository.getRecipeById(1L) } returns recipe
        coEvery { recipeRepository.updateRecipe(any()) } returns Unit
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.toggleFavorite()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.data.recipe?.isFavorite).isTrue()
        coVerify(exactly = 1) { recipeRepository.updateRecipe(match { it.isFavorite }) }
    }

    @Test
    fun toggleFavorite_repositoryThrows_emitsErrorEvent() = runTest {
        val recipe = sampleRecipe(isFavorite = false)
        coEvery { recipeRepository.getRecipeById(1L) } returns recipe
        coEvery { recipeRepository.updateRecipe(any()) } throws RuntimeException("fail")
        keepUiStateActive()
        advanceUntilIdle()

        viewModel.loadRecipe(1L)
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.toggleFavorite()
            advanceUntilIdle()
            assertThat(awaitItem()).isInstanceOf(RecipeDetailEvent.Error::class.java)
        }
        // 失败时不应翻转本地状态
        assertThat(viewModel.uiState.value.data.recipe?.isFavorite).isFalse()
    }
}
