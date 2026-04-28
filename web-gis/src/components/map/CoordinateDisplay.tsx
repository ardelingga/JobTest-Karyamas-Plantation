"use client";

import { useMapEvents } from "react-leaflet";
import { useAppDispatch, useAppSelector } from "@/store/hooks";
import { setMouseCoordinate } from "@/store/slices/mapSlice";

export function CoordinateDisplay() {
  const dispatch = useAppDispatch();
  const coords = useAppSelector((s) => s.map.mouseCoordinate);

  useMapEvents({
    mousemove: (e) => {
      dispatch(setMouseCoordinate([e.latlng.lat, e.latlng.lng]));
    },
    mouseout: () => {
      dispatch(setMouseCoordinate(null));
    },
  });

  if (!coords) return null;

  return (
    <div className="absolute bottom-6 left-6 z-[1000] pointer-events-none hidden md:block">
      <div className="bg-white/90 backdrop-blur-sm px-3 py-1.5 rounded-lg shadow-sm border border-gray-200 flex items-center gap-4 text-[11px] font-mono text-gray-600">
        <div className="flex items-center gap-1.5">
          <span className="text-gray-400 font-bold">LAT</span>
          <span className="text-gray-900 font-semibold">{coords[0].toFixed(6)}</span>
        </div>
        <div className="w-px h-3 bg-gray-200" />
        <div className="flex items-center gap-1.5">
          <span className="text-gray-400 font-bold">LNG</span>
          <span className="text-gray-900 font-semibold">{coords[1].toFixed(6)}</span>
        </div>
      </div>
    </div>
  );
}
