package com.example.mindmuscle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mindmuscle.data.local.entities.ProgressPhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressPhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: ProgressPhotoEntity)

    @Query("SELECT * FROM progress_photos WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeForUser(userId: String): Flow<List<ProgressPhotoEntity>>

    @Query("SELECT * FROM progress_photos WHERE photoId = :photoId LIMIT 1")
    suspend fun getById(photoId: String): ProgressPhotoEntity?

    @Query("DELETE FROM progress_photos WHERE photoId = :photoId")
    suspend fun deleteById(photoId: String)
}
