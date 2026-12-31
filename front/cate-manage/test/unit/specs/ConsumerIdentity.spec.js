import Vue from 'vue'
import ConsumerPage from '@/pages/ConsumerPage.vue'
import {getAllConsumer, getAllRole, getUserRoleIds, assignUserRole, delConsumer, setUserStatus, updateConsumer} from '@/api/index'

jest.mock('@/api/index', () => ({
  getAllConsumer: jest.fn(),
  getAllRole: jest.fn(),
  getUserRoleIds: jest.fn(),
  assignUserRole: jest.fn(),
  delConsumer: jest.fn(),
  updateConsumer: jest.fn(),
  setUserStatus: jest.fn()
}))

const roles = [
  {id: 1, roleKey: 'super', roleName: '超级管理员', status: 0},
  {id: 2, roleKey: 'operator', roleName: '运营', status: 0},
  {id: 3, roleKey: 'viewer', roleName: '只读管理员', status: 0},
  {id: 4, roleKey: 'user', roleName: '普通用户', status: 0}
]
const self = {id: 1, username: 'demo-admin'}
const other = {id: 2, username: 'ops', nickname: '米饭加蛋'}

describe('用户管理的身份保护', () => {
  let page
  beforeEach(() => {
    jest.clearAllMocks()
    getAllConsumer.mockImplementation(() => Promise.resolve([self, other]))
    getAllRole.mockImplementation(() => Promise.resolve({data: roles}))
    assignUserRole.mockImplementation(() => Promise.resolve({code: 200}))
    delConsumer.mockImplementation(() => Promise.resolve(true))
    page = new (Vue.extend(ConsumerPage))()
    page.$store = {state: {user: self}, getters: {hasPerm: () => true}}
    page.$confirm = jest.fn(() => Promise.resolve())
    page.$notify = jest.fn()
  })

  it('新增只需精简表单，编辑时不带旧资料或原密码', () => {
    expect(Object.keys(page.registerForm)).toEqual(['username', 'password', 'confirmPassword', 'captchaCode'])
    page.registerForm.password = 'demo-pass'
    const check = page.registrationRules.confirmPassword[1].validator
    check(null, 'different', err => expect(err.message).toBe('两次密码不一致'))
    check(null, 'demo-pass', err => expect(err).toBeUndefined())
    page.handleEdit(other)
    expect(page.form).toEqual({id: other.id, username: other.username, nickname: other.nickname, password: ''})
  })

  it('按登录账号或昵称搜索，编辑只提交昵称和可选的新密码', async () => {
    await Vue.nextTick()
    page.select_word = 'OPS'
    expect(page.tableData).toEqual([other])
    page.select_word = '加蛋'
    expect(page.tableData).toEqual([other])
    page.handleEdit(other)
    page.form.nickname = '吃饱了'
    page.$refs.form = {validate: callback => callback(true)}
    updateConsumer.mockImplementation(() => Promise.resolve({code: 1}))
    page.editSave()
    expect(Array.from(updateConsumer.mock.calls[0][0].entries())).toEqual([['id', '2'], ['nickname', '吃饱了']])
  })

  it('本人不能修改身份、停用或被批量删除', async () => {
    expect(page.canDelete(self)).toBe(false)
    await page.openRoles(self)
    await page.toggleStatus(self)
    expect(getUserRoleIds).not.toHaveBeenCalled()
    expect(setUserStatus).not.toHaveBeenCalled()
    await page.deleteUsers([self, other])
    expect(delConsumer).toHaveBeenCalledTimes(1)
    expect(delConsumer).toHaveBeenCalledWith(other.id)
  })

  it('不默认覆盖多角色，确认后仅提交所选身份', async () => {
    getUserRoleIds.mockImplementation(() => Promise.resolve({data: [1, 2, 3, 4]}))
    await page.openRoles(other)
    expect(page.currentIdentity).toBe('超级管理员、运营、只读管理员')
    expect(page.selectedRoleId).toBeNull()
    expect(page.canSaveRole).toBe(false)
    page.selectedRoleId = 2
    page.$confirm.mockImplementationOnce(() => Promise.reject('cancel'))
    await page.saveRole()
    expect(assignUserRole).not.toHaveBeenCalled()
    expect(page.rolesVisible).toBe(true)
    await page.saveRole()
    expect(page.$confirm.mock.calls[1][0]).toContain('失去超级管理员权限')
    expect(assignUserRole).toHaveBeenCalledWith(other.id, 2)
    expect(page.rolesVisible).toBe(false)
  })

  it('显示单一管理身份，选择普通用户可撤销管理权限', async () => {
    getUserRoleIds.mockImplementation(() => Promise.resolve({data: [4, 2]}))
    await page.openRoles(other)
    expect(page.currentIdentity).toBe('运营')
    expect(page.canSaveRole).toBe(false)
    page.selectedRoleId = 4
    await page.saveRole()
    expect(assignUserRole).toHaveBeenCalledWith(other.id, 4)
  })
})
