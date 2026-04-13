package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "progress_photos",
    indices = [Index("userId"), Index(value = ["userId", "dayStartMillis"])]
)
data class ProgressPhotoEntity(
    @PrimaryKey val photoId: String,
    val userId: String,
    val filePath: String,
    val dayStartMillis: Long,
    val createdAt: Long
)
