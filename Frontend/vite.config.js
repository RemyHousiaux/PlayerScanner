import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // En développement, Vite transmet les appels /api/... au backend Spring.
    // En production, c'est nginx qui jouera ce rôle.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
