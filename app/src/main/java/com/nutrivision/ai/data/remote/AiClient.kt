package com.nutrivision.ai.data.remote

import com.nutrivision.ai.BuildConfig
import com.nutrivision.ai.data.remote.api.GeminiService
import com.nutrivision.ai.data.remote.api.OpenAiService
import com.nutrivision.ai.data.remote.dto.GeminiContent
import com.nutrivision.ai.data.remote.dto.GeminiGenerationConfig
import com.nutrivision.ai.data.remote.dto.GeminiPart
import com.nutrivision.ai.data.remote.dto.GeminiRequest
import com.nutrivision.ai.data.remote.dto.OpenAiChatRequest
import com.nutrivision.ai.data.remote.dto.OpenAiMessage
import com.nutrivision.ai.data.remote.dto.OpenAiResponseFormat
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin façade that hides which provider (OpenAI or Gemini) is actually
 * answering. The first non-empty API key wins; if neither is set we throw
 * a friendly exception that the repository converts to a domain error.
 */
@Singleton
class AiClient @Inject constructor(
    private val openAi: OpenAiService,
    private val gemini: GeminiService
) {
    private val openAiKey = BuildConfig.OPENAI_API_KEY
    private val geminiKey = BuildConfig.GEMINI_API_KEY

    val hasAnyKey: Boolean get() = openAiKey.isNotBlank() || geminiKey.isNotBlank()

    /**
     * @param systemPrompt sets persona / instructions
     * @param userPrompt the actual user message
     * @param json whether to request a JSON response (used for recipe generation)
     */
    suspend fun complete(
        systemPrompt: String,
        userPrompt: String,
        json: Boolean = false
    ): String {
        return when {
            openAiKey.isNotBlank() -> callOpenAi(systemPrompt, userPrompt, json)
            geminiKey.isNotBlank() -> callGemini(systemPrompt, userPrompt, json)
            else -> throw NoApiKeyException()
        }
    }

    private suspend fun callOpenAi(system: String, user: String, json: Boolean): String {
        val resp = openAi.chat(
            OpenAiChatRequest(
                model = "gpt-4o-mini",
                messages = listOf(
                    OpenAiMessage("system", system),
                    OpenAiMessage("user", user)
                ),
                response_format = if (json) OpenAiResponseFormat() else null
            )
        )
        resp.error?.let { throw AiException("OpenAI: ${it.message}") }
        return resp.choices.firstOrNull()?.message?.content
            ?: throw AiException("OpenAI returned no content")
    }

    private suspend fun callGemini(system: String, user: String, json: Boolean): String {
        val combined = "$system\n\n$user"
        val resp = gemini.generate(
            apiKey = geminiKey,
            req = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(combined)))
                ),
                generationConfig = GeminiGenerationConfig(
                    responseMimeType = if (json) "application/json" else null
                )
            )
        )
        resp.error?.let { throw AiException("Gemini: ${it.message}") }
        return resp.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw AiException("Gemini returned no content")
    }
}

class NoApiKeyException : Exception(
    "No AI API key configured. Add OPENAI_API_KEY or GEMINI_API_KEY to secrets.properties."
)

class AiException(message: String) : Exception(message)
