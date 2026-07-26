package com.tang.prm.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.PersonRelation
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.PersonRelationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class SaveContactFormUseCaseTest {
    private lateinit var useCase: SaveContactFormUseCase
    private val createContactUseCase: CreateContactUseCase = mockk(relaxed = true)
    private val personRelationRepository: PersonRelationRepository = mockk(relaxed = true)
    private val contactRepository: ContactRepository = mockk(relaxed = true)

    private val newContact = Contact(id = 0, name = "张三")
    private val pendingRelation = PersonRelation(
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

    @BeforeEach
    fun setup() {
        useCase = SaveContactFormUseCase(createContactUseCase, personRelationRepository, contactRepository)
    }

    @Test
    fun `saveNewContact_whenNoPendingRelations_returnsNewIdWithoutInsertingAnyRelation`() = runTest {
        coEvery { createContactUseCase.createContact(any(), any(), any()) } returns 42L

        val result = useCase.saveNewContact(newContact, emptyList())

        assertThat(result).isEqualTo(42L)
        coVerify(exactly = 0) { personRelationRepository.insert(any()) }
        coVerify(exactly = 0) { contactRepository.deleteContact(any()) }
    }

    @Test
    fun `saveNewContact_whenAllRelationsSucceed_returnsNewId_andPersistsWithNewOwnerId`() = runTest {
        coEvery { createContactUseCase.createContact(any(), any(), any()) } returns 42L
        coEvery { personRelationRepository.insert(any()) } returns 1L

        val result = useCase.saveNewContact(newContact, listOf(pendingRelation))

        assertThat(result).isEqualTo(42L)
        // 验证暂存的关系被重写为 newId 作为 ownerContactId，id 重置为 0
        coVerify {
            personRelationRepository.insert(match {
                it.id == 0L && it.ownerContactId == 42L && it.targetName == "李四"
            })
        }
        coVerify(exactly = 0) { contactRepository.deleteContact(any()) }
    }

    @Test
    fun `saveNewContact_whenRelationInsertFails_rollsBackByDeletingNewContact_andThrows`() = runTest {
        // #15 修复：任一关系持久化失败时，必须删除刚创建的联系人（FK CASCADE 清理已部分插入的关系）
        coEvery { createContactUseCase.createContact(any(), any(), any()) } returns 42L
        coEvery { personRelationRepository.insert(any()) } throws RuntimeException("DB constraint violation")

        val exception = assertThrows<SaveContactFormException> {
            useCase.saveNewContact(newContact, listOf(pendingRelation))
        }

        // 验证回滚：删除刚创建的联系人
        coVerify { contactRepository.deleteContact(42L) }
        // 验证异常内容：包含失败关系信息 + newContactId（用于诊断）
        assertThat(exception.failedRelations).hasSize(1)
        assertThat(exception.failedRelations.first().relation.targetName).isEqualTo("李四")
        assertThat(exception.newContactId).isEqualTo(42L)
        assertThat(exception.message).contains("李四")
        assertThat(exception.message).contains("已回滚")
    }

    @Test
    fun `saveNewContact_whenSomeRelationsFail_andOthersSucceed_rollsBackAllAndReportsOnlyFailures`() = runTest {
        // 部分成功 + 部分失败场景：成功的关系也已通过 CASCADE 清理，异常只列出失败的
        coEvery { createContactUseCase.createContact(any(), any(), any()) } returns 42L
        val successRelation = pendingRelation.copy(targetName = "王五", customLabel = "朋友")
        val failedRelation = pendingRelation.copy(targetName = "赵六", customLabel = "家人")
        coEvery { personRelationRepository.insert(match { it.targetName == "王五" }) } returns 1L
        coEvery { personRelationRepository.insert(match { it.targetName == "赵六" }) } throws RuntimeException("DB constraint")

        val exception = assertThrows<SaveContactFormException> {
            useCase.saveNewContact(newContact, listOf(successRelation, failedRelation))
        }

        // 回滚：删除联系人，FK CASCADE 自动清理已成功插入的"王五"关系
        coVerify { contactRepository.deleteContact(42L) }
        // 异常只列出失败的"赵六"
        assertThat(exception.failedRelations).hasSize(1)
        assertThat(exception.failedRelations.first().relation.targetName).isEqualTo("赵六")
        assertThat(exception.message).contains("赵六")
        assertThat(exception.message).doesNotContain("王五")
    }

    @Test
    fun `saveNewContact_whenRollbackItselfFails_stillThrowsSaveContactFormException`() = runTest {
        // 回滚（deleteContact）失败不应吞掉主异常；主异常仍是关系持久化失败
        coEvery { createContactUseCase.createContact(any(), any(), any()) } returns 42L
        coEvery { personRelationRepository.insert(any()) } throws RuntimeException("DB constraint")
        coEvery { contactRepository.deleteContact(any()) } throws RuntimeException("Rollback failed")

        val exception = assertThrows<SaveContactFormException> {
            useCase.saveNewContact(newContact, listOf(pendingRelation))
        }

        assertThat(exception.failedRelations).hasSize(1)
        assertThat(exception.message).contains("李四")
        coVerify { contactRepository.deleteContact(42L) }  // 尝试了回滚
    }
}
