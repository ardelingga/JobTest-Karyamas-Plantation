package com.gis.features.map.data.repository

import com.gis.core.network.ApiResponse
import com.gis.core.network.safeApiCall
import com.gis.features.map.data.remote.LegendaApiService
import com.gis.features.map.data.remote.RegionApiService
import com.gis.features.map.data.remote.WmsFeatureInfoService
import com.gis.features.map.domain.model.FeatureType
import com.gis.features.map.domain.model.GeoFeature
import com.gis.features.map.domain.model.LegendaItem
import com.gis.features.map.domain.model.RegionItem
import com.gis.features.map.domain.repository.MapRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MapRepositoryImpl @Inject constructor(
    private val wmsService: WmsFeatureInfoService,
    private val legendaApiService: LegendaApiService,
    private val regionApiService: RegionApiService
) : MapRepository {

    override suspend fun getFeatureInfo(
        layerName: String,
        bbox: String,
        x: Int,
        y: Int,
        width: Int,
        height: Int
    ): ApiResponse<GeoFeature> = withContext(Dispatchers.IO) {
        safeApiCall {
            val fullLayerName = "${GEOSERVER_WORKSPACE}:$layerName"
            val response = wmsService.getFeatureInfo(
                layers = fullLayerName,
                queryLayers = fullLayerName,
                bbox = bbox,
                width = width,
                height = height,
                x = x,
                y = y
            )
            val feature = response.features.firstOrNull()
                ?: throw Exception("No features found at this location")

            GeoFeature(
                layerName = layerName,
                featureType = layerName.toFeatureType(),
                properties = feature.properties.mapValues { it.value ?: "" }
            )
        }
    }

    override suspend fun getLegenda(
        kabupaten: String?,
        kecamatan: String?,
        desa: String?
    ): ApiResponse<List<LegendaItem>> = withContext(Dispatchers.IO) {
        safeApiCall { legendaApiService.getLegenda(kabupaten, kecamatan, desa).data }
    }

    override suspend fun getKabupaten(): ApiResponse<List<RegionItem>> = withContext(Dispatchers.IO) {
        safeApiCall { regionApiService.getKabupaten().data }
    }

    override suspend fun getKecamatan(kabupaten: String): ApiResponse<List<RegionItem>> = withContext(Dispatchers.IO) {
        safeApiCall { regionApiService.getKecamatan(kabupaten).data }
    }

    override suspend fun getDesa(kecamatan: String): ApiResponse<List<RegionItem>> = withContext(Dispatchers.IO) {
        safeApiCall { regionApiService.getDesa(kecamatan).data }
    }

    private fun String.toFeatureType(): FeatureType = when {
        contains("desa") || contains("polygon") || contains("kalimantan") -> FeatureType.POLYGON
        contains("jalan") -> FeatureType.POLYLINE
        else -> FeatureType.POINT
    }

    companion object {
        const val GEOSERVER_WORKSPACE = "jobtest_workspace"
        const val GEOSERVER_BASE_URL = "https://geoserver.ardelingga.site/geoserver/"

        const val LAYER_POLYGON = "desa_kalimantan"
        const val LAYER_POINT = "random_point"

        val ALL_LAYERS = listOf(LAYER_POLYGON, LAYER_POINT)

        fun vectorTileUrl(layerName: String): String =
            "${GEOSERVER_BASE_URL}gwc/service/tms/1.0.0/${GEOSERVER_WORKSPACE}:$layerName@EPSG:900913@pbf/{z}/{x}/{y}.pbf"
    }
}
