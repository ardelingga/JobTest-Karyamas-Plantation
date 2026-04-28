"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAppDispatch, useAppSelector } from "@/store/hooks";
import { setRegionFilters, setFlyTarget } from "@/store/slices/mapSlice";
import { clearUser } from "@/store/slices/authSlice";
import { clearTokens } from "@/lib/auth";
import { unionBbox } from "@/lib/regions-api";
import { useRegions } from "@/hooks/useRegions";
import { Select } from "./Select";

interface HeaderProps {
  onMenuClick?: () => void;
}

export function Header({ onMenuClick }: HeaderProps) {
  const router = useRouter();
  const dispatch = useAppDispatch();
  const filters = useAppSelector((state) => state.map.regionFilters);
  const user = useAppSelector((state) => state.auth.user);

  const {
    kabupatenList, kecamatanList, desaList,
    loadingKabupaten, loadingKecamatan, loadingDesa,
    loadKabupaten, loadKecamatan, loadDesa,
  } = useRegions();

  // Load kabupaten on mount + fly to full layer extent
  useEffect(() => {
    loadKabupaten().then((list) => {
      const bbox = unionBbox(list);
      if (bbox) dispatch(setFlyTarget(bbox));
    });
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleKabupatenChange = async (e: React.ChangeEvent<HTMLSelectElement>) => {
    const value = e.target.value;
    dispatch(setRegionFilters({ kabupaten: value, kecamatan: "", desa: "" }));

    if (!value) {
      const bbox = unionBbox(kabupatenList);
      if (bbox) dispatch(setFlyTarget(bbox));
      return;
    }

    // Fly to selected kabupaten
    const item = kabupatenList.find((k) => k.name === value);
    if (item) dispatch(setFlyTarget(item.bbox));

    loadKecamatan(value);
  };

  const handleKecamatanChange = async (e: React.ChangeEvent<HTMLSelectElement>) => {
    const value = e.target.value;
    dispatch(setRegionFilters({ kecamatan: value, desa: "" }));

    if (!value) {
      const item = kabupatenList.find((k) => k.name === filters.kabupaten);
      if (item) dispatch(setFlyTarget(item.bbox));
      return;
    }

    const item = kecamatanList.find((k) => k.name === value);
    if (item) dispatch(setFlyTarget(item.bbox));

    loadDesa(value);
  };

  const handleDesaChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const value = e.target.value;
    dispatch(setRegionFilters({ desa: value }));

    if (!value) {
      const item = kecamatanList.find((k) => k.name === filters.kecamatan);
      if (item) dispatch(setFlyTarget(item.bbox));
      return;
    }

    const item = desaList.find((d) => d.name === value);
    if (item) dispatch(setFlyTarget(item.bbox));
  };

  const handleLogout = () => {
    clearTokens();
    dispatch(clearUser());
    router.push("/login");
  };

  const kabupatenOptions = kabupatenList.map((r) => ({ value: r.name, label: r.name }));
  const kecamatanOptions = kecamatanList.map((k) => ({ value: k.name, label: k.name }));
  const desaOptions = desaList.map((d) => ({ value: d.name, label: d.name }));

  return (
    <header className="h-[65px] bg-white border-b border-gray-100 flex items-center px-4 lg:px-6 gap-3 lg:gap-8 flex-shrink-0 z-10 backdrop-blur-xl bg-white/80 sticky top-0">
      {/* Hamburger — mobile/tablet only */}
      <button
        onClick={onMenuClick}
        className="lg:hidden p-2 rounded-lg text-gray-500 hover:bg-gray-100 hover:text-amber-500 transition-all flex-shrink-0"
        aria-label="Open menu"
      >
        <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
        </svg>
      </button>

      {/* Region Filters — hidden on mobile, shown on lg+ */}
      <div className="hidden lg:flex items-center gap-3 flex-1 max-w-5xl">
        <div className="w-[180px]">
          <Select
            label="Kabupaten"
            placeholder={loadingKabupaten ? "Memuat…" : "Pilih Kabupaten"}
            options={kabupatenOptions}
            value={filters.kabupaten}
            onChange={handleKabupatenChange}
            disabled={loadingKabupaten}
            icon={
              <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
              </svg>
            }
          />
        </div>

        <div className="flex items-center text-gray-300 pt-5">
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
          </svg>
        </div>

        <div className="w-[180px]">
          <Select
            label="Kecamatan"
            placeholder={loadingKecamatan ? "Memuat…" : "Pilih Kecamatan"}
            options={kecamatanOptions}
            value={filters.kecamatan}
            onChange={handleKecamatanChange}
            disabled={!filters.kabupaten || loadingKecamatan}
            icon={
              <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 20l-5.447-2.724A1 1 0 013 16.382V5.618a1 1 0 011.447-.894L9 7m0 13l6-3m-6 3V7m6 10l4.553 2.276A1 1 0 0021 18.382V7.618a1 1 0 00-1.447-.894L15 9m0 11V9" />
              </svg>
            }
          />
        </div>

        <div className="flex items-center text-gray-300 pt-5">
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
          </svg>
        </div>

        <div className="w-[180px]">
          <Select
            label="Desa"
            placeholder={loadingDesa ? "Memuat…" : "Pilih Desa"}
            options={desaOptions}
            value={filters.desa}
            onChange={handleDesaChange}
            disabled={!filters.kecamatan || loadingDesa}
            icon={
              <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
              </svg>
            }
          />
        </div>
      </div>

      <div className="flex items-center gap-2 ml-auto">
        {/* Bell */}
        <button className="p-2 rounded-lg text-gray-400 hover:bg-gray-100/50 hover:text-amber-500 transition-all">
          <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
          </svg>
        </button>

        {/* Settings */}
        <button className="p-2 rounded-lg text-gray-400 hover:bg-gray-100/50 hover:text-amber-500 transition-all">
          <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
        </button>

        {/* User info + logout */}
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-lg bg-amber-500 flex items-center justify-center text-[#0d1b2e] font-bold text-sm flex-shrink-0 shadow-sm select-none">
            {user?.name ? user.name.charAt(0).toUpperCase() : "U"}
          </div>
          {user?.name && (
            <div className="hidden sm:block leading-tight">
              <p className="text-sm font-semibold text-gray-800 truncate max-w-[120px]">{user.name}</p>
              <p className="text-xs text-gray-400 truncate max-w-[120px]">{user.email}</p>
            </div>
          )}
          <button
            onClick={handleLogout}
            title="Logout"
            className="p-2 rounded-lg text-gray-400 hover:bg-red-50 hover:text-red-500 transition-all"
          >
            <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
            </svg>
          </button>
        </div>
      </div>
    </header>
  );
}
