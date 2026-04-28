package com.gis.core.network

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val tokenKey = stringPreferencesKey("auth_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")

    @Volatile private var cachedToken: String? = null
    @Volatile private var cachedRefreshToken: String? = null

    private val _sessionExpiredEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<Unit> = _sessionExpiredEvent.asSharedFlow()

    fun notifySessionExpired() {
        _sessionExpiredEvent.tryEmit(Unit)
    }

    suspend fun saveToken(token: String) {
        cachedToken = token
        dataStore.edit { prefs -> prefs[tokenKey] = token }
    }

    suspend fun saveRefreshToken(token: String) {
        cachedRefreshToken = token
        dataStore.edit { prefs -> prefs[refreshTokenKey] = token }
    }

    suspend fun clearToken() {
        cachedToken = null
        cachedRefreshToken = null
        dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(refreshTokenKey)
        }
    }

    /** Loads both tokens from DataStore into in-memory cache. Call once on app start. */
    suspend fun initialize() {
        val prefs = dataStore.data.firstOrNull()
        cachedToken = prefs?.get(tokenKey)
        cachedRefreshToken = prefs?.get(refreshTokenKey)
    }

    /** Synchronous reads — safe to call from OkHttp interceptor/authenticator. */
    fun getCachedToken(): String? = cachedToken
    fun getCachedRefreshToken(): String? = cachedRefreshToken

    suspend fun hasValidToken(): Boolean {
        if (cachedToken != null) return true
        initialize()
        return cachedToken != null
    }
}
