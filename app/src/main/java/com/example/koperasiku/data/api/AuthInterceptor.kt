package com.example.koperasiku.data.api

import com.example.koperasiku.data.local.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenDataStore: TokenDataStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuth = path.endsWith("/auth/login") ||
                path.endsWith("/auth/register") ||
                path.endsWith("/auth/refresh")

        if (isPublicAuth) {
            return chain.proceed(original)
        }

        val session = runBlocking { tokenDataStore.getSession() }
        val request = if (session.accessToken.isNotBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer ${session.accessToken}")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}