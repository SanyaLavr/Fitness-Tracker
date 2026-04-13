package com.example.mindmuscle.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chat_messages",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["timestamp"])
    ]
)
data class ChatMessageEntity(
    @PrimaryKey val messageId: String,
    val userId: String,
    val role: String, // "user" or "model"
    val content: String,
    val timestamp: Long,
    val sessionId: String
)

