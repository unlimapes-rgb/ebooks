package com.nutrivision.ai.core.di

import com.nutrivision.ai.data.remote.OpenAiAuthInterceptor
import com.nutrivision.ai.data.remote.api.GeminiService
import com.nutrivision.ai.data.remote.api.OpenAiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class OpenAiClient
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class GeminiClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val OPENAI_BASE = "https://api.openai.com/"
    private const val GEMINI_BASE = "https://generativelanguage.googleapis.com/"

    @Provides @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    @Provides @Singleton
    fun provideLogger(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }

    @Provides @Singleton @OpenAiClient
    fun provideOpenAiClient(
        logger: HttpLoggingInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(OpenAiAuthInterceptor())
        .addInterceptor(logger)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    @Provides @Singleton @GeminiClient
    fun provideGeminiClient(
        logger: HttpLoggingInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logger)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    @Provides @Singleton
    fun provideOpenAiService(
        @OpenAiClient client: OkHttpClient,
        json: Json
    ): OpenAiService = Retrofit.Builder()
        .baseUrl(OPENAI_BASE)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(OpenAiService::class.java)

    @Provides @Singleton
    fun provideGeminiService(
        @GeminiClient client: OkHttpClient,
        json: Json
    ): GeminiService = Retrofit.Builder()
        .baseUrl(GEMINI_BASE)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(GeminiService::class.java)
}
