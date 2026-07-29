package com.tang.prm.feature.reflect.album

import android.database.sqlite.SQLiteException
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.AlbumPhoto
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.usecase.PhotoAlbumAggregationUseCase
import com.tang.prm.domain.usecase.PhotoAlbumAggregateData
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.ObserveFavoritesUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.io.IOException

@ExtendWith(MockKExtension::class)
class PhotoAlbumViewModelTest {

    @MockK
    private lateinit var photoAlbumUseCase: PhotoAlbumAggregationUseCase

    @MockK
    private lateinit var favoriteToggleUseCase: FavoriteToggleUseCase

    @MockK
    private lateinit var observeFavoritesUseCase: ObserveFavoritesUseCase

    private lateinit var viewModel: PhotoAlbumViewModel

    private val testPhoto = AlbumPhoto(
        id = "p1", uri = "photo1.jpg", sourceType = SourceTypes.ALBUM_EVENT,
        sourceId = 1, sourceTitle = "Meetup",
        contactId = 1L, contactName = "Alice", contactAvatar = null,
        date = 1000L, location = null
    )

    private val testAggregateData = PhotoAlbumAggregateData(
        allPhotos = listOf(testPhoto),
        contacts = emptyList()
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        every { photoAlbumUseCase() } returns flowOf(testAggregateData)
        every { observeFavoritesUseCase.getFavoriteIds(SourceTypes.PHOTO) } returns flowOf(emptySet<Long>())
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } returns true

        viewModel = PhotoAlbumViewModel(photoAlbumUseCase, favoriteToggleUseCase, observeFavoritesUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_loadsPhotos() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.photos).isNotEmpty()
            assertThat(state.data.isLoading).isFalse()
        }
    }

    @Test
    fun init_extractsEventPhotos() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            val eventPhoto = state.data.photos.find { it.sourceType == SourceTypes.ALBUM_EVENT }
            assertThat(eventPhoto).isNotNull()
            assertThat(eventPhoto!!.sourceTitle).isEqualTo("Meetup")
        }
    }

    @Test
    fun init_computesStats() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.totalPhotoCount).isAtLeast(1)
        }
    }

    @Test
    fun filterByContact_updatesSelectedContactId() = runTest {
        viewModel.uiState.test {
            awaitItem()
            viewModel.filterByContact(1L)
            val state = awaitItem()
            assertThat(state.filter.selectedContactId).isEqualTo(1L)
        }
    }

    @Test
    fun filterBySourceType_updatesFilter() = runTest {
        viewModel.uiState.test {
            awaitItem()
            viewModel.filterBySourceType(SourceTypes.ALBUM_EVENT)
            val state = awaitItem()
            assertThat(state.filter.filterSourceType).isEqualTo(SourceTypes.ALBUM_EVENT)
        }
    }

    @Test
    fun clearFilters_resetsFilters() = runTest {
        viewModel.uiState.test {
            awaitItem()
            viewModel.filterByContact(1L)
            awaitItem()
            viewModel.filterBySourceType(SourceTypes.ALBUM_EVENT)
            awaitItem()
            viewModel.clearFilters()
            var state = awaitItem()
            while (state.filter.selectedContactId != null || state.filter.filterSourceType != null) {
                state = awaitItem()
            }
            assertThat(state.filter.selectedContactId == null).isTrue()
            assertThat(state.filter.filterSourceType == null).isTrue()
        }
    }

    // ====== P0 #4 toggleFavorite 错误路径测试 ======
    // 使用 advanceUntilIdle() 确保 viewModelScope.launch 中的回滚逻辑执行完毕，
    // 再断言最终状态。避免乐观更新与回滚之间的时序竞态。

    @Test
    fun toggleFavorite_failure_rollsBackFavoriteIds() = runTest {
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } throws IOException("io error")

        viewModel.toggleFavorite(testPhoto)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.data.favoritePhotoIds).doesNotContain(testPhoto.stableId)
    }

    @Test
    fun toggleFavorite_sqliteFailure_rollsBackFavoriteIds() = runTest {
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } throws SQLiteException("constraint")

        viewModel.toggleFavorite(testPhoto)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.data.favoritePhotoIds).doesNotContain(testPhoto.stableId)
    }

    // ====== P0 #1 失败事件通知测试 ======

    @Test
    fun toggleFavorite_failure_emitsFavoriteToggleFailedEvent() = runTest {
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } throws IOException("io error")

        viewModel.events.test {
            viewModel.toggleFavorite(testPhoto)
            advanceUntilIdle()
            assertThat(awaitItem()).isEqualTo(PhotoAlbumEvent.FavoriteToggleFailed)
        }
    }

    @Test
    fun toggleFavorite_sqliteFailure_emitsFavoriteToggleFailedEvent() = runTest {
        coEvery { favoriteToggleUseCase(any(), any(), any(), any()) } throws SQLiteException("constraint")

        viewModel.events.test {
            viewModel.toggleFavorite(testPhoto)
            advanceUntilIdle()
            assertThat(awaitItem()).isEqualTo(PhotoAlbumEvent.FavoriteToggleFailed)
        }
    }
}
