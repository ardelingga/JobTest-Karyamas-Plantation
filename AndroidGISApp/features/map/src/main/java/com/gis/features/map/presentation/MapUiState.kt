package com.gis.features.map.presentation

import com.gis.features.map.domain.model.DrawingMode
import com.gis.features.map.domain.model.DrawnFeature
import com.gis.features.map.domain.model.GeoFeature
import com.gis.features.map.domain.model.LegendaItem
import com.gis.features.map.domain.model.RegionFilter
import com.gis.features.map.domain.model.RegionItem
import org.maplibre.android.geometry.LatLng

sealed class MapUiState {
    data object Idle : MapUiState()
    data class MapReady(
        val selectedBasemap: com.gis.features.map.domain.model.BasemapOption = com.gis.features.map.domain.model.BasemapOption.DEFAULT,
        val visibleLayers: Set<String> = setOf("desa_kalimantan", "random_point"),
        val selectedFeature: GeoFeature? = null,
        val isSheetVisible: Boolean = false,
        val tapLocation: LatLng? = null,
        // Legenda
        val legendaItems: List<LegendaItem> = emptyList(),
        val legendaFilters: Set<String> = emptySet(),
        // Region filter
        val kabupatenList: List<RegionItem> = emptyList(),
        val kecamatanList: List<RegionItem> = emptyList(),
        val desaList: List<RegionItem> = emptyList(),
        val regionFilter: RegionFilter = RegionFilter(),
        // Camera fly-to: [minLng, minLat, maxLng, maxLat]
        val flyToBbox: List<Double>? = null,
        // Drawing state
        val drawingMode: DrawingMode = DrawingMode.IDLE,
        val drawingPoints: List<LatLng> = emptyList(),
        val drawnFeatures: List<DrawnFeature> = emptyList()
    ) : MapUiState()
    data object LoadingFeature : MapUiState()
    data class Error(val message: String) : MapUiState()
}
