# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
./gradlew assembleDebug        # Build debug APK
./gradlew assembleRelease      # Build release APK
./gradlew clean                # Clean build artifacts
./gradlew :features/auth:test  # Run unit tests for a specific module
./gradlew lint                 # Run lint checks
```

- compileSdk 36, minSdk 24, Java 11, Kotlin with Jetpack Compose

## Required Configuration Before Running

Two constants must be set to real values before the app functions:

**`core/network/src/main/java/com/gis/core/network/NetworkModule.kt`**
```kotlin
private const val BASE_URL = "https://your-api-base-url.com/"
```

**`features/map/src/main/java/com/gis/features/map/data/repository/MapRepositoryImpl.kt`**
```kotlin
const val GEOSERVER_BASE_URL = "https://your-geoserver-url.com/geoserver/"
const val GEOSERVER_WORKSPACE = "plantation"
```

GeoServer layer names (already wired): `perkebunan_pohon` (polygon), `jalan_provinsi` (polyline), `fasum_bangunan_industri_titik` (point).

## Module Architecture

```
app/              Entry point — Hilt init, MainActivity, AppNavGraph (navigation routing)
core/design/      AppTheme, colors (NavyDark #1A2B4A, OrangeAmber #F5A623), typography
core/network/     Retrofit + OkHttp setup, TokenRepository (DataStore + in-memory cache), AuthInterceptor
core/utils/       AppLogger
features/auth/    Login + Register screens, AuthViewModel, LoginUseCase/RegisterUseCase
features/map/     MapScreen (MapLibre + GeoServer WMS), MapViewModel, FeatureBottomSheet
```

Each feature follows **Clean Architecture**: `presentation/` → `domain/` → `data/`.

## Key Architectural Patterns

**State management** — ViewModels expose `StateFlow<XxxUiState>` (sealed class: Idle, Loading, Success/FeatureSelected, Error) and `SharedFlow<XxxNavEvent>` for navigation. Screens collect both.

**Navigation** — `AppNavGraph` hosts all routes. A `StartupViewModel` checks token presence on launch and routes to LOGIN or MAP. Navigation events are emitted from ViewModels and collected in `AppNavGraph`, not inside screens.

**Dependency injection** — Hilt throughout. Feature modules each declare a `@Module @InstallIn(SingletonComponent::class)` class. The global Retrofit instance from `core/network` is injected into feature `ApiService` providers. A separate `GeoServerRetrofit` with its own base URL is provided for WMS calls.

**Token flow** — `TokenRepository` persists to DataStore and keeps an in-memory volatile cache. `AuthInterceptor` reads the cache synchronously to inject `Authorization: Bearer` headers. The cache is primed on `GisApplication.onCreate()`.

**Network results** — All API calls return `ApiResponse<T>` (sealed: Success, Error, Loading). Use the `safeApiCall {}` helper in the data layer.

## Map Implementation Notes

- **Base map**: OpenStreetMap raster tiles via inline style JSON (`OSM_STYLE_JSON` in `MapLibreView.kt`). The previous MapLibre demo style URL is commented out directly above it for easy switching.
- **WMS layers**: Added as `RasterSource` + `RasterLayer` at 0.85f opacity after style loads. Click events run a `GetFeatureInfo` WMS query; results surface as a `FeatureBottomSheet`.
- **Zoom controls**: `MapLibreView` exposes `onMapInstance: (MapLibreMap) -> Unit`; `MapScreen` stores the reference and calls `animateCamera(CameraUpdateFactory.zoomIn/Out())`.

## Auth Implementation Status

`AuthViewModel.login()` and `AuthViewModel.register()` currently emit `NavigateToMap` directly (API call logic is commented out). The full implementation skeleton is preserved in comments — uncomment and wire up once the backend URL is configured.
