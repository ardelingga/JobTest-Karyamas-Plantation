package com.gis.features.map.data.remote

import com.gis.features.map.data.remote.dto.WmsFeatureInfoResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WmsFeatureInfoService {

    @GET("wms")
    suspend fun getFeatureInfo(
        @Query("SERVICE") service: String = "WMS",
        @Query("REQUEST") request: String = "GetFeatureInfo",
        @Query("VERSION") version: String = "1.1.1",
        @Query("LAYERS") layers: String,
        @Query("QUERY_LAYERS") queryLayers: String,
        @Query("BBOX") bbox: String,
        @Query("WIDTH") width: Int,
        @Query("HEIGHT") height: Int,
        @Query("SRS") srs: String = "EPSG:3857",
        @Query("X") x: Int,
        @Query("Y") y: Int,
        @Query("INFO_FORMAT") infoFormat: String = "application/json",
        @Query("FEATURE_COUNT") featureCount: Int = 1
    ): WmsFeatureInfoResponse
}
