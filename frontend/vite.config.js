import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// Tailwind v4 uses the official Vite plugin — no postcss.config.js needed
export default defineConfig({
  plugins: [
    tailwindcss(),
    react(),
  ],
})
