package com.gis.app

import android.app.Application
import com.gis.core.network.TokenRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class GisApplication : Application() {

    @Inject
    lateinit var tokenRepository: TokenRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            // Pre-load token from DataStore into in-memory cache
            // so AuthInterceptor can access it synchronously
            tokenRepository.initialize()
        }
    }
}
