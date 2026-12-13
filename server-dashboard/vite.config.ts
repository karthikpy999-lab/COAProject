/// <reference types="vitest" />
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({ command }) => ({
  // Production is served by Nginx under /dashboard/; dev stays at root for localhost:5175.
  base: command === 'build' ? '/dashboard/' : '/',
  plugins: [react()],
  server: {
    port: 5175,
    strictPort: false,
  },
  preview: {
    port: 4175,
    strictPort: false,
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
    css: true,
  },
}))
