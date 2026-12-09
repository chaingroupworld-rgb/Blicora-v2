package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.DailyRoutineTask
import com.example.data.model.RoutineItem
import java.util.Calendar
import java.util.Locale

object RoutineNotificationScheduler {

    private const val PREFS_NAME = "blicora_alarm_registry"
    private const val KEY_IDS = "scheduled_request_codes"

    fun scheduleAll(
        context: Context,
        dailyTasks: List<DailyRoutineTask>,
        classRoutines: List<RoutineItem>
    ) {
        val appContext = context.applicationContext
        RoutineNotificationReceiver.ensureNotificationChannel(appContext)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        cancelPreviousAlarms(appContext, alarmManager)
        val newlyScheduled = mutableSetOf<String>()

        // 1. Schedule Daily Routine reminders at exact task time
        dailyTasks.forEach { task ->
            val hour24 = to24Hour(task.startHour, task.startAmPm)
            val minute = task.startMinute.coerceIn(0, 59)
            val calDay = banglaDayToCalendarDay(task.dayOfWeek) ?: return@forEach
            val triggerMillis = nextWeeklyTriggerMillis(calDay, hour24, minute)

            val requestCode = 20_000 + (task.id.toInt() and 0x7FFF)
            val message = "আপনার (${task.taskDescription}) এর সময় হয়েছে অনুগ্রহ করে সম্পূর্ণ করুন।"
            scheduleWeeklyAlarm(
                context = appContext,
                alarmManager = alarmManager,
                requestCode = requestCode,
                triggerMillis = triggerMillis,
                title = "দৈনিক রুটিন রিমাইন্ডার",
                message = message,
                isDaily = true,
                dayName = task.dayOfWeek,
                hour24 = hour24,
                minute = minute
            )
            newlyScheduled.add(requestCode.toString())
        }

        // 2. Schedule Class Routine reminder 30 minutes before the FIRST class of each day
        val groupedByDay = classRoutines.groupBy { it.dayOfWeek.trim() }
        groupedByDay.forEach { (dayName, items) ->
            val calDay = banglaDayToCalendarDay(dayName) ?: return@forEach
            val earliestMinutes = items.mapNotNull { parseStartMinutesOfDay(it.timeSlot) }.minOrNull()
                ?: return@forEach

            var reminderMinutes = earliestMinutes - 30
            var targetCalDay = calDay
            if (reminderMinutes < 0) {
                reminderMinutes += 24 * 60
                targetCalDay = previousCalendarDay(calDay)
            }
            val remHour = (reminderMinutes / 60) % 24
            val remMin = reminderMinutes % 60
            val triggerMillis = nextWeeklyTriggerMillis(targetCalDay, remHour, remMin)

            val requestCode = 30_000 + targetCalDay
            val message = "আজকে আপনার ক্লাস শুরু হবার আর মাত্র 30 মিনিট বাকি আছে দ্রুত ক্লাস এ যাবার প্রস্তুতি নিন।"
            scheduleWeeklyAlarm(
                context = appContext,
                alarmManager = alarmManager,
                requestCode = requestCode,
                triggerMillis = triggerMillis,
                title = "ক্লাস রুটিন সতর্কতা",
                message = message,
                isDaily = false,
                dayName = dayName,
                hour24 = remHour,
                minute = remMin
            )
            newlyScheduled.add(requestCode.toString())
        }

        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_IDS, newlyScheduled)
            .apply()
    }

    fun rescheduleNextWeek(
        context: Context,
        requestCode: Int,
        title: String,
        message: String,
        isDaily: Boolean,
        dayName: String,
        hour24: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nextWeekMillis = System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L
        scheduleWeeklyAlarm(
            context = context,
            alarmManager = alarmManager,
            requestCode = requestCode,
            triggerMillis = nextWeekMillis,
            title = title,
            message = message,
            isDaily = isDaily,
            dayName = dayName,
            hour24 = hour24,
            minute = minute
        )
    }

    private fun scheduleWeeklyAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerMillis: Long,
        title: String,
        message: String,
        isDaily: Boolean,
        dayName: String,
        hour24: Int,
        minute: Int
    ) {
        val intent = Intent(context, RoutineNotificationReceiver::class.java).apply {
            action = RoutineNotificationReceiver.ACTION_ROUTINE_ALARM
            putExtra(RoutineNotificationReceiver.EXTRA_NOTIFICATION_ID, requestCode)
            putExtra(RoutineNotificationReceiver.EXTRA_TITLE, title)
            putExtra(RoutineNotificationReceiver.EXTRA_MESSAGE, message)
            putExtra(RoutineNotificationReceiver.EXTRA_IS_DAILY, isDaily)
            putExtra(RoutineNotificationReceiver.EXTRA_DAY_NAME, dayName)
            putExtra(RoutineNotificationReceiver.EXTRA_HOUR_24, hour24)
            putExtra(RoutineNotificationReceiver.EXTRA_MINUTE, minute)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: SecurityException) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } catch (_: Exception) {
            }
        }
    }

    private fun cancelPreviousAlarms(context: Context, alarmManager: AlarmManager) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prevIds = prefs.getStringSet(KEY_IDS, emptySet()) ?: emptySet()
        prevIds.forEach { raw ->
            val reqCode = raw.toIntOrNull() ?: return@forEach
            val intent = Intent(context, RoutineNotificationReceiver::class.java).apply {
                action = RoutineNotificationReceiver.ACTION_ROUTINE_ALARM
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    private fun nextWeeklyTriggerMillis(targetCalendarDay: Int, hour24: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val currentDay = cal.get(Calendar.DAY_OF_WEEK)
        var daysUntil = (targetCalendarDay - currentDay + 7) % 7
        cal.add(Calendar.DAY_OF_YEAR, daysUntil)
        if (cal.timeInMillis <= now.timeInMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 7)
        }
        return cal.timeInMillis
    }

    private fun previousCalendarDay(day: Int): Int {
        return if (day == Calendar.SUNDAY) Calendar.SATURDAY else day - 1
    }

    private fun to24Hour(hour12: Int, amPm: String): Int {
        val h = hour12.coerceIn(1, 12)
        val isPm = amPm.trim().uppercase(Locale.ENGLISH) == "PM"
        return when {
            !isPm && h == 12 -> 0
            isPm && h != 12 -> h + 12
            else -> h
        }
    }

    private fun banglaDayToCalendarDay(dayBn: String): Int? {
        return when (dayBn.trim()) {
            "রবিবার" -> Calendar.SUNDAY
            "সোমবার" -> Calendar.MONDAY
            "মঙ্গলবার" -> Calendar.TUESDAY
            "বুধবার" -> Calendar.WEDNESDAY
            "বৃহস্পতিবার" -> Calendar.THURSDAY
            "শুক্রবার" -> Calendar.FRIDAY
            "শনিবার" -> Calendar.SATURDAY
            else -> null
        }
    }

    private fun parseStartMinutesOfDay(timeSlot: String): Int? {
        // Parses strings like "08:30 AM - 10:00 AM" or "8:30 AM" or "13:30"
        val firstPart = timeSlot.substringBefore("-").substringBefore("–").trim()
        val regex = Regex("""(\d{1,2})\s*:\s*(\d{1,2})\s*([AaPp][Mm])?""")
        val match = regex.find(firstPart) ?: return null
        val rawHour = match.groupValues[1].toIntOrNull() ?: return null
        val min = match.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: return null
        val amPm = match.groupValues[3]
        val hour24 = if (amPm.isNotBlank()) {
            to24Hour(rawHour, amPm)
        } else {
            rawHour.coerceIn(0, 23)
        }
        return hour24 * 60 + min
    }
}
