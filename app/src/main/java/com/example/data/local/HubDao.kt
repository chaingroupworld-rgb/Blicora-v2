package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FocusStudyRecord
import com.example.data.model.MessExpense
import com.example.data.model.StudentAssignment
import kotlinx.coroutines.flow.Flow

@Dao
interface HubDao {

    // --- 1. Mess Expenses ---
    @Query("SELECT * FROM mess_expenses ORDER BY dateMillis DESC")
    fun getAllMessExpenses(): Flow<List<MessExpense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessExpense(expense: MessExpense): Long

    @Delete
    suspend fun deleteMessExpense(expense: MessExpense)

    @Query("DELETE FROM mess_expenses")
    suspend fun clearAllMessExpenses()

    // --- 2. Student Assignments ---
    @Query("SELECT * FROM student_assignments ORDER BY isCompleted ASC, id DESC")
    fun getAllAssignments(): Flow<List<StudentAssignment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: StudentAssignment): Long

    @Update
    suspend fun updateAssignment(assignment: StudentAssignment)

    @Delete
    suspend fun deleteAssignment(assignment: StudentAssignment)

    // --- 3. Focus Study Records ---
    @Query("SELECT * FROM focus_study_records ORDER BY timestamp DESC")
    fun getAllFocusRecords(): Flow<List<FocusStudyRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusRecord(record: FocusStudyRecord): Long

    @Query("SELECT SUM(minutes) FROM focus_study_records")
    suspend fun getTotalMinutesFocused(): Int?
}
