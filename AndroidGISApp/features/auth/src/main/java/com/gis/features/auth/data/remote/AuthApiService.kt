package com.gis.features.auth.data.remote

import com.gis.features.auth.data.remote.dto.LoginRequest
import com.gis.features.auth.data.remote.dto.LoginResponse
import com.gis.features.auth.data.remote.dto.RegisterRequest
import com.gis.features.auth.data.remote.dto.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse
}
