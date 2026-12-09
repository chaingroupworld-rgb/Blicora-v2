package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routine_items")
data class RoutineItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dayOfWeek: String, // শনিবার, রবিবার, সোমবার, মঙ্গলবার, বুধবার, বৃহস্পতিবার
    val subjectName: String,
    val subjectCode: String = "",
    val timeSlot: String, // e.g. 08:30 AM - 10:00 AM
    val roomNo: String, // e.g. Room 304, Lab 2
    val teacherName: String = "", // e.g. Engr. Tanvir Ahmed
    val note: String = "" // e.g. Practical kit required
)
