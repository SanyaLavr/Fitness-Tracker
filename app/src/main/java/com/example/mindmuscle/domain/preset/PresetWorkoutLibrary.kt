package com.example.mindmuscle.domain.preset

object PresetWorkoutLibrary {

    const val ID_CHEST_DAY = "chest_day"
    const val ID_LEG_DAY = "leg_day"
    const val ID_FULL_BODY = "full_body"

    val all: List<PresetWorkoutTemplate> = listOf(
        PresetWorkoutTemplate(
            id = ID_CHEST_DAY,
            name = "День груди",
            description = "База на жим и изоляцию груди.",
            category = PresetCategory.CHEST,
            difficulty = PresetDifficulty.INTERMEDIATE,
            exercises = listOf(
                PresetExerciseLine(1, sets = 4, repsPerSet = 8, defaultWeightKg = 60f),
                PresetExerciseLine(31, sets = 3, repsPerSet = 10, defaultWeightKg = 24f),
                PresetExerciseLine(3, sets = 3, repsPerSet = 12, defaultWeightKg = 14f),
                PresetExerciseLine(32, sets = 3, repsPerSet = 10, defaultWeightKg = 0f)
            )
        ),
        PresetWorkoutTemplate(
            id = ID_LEG_DAY,
            name = "День ног",
            description = "Присед, жим ногами и задняя поверхность бедра.",
            category = PresetCategory.LEGS,
            difficulty = PresetDifficulty.INTERMEDIATE,
            exercises = listOf(
                PresetExerciseLine(21, sets = 4, repsPerSet = 8, defaultWeightKg = 80f),
                PresetExerciseLine(22, sets = 4, repsPerSet = 10, defaultWeightKg = 120f),
                PresetExerciseLine(23, sets = 3, repsPerSet = 10, defaultWeightKg = 60f),
                PresetExerciseLine(33, sets = 3, repsPerSet = 12, defaultWeightKg = 16f)
            )
        ),
        PresetWorkoutTemplate(
            id = ID_FULL_BODY,
            name = "Фулбади",
            description = "Тяга, жим, тяга в наклоне и присед — за одну сессию.",
            category = PresetCategory.FULL_BODY,
            difficulty = PresetDifficulty.ADVANCED,
            exercises = listOf(
                PresetExerciseLine(6, sets = 4, repsPerSet = 5, defaultWeightKg = 100f),
                PresetExerciseLine(11, sets = 3, repsPerSet = 8, defaultWeightKg = 40f),
                PresetExerciseLine(8, sets = 3, repsPerSet = 8, defaultWeightKg = 50f),
                PresetExerciseLine(21, sets = 3, repsPerSet = 10, defaultWeightKg = 60f)
            )
        )
    )

    private val byId: Map<String, PresetWorkoutTemplate> = all.associateBy { it.id }

    fun byId(id: String): PresetWorkoutTemplate? = byId[id]
}
