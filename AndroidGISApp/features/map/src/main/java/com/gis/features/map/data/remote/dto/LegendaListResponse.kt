package com.gis.features.map.data.remote.dto

import com.gis.features.map.domain.model.LegendaItem
import com.gis.features.map.domain.model.RegionItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LegendaListResponse(
    @SerialName("data") val data: List<LegendaItem> = emptyList()
)

@Serializable
data class RegionListResponse(
    @SerialName("data") val data: List<RegionItem> = emptyList()
)
