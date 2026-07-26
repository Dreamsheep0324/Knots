package com.tang.prm.feature.graph.editing

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.ContactRelation
import com.tang.prm.domain.repository.ContactRelationRepository
import com.tang.prm.domain.usecase.EditRelationUseCase
import com.tang.prm.feature.graph.graph.RelationSheetState
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

/**
 * [RelationEditor] 关系编辑流程单元测试。
 *
 * 覆盖：
 * - prepareNewEdgeSheet：source=target 返回 null；已存在关系预选 typeId；新关系返回 null typeId
 * - confirmRelation：正确透传参数到 EditRelationUseCase
 * - deleteRelation：正确透传 id 到 EditRelationUseCase
 *
 * 风险映射：
 * - 自环校验（source=target）防止用户给自身创建关系
 * - 已存在关系预选 typeId 让用户感知"将覆盖"语义
 * - 参数透传正确性防止关系持久化到错误的 contact
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RelationEditorTest {

    private val editRelationUseCase: EditRelationUseCase = mockk()
    private val contactRelationRepository: ContactRelationRepository = mockk()
    private val editor = RelationEditor(
        editRelationUseCase = editRelationUseCase,
        contactRelationRepository = contactRelationRepository
    )

    // ---------- prepareNewEdgeSheet ----------

    @Test
    fun `prepareNewEdgeSheet returns null when source equals target`() = runTest {
        // 风险：自环校验。source=target 时不应弹 sheet，避免用户给自身创建关系
        val result = editor.prepareNewEdgeSheet(
            sourceId = 1L, sourceName = "A",
            targetId = 1L, targetName = "A"
        )
        assertThat(result).isNull()
        // source=target 时不应查 repository（短路返回）
        coVerify(exactly = 0) { contactRelationRepository.findRelation(any(), any()) }
    }

    @Test
    fun `prepareNewEdgeSheet preselects existing relation type when relation exists`() = runTest {
        // 风险：已存在关系预选 typeId。让用户感知"将覆盖"语义，避免误以为新建
        val existingRelation = ContactRelation(
            id = 100L,
            contactIdA = 1L,
            contactIdB = 2L,
            relationTypeId = 5L,
            note = null,
            createdAt = 0L,
            updatedAt = 0L
        )
        coEvery { contactRelationRepository.findRelation(1L, 2L) } returns existingRelation

        val result = editor.prepareNewEdgeSheet(
            sourceId = 1L, sourceName = "Alice",
            targetId = 2L, targetName = "Bob"
        )

        assertThat(result).isNotNull()
        assertThat(result!!.sourceId).isEqualTo(1L)
        assertThat(result.targetId).isEqualTo(2L)
        assertThat(result.sourceName).isEqualTo("Alice")
        assertThat(result.targetName).isEqualTo("Bob")
        // 预选已存在关系的 typeId
        assertThat(result.selectedTypeId).isEqualTo(5L)
        coVerify(exactly = 1) { contactRelationRepository.findRelation(1L, 2L) }
    }

    @Test
    fun `prepareNewEdgeSheet returns null selectedTypeId when no existing relation`() = runTest {
        // 风险：新关系返回 null typeId。sheet 应不预选任何类型，由用户选择
        coEvery { contactRelationRepository.findRelation(1L, 2L) } returns null

        val result = editor.prepareNewEdgeSheet(
            sourceId = 1L, sourceName = "Alice",
            targetId = 2L, targetName = "Bob"
        )

        assertThat(result).isNotNull()
        assertThat(result!!.selectedTypeId).isNull()
        assertThat(result.sourceId).isEqualTo(1L)
        assertThat(result.targetId).isEqualTo(2L)
    }

    // ---------- confirmRelation ----------

    @Test
    fun `confirmRelation delegates to EditRelationUseCase with correct parameters`() = runTest {
        // 风险：参数透传正确性。contactIdA/contactIdB/relationTypeId/note 必须原样传给 UseCase
        val sheet = RelationSheetState.SelectType(
            sourceId = 10L,
            targetId = 20L,
            sourceName = "Alice",
            targetName = "Bob",
            selectedTypeId = null
        )
        coEvery {
            editRelationUseCase.addRelation(
                contactIdA = 10L,
                contactIdB = 20L,
                relationTypeId = 5L,
                note = "roommate"
            )
        } returns 42L

        val result = editor.confirmRelation(sheet, relationTypeId = 5L, note = "roommate")

        assertThat(result).isEqualTo(42L)
        coVerify(exactly = 1) {
            editRelationUseCase.addRelation(
                contactIdA = 10L,
                contactIdB = 20L,
                relationTypeId = 5L,
                note = "roommate"
            )
        }
    }

    @Test
    fun `confirmRelation passes null note when not provided`() = runTest {
        // 风险：note=null 路径（用户未填写备注时不应 crash，应原样传 null）
        val sheet = RelationSheetState.SelectType(
            sourceId = 10L,
            targetId = 20L,
            sourceName = "Alice",
            targetName = "Bob",
            selectedTypeId = null
        )
        coEvery {
            editRelationUseCase.addRelation(
                contactIdA = 10L,
                contactIdB = 20L,
                relationTypeId = 5L,
                note = null
            )
        } returns 99L

        val result = editor.confirmRelation(sheet, relationTypeId = 5L, note = null)

        assertThat(result).isEqualTo(99L)
        coVerify(exactly = 1) {
            editRelationUseCase.addRelation(
                contactIdA = 10L,
                contactIdB = 20L,
                relationTypeId = 5L,
                note = null
            )
        }
    }

    // ---------- deleteRelation ----------

    @Test
    fun `deleteRelation delegates to EditRelationUseCase with correct id`() = runTest {
        // 风险：删除 id 透传。错误的 id 会删除无关的关系，数据损坏
        coJustRun { editRelationUseCase.deleteRelation(99L) }

        editor.deleteRelation(99L)

        coVerify(exactly = 1) { editRelationUseCase.deleteRelation(99L) }
    }
}
