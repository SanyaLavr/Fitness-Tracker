package com.example.mindmuscle.data.local

import android.content.Context
import androidx.room.withTransaction
import com.example.mindmuscle.data.local.entities.FoodEntryEntity
import com.example.mindmuscle.data.local.entities.HabitCompletionEntity
import com.example.mindmuscle.data.local.entities.HabitEntity
import com.example.mindmuscle.data.local.entities.MacroTargetEntity
import com.example.mindmuscle.data.local.entities.SetEntryEntity
import com.example.mindmuscle.data.local.entities.UserEntity
import com.example.mindmuscle.data.local.entities.WorkoutExerciseEntity
import com.example.mindmuscle.data.local.entities.WorkoutSessionEntity
import com.example.mindmuscle.domain.model.DailyMacroTarget
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.Habit
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.model.stripTime
import com.example.mindmuscle.domain.util.NutritionDateUtils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LegacyPrefsMigrator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson,
    private val db: AppDatabase,
    private val sessionManager: SessionManager
) {

    suspend fun migrateIfNeeded() = withContext(Dispatchers.IO) {
        if (sessionManager.isRoomMigrationDone()) return@withContext

        val app = context.applicationContext
        val authPrefs = app.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
        val legacyLoggedIn = authPrefs.getBoolean(KEY_LEGACY_LOGGED_IN, false)
        val legacyGuest = authPrefs.getBoolean(KEY_LEGACY_GUEST, false)

        if (legacyLoggedIn) {
            val userId = UUID.randomUUID().toString()
            val profile: UserProfile? = authPrefs.getString(KEY_LEGACY_PROFILE_JSON, null)?.let { json ->
                try {
                    gson.fromJson(json, UserProfile::class.java)
                } catch (_: Exception) {
                    null
                }
            }

            if (legacyGuest) {
                val user = UserEntity(
                    userId = userId,
                    name = profile?.name?.takeIf { it.isNotBlank() } ?: "Гость",
                    email = "",
                    passwordHash = "",
                    gender = profile?.gender,
                    age = profile?.age,
                    heightCm = profile?.heightCm,
                    weightKg = profile?.weightKg,
                    goal = profile?.goal,
                    isSurveyCompleted = authPrefs.getBoolean(KEY_LEGACY_SURVEY, false)
                )
                db.withTransaction {
                    db.userDao().insertUser(user)
                    migrateHabitsForUser(userId)
                    migrateWorkoutsForUser(userId)
                    migrateNutritionForUser(userId)
                }
                sessionManager.saveSession(userId, "", true)
            } else {
                val email = authPrefs.getString(KEY_LEGACY_EMAIL, null) ?: ""
                val legacyPassword = authPrefs.getString(KEY_LEGACY_PASSWORD, null) ?: ""
                val legacyName = authPrefs.getString(KEY_LEGACY_NAME, null) ?: ""
                val name = profile?.name?.takeIf { it.isNotBlank() } ?: legacyName
                val user = UserEntity(
                    userId = userId,
                    name = name,
                    email = email.trim().lowercase(),
                    passwordHash = if (legacyPassword.isNotEmpty()) PasswordHasher.hash(legacyPassword) else "",
                    gender = profile?.gender,
                    age = profile?.age,
                    heightCm = profile?.heightCm,
                    weightKg = profile?.weightKg,
                    goal = profile?.goal,
                    isSurveyCompleted = authPrefs.getBoolean(KEY_LEGACY_SURVEY, false)
                )
                db.withTransaction {
                    db.userDao().insertUser(user)
                    migrateHabitsForUser(userId)
                    migrateWorkoutsForUser(userId)
                    migrateNutritionForUser(userId)
                }
                sessionManager.saveSession(userId, email.trim().lowercase(), false)
            }

            if (authPrefs.getBoolean(KEY_LEGACY_IS_NEW_USER, false) && !legacyGuest) {
                val since = authPrefs.getLong(KEY_LEGACY_NEW_USER_SINCE, System.currentTimeMillis())
                sessionManager.restoreNewUserFromLegacy(since)
            }
        }

        clearLegacyPreferenceStores(app)
        sessionManager.setRoomMigrationDone()
    }

    private suspend fun migrateHabitsForUser(userId: String) {
        val prefs = context.getSharedPreferences(PREFS_HABIT, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_HABITS_DATA, null) ?: return
        val type = object : TypeToken<ArrayList<Habit>>() {}.type
        val parsed: ArrayList<Habit>? = try {
            gson.fromJson<ArrayList<Habit>>(raw, type)
        } catch (_: Exception) {
            null
        } ?: return

        val habitDao = db.habitDao()
        parsed?.forEachIndexed { index, h ->
            val entity = HabitEntity(
                habitId = h.id,
                userId = userId,
                name = h.name,
                emoji = h.emoji,
                colorHex = h.colorHex,
                createdAt = h.createdAt,
                orderIndex = index
            )
            habitDao.insertHabit(entity)
            h.completedDates.forEach { d ->
                habitDao.insertCompletion(
                    HabitCompletionEntity(
                        habitId = h.id,
                        userId = userId,
                        date = stripTime(d)
                    )
                )
            }
        }
    }

    private suspend fun migrateWorkoutsForUser(userId: String) {
        val prefs = context.getSharedPreferences(PREFS_WORKOUT, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_WORKOUT_HISTORY, null) ?: return
        val type = object : TypeToken<List<WorkoutSession>>() {}.type
        val sessions: List<WorkoutSession> = try {
            gson.fromJson<List<WorkoutSession>>(raw, type) ?: return
        } catch (_: Exception) {
            return
        }
        val workoutDao = db.workoutDao()
        for (session in sessions) {
            workoutDao.insertSession(
                WorkoutSessionEntity(
                    sessionId = session.id,
                    userId = userId,
                    name = session.name,
                    date = session.date,
                    durationSeconds = session.durationSeconds,
                    totalVolumeKg = session.totalVolumeKg,
                    notes = session.notes,
                    hasPR = session.hasPR,
                    prExerciseName = session.prExerciseName,
                    prWeightKg = session.prWeightKg,
                    prReps = session.prReps
                )
            )
            session.exercises.forEachIndexed { exIndex, we ->
                val workoutExerciseId = UUID.randomUUID().toString()
                val ex = we.exercise
                workoutDao.insertExercise(
                    WorkoutExerciseEntity(
                        workoutExerciseId = workoutExerciseId,
                        sessionId = session.id,
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        muscleGroup = ex.muscleGroup,
                        equipment = ex.equipment,
                        description = ex.description,
                        orderIndex = exIndex
                    )
                )
                we.sets.forEach { set ->
                    workoutDao.insertSet(
                        SetEntryEntity(
                            setId = UUID.randomUUID().toString(),
                            workoutExerciseId = workoutExerciseId,
                            userId = userId,
                            setNumber = set.setNumber,
                            weightKg = set.weightKg,
                            reps = set.reps,
                            isCompleted = set.isCompleted
                        )
                    )
                }
            }
        }
    }

    private suspend fun migrateNutritionForUser(userId: String) {
        val prefs = context.getSharedPreferences(PREFS_NUTRITION, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NUTRITION_LOG, null)
        val type = object : TypeToken<List<FoodEntry>>() {}.type
        val entries: List<FoodEntry>? = if (raw.isNullOrBlank()) null else try {
            gson.fromJson<List<FoodEntry>>(raw, type)
        } catch (_: Exception) {
            null
        }
        val nutritionDao = db.nutritionDao()
        entries?.forEach { e ->
            nutritionDao.insertEntry(
                FoodEntryEntity(
                    entryId = e.id,
                    userId = userId,
                    name = e.name,
                    proteinG = e.proteinG,
                    carbsG = e.carbsG,
                    fatsG = e.fatsG,
                    calories = e.calories,
                    weightG = e.weightG,
                    mealType = e.mealType.name,
                    date = NutritionDateUtils.stripToDayStart(e.date),
                    timeAdded = e.timeAdded
                )
            )
        }

        val macroJson = prefs.getString(KEY_MACRO_TARGETS, null)
        if (!macroJson.isNullOrBlank()) {
            try {
                val target: DailyMacroTarget = gson.fromJson(macroJson, DailyMacroTarget::class.java)
                nutritionDao.insertMacroTarget(
                    MacroTargetEntity(
                        userId = userId,
                        calories = target.calories,
                        proteinG = target.proteinG,
                        carbsG = target.carbsG,
                        fatsG = target.fatsG
                    )
                )
            } catch (_: Exception) { }
        }
    }

    private fun clearLegacyPreferenceStores(app: Context) {
        listOf(PREFS_AUTH, PREFS_HABIT, PREFS_WORKOUT, PREFS_NUTRITION).forEach { name ->
            app.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }

    companion object {
        private const val PREFS_AUTH = "mindmuscle_auth"
        private const val PREFS_HABIT = "mindmuscle_habit_repository"
        private const val PREFS_WORKOUT = "mindmuscle_workouts"
        private const val PREFS_NUTRITION = "mindmuscle_nutrition"

        private const val KEY_LEGACY_LOGGED_IN = "logged_in"
        private const val KEY_LEGACY_GUEST = "guest"
        private const val KEY_LEGACY_EMAIL = "email"
        private const val KEY_LEGACY_PASSWORD = "password"
        private const val KEY_LEGACY_NAME = "name"
        private const val KEY_LEGACY_PROFILE_JSON = "user_profile_json"
        private const val KEY_LEGACY_SURVEY = "survey_completed"
        private const val KEY_LEGACY_IS_NEW_USER = "is_new_user"
        private const val KEY_LEGACY_NEW_USER_SINCE = "new_user_since_ms"

        private const val KEY_HABITS_DATA = "habits_data"
        private const val KEY_WORKOUT_HISTORY = "workout_history"
        private const val KEY_NUTRITION_LOG = "nutrition_log"
        private const val KEY_MACRO_TARGETS = "macro_targets"
    }
}
