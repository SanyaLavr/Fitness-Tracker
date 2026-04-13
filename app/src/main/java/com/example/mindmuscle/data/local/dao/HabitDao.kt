package com.example.mindmuscle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mindmuscle.data.local.entities.HabitCompletionEntity
import com.example.mindmuscle.data.local.entities.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY orderIndex ASC, createdAt ASC")
    fun getHabitsForUser(userId: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY orderIndex ASC, createdAt ASC")
    suspend fun getHabitsSnapshot(userId: String): List<HabitEntity>

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE habitId = :habitId")
    suspend fun deleteHabit(habitId: String)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
    suspend fun deleteAllCompletionsForHabit(habitId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletionEntity)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND date = :date")
    suspend fun deleteCompletion(habitId: String, date: Long)

    @Query("SELECT * FROM habit_completions WHERE userId = :userId")
    suspend fun getCompletionsForUser(userId: String): List<HabitCompletionEntity>

    @Query("SELECT * FROM habit_completions WHERE userId = :userId")
    fun observeCompletionsForUser(userId: String): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId")
    suspend fun getCompletionsForHabit(habitId: String): List<HabitCompletionEntity>
}
