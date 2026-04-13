package com.example.mindmuscle.presentation.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.usecase.workout.ObserveWorkoutsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutHistoryViewModel @Inject constructor(
    observeWorkouts: ObserveWorkoutsUseCase
) : ViewModel() {

    private val _workouts = MutableStateFlow<List<WorkoutSession>>(emptyList())
    val workouts: StateFlow<List<WorkoutSession>> = _workouts.asStateFlow()

    init {
        viewModelScope.launch {
            observeWorkouts().collect { _workouts.value = it }
        }
    }

    fun refresh() {
        // Flow-backed; kept for API compatibility with screens that call refresh()
    }
}
