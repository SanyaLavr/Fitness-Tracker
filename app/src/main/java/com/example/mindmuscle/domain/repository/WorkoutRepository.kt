package com.example.mindmuscle.domain.repository

import com.example.mindmuscle.domain.model.SetEntry
import com.example.mindmuscle.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    fun workoutsFlow(): Flow<List<WorkoutSession>>
    suspend fun saveWorkout(session: WorkoutSession)
    suspend fun getAllWorkouts(): List<WorkoutSession>
    suspend fun getLastWorkout(): WorkoutSession?
    suspend fun getWorkoutById(id: String): WorkoutSession?
    suspend fun getPreviousBest(exerciseId: Int): SetEntry?
    suspend fun getHistoricalBestVolumeSet(exerciseId: Int): SetEntry?
    suspend fun deleteWorkout(id: String)
}
