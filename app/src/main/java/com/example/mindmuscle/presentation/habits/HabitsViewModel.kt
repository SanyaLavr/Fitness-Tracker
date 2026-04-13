package com.example.mindmuscle.presentation.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmuscle.domain.model.Habit
import com.example.mindmuscle.domain.usecase.habit.DeleteHabitUseCase
import com.example.mindmuscle.domain.usecase.habit.ObserveHabitsUseCase
import com.example.mindmuscle.domain.usecase.habit.ReorderHabitsUseCase
import com.example.mindmuscle.domain.usecase.habit.SaveHabitUseCase
import com.example.mindmuscle.domain.usecase.habit.ToggleHabitTodayUseCase
import com.example.mindmuscle.domain.usecase.habit.UpdateHabitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitsViewModel @Inject constructor(
    observeHabits: ObserveHabitsUseCase,
    private val saveHabit: SaveHabitUseCase,
    private val updateHabit: UpdateHabitUseCase,
    private val deleteHabit: DeleteHabitUseCase,
    private val toggleHabitToday: ToggleHabitTodayUseCase,
    private val reorderHabits: ReorderHabitsUseCase
) : ViewModel() {

    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    init {
        viewModelScope.launch {
            observeHabits().collect { _habits.value = it }
        }
    }

    fun save(habit: Habit) {
        viewModelScope.launch {
            saveHabit(habit)
        }
    }

    fun update(habit: Habit) {
        viewModelScope.launch {
            updateHabit(habit)
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            deleteHabit(id)
        }
    }

    fun toggleToday(id: String) {
        viewModelScope.launch {
            toggleHabitToday(id)
        }
    }

    fun reorder(orderedIds: List<String>) {
        viewModelScope.launch {
            reorderHabits(orderedIds)
        }
    }
}
