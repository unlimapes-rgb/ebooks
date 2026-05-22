package com.nutrivision.ai.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class OpenAiChatRequest(
    val model: String,
    val messages: List<OpenAiMessage>,
    val temperature: Double = 0.7,
    val response_format: OpenAiResponseFormat? = null
)

@Serializable
data class OpenAiMessage(val role: String, val content: String)

@Serializable
data class OpenAiResponseFormat(val type: String = "json_object")

@Serializable
data class OpenAiChatResponse(
    val choices: List<OpenAiChoice> = emptyList(),
    val error: OpenAiError? = null
)

@Serializable
data class OpenAiChoice(val message: OpenAiMessage)

@Serializable
data class OpenAiError(val message: String, val type: String? = null)
