package com.gis.features.map.domain.model

enum class BasemapType {
    VECTOR,
    RASTER
}

data class BasemapOption(
    val name: String,
    val brand: String,
    val url: String,
    val type: BasemapType,
    val icon: String = "🗺️"
) {
    companion object {
        val DEFAULT = BasemapOption(
            name = "Liberty",
            brand = "OpenFreeMap",
            url = "https://tiles.openfreemap.org/styles/liberty",
            type = BasemapType.VECTOR,
            icon = "🗽"
        )
        
        val ALL_OPTIONS = listOf(
            // --- OpenFreeMap (Vector) ---
            DEFAULT,
            BasemapOption("Bright", "OpenFreeMap", "https://tiles.openfreemap.org/styles/bright", BasemapType.VECTOR, "☀️"),
            BasemapOption("Dark Matter", "OpenFreeMap", "https://tiles.openfreemap.org/styles/dark", BasemapType.VECTOR, "🌑"),
            BasemapOption("Positron", "OpenFreeMap", "https://tiles.openfreemap.org/styles/positron", BasemapType.VECTOR, "⚪"),
            
            // --- Google (Raster) ---
            BasemapOption("Satellite", "Google", "https://mt1.google.com/vt/lyrs=s&x={x}&y={y}&z={z}", BasemapType.RASTER, "🛰️"),
            BasemapOption("Hybrid", "Google", "https://mt1.google.com/vt/lyrs=y&x={x}&y={y}&z={z}", BasemapType.RASTER, "🌿"),
            BasemapOption("Terrain", "Google", "https://mt1.google.com/vt/lyrs=p&x={x}&y={y}&z={z}", BasemapType.RASTER, "⛰️"),
            
            // --- Esri (Raster) ---
            BasemapOption("World Imagery", "Esri", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}", BasemapType.RASTER, "🌍"),
            BasemapOption("National Geographic", "Esri", "https://server.arcgisonline.com/ArcGIS/rest/services/NatGeo_World_Map/MapServer/tile/{z}/{y}/{x}", BasemapType.RASTER, "🧭"),
            
            // --- OpenStreetMap (Raster) ---
            BasemapOption("Standard", "OpenStreetMap", "https://tile.openstreetmap.org/{z}/{x}/{y}.png", BasemapType.RASTER, "🗺️")
        )
    }
}
