package com.mindmuscle.model

data class ChatMessage(
    val role: String, // "user" or "model"
    val content: String
)

