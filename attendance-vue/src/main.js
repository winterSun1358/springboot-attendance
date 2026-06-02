import { createApp } from 'vue';
import { createPinia } from 'pinia';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';
import router from './router';
import request from './utils/request';
import App from './App.vue';

const app = createApp(App);

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

// 全局挂载
app.use(createPinia())
   .use(router)
   .use(ElementPlus)
   .provide('request', request) // 全局提供axios实例
   .mount('#app');