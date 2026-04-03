import { createApp } from "vue";
import App from "./App.vue";

// 引入 Element Plus 及样式
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";
// 统一注册 Element Plus 图标
import * as ElementPlusIconsVue from "@element-plus/icons-vue";

// 引入路由和状态管理 (我们马上会建这两个文件)
import router from "./router";
import pinia from "./store";

const app = createApp(App);

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

// 挂载插件
app.use(ElementPlus);
app.use(router);
app.use(pinia);

app.mount("#app");
