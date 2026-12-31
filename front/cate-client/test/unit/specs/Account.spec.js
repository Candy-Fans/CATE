import {rules} from '@/assets/data/form'
import Setting from '@/pages/Setting'
import AvatarUpload from '@/components/Upload'
import user from '@/store/user'
import {updateUserMsg, updateAvatar} from '@/api/index'

jest.mock('@/api/index', () => ({updateUserMsg: jest.fn(), updateAvatar: jest.fn()}))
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
      nickname: state.nickname,
      get changed () { return Setting.computed.changed.call(this) },
      registerForm: {nickname: '新昵称', password: ''},
      $refs: {registerForm: {validate: fn => { submission = fn(true) }}},
      $store: {commit: (key, value) => user.mutations[key](state, value)},
      notify: jest.fn()
    }
    updateUserMsg.mockResolvedValue({code: 1})
    Setting.methods.saveMsg.call(vm)
    await submission
    expect(Array.from(updateUserMsg.mock.calls[0][0].entries())).toEqual([['id', '3'], ['nickname', '新昵称']])
    expect(state.nickname).toBe('新昵称')
    expect(state.username).toBe('老用户')
    expect(state.createTime).toBe('2026-01-01')
  })

  it('收起修改密码时丢弃输入，不能随昵称一起提交', () => {
    const vm = {editPassword: true, nickname: '小白', registerForm: {nickname: '小白', password: 'unsaved'}}
    expect(Setting.computed.changed.call(vm)).toBe(true)
    Setting.methods.togglePassword.call(vm)
    expect(vm.registerForm.password).toBe('')
    expect(Setting.computed.changed.call(vm)).toBe(false)
  })

  it('只上传有效大小的头像，更新头像不覆盖未保存的昵称', async () => {
    const vm = {userId: 3, notify: jest.fn(), $store: {commit: jest.fn()}}
    const upload = file => AvatarUpload.methods.upload.call(vm, file)
    const file = {type: 'image/png', name: 'avatar.png', size: 5 * 1024 * 1024}
    await upload({...file, size: file.size + 1})
    await upload({...file, size: 0})
    await upload({...file, type: 'text/plain'})
    expect(updateAvatar).not.toHaveBeenCalled()
    updateAvatar.mockResolvedValue({code: 1, avatar: '/avatorImages/new.png'})
    await upload(file)
    expect(updateAvatar).toHaveBeenCalledWith(3, file)
    expect(vm.$store.commit).toHaveBeenCalledWith('setAvatar', '/avatorImages/new.png')
    expect(vm.uploading).toBe(false)
  })
})
