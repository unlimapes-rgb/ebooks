package com.nutrivision.ai.data.repository

import com.nutrivision.ai.data.local.dao.ChatMessageDao
import com.nutrivision.ai.data.local.entity.ChatMessageEntity
import com.nutrivision.ai.data.remote.AiClient
import com.nutrivision.ai.domain.model.ChatMessage
import com.nutrivision.ai.domain.model.ChatRole
import com.nutrivision.ai.domain.repository.ChatRepository
import com.nutrivision.ai.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val dao: ChatMessageDao,
    private val ai: AiClient
) : ChatRepository {

    override fun observeMessages(): Flow<List<ChatMessage>> =
        dao.observeAll().map { it.map(::toDomain) }

    override suspend fun sendMessage(content: String): AppResult<ChatMessage> {
        // 1. Persist the user message immediately.
        dao.insert(
            ChatMessageEntity(
                role = ChatRole.USER.name,
                content = content,
                timestampEpochSeconds = nowEpoch()
            )
        )

        // 2. Hit the AI (or use stub if no key).
        val replyText = try {
            if (ai.hasAnyKey) {
                ai.complete(systemPrompt = COACH_SYSTEM, userPrompt = content)
            } else {
                stubReply(content)
            }
        } catch (t: Throwable) {
            return AppResult.Error(t.message ?: "AI request failed", t)
        }

        // 3. Persist the assistant reply.
        val assistantEntity = ChatMessageEntity(
            role = ChatRole.ASSISTANT.name,
            content = replyText,
            timestampEpochSeconds = nowEpoch()
        )
        val id = dao.insert(assistantEntity)
        return AppResult.Success(toDomain(assistantEntity.copy(id = id)))
    }

    override suspend fun clear() = dao.clear()

    private fun nowEpoch() = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC)

    private fun toDomain(e: ChatMessageEntity) = ChatMessage(
        id = e.id,
        role = runCatching { ChatRole.valueOf(e.role) }.getOrDefault(ChatRole.ASSISTANT),
        content = e.content,
        timestamp = LocalDateTime.ofEpochSecond(e.timestampEpochSeconds, 0, ZoneOffset.UTC)
    )

    private fun stubReply(input: String): String = when {
        input.contains("calorie", ignoreCase = true) ->
            "A balanced 2,000 kcal day usually means ~50% carbs, 25% protein, 25% fat. " +
                "Want me to break that into meals?"
        input.contains("recipe", ignoreCase = true) ->
            "Tell me what's in your fridge and I'll suggest a quick recipe!"
        input.contains("water", ignoreCase = true) ->
            "Aim for ~2 L of water a day. Tap the water tile on Home to log a glass."
        else ->
            "(Demo reply) Add an OPENAI_API_KEY or GEMINI_API_KEY to secrets.properties to enable real AI replies."
    }

    private companion object {
        const val COACH_SYSTEM =
            "You are NutriVision's AI nutrition coach. Be concise, friendly, " +
            "evidence-based, and never give medical advice. Use Markdown sparingly."
    }
}
