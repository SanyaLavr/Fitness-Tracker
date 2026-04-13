package com.example.mindmuscle.data.repository

import com.example.mindmuscle.data.local.SessionManager
import com.example.mindmuscle.data.local.dao.HabitDao
import com.example.mindmuscle.data.local.entities.HabitCompletionEntity
import com.example.mindmuscle.data.local.entities.HabitEntity
import com.example.mindmuscle.data.local.toDomainHabits
import com.example.mindmuscle.domain.model.Habit
import com.example.mindmuscle.domain.model.stripTime
import com.example.mindmuscle.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val sessionManager: SessionManager
) : HabitRepository {

    private fun requireUserId(): String =
        sessionManager.getCurrentUserId() ?: error("Not logged in")

    override fun habitsFlow(): Flow<List<Habit>> {
        val uid = sessionManager.getCurrentUserId() ?: return flowOf(emptyList())
        return combine(
            habitDao.getHabitsForUser(uid),
            habitDao.observeCompletionsForUser(uid)
        ) { habits, completions ->
            habits.toDomainHabits(completions)
        }
    }

    override suspend fun saveHabit(habit: Habit) {
        val uid = requireUserId()
        val normalized = habit.withNormalizedDates()
        if (habitDao.getHabitsSnapshot(uid).any { it.habitId == normalized.id }) {
            updateHabit(normalized)
            return
        }
        val maxOrder = habitDao.getHabitsSnapshot(uid).maxOfOrNull { it.orderIndex } ?: -1
        habitDao.insertHabit(
            HabitEntity(
                habitId = normalized.id,
                userId = uid,
                name = normalized.name,
                emoji = normalized.emoji,
                colorHex = normalized.colorHex,
                createdAt = normalized.createdAt,
                orderIndex = maxOrder + 1
            )
        )
        habitDao.deleteAllCompletionsForHabit(normalized.id)
        normalized.completedDates.forEach { d ->
            habitDao.insertCompletion(
                HabitCompletionEntity(
                    habitId = normalized.id,
                    userId = uid,
                    date = stripTime(d)
                )
            )
        }
    }

    override suspend fun updateHabit(habit: Habit) {
        val uid = requireUserId()
        val normalized = habit.withNormalizedDates()
        val existing = habitDao.getHabitsSnapshot(uid).find { it.habitId == habit.id } ?: return
        habitDao.updateHabit(
            existing.copy(
                name = normalized.name,
                emoji = normalized.emoji,
                colorHex = normalized.colorHex,
                createdAt = normalized.createdAt
            )
        )
        habitDao.deleteAllCompletionsForHabit(normalized.id)
        normalized.completedDates.forEach { d ->
            habitDao.insertCompletion(
                HabitCompletionEntity(
                    habitId = normalized.id,
                    userId = uid,
                    date = stripTime(d)
                )
            )
        }
    }

    override suspend fun deleteHabit(id: String) {
        habitDao.deleteAllCompletionsForHabit(id)
        habitDao.deleteHabit(id)
    }

    override suspend fun toggleToday(habitId: String) {
        val uid = requireUserId()
        val today = stripTime(System.currentTimeMillis())
        val existing = habitDao.getCompletionsForHabit(habitId).any { it.date == today }
        if (existing) {
            habitDao.deleteCompletion(habitId, today)
        } else {
            habitDao.insertCompletion(
                HabitCompletionEntity(habitId = habitId, userId = uid, date = today)
            )
        }
    }

    override suspend fun reorderHabits(orderedIds: List<String>) {
        val uid = requireUserId()
        val map = habitDao.getHabitsSnapshot(uid).associateBy { it.habitId }
        orderedIds.forEachIndexed { index, id ->
            val h = map[id] ?: return@forEachIndexed
            habitDao.updateHabit(h.copy(orderIndex = index))
        }
    }
}
