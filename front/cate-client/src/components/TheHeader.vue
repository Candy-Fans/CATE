<template>
  <div class="the-header">
    <div class="header-logo" @click="goHome">
      <svg class="icon">
        <use xlink:href="#icon-erji"></use>
      </svg>
      <span>吃什么</span>
    </div>
    <ul class="navbar">
      <li :class="{active: item.name == activeName}" v-for="item in navMsg" :key="item.path"
          @click="goPage(item.path,item.name)">
        {{ item.name }}
      </li>
      <li>
        <div class="header-search">
          <input type="text" placeholder="搜索美食" @keyup.enter="goSearch()" v-model="keywords">
          <div class="search-btn" @click="goSearch()">
            <svg class="icon">
              <use xlink:href="#icon-sousuo"></use>
            </svg>
          </div>
        </div>
      </li>
      <li v-if="canAccessAdmin"><a href="/admin/" class="admin-link">管理中心</a></li>
      <li v-show="!loginIn" :class="{active: item.name == activeName}" v-for="item in loginMsg" :key="item.path"
          @click="goPage(item.path,item.name)">
        {{ item.name }}
      </li>
    </ul>
    <div class="header-right" v-show="loginIn">
      <button id="user" type="button" :title="nickname">
        <img :src="attachImageUrl(avatar)" alt="">
        <span class="nickname">{{ nickname }}</span>
      </button>
      <ul class="menu">
        <li v-for="(item,index) in menuList" :key="index" @click="goMenuList(item.path)">{{ item.name }}</li>
      </ul>
    </div>
  </div>
</template>

<script>
import {mapGetters} from 'vuex'
import {navMsg, loginMsg, menuList} from '../assets/data/header'
import {logout} from '../api/index'

export default {
  name: 'the-header',
  data () {
    return {
      navMsg: [],    //左侧导航栏
      keywords: '',  //搜索关键字
      loginMsg: [],  //右侧导航栏
      menuList: [], //用户下拉菜单
    }
  },
  computed: {
    ...mapGetters([
      'activeName',
      'loginIn',
      'canAccessAdmin',
      'nickname',
      'avatar'
    ])
  },
  created () {
    this.navMsg = navMsg
    this.loginMsg = loginMsg
    this.menuList = menuList
  },
  mounted () {
    document.querySelector('#user').addEventListener('click', function (e) {
      document.querySelector('.menu').classList.add('show')
      e.stopPropagation()           //关键在于阻止冒泡
    }, false)
    document.querySelector('.menu').addEventListener('click', function (e) {
      e.stopPropagation()           //点击菜单内部时，阻止时间冒泡，这样，点击内部时，菜单不会关闭
    }, false)
    document.addEventListener('click', function () {
      document.querySelector('.menu').classList.remove('show')
    }, false)
  },

  methods: {
    //提示信息
    notify (title, type) {
      this.$notify({
        title: title,
        type: type
      })
    },
    goHome () {
      this.$router.push({path: '/'})
    },
    goPage (path, name) {
      if (!this.loginIn && path == '/my-cate') {
        this.notify('请先登录', 'warning')
      } else {
        this.$store.commit('setActiveName', name)
        this.$router.push({path: path})
      }
    },
    goSearch () {
      this.$router.push({path: '/search', query: {keywords: this.keywords}})
    },
    //获取图片地址
    attachImageUrl (srcUrl) {
      return this.$store.state.configure.HOST + (srcUrl || '/img/user.jpg')
    },
    async goMenuList (path) {
      if (path === 0) {
        try {
          await logout()
        } finally {
          localStorage.removeItem('satoken')
          sessionStorage.removeItem('isActive')
          window.location.replace('/#/')
          window.location.reload()
        }
      } else {
        this.$router.push({path: path})
      }
    }
  }

}
</script>

<style lang="scss" scoped>
@import '../assets/css/the-header.scss';
.admin-link { color: inherit; text-decoration: none; }
</style>
