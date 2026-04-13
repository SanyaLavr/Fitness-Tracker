package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_exercises",
    indices = [Index("sessionId")],
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WorkoutExerciseEntity(
    @PrimaryKey val workoutExerciseId: String,
    val sessionId: String,
    val exerciseId: Int,
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val description: String,
    val orderIndex: Int
)
