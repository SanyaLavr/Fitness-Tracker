package com.example.mindmuscle.domain.util

import java.time.Instant
import java.time.ZoneId

object NutritionDateUtils {
    fun stripToDayStart(epochMillis: Long): Long {
        val z = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
        return z.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun todayStartMillis(): Long = stripToDayStart(System.currentTimeMillis())
}
