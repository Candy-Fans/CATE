import accountRules from '../../../../account-rules'

export const rules = {
  username: accountRules.username,
  nickname: accountRules.nickname,
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'}
  ]
}
