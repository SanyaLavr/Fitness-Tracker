package com.mindmuscle.model

import jakarta.validation.constraints.NotBlank

data class GenerateRequest(
    @field:NotBlank val userId: String,
    @field:NotBlank val type: String, // "workout" or "nutrition"
    val userContext: UserContext
)

