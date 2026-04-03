import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
import path from "path";

export default defineConfig({
  plugins: [vue()],

  // 配置文件路径别名，@ 代表 src 目录
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "src"),
    },
  },

  // 配置前端开发服务器
  server: {
    port: 5173, // 前端运行端口
    open: true, // 启动时自动打开浏览器
    proxy: {
      // 拦截所有以 /api 开头的请求
      "/api": {
        target: "http://127.0.0.1:8084", // 目标地址：我们的 Spring Cloud Gateway 网关
        changeOrigin: true, // 允许跨域
        rewrite: (path) => path.replace(/^\/api/, ""), // 转发时把 /api 抹掉
      },
    },
  },
});
