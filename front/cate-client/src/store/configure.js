const SHOW_PLAYER_KEY = 'showPlayer'
const configure = {
  state: {
    HOST: process.env.CATE_API_BASE || '/api',  //后台访问地址根目录
    activeName: '',                  //当前选中的菜单名
    loginIn: false,                 //用户是否已登录
    isActive: false,                //当前美食是否已收藏
  },
  getters: {
    activeName: state => {
      let activeName = state.activeName
      if (!activeName) {
        activeName = JSON.parse(window.sessionStorage.getItem('activeName'))
      }
      return activeName
    },
    loginIn: state => state.loginIn,
    isActive: state => {
      let isActive = state.isActive
      if (!isActive) {
        isActive = JSON.parse(window.sessionStorage.getItem('isActive'))
      }
      return isActive
    }
  },
  mutations: {
    setActiveName: (state, activeName) => {
      state.activeName = activeName
      window.sessionStorage.setItem('activeName', JSON.stringify(activeName))
    },
    setLoginIn: (state, loginIn) => {
      state.loginIn = loginIn
    },
    setIsActive: (state, isActive) => {
      state.isActive = isActive
      window.sessionStorage.setItem('isActive', JSON.stringify(isActive))
    }
  }
}

export default configure
