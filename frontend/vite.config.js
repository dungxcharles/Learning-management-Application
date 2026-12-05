import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Dev server proxies API calls to the Spring Boot backend (default http://localhost:8080,
// context path /api/v1 — see backend/src/main/resources/application.yml).
// Override the target for isolated acceptance environments without using the user's 8080 server.
const apiTarget = process.env.LEARNCLASS_API_TARGET || 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: apiTarget,
        changeOrigin: true,
      },
    },
  },
})
