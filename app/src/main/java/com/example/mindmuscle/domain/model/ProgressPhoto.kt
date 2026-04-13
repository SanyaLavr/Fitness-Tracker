package com.example.mindmuscle.domain.model

data class ProgressPhoto(
    val id: String,
    val filePath: String,
    val dayStartMillis: Long,
    val createdAt: Long
)
