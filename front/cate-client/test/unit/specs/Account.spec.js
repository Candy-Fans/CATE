import {rules} from '@/assets/data/form'
import Info from '@/components/Info'
import user from '@/store/user'
import {updateUserMsg} from '@/api/index'

jest.mock('@/api/index', () => ({updateUserMsg: jest.fn()}))
jest.mock('@/mixins', () => ({mixin: {}}))

describe('登录账号与公开昵称', () => {
  it('创建时账号须以字母开头，昵称允许汉字但不能冒充官方', () => {
    const login = rules.username[1].pattern
    expect(['abc', 'Foo_2-3', 'A'.repeat(20)].every(name => login.test(name))).toBe(true)
    expect(['ab', '小吃货', '1234', '2food', ' abc', 'abc ', 'a'.repeat(21)].some(name => login.test(name))).toBe(false)
    expect(rules.nickname[1].pattern.test('红烧肉_2')).toBe(true)
    const check = rules.nickname[2].validator
    check(null, '红烧肉_2', err => expect(err).toBeUndefined())
    for (const name of ['管-理员', 'aD_min', '_-']) {
      check(null, name, err => expect(err).toBeInstanceOf(Error))
    }
  })

  it('旧账号修改昵称时不提交或改写登录名', async () => {
    const state = {...user.state}
    user.mutations.setIdentity(state, {user: {id: 3, username: '老用户', nickname: '原昵称', createTime: '2026-01-01'}})
    let submission
    const vm = {
      userId: state.userId,
      registerForm: {nickname: '新昵称', password: ''},
      $refs: {registerForm: {validate: fn => { submission = fn(true) }}},
      $store: {commit: (key, value) => user.mutations[key](state, value)},
      $router: {push: jest.fn()},
      notify: jest.fn()
    }
    updateUserMsg.mockResolvedValue({code: 1})
    Info.methods.saveMsg.call(vm)
    await submission
    expect(Array.from(updateUserMsg.mock.calls[0][0].entries())).toEqual([['id', '3'], ['nickname', '新昵称']])
    expect(state.nickname).toBe('新昵称')
    expect(state.username).toBe('老用户')
    expect(state.createTime).toBe('2026-01-01')
  })
})
