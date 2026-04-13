package com.mindmuscle.model

data class AiResponse(
    val content: String,
    val success: Boolean,
    val error: String? = null
)

