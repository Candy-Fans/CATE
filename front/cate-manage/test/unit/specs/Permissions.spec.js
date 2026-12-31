import store from '@/store'

describe('管理中心权限', () => {
  it('在授权和撤权时替换当前用户的整组权限', () => {
    expect(store.getters.hasPerm('food:edit')).toBe(false)
    store.commit('setAuth', {permissions: ['*']})
    expect(store.getters.hasPerm('food:edit')).toBe(true)
    store.commit('setAuth', {permissions: ['admin:access', 'food:list']})
    expect(store.getters.hasPerm('food:list')).toBe(true)
    expect(store.getters.hasPerm('food:edit')).toBe(false)
  })
})
