package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_entries",
    indices = [Index("userId"), Index(value = ["userId", "date"])]
)
data class FoodEntryEntity(
    @PrimaryKey val entryId: String,
    val userId: String,
    val name: String,
    val proteinG: Float,
    val carbsG: Float,
    val fatsG: Float,
    val calories: Int,
    val weightG: Int,
    val mealType: String,
    val date: Long,
    val timeAdded: Long
)
