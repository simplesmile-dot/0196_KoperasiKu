package com.example.koperasiku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "koperasiku_session")

data class SessionData(
    val accessToken: String = "",
    val refreshToken: String = "",
    val role: String = "",
    val userId: Int = 0,
    val userName: String = ""
) {
    val isLoggedIn: Boolean get() = accessToken.isNotBlank() && refreshToken.isNotBlank()
}

class TokenDataStore(private val context: Context) {
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ROLE = stringPreferencesKey("role")
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val sessionFlow: Flow<SessionData> = context.dataStore.data.map { prefs ->
        SessionData(
            accessToken = prefs[Keys.ACCESS_TOKEN].orEmpty(),
            refreshToken = prefs[Keys.REFRESH_TOKEN].orEmpty(),
            role = prefs[Keys.ROLE].orEmpty(),
            userId = prefs[Keys.USER_ID] ?: 0,
            userName = prefs[Keys.USER_NAME].orEmpty()
        )
    }

    suspend fun getSession(): SessionData = sessionFlow.first()

    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
        role: String? = null,
        userId: Int? = null,
        userName: String? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            if (role != null) prefs[Keys.ROLE] = role
            if (userId != null) prefs[Keys.USER_ID] = userId
            if (userName != null) prefs[Keys.USER_NAME] = userName
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}