package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DailyRoutineTask
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyRoutineDao {
    @Query("SELECT * FROM daily_routine_tasks ORDER BY id DESC")
    fun getAllDailyTasks(): Flow<List<DailyRoutineTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyTask(task: DailyRoutineTask): Long

    @Update
    suspend fun updateDailyTask(task: DailyRoutineTask)

    @Query("DELETE FROM daily_routine_tasks WHERE id = :id")
    suspend fun deleteDailyTaskById(id: Long)
}
