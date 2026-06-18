import Vue from 'vue'
import { createPinia, PiniaVuePlugin } from 'pinia'

import App from './App.vue'
import router from './router'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './styles/variables.css'
import './styles/reset.css'
import './styles/element-overrides.css'
import './styles/transitions.css'
import './styles/frontend-shared.css'

Vue.config.productionTip = false

// Pinia 状态管理
Vue.use(PiniaVuePlugin)
const pinia = createPinia()

Vue.use(ElementUI)

new Vue({
  router,
  pinia,
  render: h => h(App)
}).$mount('#app')
