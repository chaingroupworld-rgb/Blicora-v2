package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveUser(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE (email = :identifier OR mobile = :identifier) AND sscBoardRoll = :boardRoll LIMIT 1")
    suspend fun findUser(identifier: String, boardRoll: String): UserProfile?

    @Query("SELECT * FROM user_profiles WHERE (email = :identifier OR mobile = :identifier) AND password = :pass LIMIT 1")
    suspend fun findUserByEmailAndPass(identifier: String, pass: String): UserProfile?

    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    suspend fun findUserByEmail(email: String): UserProfile?

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserProfile?

    @Query("SELECT COUNT(*) FROM user_profiles")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserProfile): Long

    @Update
    suspend fun updateUser(user: UserProfile)

    @Query("UPDATE user_profiles SET isLoggedIn = 0")
    suspend fun logoutAll()

    @Query("UPDATE user_profiles SET isLoggedIn = 0 WHERE customVerified = 0")
    suspend fun logoutUnverifiedUsers()

    @Query("UPDATE user_profiles SET isLoggedIn = 1 WHERE id = :userId")
    suspend fun setLoggedIn(userId: Long)
}
