package com.gis.features.map.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class RegionItem(
    val name: String,
    val bbox: List<Double> = emptyList(),
    val center: List<Double> = emptyList()
)

data class RegionFilter(
    val kabupaten: String? = null,
    val kecamatan: String? = null,
    val desa: String? = null
) {
    fun isEmpty() = kabupaten == null && kecamatan == null && desa == null
}
