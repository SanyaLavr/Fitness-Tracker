package com.example.mindmuscle.presentation.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.usecase.workout.GetWorkoutByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class WorkoutDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWorkoutById: GetWorkoutByIdUseCase
) : ViewModel() {

    val workoutId: String = checkNotNull(savedStateHandle["workoutId"])

    fun getSession(): WorkoutSession? = runBlocking(Dispatchers.IO) {
        getWorkoutById(workoutId)
    }
}
