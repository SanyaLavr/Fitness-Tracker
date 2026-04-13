package com.example.mindmuscle.domain.preset

import kotlin.math.round

/**
 * 1RM по формуле Эпли: weight × (1 + reps / 30).
 * Веса целевых подходов — доля от 1RM по таблице; округление до 2.5 кг.
 */
object OneRmEpley {

    private val repPercentAnchors: List<Pair<Int, Float>> = listOf(
        5 to 0.85f,
        6 to 0.82f,
        8 to 0.75f,
        10 to 0.70f,
        12 to 0.67f,
        15 to 0.63f
    )

    fun estimateOneRmKg(weightKg: Float, reps: Int): Float {
        if (weightKg <= 0f || reps < 1) return 0f
        return weightKg * (1f + reps / 30f)
    }

    /** Доля 1RM для целевого числа повторов в подходе (с интерполяцией между опорными точками). */
    fun fractionOfOneRmForReps(targetReps: Int): Float {
        val r = targetReps.coerceIn(1, 25)
        val first = repPercentAnchors.first()
        val last = repPercentAnchors.last()
        if (r <= first.first) return first.second
        if (r >= last.first) return last.second
        for (i in 0 until repPercentAnchors.lastIndex) {
            val (r1, p1) = repPercentAnchors[i]
            val (r2, p2) = repPercentAnchors[i + 1]
            if (r in r1..r2) {
                if (r2 == r1) return p1
                val t = (r - r1).toFloat() / (r2 - r1).toFloat()
                return p1 + t * (p2 - p1)
            }
        }
        return last.second
    }

    fun workingWeightKg(oneRmKg: Float, targetReps: Int): Float {
        if (oneRmKg <= 0f) return 0f
        val raw = oneRmKg * fractionOfOneRmForReps(targetReps)
        return roundToStep2_5(raw)
    }

    fun roundToStep2_5(kg: Float): Float {
        if (kg <= 0f) return 0f
        return round(kg / 2.5f) * 2.5f
    }
}
