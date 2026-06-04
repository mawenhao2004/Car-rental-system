import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import './styles.css'
import { installSelectDropdownWheelLock } from './utils/selectDropdownWheelLock'

const amapSecurityJsCode = import.meta.env.VITE_AMAP_SECURITY_JS_CODE || ''
if (amapSecurityJsCode) {
  window._AMapSecurityConfig = {
    securityJsCode: amapSecurityJsCode
  }
}

installSelectDropdownWheelLock()

createApp(App).use(router).use(ElementPlus).mount('#app')
