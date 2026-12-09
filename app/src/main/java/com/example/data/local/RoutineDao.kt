package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.RoutineItem
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine_items ORDER BY id ASC")
    fun getAllRoutineItems(): Flow<List<RoutineItem>>

    @Query("SELECT * FROM routine_items WHERE dayOfWeek = :day ORDER BY id ASC")
    fun getRoutineForDay(day: String): Flow<List<RoutineItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(item: RoutineItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RoutineItem>)

    @Update
    suspend fun updateRoutine(item: RoutineItem)

    @Delete
    suspend fun deleteRoutine(item: RoutineItem)

    @Query("DELETE FROM routine_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM routine_items")
    suspend fun getCount(): Int
}
