package com.example.mindmuscle.domain.catalog

import com.example.mindmuscle.domain.model.EXERCISE_EQUIPMENT_BODYWEIGHT_RU
import com.example.mindmuscle.domain.model.Exercise

object ExerciseCatalog {
    val all: List<Exercise> = listOf(
        Exercise(1, "Жим штанги лёжа", "Chest", "Штанга", "Базовое упражнение на грудные"),
        Exercise(2, "Жим штанги на наклонной", "Chest", "Штанга", "Акцент на верх груди"),
        Exercise(3, "Разведение гантелей", "Chest", "Гантели", "Изоляция груди"),
        Exercise(4, "Отжимания", "Chest", EXERCISE_EQUIPMENT_BODYWEIGHT_RU, "Классика с весом тела"),
        Exercise(5, "Сведения в кроссовере", "Chest", "Тренажёр", "Изоляция груди"),
        Exercise(6, "Становая тяга", "Back", "Штанга", "Комплексное на всё тело"),
        Exercise(7, "Подтягивания", "Back", EXERCISE_EQUIPMENT_BODYWEIGHT_RU, "Ширина верха спины"),
        Exercise(8, "Тяга штанги в наклоне", "Back", "Штанга", "Толщина середины спины"),
        Exercise(9, "Тяга верхнего блока к груди", "Back", "Тренажёр", "Ширина широчайших"),
        Exercise(10, "Тяга блока сидя", "Back", "Тренажёр", "Середина спины"),
        Exercise(11, "Жим стоя", "Shoulders", "Штанга", "Базовое на плечи"),
        Exercise(12, "Разведения в стороны", "Shoulders", "Гантели", "Изоляция средней дельты"),
        Exercise(13, "Подъёмы гантелей перед собой", "Shoulders", "Гантели", "Передняя дельта"),
        Exercise(14, "Тяга к лицу", "Shoulders", "Тренажёр", "Задняя дельта"),
        Exercise(15, "Жим Арнольда", "Shoulders", "Гантели", "Вся дельта"),
        Exercise(16, "Сгибания рук со штангой", "Arms", "Штанга", "Масса бицепса"),
        Exercise(17, "Молотковые сгибания", "Arms", "Гантели", "Бицепс и плечевая"),
        Exercise(18, "Разгибания на нижнем блоке", "Arms", "Тренажёр", "Изоляция трицепса"),
        Exercise(19, "Французский жим", "Arms", "Штанга", "Масса трицепса"),
        Exercise(20, "Сгибания на скамье Скотта", "Arms", "Гантели", "Пик бицепса"),
        Exercise(21, "Приседания со штангой", "Legs", "Штанга", "Базовое для ног"),
        Exercise(22, "Жим ногами", "Legs", "Тренажёр", "Акцент на квадрицепс"),
        Exercise(23, "Румынская тяга", "Legs", "Штанга", "Акцент на бицепс бедра"),
        Exercise(24, "Сгибания ног лёжа", "Legs", "Тренажёр", "Изоляция бицепса бедра"),
        Exercise(25, "Подъёмы на икры", "Legs", "Тренажёр", "Изоляция икр"),
        Exercise(26, "Планка", "Abs", EXERCISE_EQUIPMENT_BODYWEIGHT_RU, "Стабильность кора"),
        Exercise(27, "Скручивания", "Abs", EXERCISE_EQUIPMENT_BODYWEIGHT_RU, "Изоляция пресса"),
        Exercise(28, "Подъём ног", "Abs", EXERCISE_EQUIPMENT_BODYWEIGHT_RU, "Нижний пресс"),
        Exercise(29, "Скручивания на блоке", "Abs", "Тренажёр", "Пресс с отягощением"),
        Exercise(30, "Русские скручивания", "Abs", EXERCISE_EQUIPMENT_BODYWEIGHT_RU, "Косые мышцы живота"),
        Exercise(31, "Жим гантелей на наклонной", "Chest", "Гантели", "Верх груди с гантелями"),
        Exercise(32, "Отжимания на брусьях", "Chest", EXERCISE_EQUIPMENT_BODYWEIGHT_RU, "Акцент на нижнюю грудь"),
        Exercise(33, "Выпады с гантелями", "Legs", "Гантели", "Квадрицепс и ягодицы")
    )

    private val byId: Map<Int, Exercise> = all.associateBy { it.id }

    fun byId(id: Int): Exercise? = byId[id]

    fun requireById(id: Int): Exercise =
        byId[id] ?: Exercise(id, "Неизвестно", "—", "—", "")
}
