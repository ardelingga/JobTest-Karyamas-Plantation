package com.gis.features.auth.domain.repository

import com.gis.core.network.ApiResponse
import com.gis.features.auth.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): ApiResponse<User>
    suspend fun register(name: String, email: String, password: String): ApiResponse<User>
    suspend fun logout()
}
