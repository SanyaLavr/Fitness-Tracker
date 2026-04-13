package com.example.mindmuscle.data.workout

import com.example.mindmuscle.domain.model.WorkoutSession
import javax.inject.Inject
import javax.inject.Singleton

data class PendingWorkoutExtras(
    val fromPreset: Boolean,
    val presetId: String?,
    val presetDisplayName: String?
)

data class PendingWorkoutBundle(
    val session: WorkoutSession,
    val extras: PendingWorkoutExtras
)

/**
 * Одноразовая передача сессии из экрана готовой тренировки в [ActiveWorkoutScreen].
 */
@Singleton
class PendingWorkoutSessionStore @Inject constructor() {

    @Volatile
    private var pending: PendingWorkoutBundle? = null

    fun enqueue(session: WorkoutSession, extras: PendingWorkoutExtras) {
        pending = PendingWorkoutBundle(session, extras)
    }

    fun consume(): PendingWorkoutBundle? {
        synchronized(this) {
            val p = pending
            pending = null
            return p
        }
    }
}
