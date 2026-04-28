package com.gis.features.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gis.core.network.ApiResponse
import com.gis.core.network.TokenRepository
import com.gis.features.map.domain.model.DrawingMode
import com.gis.features.map.domain.model.DrawnFeature
import com.gis.features.map.domain.model.RegionFilter
import com.gis.features.map.domain.model.RegionItem
import com.gis.features.map.domain.repository.MapRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.maplibre.android.geometry.LatLng
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MapUiState>(MapUiState.Idle)
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableSharedFlow<MapNavEvent>()
    val navEvent: SharedFlow<MapNavEvent> = _navEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            tokenRepository.sessionExpiredEvent.collect {
                _navEvent.emit(MapNavEvent.NavigateToLogin)
            }
        }
    }

    fun onMapReady() {
        android.util.Log.d("MapViewModel", "🗺️ onMapReady() called")
        _uiState.value = MapUiState.MapReady()
        android.util.Log.d("MapViewModel", "📊 Starting to load kabupaten and legenda...")
        loadKabupaten()
        // Load legenda untuk seluruh area (tanpa filter) saat initial load
        loadLegendaForAllRegions()
    }

    // ─── Legenda ──────────────────────────────────────────────────────────────

    /**
     * Load legenda untuk seluruh area (semua kabupaten).
     * Dipanggil saat initial load untuk menampilkan distribusi keseluruhan.
     */
    private fun loadLegendaForAllRegions() {
        viewModelScope.launch {
            val state = _uiState.value as? MapUiState.MapReady ?: return@launch
            android.util.Log.d("MapViewModel", "Loading legenda for all regions (no filter)...")
            // Query tanpa filter region - akan return data untuk seluruh area
            // Backend API endpoint: /api/v1/regions/legenda (tanpa query params)
            when (val result = mapRepository.getLegenda()) {
                is ApiResponse.Success -> {
                    android.util.Log.d("MapViewModel", "✅ Legenda loaded successfully: ${result.data.size} items")
                    if (result.data.isNotEmpty()) {
                        result.data.take(5).forEach { item ->
                            android.util.Log.d("MapViewModel", "  - ${item.name}: ${item.count}")
                        }
                        if (result.data.size > 5) {
                            android.util.Log.d("MapViewModel", "  ... dan ${result.data.size - 5} items lainnya")
                        }
                    } else {
                        android.util.Log.w("MapViewModel", "⚠️ Backend return empty array - mungkin butuh filter region")
                    }
                    // Update state regardless of empty or not - UI akan handle empty state
                    _uiState.value = state.copy(legendaItems = result.data)
                }
                is ApiResponse.Error -> {
                    android.util.Log.e("MapViewModel", "❌ Error loading legenda: ${result.message}")
                }
                is ApiResponse.Loading -> {
                    android.util.Log.d("MapViewModel", "⏳ Loading legenda...")
                }
            }
        }
    }

    fun loadLegenda() {
        viewModelScope.launch {
            val state = _uiState.value as? MapUiState.MapReady ?: return@launch
            val rf = state.regionFilter
            when (val result = mapRepository.getLegenda(rf.kabupaten, rf.kecamatan, rf.desa)) {
                is ApiResponse.Success -> _uiState.value = state.copy(legendaItems = result.data)
                is ApiResponse.Error -> {
                    android.util.Log.e("MapViewModel", "Error loading legenda with filter: ${result.message}")
                }
                else -> {}
            }
        }
    }

    fun toggleLegendaFilter(name: String) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        val filters = state.legendaFilters.toMutableSet()
        if (filters.contains(name)) filters.remove(name) else filters.add(name)
        _uiState.value = state.copy(legendaFilters = filters)
    }

    fun resetLegendaFilters() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(legendaFilters = emptySet())
    }

    // ─── Region filter ────────────────────────────────────────────────────────

    fun loadKabupaten() {
        android.util.Log.d("MapViewModel", "🏙️ loadKabupaten() called")
        viewModelScope.launch {
            val state = _uiState.value as? MapUiState.MapReady ?: return@launch
            android.util.Log.d("MapViewModel", "📡 Fetching kabupaten from API...")
            when (val result = mapRepository.getKabupaten()) {
                is ApiResponse.Success -> {
                    android.util.Log.d("MapViewModel", "✅ Kabupaten loaded: ${result.data.size} items")
                    // Calculate union bbox untuk zoom otomatis ke seluruh area layer
                    val unionBbox = calculateUnionBbox(result.data)
                    _uiState.value = state.copy(
                        kabupatenList = result.data,
                        flyToBbox = unionBbox
                    )
                }
                is ApiResponse.Error -> {
                    android.util.Log.e("MapViewModel", "❌ Error loading kabupaten: ${result.message}")
                }
                else -> {
                    android.util.Log.d("MapViewModel", "⏳ Loading kabupaten...")
                }
            }
        }
    }

    /**
     * Menghitung union bbox dari list RegionItems.
     * Sama seperti unionBbox() di web version.
     * bbox format: [minLng, minLat, maxLng, maxLat]
     */
    private fun calculateUnionBbox(items: List<RegionItem>): List<Double>? {
        if (items.isEmpty()) return null
        return items.fold(
            listOf(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY)
        ) { acc, item ->
            if (item.bbox.size != 4) return@fold acc
            listOf(
                minOf(acc[0], item.bbox[0]), // minLng
                minOf(acc[1], item.bbox[1]), // minLat
                maxOf(acc[2], item.bbox[2]), // maxLng
                maxOf(acc[3], item.bbox[3])  // maxLat
            )
        }
    }

    fun selectKabupaten(item: RegionItem) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        val newFilter = RegionFilter(kabupaten = item.name)
        _uiState.value = state.copy(
            regionFilter = newFilter,
            kecamatanList = emptyList(),
            desaList = emptyList(),
            legendaFilters = emptySet(),
            flyToBbox = item.bbox.takeIf { it.size == 4 }
        )
        loadKecamatan(item.name)
        reloadLegenda(newFilter)
    }

    fun selectKecamatan(item: RegionItem) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        val newFilter = state.regionFilter.copy(kecamatan = item.name, desa = null)
        _uiState.value = state.copy(
            regionFilter = newFilter,
            desaList = emptyList(),
            legendaFilters = emptySet(),
            flyToBbox = item.bbox.takeIf { it.size == 4 }
        )
        loadDesa(item.name)
        reloadLegenda(newFilter)
    }

    fun selectDesa(item: RegionItem) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        val newFilter = state.regionFilter.copy(desa = item.name)
        _uiState.value = state.copy(
            regionFilter = newFilter,
            legendaFilters = emptySet(),
            flyToBbox = item.bbox.takeIf { it.size == 4 }
        )
        reloadLegenda(newFilter)
    }

    fun clearRegionFilter() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(
            regionFilter = RegionFilter(),
            kecamatanList = emptyList(),
            desaList = emptyList(),
            legendaFilters = emptySet(),
            flyToBbox = null
        )
        reloadLegenda(RegionFilter())
    }

    fun consumeFlyTo() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(flyToBbox = null)
    }

    private fun loadKecamatan(kabupaten: String) {
        viewModelScope.launch {
            val state = _uiState.value as? MapUiState.MapReady ?: return@launch
            when (val result = mapRepository.getKecamatan(kabupaten)) {
                is ApiResponse.Success -> _uiState.value = (_uiState.value as? MapUiState.MapReady)
                    ?.copy(kecamatanList = result.data) ?: return@launch
                else -> {}
            }
        }
    }

    private fun loadDesa(kecamatan: String) {
        viewModelScope.launch {
            val state = _uiState.value as? MapUiState.MapReady ?: return@launch
            when (val result = mapRepository.getDesa(kecamatan)) {
                is ApiResponse.Success -> _uiState.value = (_uiState.value as? MapUiState.MapReady)
                    ?.copy(desaList = result.data) ?: return@launch
                else -> {}
            }
        }
    }

    private fun reloadLegenda(filter: RegionFilter) {
        viewModelScope.launch {
            when (val result = mapRepository.getLegenda(filter.kabupaten, filter.kecamatan, filter.desa)) {
                is ApiResponse.Success -> _uiState.value = (_uiState.value as? MapUiState.MapReady)
                    ?.copy(legendaItems = result.data) ?: return@launch
                else -> {}
            }
        }
    }

    // ─── Layer / Basemap ──────────────────────────────────────────────────────

    fun toggleLayerVisibility(layerId: String) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        val layers = state.visibleLayers.toMutableSet()
        if (layers.contains(layerId)) {
            layers.remove(layerId)
        } else {
            val counterpart = when {
                layerId.endsWith("_raster") -> layerId.removeSuffix("_raster")
                else -> "${layerId}_raster"
            }
            layers.remove(counterpart)
            layers.add(layerId)
        }
        _uiState.value = state.copy(visibleLayers = layers)
    }

    fun updateBasemap(option: com.gis.features.map.domain.model.BasemapOption) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(selectedBasemap = option)
    }

    fun onFeatureSelected(feature: com.gis.features.map.domain.model.GeoFeature, location: LatLng) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(selectedFeature = feature, isSheetVisible = true, tapLocation = location)
    }

    fun dismissFeature() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(isSheetVisible = false)
    }

    fun clearSelection(location: LatLng) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(selectedFeature = null, isSheetVisible = true, tapLocation = location)
    }

    fun clearError() {
        _uiState.value = MapUiState.MapReady()
    }

    // ─── Drawing ─────────────────────────────────────────────────────────────

    fun startDrawing(mode: DrawingMode) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(drawingMode = mode, drawingPoints = emptyList(), isSheetVisible = false, selectedFeature = null, tapLocation = null)
    }

    fun addDrawingPoint(latLng: LatLng) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        if (state.drawingMode == DrawingMode.IDLE) return
        if (state.drawingMode == DrawingMode.MARKER) {
            val drawn = DrawnFeature(mode = DrawingMode.MARKER, points = listOf(latLng))
            _uiState.value = state.copy(drawingMode = DrawingMode.IDLE, drawingPoints = emptyList(), drawnFeatures = state.drawnFeatures + drawn)
        } else {
            _uiState.value = state.copy(drawingPoints = state.drawingPoints + latLng)
        }
    }

    fun undoLastPoint() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        if (state.drawingPoints.isEmpty()) return
        _uiState.value = state.copy(drawingPoints = state.drawingPoints.dropLast(1))
    }

    fun finishDrawing() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        val minPoints = if (state.drawingMode == DrawingMode.POLYGON) 3 else 2
        if (state.drawingPoints.size < minPoints) return
        val drawn = DrawnFeature(mode = state.drawingMode, points = state.drawingPoints)
        _uiState.value = state.copy(drawingMode = DrawingMode.IDLE, drawingPoints = emptyList(), drawnFeatures = state.drawnFeatures + drawn)
    }

    fun cancelDrawing() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(drawingMode = DrawingMode.IDLE, drawingPoints = emptyList())
    }

    fun deleteDrawnFeature(id: String) {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(drawnFeatures = state.drawnFeatures.filterNot { it.id == id })
    }

    fun clearAllDrawings() {
        val state = _uiState.value as? MapUiState.MapReady ?: return
        _uiState.value = state.copy(drawingMode = DrawingMode.IDLE, drawingPoints = emptyList(), drawnFeatures = emptyList())
    }

    // ─── Logout ──────────────────────────────────────────────────────────────

    fun logout() {
        viewModelScope.launch {
            tokenRepository.clearToken()
            _navEvent.emit(MapNavEvent.NavigateToLogin)
        }
    }
}
