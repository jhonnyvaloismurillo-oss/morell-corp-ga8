import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Configuración del servidor frontend de Morell Corp S.A.S.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
