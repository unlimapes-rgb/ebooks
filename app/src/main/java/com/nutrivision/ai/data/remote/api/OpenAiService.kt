package com.nutrivision.ai.data.remote.api

import com.nutrivision.ai.data.remote.dto.OpenAiChatRequest
import com.nutrivision.ai.data.remote.dto.OpenAiChatResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface OpenAiService {
    @POST("v1/chat/completions")
    suspend fun chat(@Body req: OpenAiChatRequest): OpenAiChatResponse
}
