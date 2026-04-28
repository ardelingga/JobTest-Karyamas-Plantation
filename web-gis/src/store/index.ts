"use client";

import { configureStore } from "@reduxjs/toolkit";
import mapReducer from "./slices/mapSlice";
import authReducer from "./slices/authSlice";

export const store = configureStore({
  reducer: {
    map: mapReducer,
    auth: authReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        // GeoJSON Feature objects are serializable, but we skip deep checks for performance
        ignoredActions: ["map/setSelectedFeature"],
      },
    }),
});

export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;
