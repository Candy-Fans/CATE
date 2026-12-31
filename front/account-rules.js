// 两个独立前端共用创建账号及修改昵称的规则；旧账号登录不走创建校验。
module.exports = {
  username: [
    {required: true, message: '请输入登录账号', trigger: 'blur'},
    {pattern: /^[A-Za-z][A-Za-z0-9_-]{2,19}$/, message: '请按上方格式填写登录账号', trigger: 'blur'}
  ],
  nickname: [
    {required: true, message: '请输入昵称', trigger: 'blur'},
    {pattern: /^[\u3400-\u4dbf\u4e00-\u9fffA-Za-z0-9_-]{2,20}$/, message: '限 2–20 个汉字、字母、数字、_ 或 -', trigger: 'blur'},
    {
      trigger: 'blur',
      validator: function (rule, value, done) {
        var compact = (value || '').replace(/[_-]/g, '')
        if (!compact || /官方|管理员|客服|系统通知|系统公告|admin|official/i.test(compact)) {
          return done(new Error('昵称不能仅含符号或使用官方保留称谓'))
        }
        done()
      }
    }
  ]
}
