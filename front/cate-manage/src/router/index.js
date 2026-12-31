import Vue from 'vue'
import Router from 'vue-router'
import {Message} from 'element-ui'
import store from '../store'
import {getIdentity} from '../api'

Vue.use(Router)

const router = new Router({
  routes: [
    {path: '/', redirect: '/Info'},

    {
      path: '/Home',
      component: resolve => require(['../components/Home.vue'], resolve),
      children: [
        {
          path: '/Info',
          component: resolve => require(['../pages/InfoPage.vue'], resolve)
        },
        {
          path: '/Consumer',
          component: resolve => require(['../pages/ConsumerPage.vue'], resolve)
        },
        {
          path: '/FoodWindow',
          component: resolve => require(['../pages/FoodWindowPage.vue'], resolve)
        },
        {
          path: '/FoodList',
          component: resolve => require(['../pages/FoodListPage.vue'], resolve)
        },
        {
          path: '/Food',
          component: resolve => require(['../pages/FoodPage.vue'], resolve)
        },
        {
          path: '/ListFood',
          component: resolve => require(['../pages/ListFoodPage.vue'], resolve)
        },
        {
          path: '/Collect',
          component: resolve => require(['../pages/CollectPage.vue'], resolve)
        },
        {
          path: '/Comment',
          component: resolve => require(['../pages/CommentPage.vue'], resolve)
        },
        {
          path: '/Role',
          component: resolve => require(['../pages/RolePage.vue'], resolve)
        },
        {
          path: '/Menu',
          component: resolve => require(['../pages/MenuPage.vue'], resolve)
        }
      ]
    }
  ]
})

// 先获取服务器身份再挂载管理页面，不能用上一次登录缓存的菜单判定权限。
const pages = router.options.routes.find(route => route.path === '/Home').children
function visiblePaths (items) {
  const paths = []
  items.forEach(item => {
    if (item.menuType === 'C' && pages.some(page => page.path === item.path)) paths.push(item.path)
    if (item.children) paths.push(...visiblePaths(item.children))
  })
  return paths
}

router.beforeEach(async (to, from, next) => {
  if (!localStorage.getItem('satoken')) {
    window.location.replace('/#/login-in')
    return next(false)
  }
  try {
    const {data} = await getIdentity()
    const paths = visiblePaths(data.menus)
    if (!data.canAccessAdmin || !paths.length) {
      window.location.replace('/#/?noAdmin=1')
      return next(false)
    }
    store.commit('setAuth', data)
    if (paths.some(path => path.toLowerCase() === to.path.toLowerCase())) return next()
    return next({path: paths[0], replace: true})
  } catch (error) {
    if (error.status !== 401) Message.error('无法获取管理权限，请刷新重试')
    next(false)
  }
})

export default router
