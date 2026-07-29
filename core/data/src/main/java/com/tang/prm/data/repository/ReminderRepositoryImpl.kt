package com.tang.prm.data.repository

import com.tang.prm.data.local.dao.ReminderDao
import com.tang.prm.data.mapper.toDomain
import com.tang.prm.domain.model.Reminder
import com.tang.prm.domain.repository.ReminderRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao
) : ReminderRepository {

    override suspend fun markReminderCompleted(id: Long) =
        reminderDao.markReminderCompleted(id)

    override suspend fun getActiveReminders(currentTime: Long): List<Reminder> =
        reminderDao.getActiveRemindersSync(currentTime).map { it.toDomain() }
}
