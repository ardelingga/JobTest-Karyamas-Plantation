"use client";

import dynamic from "next/dynamic";
import { MapLoading } from "./MapLoading";

// ssr: false is only valid inside a Client Component
const MapProvider = dynamic(
  () => import("./MapProvider").then((mod) => mod.MapProvider),
  {
    ssr: false,
    loading: () => <MapLoading />
  }
);

export function ClientMap() {
  return <MapProvider />;
}
