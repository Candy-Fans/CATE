<template>
  <main class="setting">
    <header class="profile-heading">
      <h1>基本资料</h1>
      <el-button type="text" icon="el-icon-lock" :aria-expanded="String(editPassword)"
                 :disabled="saving" @click="togglePassword">
        {{ editPassword ? '取消修改密码' : '修改密码' }}
      </el-button>
    </header>
    <el-form ref="registerForm" class="profile-form" :model="registerForm" :rules="rules"
             label-width="96px" label-position="left" hide-required-asterisk @submit.native.prevent="saveMsg">
      <el-form-item label="用户头像">
        <avatar-upload />
      </el-form-item>
      <el-form-item label="登录账号">
        <span class="profile-value">{{ username }}</span>
        <span class="immutable"><i class="el-icon-lock"></i> 不可修改</span>
      </el-form-item>
      <el-form-item prop="nickname" label="用户昵称" for="profile-nickname">
        <el-input id="profile-nickname" v-model="registerForm.nickname" :disabled="saving"
                  placeholder="请输入昵称" :maxlength="20" show-word-limit />
        <p class="nickname-hint">评论区将显示此昵称。可用 2–20 个汉字、字母、数字、_ 或 -。</p>
      </el-form-item>
      <el-form-item label="注册时间">
        <time class="profile-value">{{ createTime }}</time>
      </el-form-item>
      <el-form-item v-if="editPassword" label="新密码" for="profile-password">
        <el-input id="profile-password" v-model="registerForm.password" :disabled="saving" type="password"
                  autocomplete="new-password" placeholder="留空不修改" show-password />
      </el-form-item>
      <el-form-item class="profile-actions">
        <el-button type="primary" native-type="submit" :loading="saving" :disabled="!changed">保存修改</el-button>
        <el-button :disabled="saving" @click="$router.go(-1)">取消</el-button>
      </el-form-item>
    </el-form>
  </main>
</template>

<script>
import {mapGetters} from 'vuex'
import {rules} from '../assets/data/form'
import {mixin} from '../mixins'
import {updateUserMsg} from '../api/index'
import AvatarUpload from '../components/Upload'

export default {
  name: 'setting',
  components: {AvatarUpload},
  mixins: [mixin],
  data () {
    return {
      registerForm: {nickname: this.$store.getters.nickname, password: ''},
      rules: {nickname: rules.nickname},
      editPassword: false,
      saving: false
    }
  },
  computed: {
    ...mapGetters(['username', 'createTime', 'nickname']),
    changed () {
      return this.registerForm.nickname !== this.nickname || !!this.registerForm.password.trim()
    }
  },
  methods: {
    togglePassword () {
      this.editPassword = !this.editPassword
      this.registerForm.password = ''
    },
    saveMsg () {
      if (!this.changed || this.saving) return
      this.$refs.registerForm.validate(async valid => {
        if (!valid || this.saving) return
        const {nickname, password} = this.registerForm
        const params = new URLSearchParams()
        params.append('id', this.userId)
        if (nickname !== this.nickname) params.append('nickname', nickname)
        if (password.trim()) params.append('password', password)
        this.saving = true
        try {
          const res = await updateUserMsg(params)
          if (res.code !== 1) return this.notify(res.msg || '修改失败', 'error')
          if (params.has('nickname')) this.$store.commit('setNickname', nickname)
          this.registerForm.password = ''
          this.editPassword = false
          this.notify('修改成功', 'success')
        } catch (err) {
          this.notify((err.data && err.data.msg) || '修改失败', 'error')
        } finally {
          this.saving = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/setting.scss';
</style>
