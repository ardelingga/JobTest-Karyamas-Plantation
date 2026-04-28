package com.gis.features.map.presentation.utils

import org.maplibre.android.geometry.LatLng
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object GeometryUtils {

    private const val EARTH_RADIUS = 6378137.0 // WGS84 equatorial radius in meters

    fun haversineDistance(p1: LatLng, p2: LatLng): Double {
        val lat1 = Math.toRadians(p1.latitude)
        val lat2 = Math.toRadians(p2.latitude)
        val dLat = Math.toRadians(p2.latitude - p1.latitude)
        val dLng = Math.toRadians(p2.longitude - p1.longitude)

        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLng / 2).pow(2)
        val c = 2 * asin(sqrt(a))
        return EARTH_RADIUS * c
    }

    fun totalLength(points: List<LatLng>): Double {
        if (points.size < 2) return 0.0
        var total = 0.0
        for (i in 0 until points.size - 1) {
            total += haversineDistance(points[i], points[i + 1])
        }
        return total
    }

    // Spherical polygon area using the surveyor's formula adapted for geographic coords.
    // Accurate for areas up to several thousand km².
    fun polygonArea(points: List<LatLng>): Double {
        if (points.size < 3) return 0.0
        var area = 0.0
        val n = points.size
        for (i in 0 until n) {
            val j = (i + 1) % n
            val xi = Math.toRadians(points[i].longitude)
            val yi = Math.toRadians(points[i].latitude)
            val xj = Math.toRadians(points[j].longitude)
            val yj = Math.toRadians(points[j].latitude)
            area += (xj - xi) * (2 + sin(yi) + sin(yj))
        }
        return abs(area * EARTH_RADIUS * EARTH_RADIUS / 2.0)
    }

    fun polygonPerimeter(points: List<LatLng>): Double {
        if (points.size < 2) return 0.0
        var total = totalLength(points)
        // add closing segment
        total += haversineDistance(points.last(), points.first())
        return total
    }

    fun formatDistance(meters: Double): String {
        return when {
            meters < 1000 -> "%.1f m".format(meters)
            else -> "%.3f km".format(meters / 1000.0)
        }
    }

    fun formatArea(sqMeters: Double): String {
        val hectares = sqMeters / 10_000.0
        val sqKm = sqMeters / 1_000_000.0
        return when {
            hectares < 1.0 -> "%.0f m²".format(sqMeters)
            sqKm >= 1.0 -> "%.3f km²".format(sqKm)
            else -> "%.4f ha".format(hectares)
        }
    }
}
