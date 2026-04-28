"use client";

import { useMapEvents } from "react-leaflet";
import L from "leaflet";
import { useAppDispatch, useAppSelector } from "@/store/hooks";
import { setSelectedFeature, setIdentifyCoordinate } from "@/store/slices/mapSlice";
import { Feature, GeoJsonProperties, Geometry } from "geojson";

export function WMSFeatureInfo() {
  const dispatch = useAppDispatch();
  const activeLayers = useAppSelector((s) => s.map.activeLayers);

  useMapEvents({
    click: async (e) => {
      const map = e.target as L.Map;

      // Prevent identify if we are currently drawing or editing with Geoman
      if (map.pm?.globalDrawModeEnabled() || map.pm?.globalEditModeEnabled()) {
        return;
      }

      const point = map.latLngToContainerPoint(e.latlng);
      const size = map.getSize();
      const bounds = map.getBounds();
      
      const wmsLayers = activeLayers.filter(l => l.visible && l.type === "wms");
      
      let featureInfo: Feature<Geometry, GeoJsonProperties> | null = null;

      if (wmsLayers.length > 0) {
        const targetLayer = wmsLayers[0]; 
        const url = new URL(targetLayer.url!);
        const params = new URLSearchParams({
          SERVICE: "WMS",
          VERSION: "1.1.1",
          REQUEST: "GetFeatureInfo",
          LAYERS: targetLayer.layers!,
          QUERY_LAYERS: targetLayer.layers!,
          INFO_FORMAT: "application/json",
          X: Math.floor(point.x).toString(),
          Y: Math.floor(point.y).toString(),
          SRS: "EPSG:4326",
          STYLES: "",
          WIDTH: size.x.toString(),
          HEIGHT: size.y.toString(),
          BBOX: bounds.toBBoxString(),
        });

        try {
          const response = await fetch(`${url.origin}${url.pathname}?${params.toString()}`);
          if (response.ok) {
            const data = await response.json();
            if (data.features && data.features.length > 0) {
              featureInfo = data.features[0];
            }
          }
        } catch (error) {
          console.error("Error fetching WMS feature info:", error);
        }
      }

      // Drop/Update Pinpoint Marker
      dispatch(setIdentifyCoordinate([e.latlng.lat, e.latlng.lng]));
      dispatch(setSelectedFeature(featureInfo));
      
      const popupContent = buildCombinedPopupContent(e.latlng, featureInfo);
      
      const popupWidth = typeof window !== "undefined" ? Math.min(280, window.innerWidth - 40) : 280;
      L.popup({ maxWidth: popupWidth, className: "gis-popup-wrapper", offset: [0, -32] })
        .setLatLng(e.latlng)
        .setContent(popupContent)
        .on("remove", () => {
          dispatch(setIdentifyCoordinate(null));
          dispatch(setSelectedFeature(null));
        })
        .openOn(map);
    },
  });

  return null;
}

function buildCombinedPopupContent(latlng: L.LatLng, feature: Feature<Geometry, GeoJsonProperties> | null): string {
  const p = feature?.properties ?? {};
  const title = p.name || p.id || p.OBJECTID || (feature ? "WMS Feature" : "Coordinate Point");
  
  const coordinateSection = `
    <div style="margin-bottom: 12px; padding: 10px; background: #eff6ff; border-radius: 6px; border: 1px solid #dbeafe;">
      <div style="font-size: 10px; color: #3b82f6; font-weight: 800; text-transform: uppercase; margin-bottom: 4px;">Location Pin</div>
      <div style="display:flex; flex-direction:column; gap:2px;">
        <div style="display:flex; justify-content:space-between; font-family: monospace; font-size: 11px;">
          <span style="color:#64748b;">LAT:</span>
          <span style="color:#1e293b; font-weight:600;">${latlng.lat.toFixed(6)}</span>
        </div>
        <div style="display:flex; justify-content:space-between; font-family: monospace; font-size: 11px;">
          <span style="color:#64748b;">LNG:</span>
          <span style="color:#1e293b; font-weight:600;">${latlng.lng.toFixed(6)}</span>
        </div>
      </div>
    </div>
  `;

  const attributeRows = Object.entries(p)
    .filter(([key]) => !["bbox"].includes(key))
    .map(([key, value]) => `
      <div style="display:flex;justify-content:space-between;padding:5px 0;border-bottom:1px solid #f1f5f9;gap:12px;">
        <span style="color:#64748b;font-size:10px;text-transform:uppercase;">${key}</span>
        <span style="color:#0f172a;font-weight:600;text-align:right;">${value}</span>
      </div>
    `).join("");

  return `
    <div style="width:min(240px, calc(100vw - 48px)); font-family: 'Inter', system-ui, sans-serif; line-height: 1.5;">
      <div style="padding: 12px; border-bottom: 1px solid #f1f5f9;">
        <div style="display:flex; align-items:center; gap:8px;">
          <div style="width:10px; height:10px; background:#f59e0b; border-radius:50%; box-shadow: 0 0 0 4px rgba(245, 158, 11, 0.1);"></div>
          <span style="font-weight:700; color:#0f172a; font-size:14px;">${title}</span>
        </div>
      </div>
      <div style="padding: 12px;">
        ${coordinateSection}
        ${attributeRows ? `
          <div style="font-size: 10px; color: #94a3b8; font-weight: 800; text-transform: uppercase; margin-bottom: 6px;">Attributes</div>
          <div style="max-height:180px; overflow-y:auto; padding-right:4px;">
            ${attributeRows}
          </div>
        ` : ""}
      </div>
    </div>
  `;
}
