import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api/formulas': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/weighing-records': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/api/weight': {
        target: 'http://localhost:3001',
        changeOrigin: true
      },
      '/api/status': {
        target: 'http://localhost:3001',
        changeOrigin: true
      }
    }
  }
})
