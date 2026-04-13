package com.example.mindmuscle.domain.model

import com.google.gson.annotations.SerializedName

/** Значение поля [Exercise.equipment] для упражнений с собственным весом (каталог RU). */
const val EXERCISE_EQUIPMENT_BODYWEIGHT_RU = "С весом тела"

data class Exercise(
    val id: Int,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val description: String
)

fun Exercise.isBodyweight(): Boolean = equipment == EXERCISE_EQUIPMENT_BODYWEIGHT_RU

data class SetEntry(
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val isCompleted: Boolean
)

data class WorkoutExercise(
    val exercise: Exercise,
    val sets: List<SetEntry>
)

data class WorkoutSession(
    val id: String,
    val name: String,
    val date: Long,
    val durationSeconds: Int,
    val exercises: List<WorkoutExercise>,
    val notes: String,
    val totalVolumeKg: Float,
    val hasPR: Boolean,
    @SerializedName("prExerciseName")
    val prExerciseName: String? = null,
    @SerializedName("prWeightKg")
    val prWeightKg: Float? = null,
    @SerializedName("prReps")
    val prReps: Int? = null
)
