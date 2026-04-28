package com.gis.features.map.data.remote

import com.gis.features.map.data.remote.dto.RegionListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RegionApiService {
    @GET("api/v1/regions/kabupaten")
    suspend fun getKabupaten(): RegionListResponse

    @GET("api/v1/regions/kecamatan")
    suspend fun getKecamatan(@Query("kabupaten") kabupaten: String): RegionListResponse

    @GET("api/v1/regions/desa")
    suspend fun getDesa(@Query("kecamatan") kecamatan: String): RegionListResponse
}
