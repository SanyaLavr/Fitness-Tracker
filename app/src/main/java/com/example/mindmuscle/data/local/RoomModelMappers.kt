package com.example.mindmuscle.data.local

import com.example.mindmuscle.data.local.entities.FoodEntryEntity
import com.example.mindmuscle.data.local.entities.HabitCompletionEntity
import com.example.mindmuscle.data.local.entities.HabitEntity
import com.example.mindmuscle.data.local.entities.MacroTargetEntity
import com.example.mindmuscle.data.local.entities.SetEntryEntity
import com.example.mindmuscle.data.local.entities.UserEntity
import com.example.mindmuscle.data.local.entities.WorkoutExerciseEntity
import com.example.mindmuscle.data.local.entities.WorkoutSessionEntity
import com.example.mindmuscle.domain.catalog.ExerciseCatalog
import com.example.mindmuscle.domain.model.DailyMacroTarget
import com.example.mindmuscle.domain.model.Exercise
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.Habit
import com.example.mindmuscle.domain.model.MealType
import com.example.mindmuscle.domain.model.SetEntry
import com.example.mindmuscle.domain.model.UserData
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.model.WorkoutExercise
import com.example.mindmuscle.domain.model.WorkoutSession

fun UserEntity.toUserProfile(): UserProfile = UserProfile(
    name = name,
    email = email,
    gender = gender,
    age = age,
    heightCm = heightCm,
    weightKg = weightKg,
    goal = goal
)

fun UserEntity.toUserData(): UserData = UserData(name = name, email = email, password = "")

fun MacroTargetEntity.toDomain(): DailyMacroTarget = DailyMacroTarget(
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatsG = fatsG
)

fun DailyMacroTarget.toEntity(userId: String): MacroTargetEntity = MacroTargetEntity(
    userId = userId,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatsG = fatsG
)

fun FoodEntryEntity.toDomain(): FoodEntry = FoodEntry(
    id = entryId,
    name = name,
    proteinG = proteinG,
    carbsG = carbsG,
    fatsG = fatsG,
    calories = calories,
    weightG = weightG,
    mealType = try {
        MealType.valueOf(mealType)
    } catch (_: Exception) {
        MealType.SNACK
    },
    date = date,
    timeAdded = timeAdded
)

fun FoodEntry.toEntity(userId: String, dayStartMillis: Long): FoodEntryEntity = FoodEntryEntity(
    entryId = id,
    userId = userId,
    name = name,
    proteinG = proteinG,
    carbsG = carbsG,
    fatsG = fatsG,
    calories = calories,
    weightG = weightG,
    mealType = mealType.name,
    date = dayStartMillis,
    timeAdded = timeAdded
)

fun List<HabitEntity>.toDomainHabits(completions: List<HabitCompletionEntity>): List<Habit> {
    val byHabit = completions.groupBy { it.habitId }
    return map { h ->
        val dates = (byHabit[h.habitId].orEmpty().map { it.date }).distinct().sorted().toCollection(ArrayList())
        Habit(
            id = h.habitId,
            name = h.name,
            emoji = h.emoji,
            colorHex = h.colorHex,
            createdAt = h.createdAt,
            completedDates = dates
        )
    }
}

fun SetEntryEntity.toDomain(): SetEntry = SetEntry(
    setNumber = setNumber,
    weightKg = weightKg,
    reps = reps,
    isCompleted = isCompleted
)

suspend fun WorkoutSessionEntity.toDomain(
    loadExercises: suspend (String) -> List<WorkoutExerciseEntity>,
    loadSets: suspend (String) -> List<SetEntryEntity>
): WorkoutSession {
    val exRows = loadExercises(sessionId)
    val exercises = exRows.map { row ->
        val sets = loadSets(row.workoutExerciseId).map { it.toDomain() }
        val ex: Exercise = ExerciseCatalog.requireById(row.exerciseId).copy(
            name = row.exerciseName,
            muscleGroup = row.muscleGroup,
            equipment = row.equipment,
            description = row.description
        )
        WorkoutExercise(exercise = ex, sets = sets)
    }
    return WorkoutSession(
        id = sessionId,
        name = name,
        date = date,
        durationSeconds = durationSeconds,
        exercises = exercises,
        notes = notes,
        totalVolumeKg = totalVolumeKg,
        hasPR = hasPR,
        prExerciseName = prExerciseName,
        prWeightKg = prWeightKg,
        prReps = prReps
    )
}
