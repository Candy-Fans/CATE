import user from '@/store/user'
import configure from '@/store/configure'

describe('统一身份', () => {
  it('不会从上次会话缓存恢复登录资格', () => {
    window.sessionStorage.setItem('loginIn', 'true')
    window.sessionStorage.setItem('userId', '1')
    expect(configure.getters.loginIn(configure.state)).toBe(false)
    expect(user.getters.userId(user.state)).toBeNull()
    window.sessionStorage.clear()
  })

  it('只使用当前服务端身份决定管理入口', () => {
    const state = {...user.state}
    user.mutations.setIdentity(state, {user: {id: 1}, canAccessAdmin: true})
    expect(user.getters.canAccessAdmin(state)).toBe(true)
    user.mutations.setIdentity(state, {user: {id: 4}, canAccessAdmin: false})
    expect(user.getters.userId(state)).toBe(4)
    expect(user.getters.canAccessAdmin(state)).toBe(false)
  })
})
