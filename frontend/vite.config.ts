import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// In dev, /api requests are proxied to the backend so the browser only ever
// sees one origin (localhost:5173) - same pattern nginx uses in the
// dockerised build (see nginx.conf). This means api.ts never needs to know
// about a different host/port in either environment.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: process.env.API_PROXY_TARGET || 'http://localhost:8082',
        changeOrigin: true
      },
      '/images': {
        target: process.env.API_PROXY_TARGET || 'http://localhost:8082',
        changeOrigin: true
      }
    }
  }
});
