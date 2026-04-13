package com.mindmuscle.model

import jakarta.validation.constraints.NotBlank

data class ChatRequest(
    @field:NotBlank val userId: String,
    @field:NotBlank val message: String,
    val history: List<ChatMessage> = emptyList(),
    val userContext: UserContext? = null
)

