package com.gis.features.map.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LegendaItem(
    val name: String,
    val count: Int
)
