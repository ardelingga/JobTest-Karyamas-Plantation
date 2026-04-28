package com.gis.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokenResponse(
    @SerialName("success") val success: Boolean,
    @SerialName("message") val message: String = "",
    @SerialName("data") val data: RefreshTokenData
)

@Serializable
data class RefreshTokenData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String = ""
)
