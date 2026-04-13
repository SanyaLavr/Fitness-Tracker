package com.example.mindmuscle.presentation.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.mindmuscle.data.local.PresetUserLiftPreferences
import com.example.mindmuscle.data.workout.PendingWorkoutExtras
import com.example.mindmuscle.data.workout.PendingWorkoutSessionStore
import com.example.mindmuscle.domain.catalog.ExerciseCatalog
import com.example.mindmuscle.domain.model.Exercise
import com.example.mindmuscle.domain.model.SetEntry
import com.example.mindmuscle.domain.model.WorkoutExercise
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.model.isBodyweight
import com.example.mindmuscle.domain.preset.OneRmEpley
import com.example.mindmuscle.domain.preset.PresetWorkoutLibrary
import com.example.mindmuscle.domain.preset.PresetWorkoutTemplate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject

data class PresetLineEditor(
    val rowKey: Long,
    val exercise: Exercise,
    val sets: Int,
    val repsPerSet: Int,
    val testWeightText: String,
    val testRepsText: String,
    val defaultWeightKg: Float
) {
    fun estimatedOneRmKg(): Float? {
        val w = testWeightText.replace(',', '.').toFloatOrNull() ?: return null
        val r = testRepsText.toIntOrNull() ?: return null
        if (w <= 0f || r < 1) return null
        return OneRmEpley.estimateOneRmKg(w, r)
    }
}

@HiltViewModel
class PresetWorkoutSetupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userLiftPrefs: PresetUserLiftPreferences,
    private val pendingStore: PendingWorkoutSessionStore
) : ViewModel() {

    private val presetId: String = savedStateHandle.get<String>("presetId").orEmpty()

    private val template: PresetWorkoutTemplate =
        PresetWorkoutLibrary.byId(presetId) ?: PresetWorkoutLibrary.all.first()

    private val _lines = MutableStateFlow<List<PresetLineEditor>>(emptyList())
    val lines: StateFlow<List<PresetLineEditor>> = _lines.asStateFlow()

    private var nextKey = 1L

    init {
        _lines.value = template.exercises.map { line ->
            val ex = ExerciseCatalog.requireById(line.exerciseId)
            val saved = userLiftPrefs.load(line.exerciseId)
            PresetLineEditor(
                rowKey = nextKey++,
                exercise = ex,
                sets = line.sets,
                repsPerSet = line.repsPerSet,
                testWeightText = saved?.weightText ?: "",
                testRepsText = saved?.repsText ?: if (ex.isBodyweight()) "10" else "8",
                defaultWeightKg = line.defaultWeightKg
            )
        }
    }

    fun updateTestWeight(rowKey: Long, text: String) {
        _lines.update { list ->
            list.map {
                if (it.rowKey == rowKey) {
                    val t = it.copy(testWeightText = text.filter { c -> c.isDigit() || c == '.' || c == ',' })
                    userLiftPrefs.save(t.exercise.id, t.testWeightText, t.testRepsText)
                    t
                } else it
            }
        }
    }

    fun updateTestReps(rowKey: Long, text: String) {
        _lines.update { list ->
            list.map {
                if (it.rowKey == rowKey) {
                    val t = it.copy(testRepsText = text.filter { c -> c.isDigit() })
                    userLiftPrefs.save(t.exercise.id, t.testWeightText, t.testRepsText)
                    t
                } else it
            }
        }
    }

    fun updateSets(rowKey: Long, sets: Int) {
        val s = sets.coerceIn(1, 12)
        _lines.update { list -> list.map { if (it.rowKey == rowKey) it.copy(sets = s) else it } }
    }

    fun updateRepsPerSet(rowKey: Long, reps: Int) {
        val r = reps.coerceIn(1, 30)
        _lines.update { list -> list.map { if (it.rowKey == rowKey) it.copy(repsPerSet = r) else it } }
    }

    fun removeLine(rowKey: Long) {
        _lines.update { list -> list.filter { it.rowKey != rowKey } }
    }

    fun addExercise(exercise: Exercise) {
        val def = defaultWeightForExercise(exercise)
        _lines.update { list ->
            list + PresetLineEditor(
                rowKey = nextKey++,
                exercise = exercise,
                sets = 3,
                repsPerSet = 10,
                testWeightText = userLiftPrefs.load(exercise.id)?.weightText ?: "",
                testRepsText = userLiftPrefs.load(exercise.id)?.repsText
                    ?: if (exercise.isBodyweight()) "12" else "8",
                defaultWeightKg = def
            )
        }
    }

    private fun defaultWeightForExercise(exercise: Exercise): Float =
        template.exercises.firstOrNull { it.exerciseId == exercise.id }?.defaultWeightKg ?: 20f

    fun buildSession(): WorkoutSession {
        val exercises = _lines.value.map { line ->
            val sets = buildSetsForLine(line)
            WorkoutExercise(line.exercise, sets)
        }
        return WorkoutSession(
            id = UUID.randomUUID().toString(),
            name = template.name,
            date = System.currentTimeMillis(),
            durationSeconds = 0,
            exercises = exercises,
            notes = "",
            totalVolumeKg = 0f,
            hasPR = false
        )
    }

    private fun buildSetsForLine(line: PresetLineEditor): List<SetEntry> {
        val ex = line.exercise
        if (ex.isBodyweight()) {
            return (1..line.sets).map { i ->
                SetEntry(
                    setNumber = i,
                    weightKg = 0f,
                    reps = line.repsPerSet,
                    isCompleted = false
                )
            }
        }
        val oneRm = line.estimatedOneRmKg()
        val weightKg: Float = if (oneRm != null && oneRm > 0f) {
            OneRmEpley.workingWeightKg(oneRm, line.repsPerSet)
        } else {
            OneRmEpley.roundToStep2_5(line.defaultWeightKg)
        }
        return (1..line.sets).map { i ->
            SetEntry(
                setNumber = i,
                weightKg = weightKg,
                reps = line.repsPerSet,
                isCompleted = false
            )
        }
    }

    fun enqueueStartSession(onNavigate: () -> Unit) {
        val session = buildSession()
        pendingStore.enqueue(
            session,
            PendingWorkoutExtras(
                fromPreset = true,
                presetId = template.id,
                presetDisplayName = template.name
            )
        )
        onNavigate()
    }

    fun template(): PresetWorkoutTemplate = template
}
