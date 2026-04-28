import { apiFetch } from "./api-client";

// bbox: [minLng, minLat, maxLng, maxLat]  (GeoJSON / standard lng-lat order)
// center: [lng, lat]
export interface RegionItem {
  name: string;
  bbox: [number, number, number, number];
  center: [number, number];
}

async function fetchRegion(path: string): Promise<RegionItem[]> {
  const res = await apiFetch(path);
  if (!res.ok) return [];
  const json = await res.json();
  return (json.data as RegionItem[]) ?? [];
}

export interface LegendaItem {
  name: string;
  count: number;
}

async function fetchLegenda(params: { kabupaten?: string; kecamatan?: string; desa?: string }): Promise<LegendaItem[]> {
  const q = new URLSearchParams();
  if (params.kabupaten) q.set("kabupaten", params.kabupaten);
  if (params.kecamatan) q.set("kecamatan", params.kecamatan);
  if (params.desa) q.set("desa", params.desa);
  const res = await apiFetch(`/api/v1/regions/legenda?${q.toString()}`);
  if (!res.ok) return [];
  const json = await res.json();
  return (json.data as LegendaItem[]) ?? [];
}

export const regionsApi = {
  getKabupaten: () => fetchRegion("/api/v1/regions/kabupaten"),

  getKecamatan: (kabupaten: string) =>
    fetchRegion(`/api/v1/regions/kecamatan?kabupaten=${encodeURIComponent(kabupaten)}`),

  getDesa: (kecamatan: string) =>
    fetchRegion(`/api/v1/regions/desa?kecamatan=${encodeURIComponent(kecamatan)}`),

  getLegenda: (params: { kabupaten?: string; kecamatan?: string; desa?: string } = {}) =>
    fetchLegenda(params),
};

/** Compute union bbox from a list of RegionItems. */
export function unionBbox(
  items: RegionItem[]
): [number, number, number, number] | null {
  if (!items.length) return null;
  return items.reduce<[number, number, number, number]>(
    (acc, item) => [
      Math.min(acc[0], item.bbox[0]),
      Math.min(acc[1], item.bbox[1]),
      Math.max(acc[2], item.bbox[2]),
      Math.max(acc[3], item.bbox[3]),
    ],
    [Infinity, Infinity, -Infinity, -Infinity]
  );
}
