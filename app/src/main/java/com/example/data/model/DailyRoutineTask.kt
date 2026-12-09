package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

@Entity(tableName = "daily_routine_tasks")
data class DailyRoutineTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dayOfWeek: String, // শনিবার, রবিবার, সোমবার, মঙ্গলবার, বুধবার, বৃহস্পতিবার, শুক্রবার
    val startHour: Int,    // 1..12
    val startMinute: Int,  // 0..59
    val startAmPm: String, // "AM" or "PM"
    val endHour: Int? = null,
    val endMinute: Int? = null,
    val endAmPm: String? = null,
    val taskDescription: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun formattedStartTime(): String =
        String.format(Locale.ENGLISH, "%02d:%02d %s", startHour, startMinute, startAmPm)

    fun formattedEndTime(): String? {
        val eh = endHour ?: return null
        val em = endMinute ?: return null
        val ea = endAmPm ?: return null
        return String.format(Locale.ENGLISH, "%02d:%02d %s", eh, em, ea)
    }

    fun formattedTimeRange(): String {
        val start = formattedStartTime()
        val end = formattedEndTime()
        return if (end != null) "$start - $end" else start
    }

    fun startMinutesFromMidnight(): Int {
        val h24 = when {
            startAmPm == "AM" && startHour == 12 -> 0
            startAmPm == "PM" && startHour != 12 -> startHour + 12
            else -> startHour
        }
        return h24 * 60 + startMinute
    }
}
