package com.gis.core.network

import com.gis.core.network.dto.RefreshTokenRequest
import com.gis.core.network.dto.RefreshTokenResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshApiService {
    @POST("api/v1/auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): RefreshTokenResponse
}
