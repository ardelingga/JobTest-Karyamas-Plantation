"use client";

import { Marker } from "react-leaflet";
import L from "leaflet";
import { useAppSelector } from "@/store/hooks";

// Custom Amber Pin icon
const createIdentifyIcon = () => {
  return L.divIcon({
    className: "identify-marker",
    html: `
      <div class="relative flex items-center justify-center">
        <!-- Pin shadow -->
        <div class="absolute bottom-0 w-3 h-1 bg-black/20 rounded-full blur-[1px]"></div>
        <!-- Pin body -->
        <div class="relative">
          <svg width="24" height="32" viewBox="0 0 24 32" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 0C5.37258 0 0 5.37258 0 12C0 21 12 32 12 32C12 32 24 21 24 12C24 5.37258 18.6274 0 12 0Z" fill="#f59e0b"/>
            <circle cx="12" cy="11.5" r="4.5" fill="white"/>
          </svg>
        </div>
      </div>
    `,
    iconSize: [24, 32],
    iconAnchor: [12, 32],
  });
};

export function IdentifyMarker() {
  const identifyCoordinate = useAppSelector((s) => s.map.identifyCoordinate);

  if (!identifyCoordinate) return null;

  return (
    <Marker 
      position={identifyCoordinate} 
      icon={createIdentifyIcon()} 
      zIndexOffset={1100} 
    />
  );
}
