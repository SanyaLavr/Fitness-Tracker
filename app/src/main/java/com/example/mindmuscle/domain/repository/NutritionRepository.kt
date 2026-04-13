package com.example.mindmuscle.domain.repository

import com.example.mindmuscle.domain.model.DailyMacroTarget
import com.example.mindmuscle.domain.model.DailyNutrition
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface NutritionRepository {
    suspend fun saveMacroTarget(target: DailyMacroTarget)
    suspend fun loadMacroTarget(): DailyMacroTarget?
    suspend fun getMacroTarget(profile: UserProfile?): DailyMacroTarget
    suspend fun saveFoodEntry(entry: FoodEntry)
    suspend fun deleteEntry(id: String)
    fun entriesFlowForDate(dateMillis: Long): Flow<List<FoodEntry>>
    fun allEntriesFlow(): Flow<List<FoodEntry>>
    suspend fun getDailyNutrition(dateMillis: Long, profile: UserProfile?): DailyNutrition
    suspend fun getHistoryDates(): List<Long>
}
