import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173, // 前端运行端口
    proxy: {
      // 匹配所有以 /api 开头的请求
      '/api': {
        target: 'http://localhost:8080', // 后端真实的接口地址
        changeOrigin: true,              // 允许跨域
        // 如果后端接口文档里的路径本身不带 /api（例如后端是 /auth/login 而不是 /api/auth/login）
        // 那么需要取消下面这一行的注释：
        // rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})