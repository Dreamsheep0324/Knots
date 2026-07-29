package com.tang.prm.feature.reflect.thoughts

import android.database.sqlite.SQLiteException
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.model.Thought
import com.tang.prm.domain.model.ThoughtType
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.FavoriteRepository
import com.tang.prm.domain.repository.ThoughtRepository
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.ObserveFavoritesUseCase
import com.tang.prm.domain.usecase.ThoughtGamificationUseCase
import com.tang.prm.domain.usecase.ThoughtListUseCase
import com.tang.prm.domain.usecase.ThoughtWriteUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.io.IOException

@ExtendWith(MockKExtension::class)
class ThoughtsViewModelTest {

    @MockK
    private lateinit var thoughtRepository: ThoughtRepository

    @MockK
    private lateinit var contactRepository: ContactRepository

    @MockK
    private lateinit var favoriteRepository: FavoriteRepository

    private lateinit var favoriteToggleUseCase: FavoriteToggleUseCase
    private lateinit var observeFavoritesUseCase: ObserveFavoritesUseCase
    private lateinit var thoughtListUseCase: ThoughtListUseCase
    private lateinit var thoughtWriteUseCase: ThoughtWriteUseCase
    private lateinit var viewModel: ThoughtsViewModel

    private val testThought = Thought(id = 1, content = "Hello", type = ThoughtType.MURMUR)
    private val testFriendThought = Thought(id = 2, content = "Friend thought", type = ThoughtType.FRIEND, contactId = 1L)
    private val testContact = Contact(id = 1, name = "Alice")

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        every { thoughtRepository.getAllThoughts() } returns flowOf(listOf(testThought, testFriendThought))
        every { thoughtRepository.getTodoThoughts() } returns flowOf(emptyList<Thought>())
        every { contactRepository.getAllContacts() } returns flowOf(listOf(testContact))
        every { favoriteRepository.getFavoritesByType(SourceTypes.THOUGHT) } returns flowOf(emptyList())
        every { favoriteRepository.isFavorite(any<String>(), any()) } returns flowOf(false)

        favoriteToggleUseCase = FavoriteToggleUseCase(favoriteRepository)
        observeFavoritesUseCase = ObserveFavoritesUseCase(favoriteRepository)
        thoughtListUseCase = ThoughtListUseCase(thoughtRepository, contactRepository, ThoughtGamificationUseCase())
        thoughtWriteUseCase = ThoughtWriteUseCase(thoughtRepository)

        viewModel = ThoughtsViewModel(thoughtWriteUseCase, favoriteToggleUseCase, observeFavoritesUseCase, thoughtListUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_loadsThoughts() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.allThoughts).hasSize(2)
        }
    }

    @Test
    fun init_loadsContactThoughts() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.contactThoughts).hasSize(1)
            assertThat(state.data.contactThoughts[0].contact.name).isEqualTo("Alice")
        }
    }

    @Test
    fun onFilterSelected_friend_filtersByFriendType() = runTest {
        viewModel.onFilterSelected("friend")

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.selectedFilter).isEqualTo("friend")
            assertThat(state.data.filteredThoughts).hasSize(1)
            assertThat(state.data.filteredThoughts[0].type).isEqualTo(ThoughtType.FRIEND)
        }
    }

    @Test
    fun onFilterSelected_murmur_filtersByMurmurType() = runTest {
        viewModel.onFilterSelected("murmur")

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.selectedFilter).isEqualTo("murmur")
            assertThat(state.data.filteredThoughts).hasSize(1)
            assertThat(state.data.filteredThoughts[0].type).isEqualTo(ThoughtType.MURMUR)
        }
    }

    @Test
    fun onFilterSelected_all_showsAllThoughts() = runTest {
        viewModel.onFilterSelected("all")

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.filteredThoughts).hasSize(2)
        }
    }

    @Test
    fun insertThought_callsRepository() = runTest {
        coEvery { thoughtRepository.insertThought(any()) } returns 1L

        viewModel.insertThought("New thought", ThoughtType.PLAN)

        coVerify { thoughtRepository.insertThought(match { it.content == "New thought" && it.type == ThoughtType.PLAN }) }
    }

    @Test
    fun deleteThought_callsRepository() = runTest {
        coEvery { thoughtRepository.deleteThought(1L) } returns Unit

        viewModel.deleteThought(1L)

        coVerify { thoughtRepository.deleteThought(1L) }
    }

    @Test
    fun onContactFilterSelected_filtersByContact() = runTest {
        viewModel.onContactFilterSelected(1L)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.selectedContactId).isEqualTo(1L)
        }
    }

    @Test
    fun onContactFilterSelected_toggleOff() = runTest {
        viewModel.onContactFilterSelected(1L)
        viewModel.onContactFilterSelected(1L)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.selectedContactId).isNull()
        }
    }

    // ====== PR2 #6 SearchStateManager 搜索测试 ======

    @Test
    fun onSearchQueryChange_filtersByContent() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial state
            viewModel.onSearchQueryChange("hello")
            advanceTimeBy(300)
            val state = awaitItem()
            assertThat(state.data.filteredThoughts).hasSize(1)
            assertThat(state.data.filteredThoughts[0].content).isEqualTo("Hello")
        }
    }

    @Test
    fun onSearchQueryChange_filtersByContactName() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial state
            viewModel.onSearchQueryChange("alice")
            advanceTimeBy(300)
            val state = awaitItem()
            assertThat(state.data.filteredThoughts).hasSize(1)
            assertThat(state.data.filteredThoughts[0].contactId).isEqualTo(1L)
        }
    }

    @Test
    fun onSearchQueryChange_emptyQuery_showsAllThoughts() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial state
            viewModel.onSearchQueryChange("hello")
            advanceTimeBy(300)
            awaitItem() // filtered state
            viewModel.onSearchQueryChange("")
            val state = awaitItem()
            assertThat(state.data.filteredThoughts).hasSize(2)
        }
    }

    // ====== P0 #1 错误路径测试 ======

    @Test
    fun insertThought_failure_emitsSaveFailed() = runTest {
        coEvery { thoughtRepository.insertThought(any()) } throws IOException("disk full")

        viewModel.events.test {
            viewModel.insertThought("New thought", ThoughtType.PLAN)
            val event = awaitItem()
            assertThat(event).isEqualTo(ThoughtsEvent.SaveFailed)
        }
    }

    @Test
    fun insertThought_failure_keepsDialogOpen() = runTest {
        coEvery { thoughtRepository.insertThought(any()) } throws SQLiteException("constraint")

        viewModel.showAddDialog(ThoughtType.MURMUR)
        viewModel.insertThought("content", ThoughtType.MURMUR)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.dialog.showDialog).isTrue()
        }
    }

    @Test
    fun deleteThought_failure_emitsDeleteFailed() = runTest {
        coEvery { thoughtRepository.deleteThought(any()) } throws IOException("io error")

        viewModel.events.test {
            viewModel.deleteThought(1L)
            val event = awaitItem()
            assertThat(event).isEqualTo(ThoughtsEvent.DeleteFailed)
        }
    }

    @Test
    fun toggleFavorite_success_optimisticUpdate() = runTest {
        coEvery { favoriteRepository.toggleFavorite(any(), any(), any(), any()) } returns true

        viewModel.uiState.test {
            awaitItem()
            viewModel.toggleFavorite(1L, "Hello")
            val state = awaitItem()
            assertThat(state.data.favoriteIds).contains(1L)
        }
    }

    @Test
    fun toggleFavorite_failure_rollsBackAndEmitsEvent() = runTest {
        coEvery { favoriteRepository.toggleFavorite(any(), any(), any(), any()) } throws IOException("io")

        viewModel.events.test {
            viewModel.toggleFavorite(1L, "Hello")
            val event = awaitItem()
            assertThat(event).isEqualTo(ThoughtsEvent.FavoriteToggleFailed)
        }

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.data.favoriteIds).doesNotContain(1L)
        }
    }

    @Test
    fun toggleTodoDone_failure_emitsSaveFailed() = runTest {
        coEvery { thoughtRepository.updateThought(any()) } throws IOException("io")

        viewModel.events.test {
            viewModel.toggleTodoDone(testThought)
            val event = awaitItem()
            assertThat(event).isEqualTo(ThoughtsEvent.SaveFailed)
        }
    }

    @Test
    fun updateThought_failure_emitsSaveFailed() = runTest {
        coEvery { thoughtRepository.updateThought(any()) } throws IOException("io")

        viewModel.events.test {
            viewModel.updateThought(testThought)
            val event = awaitItem()
            assertThat(event).isEqualTo(ThoughtsEvent.SaveFailed)
        }
    }

}
