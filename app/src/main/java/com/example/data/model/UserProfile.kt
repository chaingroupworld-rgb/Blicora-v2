package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val classRoll: String,
    val sscBoardRoll: String,
    val mobile: String,
    val email: String,
    val password: String,
    val polytechnicName: String,
    val polytechnicType: String, // সরকারি / বেসরকারি
    val district: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val departmentName: String,
    val semester: Int,
    val isLoggedIn: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
