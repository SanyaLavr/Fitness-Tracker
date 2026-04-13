package com.example.mindmuscle.domain.preset

enum class PresetCategory {
    CHEST,
    BACK,
    LEGS,
    SHOULDERS,
    ARMS,
    FULL_BODY
}

enum class PresetDifficulty {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED
}

data class PresetExerciseLine(
    val exerciseId: Int,
    val sets: Int,
    val repsPerSet: Int,
    /** Подсказка по весу (кг), если пользователь не ввёл тестовый подход */
    val defaultWeightKg: Float
)

data class PresetWorkoutTemplate(
    val id: String,
    val name: String,
    val description: String,
    val category: PresetCategory,
    val difficulty: PresetDifficulty,
    val exercises: List<PresetExerciseLine>
)
