import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000, // <-- frontend port
    proxy: {
      '/api': 'http://localhost:8080', // backend API
    },
  },
})
