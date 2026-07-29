package com.tang.prm.feature.gifts

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Gift
import com.tang.prm.domain.model.GiftType
import com.tang.prm.domain.model.SaveResult
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.repository.GiftRepository
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.GiftListAggregateData
import com.tang.prm.domain.usecase.GiftRecord
import com.tang.prm.domain.usecase.ObserveGiftListUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class GiftsViewModelTest {

    @MockK
    private lateinit var giftRepository: GiftRepository

    @MockK
    private lateinit var favoriteToggleUseCase: FavoriteToggleUseCase

    @MockK
    private lateinit var observeGiftListUseCase: ObserveGiftListUseCase

    private lateinit var viewModel: GiftsViewModel

    private val contact = Contact(id = 1L, name = "Alice", avatar = "avatar.jpg")
    private val contact2 = Contact(id = 2L, name = "Bob", avatar = null)
    private val gift = Gift(
        id = 10L, contactId = 1L, giftName = "巧克力", giftType = GiftType.FOOD,
        date = 2000L, isSent = true
    )
    private val gift2 = Gift(
        id = 11L, contactId = 2L, giftName = "键盘", giftType = GiftType.DIGITAL,
        date = 3000L, isSent = false
    )
    private val gift3 = Gift(
        id = 12L, contactId = 1L, giftName = "诗集", giftType = GiftType.BOOKS,
        date = 4000L, isSent = true
    )

    private val aggregateFlow = MutableStateFlow(
        GiftListAggregateData(
            gifts = listOf(
                GiftRecord(gift = gift, contactName = "Alice", contactAvatar = "avatar.jpg")
            ),
            availableContacts = listOf(contact),
            favoriteGiftIds = emptySet()
        )
    )

    @BeforeEach
    fun setUp() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        every { observeGiftListUseCase() } returns aggregateFlow
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } returns true

        viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    @DisplayName("初始加载")
    inner class InitTest {

        @Test
        fun loadsGiftsAndMapsContactName() = runTest {
            viewModel.uiState.test {
                val state = awaitItem()
                assertThat(state.data.allGifts).hasSize(1)
                assertThat(state.data.allGifts[0].giftName).isEqualTo("巧克力")
                assertThat(state.data.allGifts[0].contactName).isEqualTo("Alice")
                assertThat(state.data.allGifts[0].contactAvatar).isEqualTo("avatar.jpg")
            }
        }

        @Test
        fun unknownContact_fallsBackToDefaultName() = runTest {
            val giftWithUnknownContact = gift.copy(contactId = 999L)
            every { observeGiftListUseCase() } returns flowOf(
                GiftListAggregateData(
                    gifts = listOf(
                        GiftRecord(gift = giftWithUnknownContact, contactName = "未知人物", contactAvatar = null)
                    ),
                    availableContacts = listOf(contact),
                    favoriteGiftIds = emptySet()
                )
            )

            val vm = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)

            vm.uiState.test {
                val state = awaitItem()
                assertThat(state.data.allGifts[0].contactName).isEqualTo("未知人物")
            }
        }

        @Test
        fun loadsAvailableContacts() = runTest {
            viewModel.uiState.test {
                val state = awaitItem()
                assertThat(state.data.availableContacts).hasSize(1)
                assertThat(state.data.availableContacts[0].name).isEqualTo("Alice")
            }
        }

        @Test
        fun isLoading_falseAfterLoad() = runTest {
            viewModel.uiState.test {
                val state = awaitItem()
                assertThat(state.data.isLoading).isFalse()
            }
        }

        @Test
        fun displayList_initiallyEqualsAllGifts() = runTest {
            viewModel.uiState.test {
                val state = awaitItem()
                assertThat(state.data.displayList).hasSize(1)
                assertThat(state.data.displayList).isEqualTo(state.data.allGifts)
            }
        }
    }

    @Nested
    @DisplayName("筛选")
    inner class FilterTest {

        // 复用多个礼物 + 联系人的聚合流，便于筛选断言
        private fun buildMultiGiftFlow(): MutableStateFlow<GiftListAggregateData> {
            val gifts = listOf(
                GiftRecord(gift = gift, contactName = "Alice", contactAvatar = "avatar.jpg"),
                GiftRecord(gift = gift2, contactName = "Bob", contactAvatar = null),
                GiftRecord(gift = gift3, contactName = "Alice", contactAvatar = "avatar.jpg")
            )
            return MutableStateFlow(
                GiftListAggregateData(
                    gifts = gifts,
                    availableContacts = listOf(contact, contact2),
                    favoriteGiftIds = emptySet()
                )
            )
        }

        @Test
        fun updateGiftTypeFilter_filtersDisplayListByType() = runTest {
            val flow = buildMultiGiftFlow()
            every { observeGiftListUseCase() } returns flow
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()

            // 初始：3 条
            assertThat(viewModel.uiState.value.data.displayList).hasSize(3)
            assertThat(viewModel.uiState.value.data.allGifts).hasSize(3)

            // 筛选 FOOD 类型（gift.id=10）
            viewModel.updateGiftTypeFilter(GiftType.FOOD)
            advanceUntilIdle()
            val foodList = viewModel.uiState.value.data.displayList
            assertThat(foodList).hasSize(1)
            assertThat(foodList[0].giftName).isEqualTo("巧克力")
            assertThat(viewModel.uiState.value.data.selectedGiftType).isEqualTo(GiftType.FOOD)
            // allGifts 不受筛选影响
            assertThat(viewModel.uiState.value.data.allGifts).hasSize(3)
            job.cancel()
        }

        @Test
        fun updateGiftTypeFilter_null_clearsTypeFilter() = runTest {
            val flow = buildMultiGiftFlow()
            every { observeGiftListUseCase() } returns flow
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()

            viewModel.updateGiftTypeFilter(GiftType.BOOKS)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.displayList).hasSize(1)

            // 传入 null 清除筛选
            viewModel.updateGiftTypeFilter(null)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.displayList).hasSize(3)
            assertThat(viewModel.uiState.value.data.selectedGiftType).isNull()
            job.cancel()
        }

        @Test
        fun filterByContact_filtersDisplayListByContactId() = runTest {
            val flow = buildMultiGiftFlow()
            every { observeGiftListUseCase() } returns flow
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()

            // 筛选 Alice (id=1)：gift + gift3，共 2 条
            viewModel.filterByContact(1L)
            advanceUntilIdle()
            val aliceList = viewModel.uiState.value.data.displayList
            assertThat(aliceList).hasSize(2)
            assertThat(aliceList.all { it.contactName == "Alice" }).isTrue()
            assertThat(viewModel.uiState.value.data.selectedContactId).isEqualTo(1L)
            job.cancel()
        }

        @Test
        fun clearContactFilter_restoresFullDisplayList() = runTest {
            val flow = buildMultiGiftFlow()
            every { observeGiftListUseCase() } returns flow
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()

            viewModel.filterByContact(2L)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.displayList).hasSize(1)

            viewModel.clearContactFilter()
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.displayList).hasSize(3)
            assertThat(viewModel.uiState.value.data.selectedContactId).isNull()
            job.cancel()
        }

        @Test
        fun combinedTypeAndContactFilter_intersectsResults() = runTest {
            val flow = buildMultiGiftFlow()
            every { observeGiftListUseCase() } returns flow
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()

            // 组合：Alice + BOOKS → 仅 gift3
            viewModel.filterByContact(1L)
            viewModel.updateGiftTypeFilter(GiftType.BOOKS)
            advanceUntilIdle()
            val combined = viewModel.uiState.value.data.displayList
            assertThat(combined).hasSize(1)
            assertThat(combined[0].giftName).isEqualTo("诗集")
            assertThat(combined[0].contactName).isEqualTo("Alice")
            job.cancel()
        }

        @Test
        fun filterWithNoMatch_returnsEmptyDisplayList() = runTest {
            val flow = buildMultiGiftFlow()
            every { observeGiftListUseCase() } returns flow
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()

            // 筛选 TOYS 类型（无匹配）
            viewModel.updateGiftTypeFilter(GiftType.TOYS)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.displayList).isEmpty()
            assertThat(viewModel.uiState.value.data.allGifts).hasSize(3)
            job.cancel()
        }
    }

    @Nested
    @DisplayName("收藏")
    inner class FavoriteTest {

        @Test
        fun toggleFavorite_addsToFavoriteSet() = runTest {
            val baseAggregate = GiftListAggregateData(
                gifts = listOf(GiftRecord(gift = gift, contactName = "Alice", contactAvatar = "avatar.jpg")),
                availableContacts = listOf(contact),
                favoriteGiftIds = emptySet()
            )
            val aggregateFlowWithFav = MutableStateFlow(baseAggregate)
            every { observeGiftListUseCase() } returns aggregateFlowWithFav
            coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } answers {
                val sourceId = secondArg<Long>()
                val current = aggregateFlowWithFav.value
                aggregateFlowWithFav.value = current.copy(favoriteGiftIds = current.favoriteGiftIds + sourceId)
                true
            }
            // 重新创建 viewModel 以使用新的 aggregate flow
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()
            viewModel.toggleFavorite(10L, "巧克力", "Alice")
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.favoriteGiftIds).contains(10L)
            job.cancel()
        }

        @Test
        fun toggleFavoriteTwice_removesFromFavoriteSet() = runTest {
            val baseAggregate = GiftListAggregateData(
                gifts = listOf(GiftRecord(gift = gift, contactName = "Alice", contactAvatar = "avatar.jpg")),
                availableContacts = listOf(contact),
                favoriteGiftIds = emptySet()
            )
            val aggregateFlowWithFav = MutableStateFlow(baseAggregate)
            every { observeGiftListUseCase() } returns aggregateFlowWithFav
            // T-1 修复：用 toggleCount 交替 add/remove，真正测试"二次切换移除"逻辑
            var toggleCount = 0
            coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } answers {
                val sourceId = secondArg<Long>()
                val current = aggregateFlowWithFav.value
                toggleCount++
                aggregateFlowWithFav.value = if (toggleCount % 2 == 1) {
                    current.copy(favoriteGiftIds = current.favoriteGiftIds + sourceId)
                } else {
                    current.copy(favoriteGiftIds = current.favoriteGiftIds - sourceId)
                }
                true
            }
            viewModel = GiftsViewModel(giftRepository, favoriteToggleUseCase, observeGiftListUseCase)
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()

            // 第一次 toggle：添加
            viewModel.toggleFavorite(10L, "巧克力", "Alice")
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.favoriteGiftIds).contains(10L)

            // 第二次 toggle：移除
            viewModel.toggleFavorite(10L, "巧克力", "Alice")
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.favoriteGiftIds).doesNotContain(10L)
            job.cancel()
        }

        @Test
        fun toggleFavorite_callsUseCaseWithCorrectParams() = runTest {
            viewModel.toggleFavorite(10L, "巧克力", "Alice")
            coVerify {
                favoriteToggleUseCase(
                    type = SourceTypes.GIFT,
                    sourceId = 10L,
                    title = "巧克力",
                    description = "来自Alice的礼物"
                )
            }
        }
    }

    @Nested
    @DisplayName("增删改")
    inner class CrudTest {

        @Test
        fun deleteGift_callsRepository() = runTest {
            coEvery { giftRepository.deleteGiftById(any()) } returns Unit
            viewModel.deleteGift(10L)
            coVerify { giftRepository.deleteGiftById(10L) }
        }

        @Test
        fun addGift_callsSaveGiftWithPhotos() = runTest {
            val giftRecord = GiftRecord(
                gift = gift, contactName = "Alice", contactAvatar = null
            )
            coEvery { giftRepository.saveGiftWithPhotos(any(), any()) } returns SaveResult(1L, 0)
            viewModel.addGift(giftRecord)
            coVerify { giftRepository.saveGiftWithPhotos(any(), any()) }
        }

        @Test
        fun addGift_withPhotoErrors_setsDialogErrorCount() = runTest {
            val job = launch { viewModel.uiState.collect { } }
            advanceUntilIdle()
            val giftRecord = GiftRecord(
                gift = gift, contactName = "Alice", contactAvatar = null
            )
            coEvery { giftRepository.saveGiftWithPhotos(any(), any()) } returns SaveResult(1L, 2)
            viewModel.addGift(giftRecord)
            // 等待协程完成
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.dialog.photoSaveErrorCount).isEqualTo(2)
            job.cancel()
        }

        @Test
        fun clearPhotoSaveError_resetsCount() {
            viewModel.clearPhotoSaveError()
            assertThat(viewModel.uiState.value.dialog.photoSaveErrorCount).isEqualTo(0)
        }

        @Test
        fun updateGift_callsRepositoryWithUpdatedAt() = runTest {
            coEvery { giftRepository.updateGift(any()) } returns Unit
            val giftRecord = GiftRecord(
                gift = gift, contactName = "Alice", contactAvatar = null
            )
            viewModel.updateGift(giftRecord)
            coVerify { giftRepository.updateGift(match { it.updatedAt > 0 }) }
        }
    }

    @Nested
    @DisplayName("getGiftFlow")
    inner class GetGiftFlowTest {

        @Test
        fun returnsFlowFromRepository() = runTest {
            every { giftRepository.getGiftById(any()) } returns flowOf(gift)
            val result = viewModel.getGiftFlow(10L).first()
            assertThat(result).isNotNull()
            assertThat(result?.giftName).isEqualTo("巧克力")
        }
    }
}
