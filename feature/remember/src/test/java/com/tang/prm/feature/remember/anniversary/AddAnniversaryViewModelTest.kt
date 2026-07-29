package com.tang.prm.feature.remember.anniversary

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Anniversary
import com.tang.prm.domain.model.AnniversaryType
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.repository.AnniversaryRepository
import com.tang.prm.domain.repository.ContactRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MockKExtension::class)
class AddAnniversaryViewModelTest {

    private lateinit var anniversaryRepository: AnniversaryRepository
    private lateinit var contactRepository: ContactRepository
    private lateinit var viewModel: AddAnniversaryViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        anniversaryRepository = mockk()
        contactRepository = mockk()

        coEvery { contactRepository.getAllContacts() } returns flowOf(emptyList())
        coEvery { anniversaryRepository.insertAnniversary(any()) } returns 1L
        coEvery { anniversaryRepository.updateAnniversary(any()) } returns Unit

        val savedStateHandle = SavedStateHandle(mapOf("anniversaryId" to 0L))
        viewModel = AddAnniversaryViewModel(
            anniversaryRepository,
            contactRepository,
            savedStateHandle
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveAnniversaryCallsInsert() = runTest {
        viewModel.updateName("Test Anniversary")
        viewModel.updateSelectedType(AnniversaryType.BIRTHDAY)
        viewModel.saveAnniversary()
        coVerify { anniversaryRepository.insertAnniversary(any()) }
    }

    @Test
    fun saveAnniversaryWithBlankNameDoesNotCallInsert() = runTest {
        viewModel.saveAnniversary()
        coVerify(exactly = 0) { anniversaryRepository.insertAnniversary(any()) }
    }

    // T-2 补充：编辑加载、联系人预填、hasUnsavedChanges、isSaved

    @Test
    fun loadAnniversaryPopulatesUiStateForEditing() = runTest {
        val existing = Anniversary(
            id = 1L,
            name = "现有纪念",
            type = AnniversaryType.BIRTHDAY,
            date = 1000L,
            isRepeat = true
        )
        coEvery { anniversaryRepository.getAnniversaryById(1L) } returns flowOf(existing)

        val savedStateHandle = SavedStateHandle(mapOf("anniversaryId" to 1L))
        viewModel = AddAnniversaryViewModel(
            anniversaryRepository,
            contactRepository,
            savedStateHandle
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.isEditing).isTrue()
        assertThat(state.name).isEqualTo("现有纪念")
        assertThat(state.id).isEqualTo(1L)
    }

    @Test
    fun loadPresetContactPopulatesContactInfo() = runTest {
        val contact = Contact(id = 5L, name = "张三")
        coEvery { contactRepository.getAllContacts() } returns flowOf(listOf(contact))

        val savedStateHandle = SavedStateHandle(mapOf("anniversaryId" to 0L, "contactId" to 5L))
        viewModel = AddAnniversaryViewModel(
            anniversaryRepository,
            contactRepository,
            savedStateHandle
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.contactId).isEqualTo(5L)
        assertThat(state.contactName).isEqualTo("张三")
        assertThat(state.hasUnsavedChanges).isTrue()
    }

    @Test
    fun updateNameMarksUnsavedChanges() = runTest {
        viewModel.updateName("新名称")
        assertThat(viewModel.uiState.value.hasUnsavedChanges).isTrue()
        assertThat(viewModel.uiState.value.name).isEqualTo("新名称")
    }

    @Test
    fun saveAnniversarySetsIsSavedFlag() = runTest {
        viewModel.updateName("测试")
        viewModel.saveAnniversary()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isSaved).isTrue()
    }
}
