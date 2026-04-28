package com.gis.features.map.presentation.components

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.gis.features.map.data.repository.MapRepositoryImpl.Companion.LAYER_POINT
import com.gis.features.map.data.repository.MapRepositoryImpl.Companion.LAYER_POLYGON
import com.gis.features.map.data.repository.MapRepositoryImpl.Companion.GEOSERVER_WORKSPACE
import com.gis.features.map.data.repository.MapRepositoryImpl.Companion.vectorTileUrl
import com.gis.features.map.domain.model.DrawingMode
import com.gis.features.map.domain.model.DrawnFeature
import com.gis.features.map.domain.model.RegionFilter
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.VectorSource
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import org.maplibre.android.style.expressions.Expression.*
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Color as AndroidColor
import java.net.URLEncoder

// Central Kalimantan plantation area (sama dengan web GIS)
private val DEFAULT_CENTER = LatLng(-1.470, 113.878)
private const val DEFAULT_ZOOM = 14.0

private const val COLOR_NAVY = "#1A2B4A"
private const val COLOR_ORANGE = "#F5A623"
private const val COLOR_HIGHLIGHT = "#00FFFF"
private const val COLOR_DRAW_ACTIVE = "#00C853"
private const val COLOR_DRAW_FILL = "#00C853"
private const val COLOR_SAVED_POLYGON = "#4CAF50"
private const val COLOR_SAVED_LINE = "#FF9800"
private const val COLOR_SAVED_MARKER = "#F44336"
private const val COLOR_VERTEX = "#FFFFFF"
private const val EMPTY_GEOJSON = """{"type":"FeatureCollection","features":[]}"""
private const val GEOSERVER_WMS_BASE = "https://geoserver.ardelingga.site/geoserver/wms"

private const val SRC_DRAW_GEOMETRY = "drawing_geometry_source"
private const val SRC_DRAW_VERTICES = "drawing_vertices_source"
private const val SRC_SAVED = "saved_drawings_source"
private const val LYR_DRAW_FILL = "drawing_fill_layer"
private const val LYR_DRAW_LINE = "drawing_line_layer"
private const val LYR_DRAW_VERTICES = "drawing_vertices_layer"
private const val LYR_DRAW_FIRST_VERTEX = "drawing_first_vertex_layer"
private const val LYR_SAVED_POLYGON_FILL = "saved_polygon_fill_layer"
private const val LYR_SAVED_POLYGON_LINE = "saved_polygon_line_layer"
private const val LYR_SAVED_LINE = "saved_line_layer"
private const val LYR_SAVED_MARKER = "saved_marker_layer"

private fun createRasterStyleJson(tileUrl: String): String = """
{
  "version": 8,
  "sources": {
    "raster-source": {
      "type": "raster",
      "tiles": ["$tileUrl"],
      "tileSize": 256,
      "attribution": "© Contributors"
    }
  },
  "layers": [
    {
      "id": "raster-layer",
      "type": "raster",
      "source": "raster-source",
      "minzoom": 0,
      "maxzoom": 20
    }
  ]
}
""".trimIndent()

private fun buildPolygonCqlFilter(regionFilter: RegionFilter): String? {
    val parts = mutableListOf<String>()
    regionFilter.kabupaten?.let { parts.add("wadmkk='$it'") }
    regionFilter.kecamatan?.let { parts.add("wadmkc='$it'") }
    regionFilter.desa?.let { parts.add("wadmkd='$it'") }
    val filter = if (parts.isEmpty()) null else parts.joinToString(" AND ")
    Log.d("MapLibreView", "Polygon CQL Filter: $filter")
    return filter
}

private fun buildPointCqlFilter(regionFilter: RegionFilter, legendaFilters: Set<String>): String? {
    val parts = mutableListOf<String>()
    regionFilter.kabupaten?.let { parts.add("wadmkk='$it'") }
    regionFilter.kecamatan?.let { parts.add("wadmkc='$it'") }
    regionFilter.desa?.let { parts.add("wadmkd='$it'") }
    if (legendaFilters.isNotEmpty()) {
        parts.add("legenda IN (${legendaFilters.joinToString(",") { "'$it'" }})")
    }
    val filter = if (parts.isEmpty()) null else parts.joinToString(" AND ")
    Log.d("MapLibreView", "Point CQL Filter: $filter (legendaFilters: ${legendaFilters.joinToString(",")})")
    return filter
}

/**
 * Build MapLibre expression filter untuk vector tiles (client-side filtering).
 * Expression menggunakan format: ["all", ["==", ["get", "property"], "value"], ...]
 */
private fun buildVectorLayerFilter(regionFilter: RegionFilter, legendaFilters: Set<String>, includeLegenada: Boolean): org.maplibre.android.style.expressions.Expression? {
    val filters = mutableListOf<org.maplibre.android.style.expressions.Expression>()

    // Region filters
    regionFilter.kabupaten?.let {
        filters.add(eq(get("wadmkk"), literal(it)))
    }
    regionFilter.kecamatan?.let {
        filters.add(eq(get("wadmkc"), literal(it)))
    }
    regionFilter.desa?.let {
        filters.add(eq(get("wadmkd"), literal(it)))
    }

    // Legenda filter (hanya untuk point layer)
    if (includeLegenada && legendaFilters.isNotEmpty()) {
        val legendaExpression = match(
            get("legenda"),
            *legendaFilters.flatMap { listOf(literal(it), literal(true)) }.toTypedArray(),
            literal(false)
        )
        filters.add(legendaExpression)
    }

    if (filters.isEmpty()) {
        Log.d("MapLibreView", "No vector filter applied (all features visible)")
        return null
    }

    val expression = all(*filters.toTypedArray())
    Log.d("MapLibreView", "Vector filter expression: $expression")
    return expression
}

@Composable
fun MapLibreView(
    modifier: Modifier = Modifier,
    selectedBasemap: com.gis.features.map.domain.model.BasemapOption = com.gis.features.map.domain.model.BasemapOption.DEFAULT,
    visibleLayers: Set<String> = emptySet(),
    legendaFilters: Set<String> = emptySet(),
    regionFilter: RegionFilter = RegionFilter(),
    selectedFeature: com.gis.features.map.domain.model.GeoFeature? = null,
    tapLocation: LatLng? = null,
    drawingMode: DrawingMode = DrawingMode.IDLE,
    drawingPoints: List<LatLng> = emptyList(),
    drawnFeatures: List<DrawnFeature> = emptyList(),
    onMapReady: () -> Unit = {},
    onMapInstance: (MapLibreMap) -> Unit = {},
    onFeatureSelected: (com.gis.features.map.domain.model.GeoFeature, LatLng) -> Unit,
    onMapClick: (LatLng) -> Unit = {},
    onDrawingPointAdded: (LatLng) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var mapInstance by remember { mutableStateOf<MapLibreMap?>(null) }

    val latestDrawingMode = rememberUpdatedState(drawingMode)
    val latestOnDrawingPointAdded = rememberUpdatedState(onDrawingPointAdded)
    val latestOnFeatureSelected = rememberUpdatedState(onFeatureSelected)
    val latestOnMapClick = rememberUpdatedState(onMapClick)
    val latestLegendaFilters = rememberUpdatedState(legendaFilters)
    val latestRegionFilter = rememberUpdatedState(regionFilter)

    MapLibre.getInstance(context)
    val mapView = remember { MapView(context).apply { onCreate(null) } }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var currentStyleUrl by remember { mutableStateOf("") }

    fun applyBasemapStyle(map: MapLibreMap, option: com.gis.features.map.domain.model.BasemapOption) {
        if (currentStyleUrl == option.url && map.style?.isFullyLoaded == true) return
        currentStyleUrl = option.url
        val builder = if (option.type == com.gis.features.map.domain.model.BasemapType.VECTOR) {
            Style.Builder().fromUri(option.url)
        } else {
            Style.Builder().fromJson(createRasterStyleJson(option.url))
        }
        map.setStyle(builder) { style ->
            addGeoServerLayers(style)
            val rf = latestRegionFilter.value
            val lf = latestLegendaFilters.value
            rebuildWmsLayers(style, rf, lf)
            applyVectorLayerFilters(style, rf, lf) // Apply vector filters saat initial load
            ensureDrawingLayers(style)
            updateAllLayersVisibility(map, visibleLayers, selectedFeature, tapLocation)
        }
    }

    LaunchedEffect(selectedBasemap, mapInstance) {
        val map = mapInstance ?: return@LaunchedEffect
        applyBasemapStyle(map, selectedBasemap)
    }

    LaunchedEffect(visibleLayers, selectedFeature, tapLocation, mapInstance) {
        val map = mapInstance ?: return@LaunchedEffect
        updateAllLayersVisibility(map, visibleLayers, selectedFeature, tapLocation)
    }

    // Rebuild WMS layers AND apply vector filters when legenda/region filters change
    LaunchedEffect(legendaFilters, regionFilter, mapInstance) {
        val map = mapInstance ?: return@LaunchedEffect
        map.getStyle { style ->
            if (!style.isFullyLoaded) return@getStyle
            // Rebuild WMS raster layers dengan CQL filter (server-side)
            rebuildWmsLayers(style, regionFilter, legendaFilters)
            // Apply filter expression ke vector tile layers (client-side)
            applyVectorLayerFilters(style, regionFilter, legendaFilters)
        }
    }

    LaunchedEffect(drawingPoints, drawingMode, mapInstance) {
        val map = mapInstance ?: return@LaunchedEffect
        map.getStyle { style ->
            ensureDrawingLayers(style)
            updateDrawingPreview(style, drawingPoints, drawingMode)
        }
    }

    LaunchedEffect(drawnFeatures, mapInstance) {
        val map = mapInstance ?: return@LaunchedEffect
        map.getStyle { style ->
            ensureDrawingLayers(style)
            updateSavedDrawings(style, drawnFeatures)
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.getMapAsync { map: MapLibreMap ->
                if (mapInstance == null) {
                    mapInstance = map
                    onMapInstance(map)
                    map.moveCamera(
                        CameraUpdateFactory.newCameraPosition(
                            CameraPosition.Builder().target(DEFAULT_CENTER).zoom(DEFAULT_ZOOM).build()
                        )
                    )
                    applyBasemapStyle(map, selectedBasemap)
                    onMapReady()

                    map.addOnMapClickListener { latLng: LatLng ->
                        if (latestDrawingMode.value != DrawingMode.IDLE) {
                            latestOnDrawingPointAdded.value(latLng)
                            return@addOnMapClickListener true
                        }
                        val screenPoint = map.projection.toScreenLocation(latLng)
                        val priorityLayers = listOf(
                            LAYER_POINT to "${LAYER_POINT}_layer",
                            LAYER_POLYGON to "${LAYER_POLYGON}_layer"
                        )
                        var foundFeature: Feature? = null
                        var foundLayerName = ""
                        for ((name, id) in priorityLayers) {
                            val results = map.queryRenderedFeatures(screenPoint, id)
                            if (results.isNotEmpty()) {
                                foundFeature = results.first()
                                foundLayerName = name
                                break
                            }
                        }
                        if (foundFeature != null) {
                            val featureType = when (foundLayerName) {
                                LAYER_POLYGON -> com.gis.features.map.domain.model.FeatureType.POLYGON
                                else -> com.gis.features.map.domain.model.FeatureType.POINT
                            }
                            val attrs = mutableMapOf<String, String>()
                            foundFeature.properties()?.entrySet()?.forEach { entry ->
                                attrs[entry.key] = entry.value.toString().replace("\"", "")
                            }
                            latestOnFeatureSelected.value(
                                com.gis.features.map.domain.model.GeoFeature(
                                    layerName = foundLayerName,
                                    featureType = featureType,
                                    properties = attrs,
                                    geometryJson = foundFeature.toJson()
                                ),
                                latLng
                            )
                        } else {
                            latestOnMapClick.value(latLng)
                        }
                        true
                    }
                }
            }
        }
    )
}

// ─── WMS layer rebuild with CQL filters ──────────────────────────────────────

private fun rebuildWmsLayers(style: Style, regionFilter: RegionFilter, legendaFilters: Set<String>) {
    if (!style.isFullyLoaded) return

    Log.d("MapLibreView", "Rebuilding WMS layers with filters - Region: ${regionFilter}, Legenda: ${legendaFilters.joinToString(",")}")

    // Rebuild polygon WMS (desa_kalimantan) with region CQL filter
    style.getLayer("${LAYER_POLYGON}_raster_layer")?.let {
        Log.d("MapLibreView", "Removing existing polygon raster layer")
        style.removeLayer(it)
    }
    (style.getSource("${LAYER_POLYGON}_raster_source") as? RasterSource)?.let {
        Log.d("MapLibreView", "Removing existing polygon raster source")
        style.removeSource(it)
    }
    addRasterWmsLayer(style, LAYER_POLYGON, buildPolygonCqlFilter(regionFilter))

    // Rebuild point WMS (random_point) with region + legenda CQL filter
    style.getLayer("${LAYER_POINT}_raster_layer")?.let {
        Log.d("MapLibreView", "Removing existing point raster layer")
        style.removeLayer(it)
    }
    (style.getSource("${LAYER_POINT}_raster_source") as? RasterSource)?.let {
        Log.d("MapLibreView", "Removing existing point raster source")
        style.removeSource(it)
    }
    addRasterWmsLayer(style, LAYER_POINT, buildPointCqlFilter(regionFilter, legendaFilters))

    Log.d("MapLibreView", "WMS layers rebuilt successfully")
}

// ─── Vector layer client-side filtering ──────────────────────────────────────

/**
 * Apply client-side filter expressions ke vector tile layers.
 * Ini akan hide/show features berdasarkan filter tanpa perlu re-fetch tiles.
 */
private fun applyVectorLayerFilters(style: Style, regionFilter: RegionFilter, legendaFilters: Set<String>) {
    if (!style.isFullyLoaded) return

    Log.d("MapLibreView", "Applying vector layer filters - Region: ${regionFilter}, Legenda: ${legendaFilters.joinToString(",")}")

    // Apply filter ke polygon vector layer
    style.getLayer("${LAYER_POLYGON}_layer")?.let { layer ->
        val filter = buildVectorLayerFilter(regionFilter, legendaFilters, includeLegenada = false)
        when (layer) {
            is FillLayer -> {
                // Filter with literal(true) to show all features jika tidak ada filter
                val finalFilter = filter ?: literal(true)
                layer.setFilter(finalFilter)
                if (filter != null) {
                    Log.d("MapLibreView", "Polygon vector layer filter applied")
                } else {
                    Log.d("MapLibreView", "Polygon vector layer filter cleared (show all)")
                }
            }
        }
    }

    // Apply filter ke point vector layer (with legenda filter)
    style.getLayer("${LAYER_POINT}_layer")?.let { layer ->
        val filter = buildVectorLayerFilter(regionFilter, legendaFilters, includeLegenada = true)
        when (layer) {
            is CircleLayer -> {
                // Filter with literal(true) to show all features jika tidak ada filter
                val finalFilter = filter ?: literal(true)
                layer.setFilter(finalFilter)
                if (filter != null) {
                    Log.d("MapLibreView", "Point vector layer filter applied")
                } else {
                    Log.d("MapLibreView", "Point vector layer filter cleared (show all)")
                }
            }
        }
    }

    Log.d("MapLibreView", "Vector layer filters applied successfully")
}

// ─── Drawing Layer Management ─────────────────────────────────────────────────

private fun ensureDrawingLayers(style: Style) {
    if (!style.isFullyLoaded) return
    if (style.getSource(SRC_DRAW_GEOMETRY) == null) style.addSource(GeoJsonSource(SRC_DRAW_GEOMETRY, EMPTY_GEOJSON))
    if (style.getSource(SRC_DRAW_VERTICES) == null) style.addSource(GeoJsonSource(SRC_DRAW_VERTICES, EMPTY_GEOJSON))
    if (style.getSource(SRC_SAVED) == null) style.addSource(GeoJsonSource(SRC_SAVED, EMPTY_GEOJSON))

    if (style.getLayer(LYR_SAVED_POLYGON_FILL) == null) style.addLayer(FillLayer(LYR_SAVED_POLYGON_FILL, SRC_SAVED).withProperties(fillColor(COLOR_SAVED_POLYGON), fillOpacity(0.25f)).withFilter(eq(geometryType(), "Polygon")))
    if (style.getLayer(LYR_SAVED_POLYGON_LINE) == null) style.addLayer(LineLayer(LYR_SAVED_POLYGON_LINE, SRC_SAVED).withProperties(lineColor(COLOR_SAVED_POLYGON), lineWidth(2.5f), lineJoin("round")).withFilter(any(eq(geometryType(), "Polygon"), eq(geometryType(), "LineString"))))
    if (style.getLayer(LYR_SAVED_LINE) == null) style.addLayer(LineLayer(LYR_SAVED_LINE, SRC_SAVED).withProperties(lineColor(COLOR_SAVED_LINE), lineWidth(3f), lineJoin("round"), lineCap("round")).withFilter(eq(geometryType(), "LineString")))
    if (style.getLayer(LYR_SAVED_MARKER) == null) style.addLayer(CircleLayer(LYR_SAVED_MARKER, SRC_SAVED).withProperties(circleColor(COLOR_SAVED_MARKER), circleRadius(8f), circleStrokeColor(COLOR_VERTEX), circleStrokeWidth(2.5f)).withFilter(eq(geometryType(), "Point")))
    if (style.getLayer(LYR_DRAW_FILL) == null) style.addLayer(FillLayer(LYR_DRAW_FILL, SRC_DRAW_GEOMETRY).withProperties(fillColor(COLOR_DRAW_FILL), fillOpacity(0.2f)))
    if (style.getLayer(LYR_DRAW_LINE) == null) style.addLayer(LineLayer(LYR_DRAW_LINE, SRC_DRAW_GEOMETRY).withProperties(lineColor(COLOR_DRAW_ACTIVE), lineWidth(3f), lineJoin("round"), lineCap("round")))
    if (style.getLayer(LYR_DRAW_VERTICES) == null) style.addLayer(CircleLayer(LYR_DRAW_VERTICES, SRC_DRAW_VERTICES).withProperties(circleColor(COLOR_DRAW_ACTIVE), circleRadius(7f), circleStrokeColor(COLOR_VERTEX), circleStrokeWidth(2f)))
    if (style.getLayer(LYR_DRAW_FIRST_VERTEX) == null) style.addLayer(CircleLayer(LYR_DRAW_FIRST_VERTEX, SRC_DRAW_VERTICES).withProperties(circleColor(COLOR_VERTEX), circleRadius(9f), circleStrokeColor(COLOR_DRAW_ACTIVE), circleStrokeWidth(3f)).withFilter(eq(get("first"), true)))
}

private fun updateDrawingPreview(style: Style, points: List<LatLng>, mode: DrawingMode) {
    val vertexFeatures = points.mapIndexed { index, latLng ->
        Feature.fromGeometry(Point.fromLngLat(latLng.longitude, latLng.latitude)).apply { addBooleanProperty("first", index == 0) }
    }
    (style.getSource(SRC_DRAW_VERTICES) as? GeoJsonSource)?.setGeoJson(FeatureCollection.fromFeatures(vertexFeatures).toJson())
    val geometryJson = when {
        mode == DrawingMode.POLYGON && points.size >= 3 -> {
            val coords = points.map { Point.fromLngLat(it.longitude, it.latitude) }
            FeatureCollection.fromFeature(Feature.fromGeometry(Polygon.fromLngLats(listOf(coords + coords.first())))).toJson()
        }
        (mode == DrawingMode.POLYGON || mode == DrawingMode.POLYLINE) && points.size >= 2 -> {
            FeatureCollection.fromFeature(Feature.fromGeometry(LineString.fromLngLats(points.map { Point.fromLngLat(it.longitude, it.latitude) }))).toJson()
        }
        else -> EMPTY_GEOJSON
    }
    (style.getSource(SRC_DRAW_GEOMETRY) as? GeoJsonSource)?.setGeoJson(geometryJson)
}

private fun updateSavedDrawings(style: Style, features: List<DrawnFeature>) {
    val geoFeatures = features.mapNotNull { drawn ->
        when (drawn.mode) {
            DrawingMode.POLYGON -> {
                if (drawn.points.size < 3) return@mapNotNull null
                val coords = drawn.points.map { Point.fromLngLat(it.longitude, it.latitude) }
                Feature.fromGeometry(Polygon.fromLngLats(listOf(coords + coords.first()))).apply { addStringProperty("id", drawn.id) }
            }
            DrawingMode.POLYLINE -> {
                if (drawn.points.size < 2) return@mapNotNull null
                Feature.fromGeometry(LineString.fromLngLats(drawn.points.map { Point.fromLngLat(it.longitude, it.latitude) })).apply { addStringProperty("id", drawn.id) }
            }
            DrawingMode.MARKER -> {
                val p = drawn.points.firstOrNull() ?: return@mapNotNull null
                Feature.fromGeometry(Point.fromLngLat(p.longitude, p.latitude)).apply { addStringProperty("id", drawn.id) }
            }
            DrawingMode.IDLE -> null
        }
    }
    (style.getSource(SRC_SAVED) as? GeoJsonSource)?.setGeoJson(FeatureCollection.fromFeatures(geoFeatures).toJson())
}

// ─── GeoServer Layers ─────────────────────────────────────────────────────────

private fun addGeoServerLayers(style: Style) {
    if (!style.isFullyLoaded) return
    addVectorLayer(style, LAYER_POLYGON, vectorTileUrl(LAYER_POLYGON), "fill")
    addVectorLayer(style, LAYER_POINT, vectorTileUrl(LAYER_POINT), "circle")
    addRasterWmsLayer(style, LAYER_POLYGON)
    addRasterWmsLayer(style, LAYER_POINT)
}

private fun updateAllLayersVisibility(map: MapLibreMap?, visibleLayers: Set<String>, selectedFeature: com.gis.features.map.domain.model.GeoFeature?, tapLocation: LatLng?) {
    if (map == null) return
    map.getStyle { style ->
        if (style.getImage("pin-icon") == null) style.addImage("pin-icon", createPinBitmap())
        addGeoServerLayers(style)
        ensureDrawingLayers(style)
        val datasets = listOf(LAYER_POLYGON, LAYER_POINT)
        datasets.forEach { id ->
            val vectorVisible = visibleLayers.contains(id)
            val rasterVisible = visibleLayers.contains("${id}_raster")

            // Vector layer: hanya visible jika vectorVisible TRUE dan rasterVisible FALSE
            // Ini memastikan vector layer tidak overlap dengan WMS raster yang di-filter
            style.getLayer("${id}_layer")?.let { layer ->
                val shouldShowVector = vectorVisible && !rasterVisible
                layer.setProperties(
                    visibility(
                        if (shouldShowVector) org.maplibre.android.style.layers.Property.VISIBLE
                        else org.maplibre.android.style.layers.Property.NONE
                    )
                )
                val opacity = if (shouldShowVector) 1.0f else 0.0f
                when (layer) {
                    is FillLayer -> layer.setProperties(fillOpacity(opacity))
                    is LineLayer -> layer.setProperties(lineOpacity(opacity))
                    is CircleLayer -> layer.setProperties(circleOpacity(opacity))
                }
                Log.d("MapLibreView", "Vector layer $id visibility: ${if (shouldShowVector) "VISIBLE" else "NONE"}, opacity: $opacity")
            }

            // Raster layer: visible jika rasterVisible TRUE
            style.getLayer("${id}_raster_layer")?.let { layer ->
                layer.setProperties(
                    visibility(if (rasterVisible) org.maplibre.android.style.layers.Property.VISIBLE else org.maplibre.android.style.layers.Property.NONE)
                )
                Log.d("MapLibreView", "Raster layer ${id}_raster visibility: ${if (rasterVisible) "VISIBLE" else "NONE"}")
            }
        }
        updateHighlight(style, selectedFeature)
        updatePin(style, tapLocation)
    }
}

private fun addVectorLayer(style: Style, layerId: String, tileUrl: String, layerType: String) {
    val sourceId = "${layerId}_source"
    val fullLayerId = "${layerId}_layer"
    if (style.getSource(sourceId) == null) {
        style.addSource(VectorSource(sourceId, TileSet("2.2.0", tileUrl).apply { scheme = "tms" }))
    }
    if (style.getLayer(fullLayerId) != null) return
    when (layerType) {
        "fill" -> style.addLayer(FillLayer(fullLayerId, sourceId).withSourceLayer(layerId).withProperties(fillColor("#999999"), fillOpacity(0.3f), fillOutlineColor("#CCCCCC")))
        "line" -> style.addLayer(LineLayer(fullLayerId, sourceId).withSourceLayer(layerId).withProperties(lineColor(COLOR_ORANGE), lineWidth(2.5f), lineJoin("round"), lineCap("round")))
        "circle" -> {
            // Data-driven color based on "legenda" property
            val colorExpression = match(
                get("legenda"),
                literal("Perkebunan"), literal("#F59E0B"),
                literal("Hutan Lahan Kering Primer"), literal("#15803D"),
                literal("Hutan Lahan Kering Sekunder"), literal("#22C55E"),
                literal("Hutan Rawa Primer"), literal("#0E7490"),
                literal("Hutan Rawa Sekunder"), literal("#06B6D4"),
                literal("Hutan Mangrove Primer"), literal("#1D4ED8"),
                literal("Hutan Mangrove Sekunder"), literal("#3B82F6"),
                literal("Hutan Tanaman"), literal("#4ADE80"),
                literal("Belukar"), literal("#84CC16"),
                literal("Belukar Rawa"), literal("#A3E635"),
                literal("Pertanian Lahan Kering"), literal("#FB923C"),
                literal("Pertanian Lahan Kering Campur"), literal("#F97316"),
                literal("Sawah"), literal("#34D399"),
                literal("Tambak"), literal("#2DD4BF"),
                literal("Transmigrasi"), literal("#E879F9"),
                literal("Pemukiman"), literal("#F43F5E"),
                literal("Tanah Terbuka"), literal("#D1D5DB"),
                literal("Pertambangan"), literal("#78716C"),
                literal("Bandara / Pelabuhan"), literal("#A78BFA"),
                literal("Tubuh Air"), literal("#38BDF8"),
                literal("Rawa"), literal("#67E8F9"),
                literal("#F5A623") // fallback orange
            )
            style.addLayer(
                CircleLayer(fullLayerId, sourceId)
                    .withSourceLayer(layerId)
                    .withProperties(circleColor(colorExpression), circleRadius(6f))
            )
        }
    }
}

private fun addRasterWmsLayer(style: Style, layerId: String, cqlFilter: String? = null) {
    val sourceId = "${layerId}_raster_source"
    val fullLayerId = "${layerId}_raster_layer"
    if (style.getSource(sourceId) == null) {
        var wmsUrl = "$GEOSERVER_WMS_BASE?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap" +
                "&LAYERS=$GEOSERVER_WORKSPACE:$layerId&STYLES=&FORMAT=image/png" +
                "&TRANSPARENT=true&HEIGHT=256&WIDTH=256&SRS=EPSG:3857&BBOX={bbox-epsg-3857}"
        if (cqlFilter != null) {
            wmsUrl += "&CQL_FILTER=${URLEncoder.encode(cqlFilter, "UTF-8")}"
            Log.d("MapLibreView", "WMS URL for $layerId with filter: $wmsUrl")
        } else {
            Log.d("MapLibreView", "WMS URL for $layerId without filter: $wmsUrl")
        }
        style.addSource(RasterSource(sourceId, TileSet("2.2.0", wmsUrl), 256))
    }
    if (style.getLayer(fullLayerId) == null) {
        style.addLayer(RasterLayer(fullLayerId, sourceId).withProperties(rasterOpacity(0.85f)))
    }
}

// ─── Highlight & Pin ──────────────────────────────────────────────────────────

private fun updateHighlight(style: Style, selectedFeature: com.gis.features.map.domain.model.GeoFeature?) {
    val srcId = "selection_source"; val fillId = "selection_fill"; val outlineId = "selection_outline"; val circleId = "selection_circle"
    var src = style.getSource(srcId) as? GeoJsonSource
    if (src == null) { src = GeoJsonSource(srcId); style.addSource(src) }
    if (selectedFeature?.geometryJson != null) {
        try { src.setGeoJson(selectedFeature.geometryJson) } catch (_: Exception) { src.setGeoJson(EMPTY_GEOJSON) }
    } else src.setGeoJson(EMPTY_GEOJSON)
    style.getLayer(fillId)?.let { style.removeLayer(it) }
    style.getLayer(outlineId)?.let { style.removeLayer(it) }
    style.getLayer(circleId)?.let { style.removeLayer(it) }
    if (selectedFeature != null) {
        style.addLayer(FillLayer(fillId, srcId).withProperties(fillColor(COLOR_HIGHLIGHT), fillOpacity(0.35f)).withFilter(any(eq(geometryType(), "Polygon"), eq(geometryType(), "MultiPolygon"))))
        style.addLayer(LineLayer(outlineId, srcId).withProperties(lineColor(COLOR_HIGHLIGHT), lineWidth(5.5f), lineJoin("round")).withFilter(any(eq(geometryType(), "Polygon"), eq(geometryType(), "MultiPolygon"), eq(geometryType(), "LineString"), eq(geometryType(), "MultiLineString"))))
        style.addLayer(CircleLayer(circleId, srcId).withProperties(circleColor(COLOR_HIGHLIGHT), circleRadius(12f), circleStrokeColor("#FFFFFF"), circleStrokeWidth(3f)).withFilter(eq(geometryType(), "Point")))
    }
}

private fun updatePin(style: Style, location: LatLng?) {
    val srcId = "pin_source"; val symbolId = "pin_symbol_layer"; val circleId = "pin_circle_layer"
    var src = style.getSource(srcId) as? GeoJsonSource
    if (src == null) { src = GeoJsonSource(srcId); style.addSource(src) }
    if (location == null) {
        src.setGeoJson(EMPTY_GEOJSON)
        style.getLayer(circleId)?.setProperties(visibility(org.maplibre.android.style.layers.Property.NONE))
        style.getLayer(symbolId)?.setProperties(visibility(org.maplibre.android.style.layers.Property.NONE))
        return
    }
    src.setGeoJson(FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(location.longitude, location.latitude))))
    style.getLayer(circleId)?.let { style.removeLayer(it) }
    style.getLayer(symbolId)?.let { style.removeLayer(it) }
    style.addLayer(CircleLayer(circleId, srcId).withProperties(circleColor("#182A45"), circleRadius(8f), circleStrokeColor("#FFFFFF"), circleStrokeWidth(2f), circleOpacity(0.9f)))
    if (style.getImage("pin-icon") == null) style.addImage("pin-icon", createPinBitmap())
    style.addLayer(SymbolLayer(symbolId, srcId).withProperties(iconImage("pin-icon"), iconAllowOverlap(true), iconIgnorePlacement(true), iconAnchor(org.maplibre.android.style.layers.Property.ICON_ANCHOR_BOTTOM), iconSize(1.0f)))
}

private fun createPinBitmap(): Bitmap {
    // Material icon "Place" dimensions scaled for map marker
    val size = 96
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Scale factor to fit 24dp icon into 96px bitmap
    val scale = size / 24f
    val offsetX = size / 2f - 12f * scale
    val offsetY = 4f

    // Material Icons "Place" path data: M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z
    val pinPath = Path()

    // Outer pin shape
    pinPath.moveTo(12f * scale + offsetX, 2f * scale + offsetY)
    pinPath.cubicTo(8.13f * scale + offsetX, 2f * scale + offsetY, 5f * scale + offsetX, 5.13f * scale + offsetY, 5f * scale + offsetX, 9f * scale + offsetY)
    pinPath.cubicTo(5f * scale + offsetX, 14.25f * scale + offsetY, 12f * scale + offsetX, 22f * scale + offsetY, 12f * scale + offsetX, 22f * scale + offsetY)
    pinPath.cubicTo(12f * scale + offsetX, 22f * scale + offsetY, 19f * scale + offsetX, 14.25f * scale + offsetY, 19f * scale + offsetX, 9f * scale + offsetY)
    pinPath.cubicTo(19f * scale + offsetX, 5.13f * scale + offsetY, 15.87f * scale + offsetX, 2f * scale + offsetY, 12f * scale + offsetX, 2f * scale + offsetY)
    pinPath.close()

    // Shadow
    paint.color = AndroidColor.parseColor("#40000000")
    paint.style = Paint.Style.FILL
    canvas.save()
    canvas.translate(2f, 4f)
    canvas.drawPath(pinPath, paint)
    canvas.restore()

    // Main pin - Orange/Amber color (highly visible)
    paint.color = AndroidColor.parseColor("#F5A623")
    canvas.drawPath(pinPath, paint)

    // Inner circle (white)
    val innerCircle = Path()
    val cx = 12f * scale + offsetX
    val cy = 9f * scale + offsetY
    val radius = 2.5f * scale
    innerCircle.addCircle(cx, cy, radius, Path.Direction.CW)
    paint.color = AndroidColor.WHITE
    canvas.drawPath(innerCircle, paint)

    return bitmap
}
