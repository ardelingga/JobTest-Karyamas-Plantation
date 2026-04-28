package com.gis.features.map.domain.model

import org.maplibre.android.geometry.LatLng
import java.util.UUID

data class DrawnFeature(
    val id: String = UUID.randomUUID().toString(),
    val mode: DrawingMode,
    val points: List<LatLng>,
    val label: String = ""
)
