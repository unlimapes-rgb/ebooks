package com.nutrivision.ai.domain.repository

import com.nutrivision.ai.domain.model.ChatMessage
import com.nutrivision.ai.domain.util.AppResult
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun observeMessages(): Flow<List<ChatMessage>>
    suspend fun sendMessage(content: String): AppResult<ChatMessage>
    suspend fun clear()
}
