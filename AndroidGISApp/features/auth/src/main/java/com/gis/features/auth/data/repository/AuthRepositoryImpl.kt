package com.gis.features.auth.data.repository

import com.gis.core.network.ApiResponse
import com.gis.core.network.TokenRepository
import com.gis.core.network.safeApiCall
import com.gis.features.auth.data.remote.AuthApiService
import com.gis.features.auth.data.remote.dto.LoginRequest
import com.gis.features.auth.data.remote.dto.RegisterRequest
import com.gis.features.auth.domain.model.User
import com.gis.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val apiService: AuthApiService,
    private val tokenRepository: TokenRepository
) : AuthRepository {

    override suspend fun login(email: String, password: String): ApiResponse<User> =
        withContext(Dispatchers.IO) {
            safeApiCall {
                val response = apiService.login(LoginRequest(email, password))
                tokenRepository.saveToken(response.data.accessToken)
                if (response.data.refreshToken.isNotEmpty()) {
                    tokenRepository.saveRefreshToken(response.data.refreshToken)
                }
                User(
                    id = response.data.user.id.toString(),
                    name = response.data.user.name,
                    email = response.data.user.email,
                    token = response.data.accessToken
                )
            }
        }

    override suspend fun register(name: String, email: String, password: String): ApiResponse<User> =
        withContext(Dispatchers.IO) {
            safeApiCall {
                val response = apiService.register(RegisterRequest(name, email, password))
                tokenRepository.saveToken(response.data.accessToken)
                if (response.data.refreshToken.isNotEmpty()) {
                    tokenRepository.saveRefreshToken(response.data.refreshToken)
                }
                User(
                    id = response.data.user.id.toString(),
                    name = response.data.user.name,
                    email = response.data.user.email,
                    token = response.data.accessToken
                )
            }
        }

    override suspend fun logout() {
        withContext(Dispatchers.IO) {
            tokenRepository.clearToken()
        }
    }
}
