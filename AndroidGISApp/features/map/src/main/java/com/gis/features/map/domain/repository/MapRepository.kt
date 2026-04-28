package com.gis.features.map.domain.repository

import com.gis.core.network.ApiResponse
import com.gis.features.map.domain.model.GeoFeature
import com.gis.features.map.domain.model.LegendaItem
import com.gis.features.map.domain.model.RegionItem

interface MapRepository {
    suspend fun getFeatureInfo(
        layerName: String,
        bbox: String,
        x: Int,
        y: Int,
        width: Int,
        height: Int
    ): ApiResponse<GeoFeature>

    suspend fun getLegenda(
        kabupaten: String? = null,
        kecamatan: String? = null,
        desa: String? = null
    ): ApiResponse<List<LegendaItem>>

    suspend fun getKabupaten(): ApiResponse<List<RegionItem>>
    suspend fun getKecamatan(kabupaten: String): ApiResponse<List<RegionItem>>
    suspend fun getDesa(kecamatan: String): ApiResponse<List<RegionItem>>
}
