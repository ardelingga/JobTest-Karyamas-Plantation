package com.gis.features.map.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WmsFeatureInfoResponse(
    @SerialName("type") val type: String = "",
    @SerialName("features") val features: List<WmsFeature> = emptyList()
)

@Serializable
data class WmsFeature(
    @SerialName("type") val type: String = "",
    @SerialName("id") val id: String = "",
    @SerialName("properties") val properties: Map<String, String?> = emptyMap()
)
