import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Transpile leaflet and react-leaflet for Next.js compatibility
  transpilePackages: ["leaflet", "react-leaflet"],
  output: "standalone",
};

export default nextConfig;
