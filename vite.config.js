import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
    AutoImport({ resolvers: [ElementPlusResolver({ directives: true })], dts: false }),
    Components({ resolvers: [ElementPlusResolver({ directives: true })], dts: false }),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    proxy: {
      '/api/orders': {
        target: 'http://127.0.0.1:8080', changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      '/api/products': {
        target: 'http://127.0.0.1:8080', changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      '/api/_meta': {
        target: 'http://127.0.0.1:8080', changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      '/api': {
        target: 'http://127.0.0.1:3001',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
