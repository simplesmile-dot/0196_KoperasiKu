package com.example.koperasiku.data.api

import com.example.koperasiku.data.local.TokenDataStore
import com.example.koperasiku.model.ApiResponse
import com.example.koperasiku.model.AuthTokenResponse
import com.example.koperasiku.model.RefreshTokenRequest
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

internal interface RefreshApi {
    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshTokenRequest): ApiResponse<AuthTokenResponse>
}

class TokenAuthenticator(
    private val tokenDataStore: TokenDataStore,
    private val baseUrl: String,
    private val json: Json
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            runBlocking { tokenDataStore.clearSession() }
            return null
        }

        val session = runBlocking { tokenDataStore.getSession() }
        if (session.refreshToken.isBlank()) {
            runBlocking { tokenDataStore.clearSession() }
            return null
        }

        val refreshResult = runBlocking {
            runCatching {
                val client = OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
                val refreshApi = Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                    .build()
                    .create(RefreshApi::class.java)
                refreshApi.refresh(RefreshTokenRequest(session.refreshToken))
            }.getOrNull()
        }

        val newAuth = refreshResult?.takeIf { it.success && it.data != null }?.data
        if (newAuth == null) {
            runBlocking { tokenDataStore.clearSession() }
            return null
        }

        runBlocking {
            tokenDataStore.saveTokens(
                accessToken = newAuth.access_token,
                refreshToken = newAuth.refresh_token,
                role = newAuth.user.role,
                userId = newAuth.user.id,
                userName = newAuth.user.nama_lengkap
            )
        }

        return response.request.newBuilder()
            .header("Authorization", "Bearer ${newAuth.access_token}")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}