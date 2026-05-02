import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from './router'
import pinia from './store'
import { useUserStore } from './store/user'
import App from './App.vue'
import directives from './directives'
import './styles/global.scss'
import './styles/message.scss'

const app = createApp(App)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(ElementPlus, {
  locale: zhCn
})
app.use(router)
app.use(pinia)

Object.keys(directives).forEach(key => {
  app.directive(key, directives[key as any])
})

const userStore = useUserStore()
userStore.loadFromStorage()

app.mount('#app')
