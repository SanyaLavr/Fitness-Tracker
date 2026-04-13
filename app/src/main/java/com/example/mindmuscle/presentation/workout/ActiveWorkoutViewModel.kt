package com.example.mindmuscle.presentation.workout

import androidx.lifecycle.ViewModel
import com.example.mindmuscle.domain.model.SetEntry
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.usecase.auth.ClearNewUserFlagUseCase
import com.example.mindmuscle.domain.usecase.workout.GetHistoricalBestVolumeSetUseCase
import com.example.mindmuscle.domain.usecase.workout.GetPreviousBestSetUseCase
import com.example.mindmuscle.domain.usecase.workout.SaveWorkoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val saveWorkoutUseCase: SaveWorkoutUseCase,
    private val getPreviousBestSetUseCase: GetPreviousBestSetUseCase,
    private val getHistoricalBestVolumeSetUseCase: GetHistoricalBestVolumeSetUseCase,
    private val clearNewUserFlag: ClearNewUserFlagUseCase
) : ViewModel() {

    fun getPreviousBest(exerciseId: Int): SetEntry? = runBlocking(Dispatchers.IO) {
        getPreviousBestSetUseCase(exerciseId)
    }

    fun getHistoricalBestVolumeSet(exerciseId: Int): SetEntry? = runBlocking(Dispatchers.IO) {
        getHistoricalBestVolumeSetUseCase(exerciseId)
    }

    fun completeWorkout(session: WorkoutSession) {
        runBlocking(Dispatchers.IO) {
            saveWorkoutUseCase(session)
            clearNewUserFlag()
        }
    }
}
