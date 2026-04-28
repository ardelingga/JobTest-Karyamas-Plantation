package com.gis.features.map.domain.model

data class GeoFeature(
    val layerName: String,
    val featureType: FeatureType,
    val properties: Map<String, String>,
    val geometryJson: String? = null
)

enum class FeatureType {
    POLYGON,
    POLYLINE,
    POINT
}
