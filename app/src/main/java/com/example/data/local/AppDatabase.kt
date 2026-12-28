package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.DailyRoutineTask
import com.example.data.model.FocusStudyRecord
import com.example.data.model.MessExpense
import com.example.data.model.RoutineItem
import com.example.data.model.SemesterRecord
import com.example.data.model.StudentAssignment
import com.example.data.model.StudyNote
import com.example.data.model.UserProfile

@Database(
    entities = [
        RoutineItem::class,
        DailyRoutineTask::class,
        StudyNote::class,
        SemesterRecord::class,
        UserProfile::class,
        MessExpense::class,
        StudentAssignment::class,
        FocusStudyRecord::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao
    abstract fun dailyRoutineDao(): DailyRoutineDao
    abstract fun studyNoteDao(): StudyNoteDao
    abstract fun semesterRecordDao(): SemesterRecordDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun hubDao(): HubDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "polytechnic_companion.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
