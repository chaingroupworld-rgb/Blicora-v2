package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "semester_records")
data class SemesterRecord(
    @PrimaryKey
    val semesterNumber: Int, // 1 to 8
    val gpa: Double, // e.g. 3.85
    val credits: Double = 20.0,
    val updatedTimestamp: Long = System.currentTimeMillis()
)
