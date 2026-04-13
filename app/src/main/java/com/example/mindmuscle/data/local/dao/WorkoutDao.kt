package com.example.mindmuscle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mindmuscle.data.local.entities.SetEntryEntity
import com.example.mindmuscle.data.local.entities.WorkoutExerciseEntity
import com.example.mindmuscle.data.local.entities.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: WorkoutExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: SetEntryEntity)

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId ORDER BY date DESC")
    fun getSessionsForUser(userId: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId ORDER BY date DESC")
    suspend fun getSessionsSnapshot(userId: String): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_sessions WHERE userId = :userId ORDER BY date DESC LIMIT 1")
    suspend fun getLastSession(userId: String): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    suspend fun getExercisesForSession(sessionId: String): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM set_entries WHERE workoutExerciseId = :workoutExerciseId ORDER BY setNumber ASC")
    suspend fun getSetsForExercise(workoutExerciseId: String): List<SetEntryEntity>

    @Query(
        """
            SELECT s.* FROM set_entries s
            INNER JOIN workout_exercises e ON s.workoutExerciseId = e.workoutExerciseId
            WHERE e.exerciseId = :exerciseId AND s.userId = :userId AND s.isCompleted = 1
            ORDER BY (s.weightKg * s.reps) DESC LIMIT 1
        """
    )
    suspend fun getBestVolumeSet(exerciseId: Int, userId: String): SetEntryEntity?

    @Query("DELETE FROM workout_sessions WHERE sessionId = :sessionId")
    suspend fun deleteSession(sessionId: String)
}
