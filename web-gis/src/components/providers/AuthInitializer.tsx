"use client";

import { useEffect } from "react";
import { useAppDispatch } from "@/store/hooks";
import { setUser, clearUser } from "@/store/slices/authSlice";
import {
  getRefreshToken,
  getAccessToken,
  apiRefreshAccessToken,
  apiGetProfile,
  clearTokens,
} from "@/lib/auth";

/**
 * Runs once on app mount to hydrate Redux auth state from cookies.
 * If access_token is missing but refresh_token exists, it silently refreshes.
 */
export function AuthInitializer() {
  const dispatch = useAppDispatch();

  useEffect(() => {
    async function init() {
      if (!getRefreshToken()) {
        dispatch(clearUser());
        return;
      }

      try {
        if (!getAccessToken()) {
          await apiRefreshAccessToken();
        }
        const user = await apiGetProfile();
        dispatch(setUser(user));
      } catch {
        // access_token expired → try refresh once
        try {
          await apiRefreshAccessToken();
          const user = await apiGetProfile();
          dispatch(setUser(user));
        } catch {
          clearTokens();
          dispatch(clearUser());
        }
      }
    }

    init();
  }, [dispatch]);

  return null;
}
