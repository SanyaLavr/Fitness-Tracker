package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "macro_targets")
data class MacroTargetEntity(
    @PrimaryKey val userId: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int
)
