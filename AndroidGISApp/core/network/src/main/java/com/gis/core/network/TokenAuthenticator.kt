package com.gis.core.network

import com.gis.core.network.dto.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenRepository: TokenRepository,
    private val refreshApiService: RefreshApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Prevent retrying if there's no Authorization header (public endpoint)
        if (response.request.header("Authorization") == null) return null

        synchronized(this) {
            val currentCachedToken = tokenRepository.getCachedToken()
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            // Another thread already refreshed the token — retry with the new one
            if (currentCachedToken != null && currentCachedToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentCachedToken")
                    .build()
            }

            val refreshToken = tokenRepository.getCachedRefreshToken() ?: run {
                expireSession()
                return null
            }

            return try {
                val refreshResponse = runBlocking {
                    refreshApiService.refreshToken(RefreshTokenRequest(refreshToken))
                }

                if (!refreshResponse.success) {
                    expireSession()
                    return null
                }

                val newAccessToken = refreshResponse.data.accessToken
                runBlocking {
                    tokenRepository.saveToken(newAccessToken)
                    if (refreshResponse.data.refreshToken.isNotEmpty()) {
                        tokenRepository.saveRefreshToken(refreshResponse.data.refreshToken)
                    }
                }

                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            } catch (e: Exception) {
                expireSession()
                null
            }
        }
    }

    private fun expireSession() {
        runBlocking { tokenRepository.clearToken() }
        tokenRepository.notifySessionExpired()
    }
}
