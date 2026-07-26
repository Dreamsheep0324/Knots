package com.tang.prm.domain.usecase

import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.PersonRelation
import com.tang.prm.domain.repository.ContactRepository
import com.tang.prm.domain.repository.PersonRelationRepository
import javax.inject.Inject

/**
 * 保存联系人表单（主表单 + 暂存的人物关系）的事务化 UseCase。
 *
 * #8/#15 修复：原 `AddContactViewModel.saveContact` 在新建模式下：
 * 1. 先调 `createContactUseCase.createContact` 落库主联系人（含生日纪念日）
 * 2. 再循环 `personRelationRepository.insert` 持久化暂存的人物关系
 *
 * 第 2 步用 `runCatching{}.onFailure{Log.e}` 静默吞异常，导致：
 * - 主联系人已落库但部分关系丢失，UI 仍显示"保存成功"
 * - 用户下次编辑时这部分关系永久丢失，无任何反馈
 *
 * 本 UseCase 把整个新建保存流程封装：
 * - 主表单（contact + anniversaries）由 [createContactUseCase] 在内部事务中完成
 * - 暂存的人物关系在此后顺序插入；任一失败时回滚（删除刚创建的联系人，
 *   依赖 `person_relations.owner_contact_id` 的 FK CASCADE 自动清理已部分插入的关系与生日纪念日）
 * - 失败抛出 [SaveContactFormException]，由 ViewModel 转为用户可见的 saveError
 *
 * 编辑模式不经过本 UseCase：编辑时人物关系已在 `addPersonRelation`/`removePersonRelation`
 * 中实时写入 DB，主表单走 `updateContact` 即可，不存在"暂存关系"概念。
 */
class SaveContactFormUseCase @Inject constructor(
    private val createContactUseCase: CreateContactUseCase,
    private val personRelationRepository: PersonRelationRepository,
    private val contactRepository: ContactRepository
) {
    /**
     * 新建模式：保存联系人 + 暂存的人物关系。
     *
     * @param contact 待新建的联系人（id 通常为 0）
     * @param pendingPersonRelations 新建模式下暂存到内存的人物关系列表（id 为负数临时 ID，会被重置为 0）
     * @return 新建联系人的 ID
     * @throws SaveContactFormException 当任一人物关系持久化失败且已回滚主联系人时抛出
     */
    suspend fun saveNewContact(
        contact: Contact,
        pendingPersonRelations: List<PersonRelation>
    ): Long {
        val newId = createContactUseCase.createContact(
            contact = contact,
            contactName = contact.name,
            contactAvatar = contact.avatar
        )

        if (pendingPersonRelations.isEmpty()) return newId

        val now = System.currentTimeMillis()
        val failures = mutableListOf<PersonRelationFailure>()
        pendingPersonRelations.forEach { relation ->
            runCatching {
                personRelationRepository.insert(
                    relation.copy(
                        id = 0L,
                        ownerContactId = newId,
                        updatedAt = now
                    )
                )
            }.onFailure { cause ->
                failures.add(PersonRelationFailure(relation, cause))
            }
        }

        if (failures.isNotEmpty()) {
            // 回滚：删除刚创建的联系人，FK CASCADE 清理 anniversaries + person_relations
            // 回滚本身的失败不阻塞异常传播（主异常仍是关系持久化失败）
            runCatching { contactRepository.deleteContact(newId) }
            throw SaveContactFormException(
                failedRelations = failures,
                newContactId = newId,
                message = buildErrorMessage(failures)
            )
        }

        return newId
    }

    private fun buildErrorMessage(failures: List<PersonRelationFailure>): String {
        val names = failures.joinToString("、") { it.relation.targetName ?: "未知人物" }
        return "保存失败：${failures.size} 条人物关系未能保存（$names），已回滚所有更改"
    }
}

/** 单条人物关系持久化失败的记录。 */
data class PersonRelationFailure(
    val relation: PersonRelation,
    val cause: Throwable
)

/**
 * 保存联系人表单失败时抛出的异常。
 *
 * [newContactId] 表示曾经创建但已被回滚删除的联系人 ID，主要用于诊断日志。
 * [failedRelations] 列出所有失败的关系及原因。
 */
class SaveContactFormException(
    val failedRelations: List<PersonRelationFailure>,
    val newContactId: Long,
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
