package com.example.koperasiku.data.api

import com.example.koperasiku.BuildConfig
import com.example.koperasiku.data.local.TokenDataStore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkModule {
    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    fun resolveProofUrl(buktiPath: String?): String? {
        val raw = buktiPath?.trim().orEmpty()
        if (raw.isEmpty()) return null
        if (raw.startsWith("http://", ignoreCase = true) || raw.startsWith("https://", ignoreCase = true)) {
            return raw
        }
        val origin = BuildConfig.API_BASE_URL
            .removeSuffix("/")
            .removeSuffix("/api")
            .trimEnd('/')
        val normalizedPath = raw.trimStart('/')
        return "$origin/$normalizedPath"
    }

    fun provideApiService(tokenDataStore: TokenDataStore): KoperasiApiService {
        val baseUrl = BuildConfig.API_BASE_URL
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenDataStore))
            .authenticator(TokenAuthenticator(tokenDataStore, baseUrl, json))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(KoperasiApiService::class.java)
    }
}