# 📄 PRODUCT REQUIREMENTS DOCUMENT (PRD)

**Project Name:** Android Mobile GIS
**Platform:** Android Native (Kotlin)
**Architecture:** Multi-Module Clean Architecture + MVVM
**UI Framework:** Jetpack Compose
**Document Version:** 3.0 (Updated Version - Authentication & GeoServer Integration)

## 1. Executive Summary

This application is designed as a native Android geospatial mapping (GIS) app. The application's main focus is to provide a seamless mapping interface where users, after successful authentication, can interactively view and query geospatial specific data. The application utilizes a C++ based map rendering engine (MapLibre Native) optimized for high-performance canvas rendering to display GeoServer tile layers and show related properties.

---

## 2. Technical Architecture Paradigm

To achieve standard scalability and performance, this project will be separated into independent modules (Gradle Multi-Module). Each feature module will adopt Clean Architecture:

- **Presentation Layer (Jetpack Compose + MVVM):** The UI is built entirely using Jetpack Compose. State management is handled by the `ViewModel` using `StateFlow`. UI screens do not handle navigation routes; navigation uses the Event Hoisting concept to the `AppNavGraph`.
- **Domain Layer (Use Cases):** Contains pure business logic.
- **Data Layer (Repository & Remote Sources):** Responsible for executing network calls to the Authentication API and handling vector/raster spatial data endpoints from GeoServer.
- **Asynchronous Processing:** All network or heavy rendering operations are executed on background threads using Kotlin Coroutines (`Dispatchers.IO`).

---

## 3. Project Structure (Folder Tree)

```text
GIS-App/
│
├── build.gradle.kts (Project Level)
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml           <-- Centralized dependency versions
│
├── app/                             <-- Main Module (Orchestrator)
│   ├── src/main/java/com/gis/app/
│   │   ├── di/                      <-- Dagger Hilt main setup
│   │   ├── navigation/              <-- AppNavGraph.kt (Navigation center)
│   │   └── GisApplication.kt        <-- Entry point @HiltAndroidApp
│   └── build.gradle.kts
│
├── core/                            <-- Fundamental Modules Collection
│   ├── design/                      <-- UI Module (AppToolbar, Colors, Theme)
│   ├── network/                     <-- Network Module (Retrofit / Ktor setup)
│   └── utils/                       <-- Utilities Module (AppLogger)
│
└── features/                        <-- Clean Architecture Feature Modules
    ├── auth/                        <-- Login & Register Feature
    └── map/                         <-- Map Feature (MapLibre integration)
```

---

## 4. Dependency Management (`libs.versions.toml`)

All library versions are managed centrally here to prevent conflicts between modules. _(Reference the previously provided TOML configuration draft here)._

---

## 5. Detailed Use Cases & Technical Implementation

| ID    | Feature Requirements (Use Cases)                                                         | Android Native Kotlin Technical Solution                                                                                                                                                                                                      |
| :---- | :--------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1** | **User Authentication:** Allow users to Register and Login via API.                      | Integration of standard API calls via Retrofit/Ktor in `:features:auth`. Secure token persistence (e.g., using Jetpack DataStore / EncryptedSharedPreferences).                                                                               |
| **2** | **Map Display & MapLibre Setup:** Render a blank map or a base map.                      | Integration of **MapLibre GL Android** SDK in the `:features:map` module. Establish camera positions and handle Android View composition inside Jetpack Compose.                                                                              |
| **3** | **GeoServer Layer Render:** Display dynamically layers served by the external GeoServer. | Fetch and render specific layers (e.g. via Vector Tiles MVT or WMS protocols) within `MapboxMap.getStyle()`. Targeted layers: <br>- Polygon: `perkebunan_pohon` <br>- Polyline: `jalan_provinsi` <br>- Point: `fasum_bangunan_industri_titik` |
| **4** | **Map Feature Interactivity (Query):** Click on vector/raster features to view metadata. | Use `MapboxMap.addOnMapClickListener()` and query the rendered features at the touched screen location using `queryRenderedFeatures()` (if Vector Tiles) or trigger a `GetFeatureInfo` coordinate call (if WMS).                              |
| **5** | **Property Bottom Sheet:** Display query result elegantly.                               | Use Jetpack Compose `ModalBottomSheet` injected with data models derived from MapLibre click properties. Automatically pops up when Map click returns a valid property set.                                                                   |

---

## 6. Acceptance Criteria

1. **Authentication Flow:** User must successfully hit the Login API and be navigated to the Map Screen if successful.
2. **GeoServer Integration:** The base map successfully overlays the three requested data layers: `perkebunan_pohon` (polygons), `jalan_provinsi` (lines), and `fasum_bangunan_industri_titik` (points) seamlessly without heavy lagging.
3. **Interactive Modal:** Clicking precisely on either a polygon, polyline, or point must smoothly trigger the `ModalBottomSheet` animation and correctly display the relevant attribute metadata extracted from the spatial server.
4. **Resiliency:** Handle error cases gracefully (e.g., unauthorized errors, GeoServer layer timeout).

---

## 7. Architecture & Coding Guidelines References

This project strictly follows modern Android development standards.

- **Super App Modular Architecture:** `https://www.youtube.com/watch?v=LFlobqW8Sy8`
- **Jetpack Compose & Best Practices:** `https://www.youtube.com/watch?v=twCPOfZYbjE`
