import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import { setupPermissionDirective } from './directives/permission'
import App from './App.vue'
import './style.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)

// 注册权限指令
setupPermissionDirective(app)

app.mount('#app')