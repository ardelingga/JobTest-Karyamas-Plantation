package com.gis.features.map.data.di

import com.gis.features.map.data.remote.LegendaApiService
import com.gis.features.map.data.remote.RegionApiService
import com.gis.features.map.data.remote.WmsFeatureInfoService
import com.gis.features.map.data.repository.MapRepositoryImpl
import com.gis.features.map.domain.repository.MapRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.create
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import com.gis.features.map.data.repository.MapRepositoryImpl.Companion.GEOSERVER_BASE_URL
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeoServerRetrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class MapDataModule {

    @Binds
    @Singleton
    abstract fun bindMapRepository(impl: MapRepositoryImpl): MapRepository

    companion object {

        @Provides
        @Singleton
        @GeoServerRetrofit
        fun provideGeoServerRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
            Retrofit.Builder()
                .baseUrl(GEOSERVER_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()

        @Provides
        @Singleton
        fun provideWmsFeatureInfoService(@GeoServerRetrofit retrofit: Retrofit): WmsFeatureInfoService =
            retrofit.create()

        @Provides
        @Singleton
        fun provideLegendaApiService(retrofit: Retrofit): LegendaApiService =
            retrofit.create()

        @Provides
        @Singleton
        fun provideRegionApiService(retrofit: Retrofit): RegionApiService =
            retrofit.create()
    }
}
