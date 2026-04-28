package com.gis.app.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Hilt bindings that are app-scoped but not covered by other modules.
// NetworkModule in :core:network provides DataStore and Retrofit.
// Feature modules provide their own API services and repositories.
@Module
@InstallIn(SingletonComponent::class)
object AppModule
