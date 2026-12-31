import Vue from 'vue'
import App from './App'
import router from './router/index'
import store from './store/index'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './assets/css/main.css'
import './assets/css/list.css'
import 'babel-polyfill'
import VCharts from 'v-charts'

//按钮级权限：v-perm="'food:remove'"，无权限直接移除节点
Vue.directive('perm', {
  inserted (el, binding) {
    if (!store.getters.hasPerm(binding.value) && el.parentNode) {
      el.parentNode.removeChild(el)
    }
  }
})

Vue.use(ElementUI)
Vue.use(VCharts)

// 另一个标签页登录、切换账号或退出后，重新从服务端恢复身份。
window.addEventListener('storage', event => {
  if (event.key === 'satoken') window.location.reload()
})
window.addEventListener('pageshow', event => {
  if (event.persisted) window.location.reload()
})

/* eslint-disable no-new */
new Vue({
  el: '#app',
  router,
  store,
  render: h => h(App)
})
