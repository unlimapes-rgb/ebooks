package com.nutrivision.ai.data.remote

import com.nutrivision.ai.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the Authorization: Bearer <key> header to every request, but only
 * when a key is configured. Keeps the OpenAI Retrofit instance simple.
 */
class OpenAiAuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val key = BuildConfig.OPENAI_API_KEY
        val req = if (key.isBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $key")
                .header("Content-Type", "application/json")
                .build()
        }
        return chain.proceed(req)
    }
}
