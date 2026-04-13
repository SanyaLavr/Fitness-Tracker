package com.example.mindmuscle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mindmuscle.data.local.entities.FoodEntryEntity
import com.example.mindmuscle.data.local.entities.MacroTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: FoodEntryEntity)

    @Query("SELECT * FROM food_entries WHERE userId = :userId AND date = :date ORDER BY timeAdded ASC")
    fun getEntriesForDate(userId: String, date: Long): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE userId = :userId AND date = :date ORDER BY timeAdded DESC")
    suspend fun getEntriesSnapshotForDate(userId: String, date: Long): List<FoodEntryEntity>

    @Query("DELETE FROM food_entries WHERE entryId = :entryId")
    suspend fun deleteEntry(entryId: String)

    @Query("SELECT DISTINCT date FROM food_entries WHERE userId = :userId ORDER BY date DESC")
    suspend fun getDatesWithEntries(userId: String): List<Long>

    @Query("SELECT * FROM food_entries WHERE userId = :userId")
    suspend fun getAllEntriesForUser(userId: String): List<FoodEntryEntity>

    @Query("SELECT * FROM food_entries WHERE userId = :userId")
    fun observeAllEntriesForUser(userId: String): Flow<List<FoodEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMacroTarget(target: MacroTargetEntity)

    @Query("SELECT * FROM macro_targets WHERE userId = :userId LIMIT 1")
    suspend fun getMacroTarget(userId: String): MacroTargetEntity?

    @Query("DELETE FROM food_entries WHERE userId = :userId AND date < :cutoffDayStart")
    suspend fun deleteEntriesOlderThan(userId: String, cutoffDayStart: Long)
}
