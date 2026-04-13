package com.example.mindmuscle.data.repository

import com.example.mindmuscle.data.local.SessionManager
import com.example.mindmuscle.data.local.dao.WorkoutDao
import com.example.mindmuscle.data.local.entities.SetEntryEntity
import com.example.mindmuscle.data.local.entities.WorkoutExerciseEntity
import com.example.mindmuscle.data.local.entities.WorkoutSessionEntity
import com.example.mindmuscle.data.local.toDomain
import com.example.mindmuscle.domain.catalog.ExerciseCatalog
import com.example.mindmuscle.domain.model.SetEntry
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.repository.WorkoutRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepositoryImpl @Inject constructor(
    private val workoutDao: WorkoutDao,
    private val sessionManager: SessionManager
) : WorkoutRepository {

    private fun requireUserId(): String =
        sessionManager.getCurrentUserId() ?: error("Not logged in")

    private suspend fun mapSession(row: WorkoutSessionEntity): WorkoutSession =
        row.toDomain(
            loadExercises = { sid -> workoutDao.getExercisesForSession(sid) },
            loadSets = { weId -> workoutDao.getSetsForExercise(weId) }
        )

    override fun workoutsFlow(): Flow<List<WorkoutSession>> {
        val uid = sessionManager.getCurrentUserId() ?: return flowOf(emptyList())
        return workoutDao.getSessionsForUser(uid).flatMapLatest { rows ->
            flow {
                coroutineScope {
                    val mapped = rows.map { async { mapSession(it) } }.map { it.await() }
                    emit(mapped)
                }
            }
        }
    }

    override suspend fun saveWorkout(session: WorkoutSession) {
        val uid = requireUserId()
        workoutDao.insertSession(
            WorkoutSessionEntity(
                sessionId = session.id,
                userId = uid,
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
        session.exercises.forEachIndexed { index, we ->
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
                    orderIndex = index
                )
            )
            we.sets.forEach { set ->
                workoutDao.insertSet(
                    SetEntryEntity(
                        setId = UUID.randomUUID().toString(),
                        workoutExerciseId = workoutExerciseId,
                        userId = uid,
                        setNumber = set.setNumber,
                        weightKg = set.weightKg,
                        reps = set.reps,
                        isCompleted = set.isCompleted
                    )
                )
            }
        }
        trimSessionsIfNeeded(uid)
    }

    override suspend fun getAllWorkouts(): List<WorkoutSession> {
        val uid = sessionManager.getCurrentUserId() ?: return emptyList()
        return coroutineScope {
            workoutDao.getSessionsSnapshot(uid).map { async { mapSession(it) } }.map { it.await() }
        }
    }

    override suspend fun getLastWorkout(): WorkoutSession? =
        getAllWorkouts().maxByOrNull { it.date }

    override suspend fun getWorkoutById(id: String): WorkoutSession? {
        val uid = sessionManager.getCurrentUserId() ?: return null
        val row = workoutDao.getSessionsSnapshot(uid).find { it.sessionId == id } ?: return null
        return mapSession(row)
    }

    override suspend fun getPreviousBest(exerciseId: Int): SetEntry? {
        val sorted = getAllWorkouts().sortedByDescending { it.date }
        for (session in sorted) {
            val we = session.exercises.find { it.exercise.id == exerciseId } ?: continue
            val done = we.sets.filter { it.isCompleted }
            if (done.isNotEmpty()) return done.last()
        }
        return null
    }

    override suspend fun getHistoricalBestVolumeSet(exerciseId: Int): SetEntry? {
        val uid = sessionManager.getCurrentUserId() ?: return null
        return workoutDao.getBestVolumeSet(exerciseId, uid)?.toDomain()
    }

    override suspend fun deleteWorkout(id: String) {
        workoutDao.deleteSession(id)
    }

    private suspend fun trimSessionsIfNeeded(userId: String) {
        val all = workoutDao.getSessionsSnapshot(userId)
        if (all.size <= MAX_STORED) return
        all.drop(MAX_STORED).forEach { workoutDao.deleteSession(it.sessionId) }
    }

    companion object {
        private const val MAX_STORED = 100
    }
}
