package com.example.mindmuscle.domain.repository

import com.example.mindmuscle.domain.model.Habit
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun habitsFlow(): Flow<List<Habit>>
    suspend fun saveHabit(habit: Habit)
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(id: String)
    suspend fun toggleToday(habitId: String)
    suspend fun reorderHabits(orderedIds: List<String>)
}
