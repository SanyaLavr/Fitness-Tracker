package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habits",
    indices = [Index("userId")]
)
data class HabitEntity(
    @PrimaryKey val habitId: String,
    val userId: String,
    val name: String,
    val emoji: String,
    val colorHex: String,
    val createdAt: Long,
    val orderIndex: Int = 0
)
