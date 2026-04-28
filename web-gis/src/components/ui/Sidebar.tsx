"use client";

import { useState, useEffect, useCallback } from "react";
import { useAppDispatch, useAppSelector } from "@/store/hooks";
import { toggleLayerVisibility, setBasemap, setLegendaFilters } from "@/store/slices/mapSlice";
import { regionsApi, LegendaItem } from "@/lib/regions-api";
import Image from "next/image";

import { getLegendaColor } from "@/lib/legenda-colors";
import { LegendaPieChart } from "./LegendaPieChart";

const HelpIcon = () => (
  <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M8.228 9c.549-1.165 2.03-2 3.772-2 2.21 0 4 1.343 4 3 0 1.4-1.278 2.575-3.006 2.907-.542.104-.994.54-.994 1.093m0 3h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
  </svg>
);

const basemapOptions = [
  { id: "voyager", label: "Voyager", type: "clean" },
  { id: "satellite", label: "Satellite", type: "terrain" },
  { id: "osm", label: "Standard", type: "classic" },
  { id: "dark", label: "Dark Matter", type: "dark" },
];

interface SidebarProps {
  isOpen?: boolean;
  onClose?: () => void;
}

export function Sidebar({ isOpen = false, onClose }: SidebarProps) {
  const [legendaItems, setLegendaItems] = useState<LegendaItem[]>([]);
  const [loadingLegenda, setLoadingLegenda] = useState(false);

  const dispatch = useAppDispatch();
  const activeLayers = useAppSelector((s) => s.map.activeLayers);
  const activeBasemapId = useAppSelector((s) => s.map.activeBasemapId);
  const regionFilters = useAppSelector((s) => s.map.regionFilters);
  const legendaFilters = useAppSelector((s) => s.map.legendaFilters);

  // Reload legenda list whenever region filter changes
  const loadLegenda = useCallback(async () => {
    setLoadingLegenda(true);
    try {
      const items = await regionsApi.getLegenda({
        kabupaten: regionFilters.kabupaten || undefined,
        kecamatan: regionFilters.kecamatan || undefined,
        desa: regionFilters.desa || undefined,
      });
      setLegendaItems(items);
      // Reset selection when region scope changes
      dispatch(setLegendaFilters([]));
    } finally {
      setLoadingLegenda(false);
    }
  }, [regionFilters.kabupaten, regionFilters.kecamatan, regionFilters.desa, dispatch]);

  useEffect(() => {
    loadLegenda();
  }, [loadLegenda]);

  const toggleLegenda = (name: string) => {
    const next = legendaFilters.includes(name)
      ? legendaFilters.filter((l) => l !== name)
      : [...legendaFilters, name];
    dispatch(setLegendaFilters(next));
  };

  const allSelected = legendaFilters.length === 0;

  return (
    <aside
      className={[
        "h-full flex flex-col flex-shrink-0 overflow-hidden transition-transform duration-300",
        // Desktop: always visible, static in flow
        "lg:relative lg:translate-x-0 lg:w-60",
        // Mobile/tablet: fixed drawer overlay (z-[1100] beats map controls z-[1000])
        "fixed inset-y-0 left-0 z-[1100] w-[280px]",
        isOpen ? "translate-x-0" : "-translate-x-full lg:translate-x-0",
      ].join(" ")}
      style={{ backgroundColor: "#0d1b2e" }}
    >
      {/* Close button — mobile only */}
      <button
        onClick={onClose}
        className="absolute top-3 right-3 p-1.5 rounded-lg lg:hidden"
        style={{ color: "rgba(255,255,255,0.4)" }}
        aria-label="Close sidebar"
      >
        <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
        </svg>
      </button>
      {/* Brand */}
      <div className="px-5 py-5 flex items-start gap-3" style={{ borderBottom: "1px solid rgba(255,255,255,0.08)" }}>
        <div className="w-10 h-10 rounded-lg bg-white flex items-center justify-center text-white font-bold text-sm flex-shrink-0">
          <Image src="/images/logo.png" alt="Logo" width={50} height={50} />
        </div>
        <div>
          <h1 className="text-white font-bold text-sm leading-tight">JobTest - Web GIS</h1>
          <p className="text-sm text-white font-semibold leading-tight">Karyamas Plantation</p>
          <p className="text-xs mt-0.5" style={{ color: "rgba(147,197,253,0.5)" }}>GIS Administrator</p>
        </div>
      </div>

      {/* Scrollable content area */}
      <div className="flex-1 overflow-y-auto scrollbar-thin" style={{ scrollbarColor: "rgba(255,255,255,0.1) transparent" }}>

        {/* Tutupan Lahan — Pie Chart */}
        <div className="px-4 pt-4 pb-2" style={{ borderBottom: "1px solid rgba(255,255,255,0.06)" }}>
          <h3 className="text-xs font-semibold uppercase tracking-wider mb-1" style={{ color: "rgba(147,197,253,0.45)" }}>
            Distribusi Tutupan Lahan
          </h3>
          <LegendaPieChart
            items={allSelected ? legendaItems : legendaItems.filter((i) => legendaFilters.includes(i.name))}
            loading={loadingLegenda}
          />
        </div>

        {/* Tutupan Lahan Filter */}
        <div className="px-5 pt-2 pb-3" style={{ borderTop: "1px solid rgba(255,255,255,0.06)" }}>
          <div className="flex items-center justify-between mb-2">
            <h3 className="text-xs font-semibold uppercase tracking-wider" style={{ color: "rgba(147,197,253,0.45)" }}>
              Tutupan Lahan
            </h3>
            {!allSelected && (
              <button
                onClick={() => dispatch(setLegendaFilters([]))}
                className="text-xs transition-colors"
                style={{ color: "rgba(251,191,36,0.7)" }}
              >
                Reset
              </button>
            )}
          </div>

          {loadingLegenda ? (
            <p className="text-xs" style={{ color: "rgba(255,255,255,0.3)" }}>Memuat…</p>
          ) : legendaItems.length === 0 ? (
            <p className="text-xs" style={{ color: "rgba(255,255,255,0.3)" }}>Tidak ada data</p>
          ) : (
            <div className="space-y-1.5 max-h-48 overflow-y-auto pr-1">
              {legendaItems.map((item) => {
                const color = getLegendaColor(item.name);
                const isChecked = allSelected || legendaFilters.includes(item.name);
                return (
                  <label key={item.name} className="flex items-center gap-2 cursor-pointer group">
                    <input
                      type="checkbox"
                      checked={isChecked}
                      onChange={() => toggleLegenda(item.name)}
                      className="w-3.5 h-3.5 rounded cursor-pointer flex-shrink-0"
                      style={{ accentColor: color }}
                    />
                    <span
                      className="w-2.5 h-2.5 rounded-full flex-shrink-0"
                      style={{ backgroundColor: color }}
                    />
                    <span
                      className="text-xs leading-tight flex-1 truncate"
                      style={{ color: isChecked ? "rgba(255,255,255,0.85)" : "rgba(255,255,255,0.35)" }}
                      title={item.name}
                    >
                      {item.name}
                    </span>
                    <span className="text-xs flex-shrink-0" style={{ color: "rgba(255,255,255,0.25)" }}>
                      {item.count.toLocaleString()}
                    </span>
                  </label>
                );
              })}
            </div>
          )}
        </div>

        {/* Map Layers */}
        <div className="px-5 pt-4 pb-3">
          <h3 className="text-xs font-semibold uppercase tracking-wider mb-3" style={{ color: "rgba(147,197,253,0.45)" }}>
            Map Layers
          </h3>
          <div className="space-y-2.5">
            {activeLayers.map((layer) => (
              <label key={layer.id} className="flex items-center gap-2.5 cursor-pointer group">
                <input
                  type="checkbox"
                  checked={layer.visible}
                  onChange={() => dispatch(toggleLayerVisibility(layer.id))}
                  className="w-4 h-4 rounded cursor-pointer accent-blue-500"
                />
                <span
                  className="text-sm transition-colors"
                  style={{ color: layer.visible ? "rgba(255,255,255,0.85)" : "rgba(255,255,255,0.4)" }}
                >
                  {layer.name}
                </span>
              </label>
            ))}
          </div>
        </div>

        {/* Base Maps */}
        <div className="px-5 pt-2 pb-5" style={{ borderTop: "1px solid rgba(255,255,255,0.06)" }}>
          <h3 className="text-xs font-semibold uppercase tracking-wider mb-3" style={{ color: "rgba(147,197,253,0.45)" }}>
            Base Maps
          </h3>
          <div className="space-y-2.5">
            {basemapOptions.map((opt) => {
              const isActive = activeBasemapId === opt.id;
              return (
                <label key={opt.id} className="flex items-center gap-2.5 cursor-pointer group">
                  <input
                    type="radio"
                    name="basemap"
                    checked={isActive}
                    onChange={() => dispatch(setBasemap(opt.id))}
                    className="w-4 h-4 cursor-pointer accent-amber-500"
                  />
                  <span
                    className="text-sm transition-colors"
                    style={{ color: isActive ? "rgba(255,255,255,0.85)" : "rgba(255,255,255,0.4)" }}
                  >
                    {opt.label}
                  </span>
                </label>
              );
            })}
          </div>
        </div>
      </div>

      {/* Help Center */}
      <div className="px-5 py-4" style={{ borderTop: "1px solid rgba(255,255,255,0.08)" }}>
        <button
          className="flex items-center gap-2.5 text-sm transition-colors w-full"
          style={{ color: "rgba(147,197,253,0.55)" }}
        >
          <HelpIcon />
          Help Center
        </button>
      </div>
    </aside>
  );
}
