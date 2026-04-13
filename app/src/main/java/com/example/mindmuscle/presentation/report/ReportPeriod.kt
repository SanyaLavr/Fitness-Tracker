package com.example.mindmuscle.presentation.report

import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.Habit
import com.example.mindmuscle.domain.model.WorkoutSession
import com.example.mindmuscle.domain.model.isBodyweight
import com.example.mindmuscle.domain.util.NutritionDateUtils
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ReportPeriod {
    WEEK,
    MONTH,
    YEAR
}

data class ChartPoint(
    val label: String,
    val value: Float
)

data class ExerciseHighlight(
    val name: String,
    val detail: String
)

/** Прогресс по одному упражнению: для упражнений с отягощением — макс. вес в подходе; для СВ — макс. повторов в подходе. */
data class ExerciseProgressSeries(
    val exerciseId: Int,
    val exerciseName: String,
    val isWeightBased: Boolean,
    val series: List<ChartPoint>
)

data class ReportUiState(
    val period: ReportPeriod,
    val habitPercent: Int,
    val habitSeries: List<ChartPoint>,
    val calorieSeries: List<ChartPoint>,
    val proteinTotalG: Float,
    val carbsTotalG: Float,
    val fatsTotalG: Float,
    val weightSeries: List<ChartPoint>,
    val hasWeightData: Boolean,
    val profileWeightKg: Float?,
    val workoutCount: Int,
    val workoutMinutesTotal: Int,
    val exerciseProgressOptions: List<ExerciseProgressSeries>,
    val exerciseHighlights: List<ExerciseHighlight>
)

object ReportStatsCalculator {

    private val zone: ZoneId get() = ZoneId.systemDefault()

    /** Минимальный вес (кг), выше которого подход считается «с весом», а не СВ. */
    private const val WEIGHT_THRESHOLD_KG = 0.5f

    fun build(
        period: ReportPeriod,
        habits: List<Habit>,
        workouts: List<WorkoutSession>,
        foods: List<FoodEntry>,
        weightHistory: List<Pair<Long, Float>>,
        profileWeightKg: Float?
    ): ReportUiState {
        val today = LocalDate.now(zone)
        return when (period) {
            ReportPeriod.WEEK -> buildRolling(
                period, habits, workouts, foods, weightHistory, profileWeightKg,
                dayStarts = (6 downTo 0).map { today.minusDays(it.toLong()) },
                dayLabel = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
            )
            ReportPeriod.MONTH -> buildRolling(
                period, habits, workouts, foods, weightHistory, profileWeightKg,
                dayStarts = (29 downTo 0).map { today.minusDays(it.toLong()) },
                dayLabel = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
            )
            ReportPeriod.YEAR -> buildYearly(
                period, habits, workouts, foods, weightHistory, profileWeightKg, today
            )
        }
    }

    private fun buildRolling(
        period: ReportPeriod,
        habits: List<Habit>,
        workouts: List<WorkoutSession>,
        foods: List<FoodEntry>,
        weightHistory: List<Pair<Long, Float>>,
        profileWeightKg: Float?,
        dayStarts: List<LocalDate>,
        dayLabel: DateTimeFormatter
    ): ReportUiState {
        val dayMillis = dayStarts.map { d ->
            d.atStartOfDay(zone).toInstant().toEpochMilli()
        }
        val rangeStart = dayMillis.first()
        val rangeEnd = dayMillis.last()

        val habitSeries = dayStarts.mapIndexed { i, d ->
            val start = d.atStartOfDay(zone).toInstant().toEpochMilli()
            val completionsThisDay = habits.sumOf { h ->
                if (h.completedDates.any { NutritionDateUtils.stripToDayStart(it) == start }) 1L else 0L
            }.toFloat()
            val denom = habits.size.coerceAtLeast(1)
            val pct = (completionsThisDay / denom * 100f).coerceIn(0f, 100f)
            ChartPoint(dayLabel.format(d), pct)
        }

        val totalSlots = (habits.size * dayStarts.size).coerceAtLeast(1)
        val totalDone = dayStarts.sumOf { d ->
            val start = d.atStartOfDay(zone).toInstant().toEpochMilli()
            habits.count { h ->
                h.completedDates.any { NutritionDateUtils.stripToDayStart(it) == start }
            }.toLong()
        }
        val habitPercent = ((totalDone * 100L) / totalSlots).toInt().coerceIn(0, 100)

        val calorieSeries = dayMillis.map { day ->
            val kcal = foods.filter { NutritionDateUtils.stripToDayStart(it.date) == day }
                .sumOf { it.calories.toLong() }.toFloat()
            ChartPoint(dayLabel.format(LocalDate.ofInstant(Instant.ofEpochMilli(day), zone)), kcal)
        }

        val foodsInRange = foods.filter {
            val d = NutritionDateUtils.stripToDayStart(it.date)
            d in rangeStart..rangeEnd
        }
        val p = foodsInRange.sumOf { it.proteinG.toDouble() }.toFloat()
        val c = foodsInRange.sumOf { it.carbsG.toDouble() }.toFloat()
        val f = foodsInRange.sumOf { it.fatsG.toDouble() }.toFloat()

        val weightFiltered = weightHistory.filter { (day, _) ->
            day in rangeStart..rangeEnd
        }.sortedBy { it.first }
        val weightSeries = weightFiltered.map { (day, kg) ->
            val ld = LocalDate.ofInstant(Instant.ofEpochMilli(day), zone)
            ChartPoint(dayLabel.format(ld), kg)
        }
        val hasWeight = weightSeries.isNotEmpty() || (profileWeightKg != null && profileWeightKg > 0f)

        val workoutsInRange = workouts.filter { w ->
            val wd = NutritionDateUtils.stripToDayStart(w.date)
            wd in rangeStart..rangeEnd
        }
        val workoutCount = workoutsInRange.size
        val workoutMinutesTotal = workoutsInRange.sumOf { it.durationSeconds / 60 }.toInt()

        val exerciseProgressOptions = buildExerciseProgressRolling(
            workoutsInRange, dayStarts, dayLabel
        )

        val exerciseHighlights = topExerciseHighlights(workoutsInRange, maxItems = 5)

        return ReportUiState(
            period = period,
            habitPercent = habitPercent,
            habitSeries = habitSeries,
            calorieSeries = calorieSeries,
            proteinTotalG = p,
            carbsTotalG = c,
            fatsTotalG = f,
            weightSeries = weightSeries,
            hasWeightData = hasWeight,
            profileWeightKg = profileWeightKg,
            workoutCount = workoutCount,
            workoutMinutesTotal = workoutMinutesTotal,
            exerciseProgressOptions = exerciseProgressOptions,
            exerciseHighlights = exerciseHighlights
        )
    }

    private fun buildYearly(
        period: ReportPeriod,
        habits: List<Habit>,
        workouts: List<WorkoutSession>,
        foods: List<FoodEntry>,
        weightHistory: List<Pair<Long, Float>>,
        profileWeightKg: Float?,
        today: LocalDate
    ): ReportUiState {
        val ymList = (11 downTo 0).map { YearMonth.from(today).minusMonths(it.toLong()) }
        val monthFmt = DateTimeFormatter.ofPattern("LLL", Locale.getDefault())

        val habitSeries = ymList.map { ym ->
            val start = ym.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val endDay = if (ym == YearMonth.from(today)) today else ym.atEndOfMonth()
            val daysInChunk = generateSequence(ym.atDay(1)) { d -> d.plusDays(1) }
                .takeWhile { !it.isAfter(endDay) }
                .toList()
            val slots = (habits.size * daysInChunk.size).coerceAtLeast(1)
            val done = daysInChunk.sumOf { d ->
                val dm = d.atStartOfDay(zone).toInstant().toEpochMilli()
                habits.count { h ->
                    h.completedDates.any { NutritionDateUtils.stripToDayStart(it) == dm }
                }.toLong()
            }
            val pct = (done * 100f / slots).coerceIn(0f, 100f)
            ChartPoint(monthFmt.format(ym), pct)
        }

        val globalStart = ymList.first().atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val globalEnd = today.atStartOfDay(zone).toInstant().toEpochMilli()

        val totalSlotsYear = ymList.sumOf { ym ->
            val endDay = if (ym == YearMonth.from(today)) today else ym.atEndOfMonth()
            val n = generateSequence(ym.atDay(1)) { d -> d.plusDays(1) }
                .takeWhile { !it.isAfter(endDay) }
                .count()
            (habits.size * n).toLong()
        }.coerceAtLeast(1)
        val totalDoneYear = ymList.sumOf { ym ->
            val endDay = if (ym == YearMonth.from(today)) today else ym.atEndOfMonth()
            generateSequence(ym.atDay(1)) { d -> d.plusDays(1) }
                .takeWhile { !it.isAfter(endDay) }
                .sumOf { d ->
                    val dm = d.atStartOfDay(zone).toInstant().toEpochMilli()
                    habits.count { h ->
                        h.completedDates.any { NutritionDateUtils.stripToDayStart(it) == dm }
                    }.toLong()
                }
        }
        val habitPercent = ((totalDoneYear * 100L) / totalSlotsYear).toInt().coerceIn(0, 100)

        val calorieSeries = ymList.map { ym ->
            val endDay = if (ym == YearMonth.from(today)) today else ym.atEndOfMonth()
            val kcal = generateSequence(ym.atDay(1)) { d -> d.plusDays(1) }
                .takeWhile { !it.isAfter(endDay) }
                .flatMap { d ->
                    val dm = d.atStartOfDay(zone).toInstant().toEpochMilli()
                    foods.filter { NutritionDateUtils.stripToDayStart(it.date) == dm }
                }
                .sumOf { it.calories.toLong() }
                .toFloat()
            ChartPoint(monthFmt.format(ym), kcal)
        }

        val foodsInRange = foods.filter {
            val d = NutritionDateUtils.stripToDayStart(it.date)
            d in globalStart..globalEnd
        }
        val p = foodsInRange.sumOf { it.proteinG.toDouble() }.toFloat()
        val c = foodsInRange.sumOf { it.carbsG.toDouble() }.toFloat()
        val f = foodsInRange.sumOf { it.fatsG.toDouble() }.toFloat()

        val weightFiltered = weightHistory.filter { (day, _) ->
            day in globalStart..globalEnd
        }.sortedBy { it.first }
        val weightSeries = weightFiltered.map { (day, kg) ->
            val ld = LocalDate.ofInstant(Instant.ofEpochMilli(day), zone)
            ChartPoint(DateTimeFormatter.ofPattern("d MMM yy", Locale.getDefault()).format(ld), kg)
        }
        val hasWeight = weightSeries.isNotEmpty() || (profileWeightKg != null && profileWeightKg > 0f)

        val workoutsInRange = workouts.filter { w ->
            val wd = NutritionDateUtils.stripToDayStart(w.date)
            wd in globalStart..globalEnd
        }
        val workoutCount = workoutsInRange.size
        val workoutMinutesTotal = workoutsInRange.sumOf { it.durationSeconds / 60 }.toInt()

        val exerciseProgressOptions = buildExerciseProgressYearly(
            workoutsInRange, ymList, today, monthFmt
        )

        val exerciseHighlights = topExerciseHighlights(workoutsInRange, maxItems = 5)

        return ReportUiState(
            period = period,
            habitPercent = habitPercent,
            habitSeries = habitSeries,
            calorieSeries = calorieSeries,
            proteinTotalG = p,
            carbsTotalG = c,
            fatsTotalG = f,
            weightSeries = weightSeries,
            hasWeightData = hasWeight,
            profileWeightKg = profileWeightKg,
            workoutCount = workoutCount,
            workoutMinutesTotal = workoutMinutesTotal,
            exerciseProgressOptions = exerciseProgressOptions,
            exerciseHighlights = exerciseHighlights
        )
    }

    private fun buildExerciseProgressRolling(
        workoutsInRange: List<WorkoutSession>,
        dayStarts: List<LocalDate>,
        dayLabel: DateTimeFormatter
    ): List<ExerciseProgressSeries> {
        val ids = workoutsInRange
            .flatMap { s -> s.exercises.map { it.exercise.id } }
            .distinct()
            .filter { id -> hasCompletedWorkForExercise(workoutsInRange, id) }
        return ids.map { exId ->
            val name = exerciseName(workoutsInRange, exId)
            val weighted = isExerciseWeightBased(workoutsInRange, exId)
            val series = dayStarts.mapNotNull { d ->
                val dayStart = d.atStartOfDay(zone).toInstant().toEpochMilli()
                if (!hasExerciseOnDay(workoutsInRange, exId, dayStart)) return@mapNotNull null
                val value = maxExerciseMetricOnDay(workoutsInRange, exId, dayStart, weighted)
                ChartPoint(dayLabel.format(d), value)
            }
            ExerciseProgressSeries(exId, name, weighted, series)
        }.sortedBy { it.exerciseName }
    }

    private fun buildExerciseProgressYearly(
        workoutsInRange: List<WorkoutSession>,
        ymList: List<YearMonth>,
        today: LocalDate,
        monthFmt: DateTimeFormatter
    ): List<ExerciseProgressSeries> {
        val ids = workoutsInRange
            .flatMap { s -> s.exercises.map { it.exercise.id } }
            .distinct()
            .filter { id -> hasCompletedWorkForExercise(workoutsInRange, id) }
        return ids.map { exId ->
            val name = exerciseName(workoutsInRange, exId)
            val weighted = isExerciseWeightBased(workoutsInRange, exId)
            val series = ymList.mapNotNull { ym ->
                val endDay = if (ym == YearMonth.from(today)) today else ym.atEndOfMonth()
                val days = generateSequence(ym.atDay(1)) { d -> d.plusDays(1) }
                    .takeWhile { !it.isAfter(endDay) }
                    .toList()
                var best = 0f
                var hadWork = false
                for (d in days) {
                    val dm = d.atStartOfDay(zone).toInstant().toEpochMilli()
                    if (!hasExerciseOnDay(workoutsInRange, exId, dm)) continue
                    hadWork = true
                    val v = maxExerciseMetricOnDay(workoutsInRange, exId, dm, weighted)
                    if (v > best) best = v
                }
                if (!hadWork) null else ChartPoint(monthFmt.format(ym), best)
            }
            ExerciseProgressSeries(exId, name, weighted, series)
        }.sortedBy { it.exerciseName }
    }

    private fun hasCompletedWorkForExercise(sessions: List<WorkoutSession>, exerciseId: Int): Boolean =
        sessions.any { s ->
            s.exercises.any { we ->
                we.exercise.id == exerciseId && we.sets.any { it.isCompleted }
            }
        }

    /** В этот календарный день была тренировка с этим упражнением (есть завершённый подход). */
    private fun hasExerciseOnDay(
        sessions: List<WorkoutSession>,
        exerciseId: Int,
        dayStartMillis: Long
    ): Boolean =
        sessions.any { s ->
            NutritionDateUtils.stripToDayStart(s.date) == dayStartMillis &&
                s.exercises.any { we ->
                    we.exercise.id == exerciseId && we.sets.any { it.isCompleted }
                }
        }

    private fun exerciseName(sessions: List<WorkoutSession>, exerciseId: Int): String =
        sessions.firstNotNullOfOrNull { s ->
            s.exercises.find { it.exercise.id == exerciseId }?.exercise?.name
        }.orEmpty()

    /** Упражнение с доп. весом (не «собственный вес» по каталогу). */
    private fun isExerciseWeightBased(sessions: List<WorkoutSession>, exerciseId: Int): Boolean {
        val ex = sessions.firstNotNullOfOrNull { s ->
            s.exercises.find { it.exercise.id == exerciseId }?.exercise
        } ?: return false
        return !ex.isBodyweight()
    }

    private fun maxExerciseMetricOnDay(
        sessions: List<WorkoutSession>,
        exerciseId: Int,
        dayStartMillis: Long,
        weighted: Boolean
    ): Float {
        val sets = sessions
            .filter { NutritionDateUtils.stripToDayStart(it.date) == dayStartMillis }
            .flatMap { s -> s.exercises.filter { it.exercise.id == exerciseId } }
            .flatMap { we -> we.sets.filter { it.isCompleted } }
        return if (weighted) {
            sets.filter { it.weightKg > WEIGHT_THRESHOLD_KG }.maxOfOrNull { it.weightKg } ?: 0f
        } else {
            sets.maxOfOrNull { it.reps }?.toFloat() ?: 0f
        }
    }

    private fun topExerciseHighlights(
        sessions: List<WorkoutSession>,
        maxItems: Int
    ): List<ExerciseHighlight> {
        data class Best(val name: String, val rank: Float, val weight: Float, val reps: Int)

        val bestByExercise = mutableMapOf<Int, Best>()
        sessions.forEach { s ->
            s.exercises.forEach { we ->
                we.sets.filter { it.isCompleted }.forEach { set ->
                    val rank = if (set.weightKg > WEIGHT_THRESHOLD_KG) {
                        set.weightKg * set.reps
                    } else {
                        set.reps.toFloat()
                    }
                    val cur = bestByExercise[we.exercise.id]
                    if (cur == null || rank > cur.rank) {
                        bestByExercise[we.exercise.id] = Best(
                            name = we.exercise.name,
                            rank = rank,
                            weight = set.weightKg,
                            reps = set.reps
                        )
                    }
                }
            }
        }
        return bestByExercise.values
            .sortedByDescending { it.rank }
            .take(maxItems)
            .map {
                ExerciseHighlight(
                    name = it.name,
                    detail = if (it.weight > WEIGHT_THRESHOLD_KG) {
                        "${it.weight.toInt()} кг × ${it.reps}"
                    } else {
                        "${it.reps} повт."
                    }
                )
            }
    }
}
