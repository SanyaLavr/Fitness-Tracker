package com.example.mindmuscle.domain.util

import kotlin.math.pow
import kotlin.math.roundToInt

fun computeBmi(weightKg: Float?, heightCm: Float?): Float? {
    if (weightKg == null || heightCm == null || heightCm <= 0f) return null
    val m = heightCm / 100f
    val raw = weightKg / m.pow(2)
    return (raw * 10f).roundToInt() / 10f
}

enum class BmiCategory {
    UNDERWEIGHT, NORMAL, OVERWEIGHT, OBESE
}

fun bmiCategory(bmi: Float): BmiCategory = when {
    bmi < 18.5f -> BmiCategory.UNDERWEIGHT
    bmi < 25f -> BmiCategory.NORMAL
    bmi < 30f -> BmiCategory.OVERWEIGHT
    else -> BmiCategory.OBESE
}

fun bmiPointerFraction(bmi: Float): Float = ((bmi - 15f) / (40f - 15f)).coerceIn(0f, 1f)
