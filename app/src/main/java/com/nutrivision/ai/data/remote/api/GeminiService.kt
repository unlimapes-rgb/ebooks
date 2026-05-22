package com.nutrivision.ai.data.remote.api

import com.nutrivision.ai.data.remote.dto.GeminiRequest
import com.nutrivision.ai.data.remote.dto.GeminiResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GeminiService {
    /** Uses Gemini 1.5 Flash by default - fast and cheap, good enough for recipes/chat. */
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generate(
        @Path("model") model: String = "gemini-1.5-flash",
        @Query("key") apiKey: String,
        @Body req: GeminiRequest
    ): GeminiResponse
}
