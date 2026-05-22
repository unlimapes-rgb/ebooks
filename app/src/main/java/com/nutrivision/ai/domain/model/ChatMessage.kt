package com.nutrivision.ai.domain.model

import java.time.LocalDateTime

enum class ChatRole { USER, ASSISTANT, SYSTEM }

data class ChatMessage(
    val id: Long = 0,
    val role: ChatRole,
    val content: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
