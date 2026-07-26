package com.tang.prm.feature.people.contacts

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.PersonRelation
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.CustomTypeRepository
import com.tang.prm.domain.repository.PersonRelationRepository
import com.tang.prm.domain.usecase.ContactFormReferenceData
import com.tang.prm.domain.usecase.CreateContactUseCase
import com.tang.prm.domain.usecase.DeleteCustomTypeUseCase
import com.tang.prm.domain.usecase.ObserveContactFormReferenceDataUseCase
import com.tang.prm.domain.usecase.PersonRelationFailure
import com.tang.prm.domain.usecase.SaveContactFormException
import com.tang.prm.domain.usecase.SaveContactFormUseCase
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.people.contacts.components.PersonRelationDraft
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class AddContactViewModelTest {

    private lateinit var createContactUseCase: CreateContactUseCase
    private lateinit var observeReferenceDataUseCase: ObserveContactFormReferenceDataUseCase
    private lateinit var customTypeRepository: CustomTypeRepository
    private lateinit var deleteCustomTypeUseCase: DeleteCustomTypeUseCase
    private lateinit var personRelationRepository: PersonRelationRepository
    private lateinit var contactRepository: ContactRepository
    private lateinit var saveContactFormUseCase: SaveContactFormUseCase
    private lateinit var viewModel: AddContactViewModel

    private val referenceData = ContactFormReferenceData()

    /** birthday 用 DateUtils 做往返：parseDateToMillis("1990-05-20") -> formatDate -> "1990-05-20" */
    private val testContact = Contact(
        id = 1L,
        name = "测试联系人",
        birthday = DateUtils.parseDateToMillis("1990-05-20"),
        intimacyScore = 70
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        createContactUseCase = mockk()
        observeReferenceDataUseCase = mockk()
        customTypeRepository = mockk()
        deleteCustomTypeUseCase = mockk()
        personRelationRepository = mockk()
        contactRepository = mockk()
        saveContactFormUseCase = mockk()

        every { observeReferenceDataUseCase() } returns flowOf(referenceData)
        every { contactRepository.getAllContacts() } returns flowOf(emptyList())
        every { contactRepository.getContactById(1L) } returns flowOf(testContact)
        every { personRelationRepository.observeRelations(1L) } returns flowOf(emptyList())
        coEvery { personRelationRepository.insert(any()) } returns 1L
        coEvery { customTypeRepository.insertType(any()) } returns 1L
        coEvery { deleteCustomTypeUseCase(any()) } returns Unit

        // 默认新建模式（contactId = 0）
        viewModel = AddContactViewModel(
            createContactUseCase,
            observeReferenceDataUseCase,
            customTypeRepository,
            deleteCustomTypeUseCase,
            personRelationRepository,
            contactRepository,
            saveContactFormUseCase,
            SavedStateHandle()
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `saveContact_givenBlankName_doesNotCallCreateContact`() = runTest {
        coEvery { createContactUseCase.createContact(any(), any(), any()) } returns 42L

        // name 默认为空，saveContact 应在入口处提前返回
        viewModel.saveContact()

        coVerify(exactly = 0) {
            createContactUseCase.createContact(any(), any(), any())
        }
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.formStatus.isSaved).isFalse()
            assertThat(state.formStatus.isSaving).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `saveContact_inNewMode_delegatesToSaveContactFormUseCase_andPersistsTempRelations`() = runTest {
        val newId = 42L
        coEvery { saveContactFormUseCase.saveNewContact(any(), any()) } returns newId

        viewModel.updateName("张三")
        val draft = PersonRelationDraft(
            ownerId = 0L,
            isExternal = true,
            selectedContact = null,
            externalName = "李四",
            externalAvatar = null,
            selectedTypeId = null,
            customLabel = "同事",
            note = null
        )
        viewModel.addPersonRelation(draft)

        viewModel.saveContact()

        coVerify {
            // #8 修复：新建模式整个保存流程由 SaveContactFormUseCase 封装
            // AddContactViewModel 不再直接调 createContactUseCase / personRelationRepository.insert
            saveContactFormUseCase.saveNewContact(any(), any())
        }
        viewModel.uiState.test {
            assertThat(awaitItem().formStatus.isSaved).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `saveContact_inNewMode_whenSaveContactFormThrows_setsSaveError_andDoesNotMarkSaved`() = runTest {
        // #15 修复：SaveContactFormUseCase 抛出 SaveContactFormException 时，
        // AddContactViewModel 应捕获并展示用户可见的 saveError，且 isSaved 必须保持 false
        val draft = PersonRelationDraft(
            ownerId = 0L,
            isExternal = true,
            selectedContact = null,
            externalName = "李四",
            externalAvatar = null,
            selectedTypeId = null,
            customLabel = "同事",
            note = null
        )
        viewModel.updateName("张三")
        viewModel.addPersonRelation(draft)

        val failedRelation = PersonRelation(
            id = -1L,
            ownerContactId = 0L,
            targetContactId = null,
            targetName = "李四",
            targetAvatar = null,
            relationTypeId = null,
            customLabel = "同事",
            note = null,
            createdAt = 0L,
            updatedAt = 0L
        )
        coEvery { saveContactFormUseCase.saveNewContact(any(), any()) } throws SaveContactFormException(
            failedRelations = listOf(PersonRelationFailure(failedRelation, RuntimeException("DB constraint"))),
            newContactId = 42L,
            message = "保存失败：1 条人物关系未能保存（李四），已回滚所有更改"
        )

        viewModel.saveContact()

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.formStatus.isSaved).isFalse()
            assertThat(state.formStatus.isSaving).isFalse()
            assertThat(state.formStatus.saveError).contains("李四")
            assertThat(state.formStatus.saveError).contains("已回滚")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addPersonRelation_inNewMode_assignsNegativeTempIdAndAppendsToList`() = runTest {
        val draft = PersonRelationDraft(
            ownerId = 0L,
            isExternal = true,
            selectedContact = null,
            externalName = "王五",
            externalAvatar = null,
            selectedTypeId = null,
            customLabel = "朋友",
            note = null
        )

        viewModel.addPersonRelation(draft)

        viewModel.uiState.test {
            val state = awaitItem()
            val relations = state.personRelations.relations
            assertThat(relations).hasSize(1)
            assertThat(relations.first().id).isLessThan(0L)
            assertThat(relations.first().targetName).isEqualTo("王五")
            assertThat(state.formStatus.hasUnsavedChanges).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteCustomType_forHobby_removesSelectedHobbyFromState`() = runTest {
        viewModel.updateHobbies(listOf("摄影", "阅读"))

        viewModel.deleteCustomType(
            CustomType(id = 10L, category = CustomCategory.HOBBY, name = "摄影")
        )

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.personalFeatures.hobbies).containsExactly("阅读")
            assertThat(state.formStatus.hasUnsavedChanges).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updateIntimacyScore_coercesTo100_whenValueExceeds`() = runTest {
        viewModel.updateIntimacyScore(150)

        viewModel.uiState.test {
            assertThat(awaitItem().intimacyScore).isEqualTo(100)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadContact_preservesBirthdayAsMillis_andSetsIsEditing`() = runTest {
        // 编辑模式：contactId = 1，init 会触发 loadContact
        viewModel = AddContactViewModel(
            createContactUseCase,
            observeReferenceDataUseCase,
            customTypeRepository,
            deleteCustomTypeUseCase,
            personRelationRepository,
            contactRepository,
            saveContactFormUseCase,
            SavedStateHandle(mapOf("contactId" to 1L))
        )

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.basicInfo.isEditing).isTrue()
            assertThat(state.basicInfo.id).isEqualTo(1L)
            assertThat(state.basicInfo.name).isEqualTo("测试联系人")
            // #10 修复：birthday 直接保留 Long?（与 Contact.birthday 一致），消除 String↔Long 往返转换
            assertThat(state.importantDates.birthday).isEqualTo(testContact.birthday)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
