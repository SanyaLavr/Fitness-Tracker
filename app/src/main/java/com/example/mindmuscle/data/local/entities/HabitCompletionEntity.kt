package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "habit_completions",
    primaryKeys = ["habitId", "date"],
    indices = [Index("userId"), Index("habitId")]
)
data class HabitCompletionEntity(
    val habitId: String,
    val userId: String,
    val date: Long
)
