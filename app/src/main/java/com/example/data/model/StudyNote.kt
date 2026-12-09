package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "",
    val subjectCode: String = "",
    val subjectName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isImportant: Boolean = false,
    val isCompleted: Boolean = false,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val formattedSpansJson: String = ""
)
