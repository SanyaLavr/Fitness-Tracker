package com.example.mindmuscle.presentation.workout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mindmuscle.data.workout.PendingWorkoutExtras
import com.example.mindmuscle.data.workout.PendingWorkoutSessionStore
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.usecase.workout.GetWorkoutByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class ActiveWorkoutLaunchViewModel @Inject constructor(
    private val getWorkoutById: GetWorkoutByIdUseCase,
    private val pending: PendingWorkoutSessionStore
) : ViewModel() {

    var sessionForActive: WorkoutSession? by mutableStateOf(null)
        private set

    var extras: PendingWorkoutExtras by mutableStateOf(PendingWorkoutExtras(false, null, null))
        private set

    private var resolved = false

    fun resolve(repeatId: String) {
        if (resolved) return
        resolved = true
        if (repeatId.isNotBlank()) {
            sessionForActive = runBlocking(Dispatchers.IO) {
                getWorkoutById(repeatId)
            }
            extras = PendingWorkoutExtras(false, null, null)
        } else {
            val bundle = pending.consume()
            sessionForActive = bundle?.session
            extras = bundle?.extras ?: PendingWorkoutExtras(false, null, null)
        }
    }
}
