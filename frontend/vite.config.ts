import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Dev server runs on 5173 (allowed by the backend CorsConfig).
// The /api proxy is an optional zero-CORS fallback: set VITE_USE_PROXY=true
// and the browser will call the same origin instead of localhost:8080.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": {
        target: "http://localhost:8080",
        changeOrigin: true,
      },
    },
  },
});
