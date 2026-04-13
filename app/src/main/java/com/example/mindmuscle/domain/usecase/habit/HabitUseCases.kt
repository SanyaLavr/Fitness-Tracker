package com.example.mindmuscle.domain.usecase.habit

import com.example.mindmuscle.domain.model.Habit
import com.example.mindmuscle.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveHabitsUseCase @Inject constructor(
    private val habitRepository: HabitRepository
) {
    operator fun invoke(): Flow<List<Habit>> = habitRepository.habitsFlow()
}

class SaveHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(habit: Habit) = habitRepository.saveHabit(habit)
}

class UpdateHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(habit: Habit) = habitRepository.updateHabit(habit)
}

class DeleteHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(id: String) = habitRepository.deleteHabit(id)
}

class ToggleHabitTodayUseCase @Inject constructor(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(habitId: String) = habitRepository.toggleToday(habitId)
}

class ReorderHabitsUseCase @Inject constructor(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(orderedIds: List<String>) = habitRepository.reorderHabits(orderedIds)
}
