"use client";

import { useEffect, useRef } from "react";
import { useMap } from "react-leaflet";
import L from "leaflet";
import { useAppSelector } from "@/store/hooks";
import type { BBox } from "@/store/slices/mapSlice";

/**
 * Headless Leaflet component (must live inside <MapContainer>).
 * Watches Redux flyTarget and animates the map to fit that bbox.
 * bbox is in GeoJSON order [minLng, minLat, maxLng, maxLat].
 */
export function FlyToController() {
  const map = useMap();
  const flyTarget = useAppSelector((s) => s.map.flyTarget);
  const prevRef = useRef<BBox | null>(null);

  useEffect(() => {
    if (!flyTarget) return;

    // Skip if bbox hasn't changed (strict array equality by value)
    if (
      prevRef.current &&
      prevRef.current.every((v, i) => v === flyTarget[i])
    ) return;

    prevRef.current = flyTarget;

    const [minLng, minLat, maxLng, maxLat] = flyTarget;
    const bounds = L.latLngBounds(
      [minLat, minLng],
      [maxLat, maxLng]
    );

    map.flyToBounds(bounds, { padding: [48, 48], maxZoom: 13, duration: 1.2 });
  }, [flyTarget, map]);

  return null;
}
