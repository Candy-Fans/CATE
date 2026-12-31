const user = {
  state: {
    userId: null,
    username: '',
    nickname: '',
    createTime: '',
    avatar: '',
    canAccessAdmin: false
  },
  getters: {
    userId: state => state.userId,
    username: state => state.username,
    nickname: state => state.nickname,
    createTime: state => state.createTime,
    avatar: state => state.avatar,
    canAccessAdmin: state => state.canAccessAdmin
  },
  mutations: {
    setIdentity (state, data) {
      state.userId = data.user.id
      state.username = data.user.username
      state.nickname = data.user.nickname
      state.createTime = data.user.createTime
      state.avatar = data.user.avatar
      state.canAccessAdmin = data.canAccessAdmin
    },
    setNickname: (state, value) => { state.nickname = value },
    setAvatar: (state, value) => { state.avatar = value }
  }
}

export default user
