package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// -------------------------------------------------------------
// 1. Room Persistent Entities for Study Hub Tools
// -------------------------------------------------------------

@Entity(tableName = "mess_expenses")
data class MessExpense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String, // "খাবার/মিল", "রুম ভাড়া", "বই/ফটোকপি", "বিদ্যুৎ/ওয়াইফাই", "অন্যান্য"
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_assignments")
data class StudentAssignment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subject: String,
    val dueDate: String,
    val isCompleted: Boolean = false,
    val priority: String = "Normal" // "High", "Normal"
)

@Entity(tableName = "focus_study_records")
data class FocusStudyRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectName: String,
    val minutes: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// -------------------------------------------------------------
// 2. Hub In-Memory & Curated Content Models
// -------------------------------------------------------------

data class BtebQuestionItem(
    val id: String,
    val department: String, // "CST", "Civil", "Electrical", "Mechanical", "Electronics"
    val semester: Int,
    val subjectName: String,
    val subjectCode: String,
    val examYear: String,
    val partAQuestions: List<String>, // অতিসংক্ষিপ্ত
    val partBQuestions: List<String>, // সংক্ষিপ্ত
    val partCQuestions: List<String>, // রচনামূলক
    val solutionHighlight: String
)

data class LabManualItem(
    val id: String,
    val title: String,
    val technology: String,
    val semester: Int,
    val objective: String,
    val apparatusRequired: List<String>,
    val theoryAndFormula: String,
    val procedures: List<String>,
    val circuitOrCode: String,
    val precautions: List<String>
)

data class VivaQuestionItem(
    val id: String,
    val topic: String,
    val technology: String,
    val questionBn: String,
    val answerBn: String,
    val tips: String = ""
)

data class IndustrialTrainingGuideItem(
    val id: String,
    val category: String, // "আবেদন প্রক্রিয়া", "কোম্পানি ও ইন্ডাস্ট্রি তালিকা", "ডেইলি লগবুক নমুনা", "ডিফেন্স কৌশল"
    val title: String,
    val summary: String,
    val fullContent: String
)

data class ProjectIdeaItem(
    val id: String,
    val title: String,
    val technology: String,
    val difficulty: String, // "সহজ", "মাঝারি", "অ্যাডভান্সড"
    val estimatedBudget: String,
    val summary: String,
    val componentsNeeded: List<String>,
    val implementationSteps: List<String>
)

data class FlashcardItem(
    val id: String,
    val technology: String,
    val category: String, // "সংজ্ঞা ও ল", "শর্টকাট ফর্মুলা", "অ্যাক্রোনিম ও ফুলফর্ম"
    val frontText: String,
    val backText: String,
    val formulaNote: String = ""
)

data class ExamNoticeCountdown(
    val id: String,
    val title: String,
    val eventDateStr: String,
    val targetTimestamp: Long,
    val tag: String,
    val details: String
)
