"use client";

import { useEffect } from "react";
import { useAppDispatch } from "@/store/hooks";
import { addLayer } from "@/store/slices/mapSlice";
import { defaultLayers } from "@/data/sampleLayers";
import { MapView } from "./MapView";

/**
 * MapProvider is responsible for:
 * 1. Seeding the Redux store with the default GeoJSON layers on mount
 * 2. Rendering the MapView (client-only, no SSR)
 */
export function MapProvider() {
  const dispatch = useAppDispatch();

  useEffect(() => {
    defaultLayers.forEach((layer) => dispatch(addLayer(layer)));
  }, [dispatch]);

  return (
    <div className="h-full w-full relative">
      <MapView />
    </div>
  );
}
