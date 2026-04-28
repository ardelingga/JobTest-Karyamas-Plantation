"use client";

import { useEffect } from "react";
import { useMap } from "react-leaflet";
import "@geoman-io/leaflet-geoman-free";
import "@geoman-io/leaflet-geoman-free/dist/leaflet-geoman.css";
import L from "leaflet";

export function GeomanControl() {
  const map = useMap();

  useEffect(() => {
    if (!map) return;

    // Add Geoman controls
    map.pm.addControls({
      position: "topright",
      drawMarker: true,
      drawPolyline: true,
      drawRectangle: true,
      drawPolygon: true,
      drawCircle: false,
      drawCircleMarker: false,
      editMode: true,
      dragMode: true,
      cutPolygon: true,
      removalMode: true,
    });

    // Language and measurements
    map.pm.setLang("id"); // Set to Indonesian

    // Enable measurements globally
    map.pm.setGlobalOptions({
      measurements: {
        showTooltip: true,
        // Using Metric as base, we will handle Hectares for polygons
      },
    });

    // Custom measurement formatting for Area (Hectares)
    map.on("pm:create", (e) => {
      const layer = e.layer;
      if (layer instanceof L.Polygon) {
        // We can add custom tooltips for Hectares if needed, 
        // Geoman shows meters squared by default for smaller areas
      }
    });

    return () => {
      map.pm.removeControls();
    };
  }, [map]);

  return null;
}
