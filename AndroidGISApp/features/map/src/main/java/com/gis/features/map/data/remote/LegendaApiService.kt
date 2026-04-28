package com.gis.features.map.data.remote

import com.gis.features.map.data.remote.dto.LegendaListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface LegendaApiService {
    @GET("api/v1/regions/legenda")
    suspend fun getLegenda(
        @Query("kabupaten") kabupaten: String? = null,
        @Query("kecamatan") kecamatan: String? = null,
        @Query("desa") desa: String? = null
    ): LegendaListResponse
}
