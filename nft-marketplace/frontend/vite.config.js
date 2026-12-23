import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    // During development, send API calls to the Java backend.
    proxy: { '/api': 'http://localhost:8080' },
  },
})
