package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // ল্যাব রিপোর্ট, অ্যাসাইনমেন্ট, থিওরি নোট, পরীক্ষার প্রস্তুতি
    val subjectCode: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isImportant: Boolean = false,
    val isCompleted: Boolean = false,
    val formattedSpansJson: String = ""
)
