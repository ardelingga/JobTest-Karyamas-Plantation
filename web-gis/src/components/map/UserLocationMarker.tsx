"use client";

import { useEffect } from "react";
import { Marker, useMap } from "react-leaflet";
import L from "leaflet";
import { useAppSelector } from "@/store/hooks";

// Custom Blue Dot icon with pulse effect
const createUserLocationIcon = () => {
  return L.divIcon({
    className: "user-location-marker",
    html: `
      <div class="relative flex items-center justify-center">
        <div class="absolute w-6 h-6 bg-blue-500 rounded-full opacity-40 animate-ping"></div>
        <div class="relative w-4 h-4 bg-blue-600 rounded-full border-2 border-white shadow-md"></div>
      </div>
    `,
    iconSize: [24, 24],
    iconAnchor: [12, 12],
  });
};

export function UserLocationMarker() {
  const userLocation = useAppSelector((s) => s.map.userLocation);
  const map = useMap();

  useEffect(() => {
    if (userLocation) {
      // Small style injection for the custom marker if needed, 
      // but Tailwind classes like animate-ping should work if configured.
      // If not, we can use a standard CSS pulse.
    }
  }, [userLocation]);

  if (!userLocation) return null;

  return (
    <Marker 
      position={userLocation} 
      icon={createUserLocationIcon()} 
      zIndexOffset={1000} 
    />
  );
}
