package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RoutineNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context.applicationContext)
                    val tasks = db.dailyRoutineDao().getAllDailyTasks().first()
                    val routines = db.routineDao().getAllRoutineItems().first()
                    RoutineNotificationScheduler.scheduleAll(context.applicationContext, tasks, routines)
                } catch (_: Exception) {
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "রুটিন রিমাইন্ডার"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: return
        val isDaily = intent.getBooleanExtra(EXTRA_IS_DAILY, true)
        val dayName = intent.getStringExtra(EXTRA_DAY_NAME).orEmpty()
        val hour24 = intent.getIntExtra(EXTRA_HOUR_24, -1)
        val minute = intent.getIntExtra(EXTRA_MINUTE, -1)

        showRoutineNotification(context, notifId, title, message)

        // Automatically schedule the same weekly reminder for next week (+7 days)
        if (dayName.isNotBlank() && hour24 >= 0 && minute >= 0) {
            RoutineNotificationScheduler.rescheduleNextWeek(
                context = context.applicationContext,
                requestCode = notifId,
                title = title,
                message = message,
                isDaily = isDaily,
                dayName = dayName,
                hour24 = hour24,
                minute = minute
            )
        }
    }

    private fun showRoutineNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {
        ensureNotificationChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS permission not granted on Android 13+
        }
    }

    companion object {
        const val CHANNEL_ID = "blicora_routine_alerts"
        const val ACTION_ROUTINE_ALARM = "com.example.ACTION_ROUTINE_ALARM"
        const val EXTRA_NOTIFICATION_ID = "extra_notif_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_IS_DAILY = "extra_is_daily"
        const val EXTRA_DAY_NAME = "extra_day_name"
        const val EXTRA_HOUR_24 = "extra_hour_24"
        const val EXTRA_MINUTE = "extra_minute"

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val existing = manager.getNotificationChannel(CHANNEL_ID)
                if (existing == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "ক্লাস ও দৈনিক রুটিন রিমাইন্ডার",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "দৈনিক রুটিন এবং ক্লাস শুরুর ৩০ মিনিট আগে অফলাইন অ্যালার্ট"
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}
