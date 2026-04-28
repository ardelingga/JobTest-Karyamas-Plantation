import { MapLayer } from "@/store/slices/mapSlice";

const GEOSERVER_WMS_URL =
  process.env.NEXT_PUBLIC_GEOSERVER_URL ||
  "https://geoserver.ardelingga.site/geoserver/wms";

export const defaultLayers: MapLayer[] = [
  {
    id: "desa_kalimantan",
    name: "Desa Kalimantan",
    visible: true,
    type: "wms",
    url: GEOSERVER_WMS_URL,
    layers: "jobtest_workspace:desa_kalimantan",
    format: "image/png",
    transparent: true,
    supportsCqlFilter: true,
  },
  // {
  //   id: "jalan-provinsi",
  //   name: "Jalan Provinsi",
  //   visible: true,
  //   type: "wms",
  //   url: GEOSERVER_WMS_URL,
  //   layers: "gis_app:jalan_provinsi",
  //   format: "image/png",
  //   transparent: true,
  // },
  {
    id: "random_point",
    name: "Random Points",
    visible: true,
    type: "wms",
    url: GEOSERVER_WMS_URL,
    layers: "jobtest_workspace:random_point",
    format: "image/png",
    transparent: true,
    supportsCqlFilter: true,
    supportsLegendaFilter: true,
  },
];
