package com.gis.features.map.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.gis.features.map.domain.model.DrawingMode
import com.gis.features.map.domain.model.RegionFilter
import com.gis.features.map.presentation.components.BasemapBottomSheet
import com.gis.features.map.presentation.components.DrawingToolbar
import com.gis.features.map.presentation.components.FeatureBottomSheet
import com.gis.features.map.presentation.components.LayerBottomSheet
import com.gis.features.map.presentation.components.MapLibreView
import com.gis.features.map.presentation.components.RegionFilterSheet
import com.gis.features.map.presentation.components.StatisticsBottomSheet
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap

private val Navy       = Color(0xFF182A45)
private val Amber      = Color(0xFFF5AA1C)
private val PanelBg    = Color(0xFF182A45).copy(alpha = 0.94f)
private val IconTint   = Color.White
private val SubtleIcon = Color.White.copy(alpha = 0.55f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var mapInstance by remember { mutableStateOf<MapLibreMap?>(null) }
    var showLayerSheet by remember { mutableStateOf(false) }
    var showBasemapSheet by remember { mutableStateOf(false) }
    var showStatisticsSheet by remember { mutableStateOf(false) }
    var showRegionSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var isLocationGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    var triggerGpsZoom by remember { mutableStateOf(false) }

    fun enableLocation(map: MapLibreMap, follow: Boolean = false) {
        val style = map.style ?: return
        if (!isLocationGranted) return
        try {
            val lc = map.locationComponent
            if (!lc.isLocationComponentActivated) lc.activateLocationComponent(LocationComponentActivationOptions.builder(context, style).build())
            lc.isLocationComponentEnabled = true
            if (follow) { lc.cameraMode = CameraMode.TRACKING; lc.renderMode = RenderMode.COMPASS; triggerGpsZoom = true }
        } catch (_: Exception) {}
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        isLocationGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (isLocationGranted) mapInstance?.let { enableLocation(it, true) }
    }

    LaunchedEffect(mapInstance, isLocationGranted) {
        mapInstance?.let { if (isLocationGranted) enableLocation(it) }
    }

    LaunchedEffect(uiState) {
        if (uiState is MapUiState.Error) {
            snackbarHostState.showSnackbar((uiState as MapUiState.Error).message)
            viewModel.clearError()
        }
    }

    LaunchedEffect(triggerGpsZoom) {
        if (!triggerGpsZoom) return@LaunchedEffect
        mapInstance?.let { map ->
            val lc = map.locationComponent; var attempts = 0
            while (lc.lastKnownLocation == null && attempts < 50) { kotlinx.coroutines.delay(100); attempts++ }
            lc.lastKnownLocation?.let { loc -> map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(loc.latitude, loc.longitude), 18.0)) }
            triggerGpsZoom = false
        }
    }

    val readyState = uiState as? MapUiState.MapReady
    val drawingMode = readyState?.drawingMode ?: DrawingMode.IDLE
    val regionFilter = readyState?.regionFilter ?: RegionFilter()
    val legendaFilters = readyState?.legendaFilters ?: emptySet()

    // Fly to bbox when region is selected
    LaunchedEffect(readyState?.flyToBbox) {
        val bbox = readyState?.flyToBbox ?: return@LaunchedEffect
        if (bbox.size == 4) {
            try {
                val bounds = LatLngBounds.from(bbox[3], bbox[2], bbox[1], bbox[0])
                mapInstance?.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80))
            } catch (_: Exception) {}
            viewModel.consumeFlyTo()
        }
    }

    Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {

        MapLibreView(
            modifier = Modifier.fillMaxSize(),
            selectedBasemap = readyState?.selectedBasemap ?: com.gis.features.map.domain.model.BasemapOption.DEFAULT,
            visibleLayers = readyState?.visibleLayers ?: emptySet(),
            legendaFilters = legendaFilters,
            regionFilter = regionFilter,
            selectedFeature = readyState?.selectedFeature,
            tapLocation = readyState?.tapLocation,
            drawingMode = drawingMode,
            drawingPoints = readyState?.drawingPoints ?: emptyList(),
            drawnFeatures = readyState?.drawnFeatures ?: emptyList(),
            onMapReady = { viewModel.onMapReady() },
            onMapInstance = { mapInstance = it },
            onFeatureSelected = { feature, latLng -> viewModel.onFeatureSelected(feature, latLng) },
            onMapClick = { latLng -> viewModel.clearSelection(latLng) },
            onDrawingPointAdded = { latLng -> viewModel.addDrawingPoint(latLng) }
        )

        if (readyState?.isSheetVisible == true && (readyState.selectedFeature != null || readyState.tapLocation != null) && drawingMode == DrawingMode.IDLE) {
            FeatureBottomSheet(feature = readyState.selectedFeature, location = readyState.tapLocation, onDismiss = { viewModel.dismissFeature() })
        }

        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar ─────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title and filter badge in column for better space management
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "JobTest GIS App",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    // Region filter badge below title
                    if (!regionFilter.isEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(4.dp).background(Amber, RoundedCornerShape(2.dp)))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = listOfNotNull(
                                    regionFilter.kabupaten?.take(10),
                                    regionFilter.kecamatan?.take(10),
                                    regionFilter.desa?.take(10)
                                ).joinToString(" › "),
                                fontSize = 10.sp,
                                color = Amber,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Region filter button
                IconButton(onClick = { showRegionSheet = true }) {
                    Box(
                        modifier = Modifier.size(36.dp).background(
                            if (!regionFilter.isEmpty()) Amber.copy(alpha = 0.25f) else Amber.copy(alpha = 0.12f),
                            RoundedCornerShape(9.dp)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.FilterList,
                            contentDescription = "Filter",
                            tint = if (!regionFilter.isEmpty()) Amber else Amber.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Logout button
                IconButton(onClick = { viewModel.logout() }) {
                    Box(
                        modifier = Modifier.size(36.dp).background(
                            Amber.copy(alpha = 0.15f),
                            RoundedCornerShape(9.dp)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Logout,
                            contentDescription = "Logout",
                            tint = Amber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {

                // Left: Layers | Basemap | Statistics
                Column(modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MapControlButton(onClick = { showLayerSheet = true }, isActive = showLayerSheet) {
                        Icon(Icons.Filled.Layers, null, tint = IconTint, modifier = Modifier.size(22.dp))
                    }
                    MapControlButton(onClick = { showBasemapSheet = true }, isActive = showBasemapSheet) {
                        Icon(Icons.Filled.Map, null, tint = IconTint, modifier = Modifier.size(22.dp))
                    }
                    MapControlButton(onClick = {
                        showStatisticsSheet = true
                        // Reload legenda setiap kali statistics sheet dibuka untuk ensure fresh data
                        viewModel.loadLegenda()
                    }, isActive = showStatisticsSheet || legendaFilters.isNotEmpty()) {
                        Icon(Icons.Filled.PieChart, null, tint = if (legendaFilters.isNotEmpty()) Amber else IconTint, modifier = Modifier.size(22.dp))
                    }
                }

                // Right: Zoom + GPS
                Column(modifier = Modifier.align(Alignment.TopEnd).padding(end = 12.dp, top = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.background(PanelBg, RoundedCornerShape(12.dp)).width(48.dp)) {
                        IconButton(onClick = { mapInstance?.animateCamera(CameraUpdateFactory.zoomIn()) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Add, null, tint = IconTint, modifier = Modifier.size(20.dp))
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 10.dp), color = Color.White.copy(alpha = 0.12f), thickness = 0.8.dp)
                        IconButton(onClick = { mapInstance?.animateCamera(CameraUpdateFactory.zoomOut()) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Remove, null, tint = IconTint, modifier = Modifier.size(20.dp))
                        }
                    }

                    MapControlButton(onClick = {
                        if (isLocationGranted) mapInstance?.let { enableLocation(it, true) }
                        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }, isActive = isLocationGranted) {
                        Icon(Icons.Filled.MyLocation, null, tint = if (isLocationGranted) Amber else SubtleIcon, modifier = Modifier.size(22.dp))
                    }
                }

                DrawingToolbar(
                    drawingMode = drawingMode,
                    drawingPoints = readyState?.drawingPoints ?: emptyList(),
                    drawnFeaturesCount = readyState?.drawnFeatures?.size ?: 0,
                    onStartDrawing = { viewModel.startDrawing(it) },
                    onUndo = { viewModel.undoLastPoint() },
                    onFinish = { viewModel.finishDrawing() },
                    onCancel = { viewModel.cancelDrawing() },
                    onClearAll = { viewModel.clearAllDrawings() },
                    modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = 12.dp, bottom = 12.dp).fillMaxWidth(0.75f)
                )
            }
        }

        if (uiState is MapUiState.LoadingFeature) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Amber)
        }

        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (showLayerSheet && readyState != null) {
        LayerBottomSheet(visibleLayers = readyState.visibleLayers, onToggleLayer = { viewModel.toggleLayerVisibility(it) }, onDismiss = { showLayerSheet = false })
    }
    if (showBasemapSheet && readyState != null) {
        BasemapBottomSheet(selectedBasemap = readyState.selectedBasemap, onBasemapSelected = { viewModel.updateBasemap(it) }, onDismiss = { showBasemapSheet = false })
    }
    // Show statistics sheet - recreate completely on each data change
    LaunchedEffect(showStatisticsSheet, readyState?.legendaItems?.size) {
        if (showStatisticsSheet && readyState != null) {
            android.util.Log.d("MapScreen", "📊 Opening Statistics with ${readyState.legendaItems.size} items")
        }
    }

    if (showStatisticsSheet && readyState != null) {
        StatisticsBottomSheet(
            legendaItems = readyState.legendaItems,
            legendaFilters = readyState.legendaFilters,
            onToggleFilter = { viewModel.toggleLegendaFilter(it) },
            onResetFilters = { viewModel.resetLegendaFilters() },
            onDismiss = { showStatisticsSheet = false }
        )
    }
    if (showRegionSheet && readyState != null) {
        RegionFilterSheet(
            regionFilter = readyState.regionFilter,
            kabupatenList = readyState.kabupatenList,
            kecamatanList = readyState.kecamatanList,
            desaList = readyState.desaList,
            onSelectKabupaten = { viewModel.selectKabupaten(it) },
            onSelectKecamatan = { viewModel.selectKecamatan(it) },
            onSelectDesa = { viewModel.selectDesa(it) },
            onClearFilter = { viewModel.clearRegionFilter() },
            onDismiss = { showRegionSheet = false }
        )
    }
}

@Composable
private fun MapControlButton(onClick: () -> Unit, isActive: Boolean = false, content: @Composable () -> Unit) {
    val bg = if (isActive) Color(0xFF1A3050) else Color(0xFF182A45).copy(alpha = 0.94f)
    IconButton(onClick = onClick, modifier = Modifier.background(bg, RoundedCornerShape(12.dp)).size(48.dp)) { content() }
}
