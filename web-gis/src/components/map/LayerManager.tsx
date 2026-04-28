"use client";

import { useEffect, useRef } from "react";
import { GeoJSON, useMap, WMSTileLayer } from "react-leaflet";
import L, { GeoJSONOptions, PathOptions, Layer } from "leaflet";
import { Feature, GeoJsonProperties, Geometry } from "geojson";
import { useAppDispatch, useAppSelector } from "@/store/hooks";
import { setSelectedFeature, MapLayer, MapState } from "@/store/slices/mapSlice";

function buildCqlFilter(
  filters: MapState["regionFilters"],
  legendaFilters: string[],
  includeLegenda = false
): string {
  const parts: string[] = [];
  if (filters.kabupaten) parts.push(`wadmkk='${filters.kabupaten}'`);
  if (filters.kecamatan) parts.push(`wadmkc='${filters.kecamatan}'`);
  if (filters.desa) parts.push(`wadmkd='${filters.desa}'`);
  if (includeLegenda && legendaFilters.length > 0) {
    const quoted = legendaFilters.map((l) => `'${l}'`).join(",");
    parts.push(`legenda IN (${quoted})`);
  }
  return parts.join(" AND ");
}

const CROP_COLORS: Record<string, string> = {
  Mature: "#22c55e",
  Immature: "#f59e0b",
  Unplanted: "#9ca3af",
};

function cropDotColor(crop: string): string {
  return CROP_COLORS[crop] ?? "#9ca3af";
}

function buildPopup(feature: Feature<Geometry, GeoJsonProperties>): string {
  const p = feature.properties ?? {};

  if (p.blockId) {
    const dotColor = cropDotColor(p.crop ?? "");
    const dotBorder = p.crop === "Unplanted" ? `border:1.5px solid #9ca3af;background:transparent;` : `background:${dotColor};`;

    return `
      <div style="width:230px;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',sans-serif;font-size:13px;line-height:1.4;">
        <div style="display:flex;justify-content:space-between;align-items:center;padding:12px 14px 10px;border-bottom:1px solid #f3f4f6;">
          <span style="font-weight:600;color:#111827;font-size:14px;">Block ID: ${p.blockId}</span>
          <svg width="14" height="14" fill="none" viewBox="0 0 24 24" stroke="#9ca3af" style="flex-shrink:0;">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"/>
          </svg>
        </div>
        <div style="padding:6px 14px 10px;">
          <div style="display:flex;justify-content:space-between;align-items:center;padding:5px 0;border-bottom:1px solid #f9fafb;">
            <span style="color:#6b7280;">Area</span>
            <span style="color:#111827;font-weight:500;">${p.area} Ha</span>
          </div>
          <div style="display:flex;justify-content:space-between;align-items:center;padding:5px 0;border-bottom:1px solid #f9fafb;">
            <span style="color:#6b7280;">Crop</span>
            <span style="color:#111827;font-weight:500;display:flex;align-items:center;gap:5px;">
              <span style="width:8px;height:8px;border-radius:50%;display:inline-block;flex-shrink:0;${dotBorder}"></span>
              ${p.crop ?? "—"}
            </span>
          </div>
          <div style="display:flex;justify-content:space-between;align-items:center;padding:5px 0;">
            <span style="color:#6b7280;">Last Survey</span>
            <span style="color:#111827;font-weight:500;">${p.lastSurvey ?? "—"}</span>
          </div>
        </div>
      </div>`;
  }

  // Generic popup for roads / boundary features
  const name = p.name ?? p.blockId ?? "Feature";
  const entries = Object.entries(p)
    .filter(([k]) => k !== "name")
    .map(([k, v]) => `<div style="display:flex;justify-content:space-between;padding:4px 0;border-bottom:1px solid #f9fafb;"><span style="color:#6b7280;text-transform:capitalize;">${k}</span><span style="color:#111827;font-weight:500;">${v}</span></div>`)
    .join("");

  return `
    <div style="width:200px;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',sans-serif;font-size:13px;">
      <div style="padding:10px 14px 8px;border-bottom:1px solid #f3f4f6;font-weight:600;color:#111827;">${name}</div>
      ${entries ? `<div style="padding:6px 14px 8px;">${entries}</div>` : ""}
    </div>`;
}

interface LayerItemProps {
  layer: MapLayer;
}

function GeoJsonLayer({ layer }: LayerItemProps) {
  const dispatch = useAppDispatch();
  const map = useMap();
  const ref = useRef<L.GeoJSON | null>(null);

  useEffect(() => {
    if (!ref.current) return;
    if (layer.visible) {
      ref.current.addTo(map);
    } else {
      ref.current.removeFrom(map);
    }
  }, [layer.visible, map]);

  const style = (feature?: Feature): PathOptions => {
    const crop = feature?.properties?.crop as string | undefined;
    const color = crop ? (CROP_COLORS[crop] ?? layer.color) : layer.color;
    return { color, weight: 2, opacity: 0.9, fillOpacity: 0.2 };
  };

  const onEachFeature = (
    feature: Feature<Geometry, GeoJsonProperties>,
    leafletLayer: Layer
  ) => {
    leafletLayer.bindPopup(buildPopup(feature), {
      maxWidth: 260,
      className: "gis-popup-wrapper",
    });

    leafletLayer.on("click", () => {
      dispatch(setSelectedFeature(feature));
      const crop = feature.properties?.crop as string | undefined;
      const highlightColor = crop ? (CROP_COLORS[crop] ?? "#ef4444") : "#ef4444";
      (leafletLayer as L.Path).setStyle?.({
        color: highlightColor,
        weight: 3,
        fillOpacity: 0.4,
      });
    });

    leafletLayer.on("popupclose", () => {
      dispatch(setSelectedFeature(null));
      ref.current?.resetStyle(leafletLayer as L.Path);
    });
  };

  const pointToLayer = (
    _feature: Feature<Geometry, GeoJsonProperties>,
    latlng: L.LatLng
  ) =>
    L.circleMarker(latlng, {
      radius: 8,
      fillColor: layer.color || "#3b82f6",
      color: "#fff",
      weight: 2,
      opacity: 1,
      fillOpacity: 0.9,
    });

  const options: GeoJSONOptions = { style, onEachFeature, pointToLayer };

  if (!layer.visible || !layer.data) return null;

  return <GeoJSON key={layer.id} data={layer.data} ref={ref} {...options} />;
}

function SelectionHighlighter() {
  const selectedFeature = useAppSelector((s) => s.map.selectedFeature);
  const map = useMap();

  if (!selectedFeature) return null;

  const style: PathOptions = {
    color: "#f59e0b", // Karyamas Amber
    weight: 3,
    opacity: 1,
    fillColor: "#f59e0b",
    fillOpacity: 0.1,
    lineCap: "round",
    lineJoin: "round",
    className: "path-selection-highlight",
  };

  return (
    <GeoJSON
      key={`highlight-${JSON.stringify(selectedFeature.id || selectedFeature.properties)}`}
      data={selectedFeature}
      style={style}
      eventHandlers={{
        add: (e) => {
          const layer = e.target as L.GeoJSON;
          // Zoom to feature if it's not currently in view? 
          // Maybe just ensure it's visible.
        }
      }}
    />
  );
}

export function LayerManager() {
  const activeLayers = useAppSelector((s) => s.map.activeLayers);
  const regionFilters = useAppSelector((s) => s.map.regionFilters);
  const legendaFilters = useAppSelector((s) => s.map.legendaFilters);

  return (
    <>
      {activeLayers.map((layer) => {
        if (!layer.visible) return null;

        if (layer.type === "wms" && layer.url && layer.layers) {
          const cqlFilter = buildCqlFilter(
            regionFilters,
            legendaFilters,
            layer.supportsLegendaFilter ?? false
          );
          const appliedFilter =
            layer.supportsCqlFilter && cqlFilter ? cqlFilter : undefined;

          return (
            <WMSTileLayer
              key={`${layer.id}-${appliedFilter ?? ""}-${legendaFilters.join(",")}`}
              url={layer.url}
              layers={layer.layers}
              format={layer.format || "image/png"}
              transparent={layer.transparent ?? true}
              version="1.1.1"
              zIndex={10}
              // eslint-disable-next-line @typescript-eslint/no-explicit-any
              {...(appliedFilter ? ({ CQL_FILTER: appliedFilter } as any) : {})}
            />
          );
        }

        if (layer.type === "geojson") {
          return <GeoJsonLayer key={layer.id} layer={layer} />;
        }

        return null;
      })}
      <SelectionHighlighter />
    </>
  );
}
