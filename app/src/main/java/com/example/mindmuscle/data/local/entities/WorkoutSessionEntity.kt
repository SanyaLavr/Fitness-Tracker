package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_sessions",
    indices = [Index("userId")]
)
data class WorkoutSessionEntity(
    @PrimaryKey val sessionId: String,
    val userId: String,
    val name: String,
    val date: Long,
    val durationSeconds: Int,
    val totalVolumeKg: Float,
    val notes: String,
    val hasPR: Boolean,
    val prExerciseName: String?,
    val prWeightKg: Float?,
    val prReps: Int?
)
