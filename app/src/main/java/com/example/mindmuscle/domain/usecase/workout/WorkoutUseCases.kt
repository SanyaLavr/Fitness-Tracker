package com.example.mindmuscle.domain.usecase.workout

import com.example.mindmuscle.domain.model.SetEntry
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SaveWorkoutUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(session: WorkoutSession) = workoutRepository.saveWorkout(session)
}

class ObserveWorkoutsUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    operator fun invoke(): Flow<List<WorkoutSession>> = workoutRepository.workoutsFlow()
}

class GetAllWorkoutsUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(): List<WorkoutSession> = workoutRepository.getAllWorkouts()
}

class GetWorkoutByIdUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(id: String): WorkoutSession? = workoutRepository.getWorkoutById(id)
}

class DeleteWorkoutUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(id: String) = workoutRepository.deleteWorkout(id)
}

class GetLastWorkoutUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(): WorkoutSession? = workoutRepository.getLastWorkout()
}

class GetPreviousBestSetUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(exerciseId: Int): SetEntry? = workoutRepository.getPreviousBest(exerciseId)
}

class GetHistoricalBestVolumeSetUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(exerciseId: Int): SetEntry? =
        workoutRepository.getHistoricalBestVolumeSet(exerciseId)
}
