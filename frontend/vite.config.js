import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

/**
 * Vite 配置文件
 *
 * Vite 是一个现代的前端构建工具，特点是：
 * 1. 极速冷启动 - 不需要打包，直接运行
 * 2. 热更新 - 修改代码后页面即时刷新
 * 3. 真正的按需编译 - 只编译当前页面用到的代码
 */
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')  // 配置 @ 指向 src 目录
    }
  },
  server: {
    port: 3000,  // 前端开发服务器端口
    proxy: {
      // 配置代理，解决跨域问题
      // 所有以 /api 开头的请求，都会转发到网关服务
      '/api': {
        target: 'http://localhost:8080',  // 网关地址
        changeOrigin: true,  // 改变请求源头，解决跨域
        // rewrite: (path) => path.replace(/^\/api/, '')  // 网关已配置 StripPrefix，这里不需要重写
      }
    }
  }
})
