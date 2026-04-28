# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
npm run dev      # Start dev server (Next.js)
npm run build    # Production build
npm run start    # Start production server
npm run lint     # ESLint (next lint)
```

No test runner is configured.

## Architecture

This is a **Next.js 15 App Router** web GIS application for Karyamas Plantation. It renders plantation data (blocks, roads, facilities) on an interactive Leaflet map backed by WMS layers served from a GeoServer instance (`https://geoserver.ardelingga.site/geoserver/wms`).

### Critical: SSR Disabled for All Map Components

Leaflet requires the DOM and cannot run server-side. The map is loaded via:
```ts
dynamic(() => import("./map/ClientMap"), { ssr: false })
```
Any component that imports Leaflet directly must either be inside `ClientMap`'s subtree or wrapped with its own `dynamic(..., { ssr: false })`.

### State Management

All map state lives in a single Redux slice ([src/store/mapSlice.ts](src/store/mapSlice.ts)):
- `center` / `zoom` — map viewport
- `activeLayers` — array of layer objects with `visible`, `type` (`wms` | `geojson`), and source config
- `activeBasemapId` — currently selected tile provider
- `selectedFeature` — clicked GeoJSON feature properties for popup display
- `userLocation` / `mouseCoordinate` / `identifyCoordinate` — interaction state

Components read state with `useAppSelector` and dispatch actions from `mapSlice`. No async thunks — all data fetching is either WMS tile requests handled by Leaflet internally or WFS/GetFeatureInfo calls made inside map components.

### Map Component Tree

```
page.tsx
  └── ClientMap (dynamic, ssr:false)
        ├── MapProvider       — seeds Redux with default layers on mount
        └── MapView           — Leaflet MapContainer + all map children
              ├── LayerManager        — renders WMS TileLayers and GeoJSON Layers from Redux
              ├── WMSFeatureInfo      — handles map click → GetFeatureInfo → popup
              ├── GeomanControl       — drawing tools (@geoman-io/leaflet-geoman-free)
              ├── UserLocationMarker  — geolocation flyTo
              ├── IdentifyMarker      — identify click marker
              └── CoordinateDisplay   — mouse lat/lng display
```

Sidebar and Header are rendered as siblings of `ClientMap` in the server component (`page.tsx`) and communicate with the map exclusively through Redux.

### Layer Data

Default WMS layers are defined in [src/data/sampleLayers.ts](src/data/sampleLayers.ts). Each layer object conforms to the `MapLayer` type in [src/types/](src/types/). Adding a new layer means pushing a conformant object into `activeLayers` (either at initialization in `MapProvider` or dynamically via `addLayer` action).

### Leaflet Icon Fix

[src/lib/leaflet-icon.ts](src/lib/leaflet-icon.ts) patches Leaflet's default marker icon URLs for webpack compatibility. It must be imported once before any `L.Marker` is created — currently imported at the top of `MapView.tsx`.

### Basemaps

Four tile providers are defined inline in `MapView.tsx` (Voyager, Satellite/Esri, OSM, Dark Matter). The active one is selected by `activeBasemapId` in Redux; the Sidebar renders radio buttons to switch between them.
