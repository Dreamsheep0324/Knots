package com.tang.prm.service.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.tang.prm.MainActivity
import com.tang.prm.R
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.repository.ReminderRepository
import java.util.concurrent.atomic.AtomicInteger
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@dagger.hilt.InstallIn(dagger.hilt.components.SingletonComponent::class)
@dagger.hilt.EntryPoint
interface ReminderEntryPoint {
    fun reminderRepository(): ReminderRepository
}

// ---- top-level 通知工具函数 ----
// 从 ReminderReceiver 类内提取为文件级函数，供 ReminderReceiver 与 BootReceiver 共享调用。

private fun ensureNotificationChannel(context: Context) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (notificationManager.getNotificationChannel(ReminderReceiver.CHANNEL_ID) != null) return
    val channel = NotificationChannel(
        ReminderReceiver.CHANNEL_ID,
        context.getString(R.string.notification_channel_name),
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = context.getString(R.string.notification_channel_description)
    }
    notificationManager.createNotificationChannel(channel)
}

private fun showReminderNotification(
    context: Context, title: String, content: String, reminderId: Long
) {
    ensureNotificationChannel(context)
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    val notification = NotificationCompat.Builder(context, ReminderReceiver.CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(content)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    val notifyId = if (reminderId > 0) (reminderId % Int.MAX_VALUE).toInt() else notificationIdCounter.incrementAndGet()
    notificationManager.notify(notifyId, notification)
}

private val notificationIdCounter = AtomicInteger(10_000)

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: AppStrings.App.ReminderNotification.DEFAULT_TITLE
        val content = intent.getStringExtra(EXTRA_CONTENT) ?: AppStrings.App.ReminderNotification.DEFAULT_CONTENT
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)

        showReminderNotification(context, title, content, reminderId)

        if (reminderId > 0) {
            markReminderCompleted(context, reminderId)
        }
    }

    private fun markReminderCompleted(context: Context, reminderId: Long) {
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                ReminderEntryPoint::class.java
            )
            val reminderRepository = entryPoint.reminderRepository()
            val pendingResult = goAsync()
            val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
                Log.w("ReminderReceiver", "标记提醒完成异常", throwable)
            }
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob() + exceptionHandler)
            scope.launch {
                try {
                    reminderRepository.markReminderCompleted(reminderId)
                } catch (e: Exception) {
                    Log.w("ReminderReceiver", "标记提醒完成失败", e)
                } finally {
                    scope.cancel()
                    pendingResult.finish()
                }
            }
        } catch (e: Exception) {
            Log.w("ReminderReceiver", "EntryPoint 初始化失败", e)
        }
    }

    companion object {
        const val CHANNEL_ID = "tang_reminder_channel"

        // Intent extra key 常量化（Q-3），消除 ReminderReceiver 与 BootReceiver 间的字符串字面量重复
        const val EXTRA_TITLE = "title"
        const val EXTRA_CONTENT = "content"
        const val EXTRA_REMINDER_ID = "reminderId"
    }
}

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            rescheduleReminders(context)
        }
    }

    private fun rescheduleReminders(context: Context) {
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                ReminderEntryPoint::class.java
            )
            val reminderRepository = entryPoint.reminderRepository()

            val pendingResult = goAsync()
            val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
                Log.w("BootReceiver", "重新调度提醒异常", throwable)
            }
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob() + exceptionHandler)
            scope.launch {
                try {
                    val reminders = reminderRepository.getActiveReminders()
                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                    val now = System.currentTimeMillis()
                    for (reminder in reminders) {
                        if (reminder.time > now) {
                            // 未来提醒：调度 alarm
                            val scheduleIntent = Intent(context, ReminderReceiver::class.java).apply {
                                putExtra(ReminderReceiver.EXTRA_TITLE, reminder.title)
                                putExtra(ReminderReceiver.EXTRA_CONTENT, reminder.content)
                                putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminder.id)
                            }
                            val pendingIntent = PendingIntent.getBroadcast(
                                context,
                                reminder.id.toInt(),
                                scheduleIntent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            scheduleAlarm(alarmManager, reminder.time, pendingIntent)
                        } else {
                            // 过期提醒：立即补发通知（B-1 修复）
                            // 设备关机期间错过的提醒，重启后立即通知用户
                            showReminderNotification(context, reminder.title, reminder.content, reminder.id)
                        }
                    }
                } finally {
                    scope.cancel()
                    pendingResult.finish()
                }
            }
        } catch (e: Exception) {
            Log.w("BootReceiver", "重新调度提醒失败", e)
        }
    }

    private fun scheduleAlarm(
        alarmManager: android.app.AlarmManager,
        time: Long,
        pendingIntent: PendingIntent
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    android.app.AlarmManager.RTC_WAKEUP,
                    time,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    android.app.AlarmManager.RTC_WAKEUP,
                    time,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                android.app.AlarmManager.RTC_WAKEUP,
                time,
                pendingIntent
            )
        }
    }
}
