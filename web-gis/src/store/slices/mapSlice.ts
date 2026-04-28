import { createSlice, PayloadAction } from "@reduxjs/toolkit";
import { GeoJsonObject, Feature, GeoJsonProperties, Geometry } from "geojson";

export type LayerType = "geojson" | "wms";

export interface MapLayer {
  id: string;
  name: string;
  visible: boolean;
  type: LayerType;
  // GeoJSON specific
  data?: GeoJsonObject;
  color?: string;
  // WMS specific
  url?: string;
  layers?: string;
  format?: string;
  transparent?: boolean;
  // Set true for WMS layers that have wadmpr/wadmkk/wadmkc/wadmkd columns
  supportsCqlFilter?: boolean;
  // Set true for WMS layers that also have a legenda column (e.g. random_point)
  supportsLegendaFilter?: boolean;
}

// bbox in GeoJSON order: [minLng, minLat, maxLng, maxLat]
export type BBox = [number, number, number, number];

export interface MapState {
  center: [number, number];
  zoom: number;
  selectedFeature: Feature<Geometry, GeoJsonProperties> | null;
  activeLayers: MapLayer[];
  activeBasemapId: string;
  userLocation: [number, number] | null;
  mouseCoordinate: [number, number] | null;
  identifyCoordinate: [number, number] | null;
  regionFilters: {
    provinsi: string;
    kabupaten: string;
    kecamatan: string;
    desa: string;
  };
  // Selected land-cover types to filter random_point layer. Empty = show all.
  legendaFilters: string[];
  // Target bbox for FlyToController. Set to trigger a map fly-to animation.
  flyTarget: BBox | null;
}

const initialState: MapState = {
  center: [-1.470, 113.878], // Central Kalimantan plantation area
  zoom: 14,
  selectedFeature: null,
  activeLayers: [],
  activeBasemapId: "voyager",
  userLocation: null,
  mouseCoordinate: null,
  identifyCoordinate: null,
  regionFilters: {
    provinsi: "",
    kabupaten: "",
    kecamatan: "",
    desa: "",
  },
  legendaFilters: [],
  flyTarget: null,
};

const mapSlice = createSlice({
  name: "map",
  initialState,
  reducers: {
    setCenter(state, action: PayloadAction<[number, number]>) {
      state.center = action.payload;
    },

    setZoom(state, action: PayloadAction<number>) {
      state.zoom = action.payload;
    },

    setSelectedFeature(
      state,
      action: PayloadAction<Feature<Geometry, GeoJsonProperties> | null>
    ) {
      state.selectedFeature = action.payload;
    },

    addLayer(state, action: PayloadAction<MapLayer>) {
      const exists = state.activeLayers.find((l) => l.id === action.payload.id);
      if (!exists) {
        state.activeLayers.push(action.payload);
      }
    },

    removeLayer(state, action: PayloadAction<string>) {
      state.activeLayers = state.activeLayers.filter(
        (l) => l.id !== action.payload
      );
    },

    toggleLayerVisibility(state, action: PayloadAction<string>) {
      const layer = state.activeLayers.find((l) => l.id === action.payload);
      if (layer) {
        layer.visible = !layer.visible;
      }
    },

    setBasemap(state, action: PayloadAction<string>) {
      state.activeBasemapId = action.payload;
    },

    setUserLocation(state, action: PayloadAction<[number, number] | null>) {
      state.userLocation = action.payload;
    },

    setMouseCoordinate(state, action: PayloadAction<[number, number] | null>) {
      state.mouseCoordinate = action.payload;
    },

    setIdentifyCoordinate(state, action: PayloadAction<[number, number] | null>) {
      state.identifyCoordinate = action.payload;
    },

    setRegionFilters(
      state,
      action: PayloadAction<Partial<MapState["regionFilters"]>>
    ) {
      state.regionFilters = { ...state.regionFilters, ...action.payload };
    },

    setLegendaFilters(state, action: PayloadAction<string[]>) {
      state.legendaFilters = action.payload;
    },

    setFlyTarget(state, action: PayloadAction<BBox | null>) {
      state.flyTarget = action.payload;
    },
  },
});

export const {
  setCenter,
  setZoom,
  setSelectedFeature,
  addLayer,
  removeLayer,
  toggleLayerVisibility,
  setBasemap,
  setUserLocation,
  setMouseCoordinate,
  setIdentifyCoordinate,
  setRegionFilters,
  setLegendaFilters,
  setFlyTarget,
} = mapSlice.actions;

export default mapSlice.reducer;
