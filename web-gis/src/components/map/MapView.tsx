"use client";

import { useEffect, useRef } from "react";
import { MapContainer, TileLayer, useMapEvents, useMap } from "react-leaflet";
import L from "leaflet";
import { useAppDispatch, useAppSelector } from "@/store/hooks";
import { setCenter, setZoom } from "@/store/slices/mapSlice";
import { setUserLocation } from "@/store/slices/mapSlice";
import { LayerManager } from "./LayerManager";
import { WMSFeatureInfo } from "./WMSFeatureInfo";
import { UserLocationMarker } from "./UserLocationMarker";
import { IdentifyMarker } from "./IdentifyMarker";
import { GeomanControl } from "./GeomanControl";
import { CoordinateDisplay } from "./CoordinateDisplay";
import { FlyToController } from "./FlyToController";
import "@/lib/leaflet";

const BASEMAPS: Record<string, { url: string; attribution: string }> = {
  voyager: {
    url: "https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png",
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>',
  },
  satellite: {
    url: "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
    attribution: "Tiles &copy; Esri &mdash; Source: Esri, i-cubed, USDA, USGS, AEX, GeoEye, Getmapping, Aerogrid, IGN, IGP, UPR-EBP, and the GIS User Community",
  },
  osm: {
    url: "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png",
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
  },
  dark: {
    url: "https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png",
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>',
  },
};

function MapEventHandler() {
  const dispatch = useAppDispatch();
  useMapEvents({
    moveend(e) {
      const { lat, lng } = e.target.getCenter();
      dispatch(setCenter([lat, lng]));
    },
    zoomend(e) {
      dispatch(setZoom(e.target.getZoom()));
    },
  });
  return null;
}

function MapRefCapture({ mapRef }: { mapRef: React.MutableRefObject<L.Map | null> }) {
  const map = useMap();
  useEffect(() => {
    mapRef.current = map;
  }, [map, mapRef]);
  return null;
}

function ZoomInIcon() {
  return (
    <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M12 4v16m8-8H4" />
    </svg>
  );
}

function ZoomOutIcon() {
  return (
    <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M20 12H4" />
    </svg>
  );
}

function LocationIcon() {
  return (
    <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8c-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4-1.79-4-4-4zm8.94 3A8.994 8.994 0 0013 3.06V1h-2v2.06A8.994 8.994 0 003.06 11H1v2h2.06A8.994 8.994 0 0011 20.94V23h2v-2.06A8.994 8.994 0 0020.94 13H23v-2h-2.06z" />
    </svg>
  );
}

function MapControls({ mapRef }: { mapRef: React.MutableRefObject<L.Map | null> }) {
  const dispatch = useAppDispatch();

  const handleLocate = () => {
    if (!navigator.geolocation) {
      alert("Geolocation is not supported by your browser");
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        const { latitude, longitude } = position.coords;
        dispatch(setUserLocation([latitude, longitude]));
        mapRef.current?.flyTo([latitude, longitude], 16, { duration: 1.5 });
      },
      (error) => {
        console.error("Error obtaining location:", error);
        alert("Unable to retrieve your location. Please check your permissions.");
      },
      { enableHighAccuracy: true }
    );
  };

  return (
    <div className="absolute top-4 left-4 z-[1000] flex flex-col gap-1">
      <button
        onClick={() => mapRef.current?.zoomIn()}
        title="Zoom in"
        className="w-10 h-10 bg-white shadow-md rounded-lg flex items-center justify-center text-gray-700 hover:bg-gray-50 hover:text-amber-600 transition-all border border-gray-100"
      >
        <ZoomInIcon />
      </button>
      <button
        onClick={() => mapRef.current?.zoomOut()}
        title="Zoom out"
        className="w-10 h-10 bg-white shadow-md rounded-lg flex items-center justify-center text-gray-700 hover:bg-gray-50 hover:text-amber-600 transition-all border border-gray-100"
      >
        <ZoomOutIcon />
      </button>
      <button
        onClick={handleLocate}
        title="Get my location"
        className="w-10 h-10 bg-white shadow-md rounded-lg flex items-center justify-center text-gray-700 hover:bg-gray-50 hover:text-amber-600 transition-all border border-gray-100 mt-1"
      >
        <LocationIcon />
      </button>
    </div>
  );
}

export function MapView() {
  const mapRef = useRef<L.Map | null>(null);
  const center = useAppSelector((s) => s.map.center);
  const zoom = useAppSelector((s) => s.map.zoom);
  const activeBasemapId = useAppSelector((s) => s.map.activeBasemapId);

  const basemap = BASEMAPS[activeBasemapId] || BASEMAPS.voyager;

  return (
    <div className="relative h-full w-full">
      <MapContainer
        center={center}
        zoom={zoom}
        zoomControl={false}
        className="h-full w-full z-0"
        style={{ height: "100%", width: "100%" }}
      >
        <TileLayer
          attribution={basemap.attribution}
          url={basemap.url}
          key={activeBasemapId} // Key force re-mount to ensure clean tile transition
          zIndex={0}
        />
        <MapEventHandler />
        <LayerManager />
        <WMSFeatureInfo />
        <UserLocationMarker />
        <IdentifyMarker />
        <GeomanControl />
        <CoordinateDisplay />
        <FlyToController />
        <MapRefCapture mapRef={mapRef} />
      </MapContainer>
      <MapControls mapRef={mapRef} />
    </div>
  );
}
