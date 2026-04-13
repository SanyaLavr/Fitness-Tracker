package com.example.mindmuscle.domain.model

data class UserProfile(
    val name: String,
    val email: String,
    val gender: String?,
    val age: Int?,
    val heightCm: Float?,
    val weightKg: Float?,
    val goal: String?
)
