package com.example.mindmuscle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mindmuscle.data.local.entities.WeightLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WeightLogEntity)

    @Query("DELETE FROM weight_log WHERE userId = :userId AND dayStartMillis = :dayStartMillis")
    suspend fun deleteForDay(userId: String, dayStartMillis: Long)

    @Query("SELECT * FROM weight_log WHERE userId = :userId ORDER BY dayStartMillis ASC")
    fun observeForUser(userId: String): Flow<List<WeightLogEntity>>
}
