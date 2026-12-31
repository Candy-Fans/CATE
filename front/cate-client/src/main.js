import Vue from 'vue'
import App from './App'
import {getIdentity} from './api'
import router from './router'
import store from './store/index'
import './assets/css/index.scss'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import '@/assets/js/iconfont.js'
import '@/assets/js/iconfont1.js'
import '@/assets/js/iconfont2.js'
import '@/assets/js/iconfont3.js'

Vue.use(ElementUI)

Vue.config.productionTip = false

// 另一个标签页登录、切换账号或退出后，重新从服务端恢复身份。
window.addEventListener('storage', event => {
  if (event.key === 'satoken') window.location.reload()
})
window.addEventListener('pageshow', event => {
  if (event.persisted) window.location.reload()
})

router.beforeEach((to, from, next) => {
  if (['/my-cate', '/setting'].includes(to.path) && !store.getters.loginIn) return next('/login-in')
  if (to.path === '/login-in' && store.getters.loginIn) return next('/')
  next()
})

async function boot () {
  if (localStorage.getItem('satoken')) {
    try {
      const {data} = await getIdentity()
      store.commit('setIdentity', data)
      store.commit('setLoginIn', true)
    } catch (error) {
      if (error.status === 401) return
      ElementUI.Message.error('身份获取失败，请刷新重试')
    }
  }
  if (window.location.hash === '#/?noAdmin=1') {
    ElementUI.Message.warning('没有管理中心访问权限')
    window.history.replaceState(null, '', '/#/')
  }
  /* eslint-disable no-new */
  new Vue({el: '#app', router, store, render: h => h(App)})
}

boot()
