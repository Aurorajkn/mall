import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    proxy: {
      // 将/api开头的请求代理到后端服务器
      '/api': {
        target: 'http://localhost:8081', // 后端服务器地址
        changeOrigin: true, // 允许跨域
        ws: true, // 支持websocket
      }
    }
  }
})
