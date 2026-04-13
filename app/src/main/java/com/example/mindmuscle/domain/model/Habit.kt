package com.example.mindmuscle.domain.model

import java.util.Calendar
import java.util.UUID

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val emoji: String,
    val colorHex: String,
    val createdAt: Long = System.currentTimeMillis(),
    val completedDates: ArrayList<Long> = ArrayList()
) {

    fun currentStreak(): Int {
        val today = stripTime(System.currentTimeMillis())
        val daySet = completedDates.map { stripTime(it) }.toSet()
        var streak = 0
        var check = today
        while (check in daySet) {
            streak++
            check = addCalendarDays(check, -1)
        }
        return streak
    }

    fun longestStreak(): Int {
        val days = completedDates.map { stripTime(it) }.distinct().sorted()
        if (days.isEmpty()) return 0
        var best = 1
        var cur = 1
        for (i in 1 until days.size) {
            if (addCalendarDays(days[i - 1], 1) == days[i]) {
                cur++
                if (cur > best) best = cur
            } else {
                cur = 1
            }
        }
        return best
    }

    fun completionRate(): Int {
        val today = stripTime(System.currentTimeMillis())
        val set = completedDates.map { stripTime(it) }.toSet()
        var done = 0
        var d = today
        repeat(30) {
            if (d in set) done++
            d = addCalendarDays(d, -1)
        }
        return (done * 100 / 30).coerceIn(0, 100)
    }

    fun isCompletedToday(): Boolean {
        return completedDates.map { stripTime(it) }.contains(stripTime(System.currentTimeMillis()))
    }

    fun withNormalizedDates(): Habit {
        val norm = completedDates.map { stripTime(it) }.distinct().sorted().toCollection(ArrayList())
        return copy(completedDates = norm)
    }
}

fun stripTime(timestamp: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = timestamp
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun addCalendarDays(stripedOrAnyMillis: Long, deltaDays: Int): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = stripedOrAnyMillis
    cal.add(Calendar.DAY_OF_MONTH, deltaDays)
    return stripTime(cal.timeInMillis)
}
