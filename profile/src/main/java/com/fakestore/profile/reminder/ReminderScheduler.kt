package com.fakestore.profile.reminder

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

class ReminderScheduler(private val context: Context) {
    private val alarms = requireNotNull(context.getSystemService(AlarmManager::class.java))

    fun canSchedule(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    fun schedule(timeMillis: Long, name: String) {
        check(canSchedule()) { "Нет разрешения на точные напоминания" }
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_NAME, name)
        }
        val pending = PendingIntent.getBroadcast(
            context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMillis, pending)
    }

    fun notificationsEnabled(): Boolean {
        val manager = requireNotNull(context.getSystemService(NotificationManager::class.java))
        return manager.areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
                manager.getNotificationChannel(ReminderReceiver.CHANNEL_ID)?.importance !=
                NotificationManager.IMPORTANCE_NONE)
    }
}
