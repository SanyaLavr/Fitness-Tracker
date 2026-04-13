package com.example.mindmuscle.domain.model

enum class MealType {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK
}

data class FoodEntry(
    val id: String,
    val name: String,
    val proteinG: Float,
    val carbsG: Float,
    val fatsG: Float,
    val calories: Int,
    val weightG: Int,
    val mealType: MealType,
    val date: Long,
    val timeAdded: Long
)

data class DailyMacroTarget(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int
)

data class DailyNutrition(
    val date: Long,
    val entries: List<FoodEntry>,
    val target: DailyMacroTarget
) {
    val totalCalories: Int get() = entries.sumOf { it.calories }
    val totalProtein: Float get() = entries.sumOf { it.proteinG.toDouble() }.toFloat()
    val totalCarbs: Float get() = entries.sumOf { it.carbsG.toDouble() }.toFloat()
    val totalFats: Float get() = entries.sumOf { it.fatsG.toDouble() }.toFloat()
}
