package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "weight_log",
    indices = [Index("userId"), Index(value = ["userId", "dayStartMillis"])]
)
data class WeightLogEntity(
    @PrimaryKey val entryId: String,
    val userId: String,
    val dayStartMillis: Long,
    val weightKg: Float
)
