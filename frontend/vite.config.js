import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  // 路径别名 @ → src
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  // 开发服务器配置
  server: {
    host: '0.0.0.0',
    port: 8080,        // 前端端口
    open: true,        // 自动打开浏览器
    // ✅ 核心：代理后端（Java + Python），完美适配你的架构
    proxy: {
      // Python AI 服务代理：/api/ai → http://localhost:8000/api/ai
      '/api/ai': {
        target: 'http://localhost:8000',
        changeOrigin: true,
        ws: false
      },
      // Java 后端代理：/api → http://localhost:8081/api
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        ws: false
      },
      // 上传接口代理：/upload → http://localhost:8081/api/upload
      '/upload': {
        target: 'http://localhost:8081/api',
        changeOrigin: true,
        ws: false
      }
    }
  }
})