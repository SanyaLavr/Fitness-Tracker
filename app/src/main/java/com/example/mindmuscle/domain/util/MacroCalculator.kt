package com.example.mindmuscle.domain.util

import com.example.mindmuscle.domain.model.DailyMacroTarget
import com.example.mindmuscle.domain.model.ProfileGoals
import com.example.mindmuscle.domain.model.UserProfile
import kotlin.math.roundToInt

object MacroCalculator {

    private const val DEFAULT_CAL = 2000
    private const val DEFAULT_P = 150
    private const val DEFAULT_C = 220
    private const val DEFAULT_F = 65

    fun calculate(profile: UserProfile?): DailyMacroTarget {
        val w = profile?.weightKg
        val h = profile?.heightCm
        val age = profile?.age
        val goal = profile?.goal
        if (w == null || h == null || age == null || w <= 0f || h <= 0f || age <= 0 || goal.isNullOrBlank()) {
            return DailyMacroTarget(DEFAULT_CAL, DEFAULT_P, DEFAULT_C, DEFAULT_F)
        }

        val isMale = profile.gender.equals("Male", ignoreCase = true)
        val bmr = if (isMale) {
            10.0 * w + 6.25 * h - 5.0 * age + 5.0
        } else {
            10.0 * w + 6.25 * h - 5.0 * age - 161.0
        }
        val tdee = bmr * 1.55
        val calories = when (goal) {
            ProfileGoals.LOSE -> (tdee * 0.80).roundToInt()
            ProfileGoals.BUILD -> (tdee * 1.10).roundToInt()
            ProfileGoals.STAY -> tdee.roundToInt()
            else -> tdee.roundToInt()
        }.coerceAtLeast(1200)

        val protein: Float
        val fats: Float
        when (goal) {
            ProfileGoals.LOSE -> {
                protein = (w * 2.2f)
                fats = (w * 0.8f)
            }
            ProfileGoals.BUILD -> {
                protein = (w * 2.0f)
                fats = (w * 1.0f)
            }
            else -> {
                protein = (w * 1.8f)
                fats = (w * 0.9f)
            }
        }
        val carbs = ((calories - protein * 4f - fats * 9f) / 4f).roundToInt().coerceAtLeast(0)
        return DailyMacroTarget(
            calories = calories,
            proteinG = protein.roundToInt(),
            carbsG = carbs,
            fatsG = fats.roundToInt()
        )
    }
}
