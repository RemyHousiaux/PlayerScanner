import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // En développement, Vite transmet les appels /api/... au backend Spring.
    // Ne concerne que "npm run dev" : ce proxy n'existe pas en production.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
