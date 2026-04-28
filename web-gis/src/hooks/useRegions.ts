"use client";

import { useState, useCallback } from "react";
import { regionsApi, RegionItem } from "@/lib/regions-api";

export type { RegionItem };

export interface RegionsState {
  kabupatenList: RegionItem[];
  kecamatanList: RegionItem[];
  desaList: RegionItem[];
  loadingKabupaten: boolean;
  loadingKecamatan: boolean;
  loadingDesa: boolean;
}

export interface RegionsActions {
  loadKabupaten: () => Promise<RegionItem[]>;
  loadKecamatan: (kabupaten: string) => Promise<RegionItem[]>;
  loadDesa: (kecamatan: string) => Promise<RegionItem[]>;
  resetKecamatan: () => void;
  resetDesa: () => void;
}

export function useRegions(): RegionsState & RegionsActions {
  const [kabupatenList, setKabupatenList] = useState<RegionItem[]>([]);
  const [kecamatanList, setKecamatanList] = useState<RegionItem[]>([]);
  const [desaList, setDesaList] = useState<RegionItem[]>([]);
  const [loadingKabupaten, setLoadingKabupaten] = useState(false);
  const [loadingKecamatan, setLoadingKecamatan] = useState(false);
  const [loadingDesa, setLoadingDesa] = useState(false);

  const loadKabupaten = useCallback(async () => {
    setLoadingKabupaten(true);
    try {
      const data = await regionsApi.getKabupaten();
      setKabupatenList(data);
      return data;
    } finally {
      setLoadingKabupaten(false);
    }
  }, []);

  const loadKecamatan = useCallback(async (kabupaten: string) => {
    setKecamatanList([]);
    setDesaList([]);
    setLoadingKecamatan(true);
    try {
      const data = await regionsApi.getKecamatan(kabupaten);
      setKecamatanList(data);
      return data;
    } finally {
      setLoadingKecamatan(false);
    }
  }, []);

  const loadDesa = useCallback(async (kecamatan: string) => {
    setDesaList([]);
    setLoadingDesa(true);
    try {
      const data = await regionsApi.getDesa(kecamatan);
      setDesaList(data);
      return data;
    } finally {
      setLoadingDesa(false);
    }
  }, []);

  const resetKecamatan = useCallback(() => {
    setKecamatanList([]);
    setDesaList([]);
  }, []);

  const resetDesa = useCallback(() => {
    setDesaList([]);
  }, []);

  return {
    kabupatenList,
    kecamatanList,
    desaList,
    loadingKabupaten,
    loadingKecamatan,
    loadingDesa,
    loadKabupaten,
    loadKecamatan,
    loadDesa,
    resetKecamatan,
    resetDesa,
  };
}
