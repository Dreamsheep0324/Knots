package com.tang.prm.domain.repository

import com.tang.prm.domain.model.Reminder

/**
 * 提醒仓库。
 *
 * 写入接口（insert/update/markIgnored/delete）已在 A-3 清理中移除——生产代码无任何调用方
 * （创建提醒的 UI/UseCase 从未实现，导致整条写入链路为孤儿代码）。仅保留通知调度与完成标记
 * 所需的两个只读/状态接口。如未来恢复提醒创建功能，应同步补全 ReminderScheduler 调度逻辑。
 */
interface ReminderRepository {

    /**
     * 标记提醒为已完成。由 [com.tang.prm.service.reminder.ReminderReceiver] 在通知触发后调用。
     */
    suspend fun markReminderCompleted(id: Long)

    /**
     * 获取当前活跃的提醒列表（一次性快照）。
     *
     * 与 Flow 订阅不同，此方法是 **suspend + 一次性快照**，用于 [com.tang.prm.service.reminder.BootReceiver]
     * 在设备重启后重新调度 alarm。
     *
     * 默认参数 [currentTime] 允许调用方注入时间（测试可固定时间避免 flaky），
     * 不传则取 [System.currentTimeMillis]。
     *
     * @param currentTime 用于判定"活跃"的基准时间戳（epoch millis）
     * @return 未完成、未忽略且时刻晚于基准时间的提醒。注意：已过期未完成的记录
     *   **不会**包含在结果中（与查询语义一致）——若未来需要"错过后补通知"需另行扩展
     */
    suspend fun getActiveReminders(currentTime: Long = System.currentTimeMillis()): List<Reminder>
}
