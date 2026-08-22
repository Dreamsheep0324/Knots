package com.tang.prm.domain.usecase

import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.Thought
import com.tang.prm.domain.model.ThoughtType
import com.tang.prm.domain.util.TimeZones
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

data class GamificationState(
    val totalCount: Int,
    val friendCount: Int,
    val planCount: Int,
    val murmurCount: Int,
    val currentExp: Int,
    val currentLevel: Int,
    val nextLevel: Int,
    val expInLevel: Int,
    val expNeeded: Int,
    val expForNextLevel: Int,
    val expToNextLevel: Int,
    val levelProgress: Float,
    val streak: Int,
    val todoDoneCount: Int,
    val todoTotalCount: Int
)

data class ContactThoughts(
    val contact: Contact,
    val thoughts: List<Thought>,
    val latestThought: Thought?
)

class ThoughtGamificationUseCase @Inject constructor() {

    companion object {
        const val XP_BASE = 3
        const val XP_DONE_BONUS = 2
        const val XP_CONTACT_BONUS = 1
        const val XP_STREAK_BONUS = 1
        const val BASE_XP_PER_LEVEL = 15
    }

    fun calcLevel(exp: Int): Int {
        var level = 1
        while (expForLevel(level + 1) <= exp) level++
        return level
    }

    fun expForLevel(level: Int): Int {
        if (level <= 1) return 0
        return BASE_XP_PER_LEVEL * level * (level - 1) / 2
    }

    fun calcStreak(thoughts: List<Thought>): Int {
        if (thoughts.isEmpty()) return 0
        // SSOT-1 修复：打卡日归类统一北京时区
        val zone = TimeZones.BEIJING
        val daysWithThoughts = thoughts.map {
            Instant.ofEpochMilli(it.createdAt).atZone(zone).toLocalDate().toEpochDay()
        }.toSet()
        val today = LocalDate.now(zone).toEpochDay()
        var streak = 0
        var checkDay = today
        if (daysWithThoughts.contains(checkDay)) {
            streak = 1
            checkDay--
            while (daysWithThoughts.contains(checkDay)) { streak++; checkDay-- }
        }
        return streak
    }

    /**
     * 单条想法的经验值（卡片逐条展示口径）。
     *
     * 口径契约（BUG-3 修复文档化）：卡片经验 = XP_BASE + 完成加成 + 联系人加成（**每条**
     * 关联联系人的想法 +XP_CONTACT_BONUS）；
     * [getGamificationState] 的横幅总经验 = Σ卡片经验 + streak × XP_STREAK_BONUS
     * （连续打卡为全局加成，不归属单卡）——横幅必须与卡片可加和，否则用户心算对不上。
     */
    fun thoughtExp(thought: Thought): Int =
        XP_BASE + (if (thought.isDone) XP_DONE_BONUS else 0) + (if (thought.contactId != null) XP_CONTACT_BONUS else 0)

    /**
     * 横幅总经验状态。
     *
     * 口径契约（BUG-3 修复文档化）：总经验 = Σ卡片经验（thoughtExp）+ streak ×
     * XP_STREAK_BONUS——横幅必须与卡片可加和。
     * 原参数 contactThoughts 在 BUG-3 改为按想法计数后不再被读取，已删除
     * （调用方 ThoughtListUseCase 仍为 UI 提供 ContactThoughts 分组数据）。
     */
    fun getGamificationState(
        allThoughts: List<Thought>,
        todoThoughts: List<Thought>
    ): GamificationState {
        val totalCount = allThoughts.size
        val friendCount = allThoughts.count { it.type == ThoughtType.FRIEND }
        val planCount = allThoughts.count { it.type == ThoughtType.PLAN }
        val murmurCount = allThoughts.count { it.type == ThoughtType.MURMUR }
        val streak = calcStreak(allThoughts)
        // BUG-3 修复：联系人加成改为「按想法计数」，与 thoughtExp 卡片口径对齐——
        // 原实现按 contactThoughts.size（联系人数）计数，同一联系人多条想法时横幅 < Σ卡片，
        // 用户心算对不上。streak 为全局加成保留在横幅侧（见 thoughtExp KDoc 口径契约）。
        val currentExp = allThoughts.size * XP_BASE +
                todoThoughts.count { it.isDone } * XP_DONE_BONUS +
                allThoughts.count { it.contactId != null } * XP_CONTACT_BONUS +
                streak * XP_STREAK_BONUS
        val currentLevel = calcLevel(currentExp)
        val nextLevel = currentLevel + 1
        val expInLevel = currentExp - expForLevel(currentLevel)
        val expNeeded = expForLevel(nextLevel) - expForLevel(currentLevel)
        val levelProgress = if (expNeeded > 0) expInLevel.toFloat() / expNeeded else 1f
        val expForNextLevel = expForLevel(nextLevel)
        val expToNextLevel = expForNextLevel - currentExp

        return GamificationState(
            totalCount = totalCount,
            friendCount = friendCount,
            planCount = planCount,
            murmurCount = murmurCount,
            currentExp = currentExp,
            currentLevel = currentLevel,
            nextLevel = nextLevel,
            expInLevel = expInLevel,
            expNeeded = expNeeded,
            expForNextLevel = expForNextLevel,
            expToNextLevel = expToNextLevel,
            levelProgress = levelProgress,
            streak = streak,
            todoDoneCount = todoThoughts.count { it.isDone },
            todoTotalCount = todoThoughts.size
        )
    }
}
