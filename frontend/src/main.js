import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

// 引入 Element Plus UI 组件库
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

/**
 * 应用入口文件
 * 
 * 流程说明：
 * 1. createApp(App) - 创建 Vue 应用实例
 * 2. use(router) - 注册路由插件，让应用支持页面跳转
 * 3. use(ElementPlus) - 注册 UI 组件库，使用现成的组件
 * 4. mount('#app') - 将应用挂载到 HTML 的 #app 元素上
 */
const app = createApp(App)

app.use(router)
app.use(ElementPlus)

app.mount('#app')
