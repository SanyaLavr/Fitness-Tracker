package com.mindmuscle.model

data class UserContext(
    val name: String?,
    val age: Int?,
    val weightKg: Float?,
    val heightCm: Float?,
    val goal: String?, // "Похудеть" / "Набрать массу" / "Поддерживать форму"
    val gender: String?
)

