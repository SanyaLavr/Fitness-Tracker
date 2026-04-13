package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index("email")]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val gender: String?,
    val age: Int?,
    val heightCm: Float?,
    val weightKg: Float?,
    val goal: String?,
    val isSurveyCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
