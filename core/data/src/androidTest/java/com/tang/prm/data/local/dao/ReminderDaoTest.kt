package com.tang.prm.data.local.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import com.tang.prm.data.local.database.TangDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * ReminderDao 回归测试（DEAD-1 清理后仅覆盖生产消费的两个方法）。
 *
 * 播种数据改用原生 SQL——写侧 DAO 方法已删除，测试不得依赖被删除的生产 API 自证。
 */
@RunWith(AndroidJUnit4::class)
class ReminderDaoTest {
    private lateinit var database: TangDatabase
    private lateinit var dao: ReminderDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            TangDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.reminderDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    /** 经原生 SQL 播种一条提醒，返回自增 id */
    private fun seedReminder(
        title: String,
        time: Long,
        isCompleted: Boolean = false,
        isIgnored: Boolean = false
    ): Long {
        val db = database.openHelper.writableDatabase
        db.execSQL(
            "INSERT INTO reminders (type, title, content, time, isCompleted, isIgnored, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf(
                "anniversary", title, "内容", time,
                if (isCompleted) 1 else 0, if (isIgnored) 1 else 0,
                System.currentTimeMillis()
            )
        )
        db.query("SELECT last_insert_rowid()").use { cursor ->
            check(cursor.moveToFirst()) { "last_insert_rowid 无结果" }
            return cursor.getLong(0)
        }
    }

    @Test
    fun getActiveRemindersSync_returnsOnlyFutureUnfinished() = runBlocking {
        val now = System.currentTimeMillis()
        seedReminder(title = "未来提醒", time = now + 10000L)
        seedReminder(title = "过去提醒", time = now - 10000L)
        seedReminder(title = "已完成", time = now + 10000L, isCompleted = true)
        seedReminder(title = "已忽略", time = now + 10000L, isIgnored = true)

        val result = dao.getActiveRemindersSync(currentTime = now)

        assertThat(result).hasSize(1)
        assertThat(result[0].title).isEqualTo("未来提醒")
    }

    @Test
    fun markReminderCompleted_excludesFromActive() = runBlocking {
        val id = seedReminder(title = "待完成提醒", time = System.currentTimeMillis() + 10000L)

        dao.markReminderCompleted(id)

        assertThat(dao.getActiveRemindersSync()).isEmpty()
    }
}
