package com.tang.prm.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.tang.prm.data.local.entity.ReminderEntity

/**
 * 提醒 DAO。
 *
 * DEAD-1 清理：写入侧方法（insert/update/markIgnored/delete×2/getByContact/Flow 版 getActive）
 * 已随 A-3 接口治理一并删除——创建提醒的 UI/UseCase 从未实现，整条写入链路为孤儿代码，
 * 此前仅剩 androidTest 自证调用。保留 ReminderRepository 实际消费的两个只读/状态方法。
 * 如未来恢复提醒创建功能，应按 ReminderRepository KDoc 指引重新设计（含调度逻辑）。
 */
@Dao
interface ReminderDao {
    /** 标记提醒已完成。由 ReminderReceiver 在通知触发后调用。 */
    @Query("UPDATE reminders SET isCompleted = 1 WHERE id = :id")
    suspend fun markReminderCompleted(id: Long)

    /**
     * 一次性快照查询活跃提醒（未完成、未忽略、时刻晚于基准时间）。
     * 供重启后重调度 alarm 使用；已过期未完成的记录不包含在结果中。
     */
    @Query("SELECT * FROM reminders WHERE isCompleted = 0 AND isIgnored = 0 AND time > :currentTime")
    suspend fun getActiveRemindersSync(currentTime: Long = System.currentTimeMillis()): List<ReminderEntity>
}
