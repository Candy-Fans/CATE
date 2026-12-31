import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

const store = new Vuex.Store({
  state: {
    HOST: process.env.CATE_API_BASE || '/api',
    isPlay: false,          //是否播放中
    url: '',                //美食地址
    id: '',                 //美食id
    user: {},
    roles: [],
    perms: [],
    menus: []
  },
  getters: {
    isPlay: state => state.isPlay,
    url: state => state.url,
    id: state => state.id,
    //权限判断：超级管理员的 perms 里是通配 *
    hasPerm: state => (perm) => {
      if (!perm) return true
      return state.perms.indexOf('*') > -1 || state.perms.indexOf(perm) > -1
    }
  },
  mutations: {
    setIsPlay: (state, isPlay) => {
      state.isPlay = isPlay
    },
    setUrl: (state, url) => {
      state.url = url
    },
    setId: (state, id) => {
      state.id = id
    },
    setNickname: (state, nickname) => { state.user.nickname = nickname },
    setAuth: (state, payload) => {
      state.user = payload.user
      state.roles = payload.roles
      state.perms = payload.permissions
      state.menus = payload.menus
    }
  }
})

export default store
