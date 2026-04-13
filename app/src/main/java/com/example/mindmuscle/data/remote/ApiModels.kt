package com.example.mindmuscle.data.remote

data class ChatMessageDto(val role: String, val content: String)

data class ChatRequestDto(
    val userId: String,
    val message: String,
    val history: List<ChatMessageDto>,
    val userContext: UserContextDto?
)

data class UserContextDto(
    val name: String?,
    val age: Int?,
    val weightKg: Float?,
    val heightCm: Float?,
    val goal: String?,
    val gender: String?
)

data class GenerateRequestDto(
    val userId: String,
    val type: String,
    val userContext: UserContextDto
)

data class AiResponseDto(
    val content: String,
    val success: Boolean,
    val error: String?
)

