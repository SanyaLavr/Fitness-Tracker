package com.example.mindmuscle.data.repository

import com.example.mindmuscle.data.local.SessionManager
import com.example.mindmuscle.data.local.dao.NutritionDao
import com.example.mindmuscle.data.local.toDomain
import com.example.mindmuscle.data.local.toEntity
import com.example.mindmuscle.domain.model.DailyMacroTarget
import com.example.mindmuscle.domain.model.DailyNutrition
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.repository.NutritionRepository
import com.example.mindmuscle.domain.util.MacroCalculator
import com.example.mindmuscle.domain.util.NutritionDateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NutritionRepositoryImpl @Inject constructor(
    private val nutritionDao: NutritionDao,
    private val sessionManager: SessionManager
) : NutritionRepository {

    private fun requireUserId(): String =
        sessionManager.getCurrentUserId() ?: error("Not logged in")

    override suspend fun saveMacroTarget(target: DailyMacroTarget) {
        nutritionDao.insertMacroTarget(target.toEntity(requireUserId()))
    }

    override suspend fun loadMacroTarget(): DailyMacroTarget? {
        val uid = sessionManager.getCurrentUserId() ?: return null
        return nutritionDao.getMacroTarget(uid)?.toDomain()
    }

    override suspend fun getMacroTarget(profile: UserProfile?): DailyMacroTarget {
        return loadMacroTarget() ?: MacroCalculator.calculate(profile)
    }

    override suspend fun saveFoodEntry(entry: FoodEntry) {
        val uid = requireUserId()
        val day = NutritionDateUtils.stripToDayStart(entry.date)
        nutritionDao.insertEntry(entry.toEntity(uid, day))
        pruneOldEntries(uid)
    }

    override suspend fun deleteEntry(id: String) {
        nutritionDao.deleteEntry(id)
    }

    override fun entriesFlowForDate(dateMillis: Long): Flow<List<FoodEntry>> {
        val uid = sessionManager.getCurrentUserId() ?: return flowOf(emptyList())
        val day = NutritionDateUtils.stripToDayStart(dateMillis)
        return nutritionDao.getEntriesForDate(uid, day).map { rows ->
            rows.map { it.toDomain() }.sortedByDescending { it.timeAdded }
        }
    }

    override fun allEntriesFlow(): Flow<List<FoodEntry>> =
        sessionManager.currentUserIdFlow.flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else nutritionDao.observeAllEntriesForUser(uid).map { rows -> rows.map { it.toDomain() } }
        }

    override suspend fun getDailyNutrition(dateMillis: Long, profile: UserProfile?): DailyNutrition {
        val uid = sessionManager.getCurrentUserId()
        val day = NutritionDateUtils.stripToDayStart(dateMillis)
        if (uid == null) {
            return DailyNutrition(
                date = day,
                entries = emptyList(),
                target = MacroCalculator.calculate(profile)
            )
        }
        val entries = nutritionDao.getEntriesSnapshotForDate(uid, day)
            .map { it.toDomain() }
            .sortedByDescending { it.timeAdded }
        return DailyNutrition(
            date = day,
            entries = entries,
            target = getMacroTarget(profile)
        )
    }

    override suspend fun getHistoryDates(): List<Long> {
        val uid = sessionManager.getCurrentUserId() ?: return emptyList()
        return nutritionDao.getDatesWithEntries(uid)
    }

    private suspend fun pruneOldEntries(userId: String) {
        val cutoff = Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()
            .minusDays(KEEP_DAYS.toLong())
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val cutoffDay = NutritionDateUtils.stripToDayStart(cutoff)
        nutritionDao.deleteEntriesOlderThan(userId, cutoffDay)
    }

    companion object {
        private const val KEEP_DAYS = 90
    }
}
