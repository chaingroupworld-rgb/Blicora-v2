package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.SemesterRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface SemesterRecordDao {
    @Query("SELECT * FROM semester_records ORDER BY semesterNumber ASC")
    fun getAllRecords(): Flow<List<SemesterRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: SemesterRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<SemesterRecord>)

    @Query("DELETE FROM semester_records WHERE semesterNumber = :sem")
    suspend fun deleteRecord(sem: Int)

    @Query("DELETE FROM semester_records")
    suspend fun clearAll()
}
