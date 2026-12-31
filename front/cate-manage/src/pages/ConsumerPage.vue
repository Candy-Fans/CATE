<template>
  <div class="table">
    <div class="container">
      <div class="handle-box">
        <el-button type="danger" plain size="mini" v-if="$store.getters.hasPerm('consumer:remove')"
                   :disabled="!multipleSelection.length || deleting" @click="deleteUsers(multipleSelection)">批量删除</el-button>
        <el-input v-model="select_word" size="mini" placeholder="搜索登录账号或昵称"
                  class="handle-input"></el-input>
        <div class="handle-right">
          <el-button type="primary" size="mini" v-perm="'consumer:edit'"
                     @click="centerDialogVisible = true">添加新用户
          </el-button>
        </div>
      </div>
      <el-table size="mini" ref="multipleTable" border style="width:100%"
                height="680px" :data="data"
                @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="40" :selectable="canDelete"></el-table-column>
        <el-table-column label="用户图片" width="110" align="center">
          <template slot-scope="scope">
            <div class="consumer-img">
              <img :src="getUrl(scope.row.avatar)" style="width:100%"/>
            </div>
            <el-upload v-if="$store.getters.hasPerm('consumer:edit')" :action="uploadUrl(scope.row.id)"
                       :headers="uploadHeaders"
                       :before-upload="beforeAvatorUpload"
                       :on-success="handleAvatorSuccess">
              <el-button size="mini">更新图片</el-button>
            </el-upload>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="登录账号" width="145" align="center">
          <template slot-scope="{row}">
            {{ row.username }} <el-tag v-if="isSelf(row)" size="mini" type="info">本人</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="用户昵称" min-width="130" align="center" show-overflow-tooltip/>
        <el-table-column label="用户身份" min-width="140" align="center">
          <template slot-scope="{row}">
            <el-tag v-for="role in row.roleNames" :key="role" size="mini">{{ role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" width="88" align="center">
          <template slot-scope="{row}">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="mini">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="158" align="center"/>
        <el-table-column label="操作" width="350" align="center">
          <template slot-scope="{row}">
            <el-button size="mini" v-perm="'collect:list'" @click="getCollect(row.id)">收藏</el-button>
            <el-button size="mini" v-perm="'consumer:edit'" @click="handleEdit(row)">编辑</el-button>
            <template v-if="!isSelf(row)">
              <el-button size="mini" v-if="$store.getters.hasPerm('consumer:role')" type="primary"
                         :loading="loadingUserId === row.id" :disabled="loadingUserId !== null"
                         @click="openRoles(row)">修改身份</el-button>
              <el-button size="mini" v-if="$store.getters.hasPerm('consumer:status')"
                         @click="toggleStatus(row)">{{ row.status === 0 ? '停用' : '启用' }}</el-button>
              <el-button size="mini" v-if="canDelete(row)" type="danger" :disabled="deleting"
                         @click="deleteUsers([row])">删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          background
          layout="total,prev,pager,next"
          :current-page="currentPage"
          :page-size="pageSize"
          :total="tableData.length"
          @current-change="handleCurrentChange"
        >
        </el-pagination>
      </div>

      <el-dialog title="添加新用户" :visible.sync="centerDialogVisible" width="400px"
                 center>
        <el-form :model="registerForm" ref="registerForm" label-width="90px"
                 :rules="registrationRules">
          <el-form-item prop="username" label="登录账号" size="mini">
            <el-input v-model="registerForm.username" placeholder="例如 food_2026"></el-input>
            <div class="account-hint">3–20 位，英文字母开头，可用字母、数字、_ 和 -，不区分大小写，注册后不可修改。</div>
          </el-form-item>
          <el-form-item prop="password" label="密码" size="mini">
            <el-input type="password" v-model="registerForm.password"
                      placeholder="密码"></el-input>
          </el-form-item>
          <el-form-item prop="confirmPassword" label="确认密码" size="mini">
            <el-input type="password" v-model="registerForm.confirmPassword" placeholder="请再次输入密码"></el-input>
          </el-form-item>
          <el-form-item prop="captchaCode" label="验证码" size="mini">
            <div class="captcha-row">
              <el-input v-model.trim="registerForm.captchaCode" placeholder="图片字符" :maxlength="5" autocomplete="off" :disabled="addingConsumer"></el-input>
              <button type="button" class="captcha-button" :disabled="captchaLoading || addingConsumer" title="点击换一张" aria-label="刷新验证码" @click="refreshCaptcha">
                <img v-if="captchaImage" :src="captchaImage" alt="添加用户验证码">
                <span v-else>{{ captchaLoading ? '加载中' : '点击重试' }}</span>
              </button>
            </div>
            <div class="captcha-hint">不区分大小写，5 分钟有效；点击图片可更换</div>
          </el-form-item>
        </el-form>
        <span slot="footer">
                  <el-button size="mini"
                             @click="centerDialogVisible = false">取消</el-button>
                  <el-button size="mini" :loading="addingConsumer" :disabled="captchaLoading || !captchaId" @click="addConsumer">确定</el-button>
              </span>
      </el-dialog>

      <el-dialog :title="'修改身份 · ' + roleUser.username" :visible.sync="rolesVisible" width="440px"
                 :close-on-click-modal="false" :close-on-press-escape="!savingRole" :show-close="!savingRole">
        <p>当前身份：{{ currentIdentity }}</p>
        <el-alert v-if="currentRoles.length > 1" type="warning" :closable="false"
                  title="此账号有多个历史管理角色。选择并确认新身份后，将替换原有全部管理角色。"/>
        <el-radio-group v-model="selectedRoleId" class="identity-options" :disabled="savingRole">
          <el-radio v-for="role in roles" :key="role.id" :label="role.id" :disabled="role.status !== 0">
            {{ role.roleName }}{{ role.status === 0 ? '' : '（停用）' }}
          </el-radio>
        </el-radio-group>
        <span slot="footer">
          <el-button size="mini" :disabled="savingRole" @click="rolesVisible = false">取消</el-button>
          <el-button size="mini" type="primary" :loading="savingRole" :disabled="!canSaveRole" @click="saveRole">保存</el-button>
        </span>
      </el-dialog>

      <el-dialog title="修改用户" :visible.sync="editVisible" width="400px" center>
        <el-form :model="form" ref="form" label-width="90px" :rules="editRules">
          <el-form-item label="登录账号" size="mini">
            <span class="account-value">{{ form.username }}</span>
          </el-form-item>
          <el-form-item prop="nickname" label="用户昵称" size="mini">
            <el-input v-model="form.nickname" placeholder="公开显示的昵称"></el-input>
          </el-form-item>
          <el-form-item prop="password" label="密码" size="mini">
            <el-input type="password" v-model="form.password" placeholder="留空不修改"></el-input>
          </el-form-item>
        </el-form>
        <span slot="footer">
                  <el-button size="mini"
                             @click="editVisible = false">取消</el-button>
                  <el-button size="mini" @click="editSave">确定</el-button>
              </span>
      </el-dialog>

    </div>
  </div>
</template>

<script>
import {
  getAllConsumer,
  setConsumer,
  getRegistrationCaptcha,
  updateConsumer,
  delConsumer,
  getAllRole,
  getUserRoleIds,
  assignUserRole,
  setUserStatus
} from '../api/index'
import {mixin} from '../mixins/index'
import accountRules from '../../../account-rules'

export default {
  mixins: [mixin],
  data () {
    return {
      rolesVisible: false,
      roleUser: {},
      roles: [],
      currentRoles: [],
      selectedRoleId: null,
      loadingUserId: null,
      savingRole: false,
      deleting: false,
      centerDialogVisible: false, //添加弹窗是否显示
      editVisible: false,         //编辑弹窗是否显示
      registerForm: {      //添加框
        username: '',
        password: '',
        confirmPassword: '',
        captchaCode: ''
      },
      captchaId: '',
      captchaImage: '',
      captchaLoading: false,
      addingConsumer: false,
      form: {      //编辑框
        id: '',
        username: '',
        nickname: '',
        password: ''
      },
      users: [],
      select_word: '',
      pageSize: 5,    //分页每页大小
      currentPage: 1,  //当前页
      multipleSelection: [],   //哪些项已经打勾
      rules: {
        username: accountRules.username,
        password: [
          {required: true, message: '请输入密码', trigger: 'blur'}
        ],
        confirmPassword: [
          {required: true, message: '请再次输入密码', trigger: 'blur'},
          {validator: (rule, value, done) => done(value === this.registerForm.password ? undefined : new Error('两次密码不一致')), trigger: 'blur'}
        ]
      }
    }
  },
  computed: {
    currentIdentity () {
      return this.currentRoles.map(role => role.roleName + (role.status === 0 ? '' : '（停用）')).join('、')
    },
    selectedRole () {
      return this.roles.find(role => role.id === this.selectedRoleId && role.status === 0)
    },
    canSaveRole () {
      return !!this.selectedRole && !this.savingRole && !this.isSelf(this.roleUser) &&
        (this.currentRoles.length !== 1 || this.currentRoles[0].id !== this.selectedRoleId)
    },
    editRules () {
      return {nickname: accountRules.nickname}
    },
    //el-upload 走原生请求，需要手动带上 token
    uploadHeaders () {
      return {satoken: localStorage.getItem('satoken') || ''}
    },
    registrationRules () {
      return Object.assign({}, this.rules, {
        captchaCode: [
          {required: true, message: '请输入图片验证码', trigger: 'blur'},
          {pattern: /^[a-zA-Z0-9]{5}$/, message: '请输入 5 位图片字符', trigger: 'blur'}
        ]
      })
    },
    tableData () {
      const term = this.select_word.trim().toLowerCase()
      if (!term) return this.users
      return this.users.filter(user => [user.username, user.nickname].some(value => (value || '').toLowerCase().includes(term)))
    },
    //计算当前搜索结果表里的数据
    data () {
      return this.tableData.slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize)
    }
  },
  watch: {
    centerDialogVisible (visible) {
      if (visible) this.refreshCaptcha()
    },
    select_word () {
      this.currentPage = 1
    }
  },
  created () {
    this.getData()
  },
  methods: {
    isSelf (row) {
      return row.id === this.$store.state.user.id
    },
    canDelete (row) {
      return !this.isSelf(row) && this.$store.getters.hasPerm('consumer:remove')
    },
    async openRoles (row) {
      if (this.isSelf(row) || this.loadingUserId !== null || this.savingRole) return
      this.loadingUserId = row.id
      try {
        const [roles, selected] = await Promise.all([getAllRole(), getUserRoleIds(row.id)])
        const base = roles.data.find(role => role.roleKey === 'user')
        const assigned = roles.data.filter(role => selected.data.includes(role.id))
        if (!base || assigned.length !== selected.data.length) throw new Error('角色列表已变更')
        const managed = assigned.filter(role => role.roleKey !== 'user')
        this.roles = [base, ...roles.data.filter(role => role.roleKey !== 'user')]
        this.currentRoles = managed.length ? managed : [base]
        this.selectedRoleId = this.currentRoles.length === 1 ? this.currentRoles[0].id : null
        this.roleUser = row
        this.rolesVisible = true
      } catch (error) {
        this.notify('无法加载角色', 'error')
      } finally {
        this.loadingUserId = null
      }
    },
    async saveRole () {
      if (!this.canSaveRole) return
      const role = this.selectedRole
      const user = this.roleUser
      const warning = role.roleKey === 'super' ? '该账号将获得全部系统管理权限。'
        : this.currentRoles.some(item => item.roleKey === 'super') ? '该账号将失去超级管理员权限。' : ''
      this.savingRole = true
      try {
        await this.$confirm(`确认将「${user.username}」的身份从「${this.currentIdentity}」改为「${role.roleName}」？${warning}`,
          '确认身份变更', {type: 'warning', confirmButtonText: '确认修改', cancelButtonText: '取消'})
        const result = await assignUserRole(user.id, role.id)
        if (result.code !== 200) return this.notify(result.msg || '身份修改失败', 'error')
        this.rolesVisible = false
        this.getData()
        this.notify('身份已更新', 'success')
      } catch (error) {
        if (error !== 'cancel' && error !== 'close') this.notify((error.data && error.data.msg) || '身份修改失败', 'error')
      } finally {
        this.savingRole = false
      }
    },
    async toggleStatus (row) {
      if (this.isSelf(row)) return
      const action = row.status === 0 ? '停用' : '启用'
      try {
        await this.$confirm(`确认${action}账号 ${row.username}？`, '账号状态', {
          confirmButtonText: '确定', cancelButtonText: '取消'
        })
        await setUserStatus(row.id, row.status === 0 ? 1 : 0)
        this.getData()
        this.notify(`账号已${action}`, 'success')
      } catch (error) {
        if (error !== 'cancel' && error !== 'close') this.notify((error.data && error.data.msg) || '操作失败', 'error')
      }
    },
    async refreshCaptcha () {
      if (this.captchaLoading || this.addingConsumer) return
      this.captchaLoading = true
      this.captchaId = ''
      this.captchaImage = ''
      this.registerForm.captchaCode = ''
      try {
        const res = await getRegistrationCaptcha()
        if (res.code !== 1 || !res.captchaId || !res.image) throw new Error('验证码加载失败')
        this.captchaId = res.captchaId
        this.captchaImage = res.image
      } catch (err) {
        this.notify('验证码加载失败，请点击重试', 'error')
      } finally {
        this.captchaLoading = false
      }
    },
    //获取当前页
    handleCurrentChange (val) {
      this.currentPage = val
    },
    //查询所有用户
    getData () {
      getAllConsumer().then(res => {
        this.users = res
        this.currentPage = 1
      })
    },
    //添加用户
    addConsumer () {
      if (this.addingConsumer || this.captchaLoading || !this.captchaId) return
      this.$refs['registerForm'].validate(valid => {
        if (valid && !this.addingConsumer) {
          let params = new URLSearchParams()
          params.append('username', this.registerForm.username)
          params.append('password', this.registerForm.password)
          params.append('captchaId', this.captchaId)
          params.append('captchaCode', this.registerForm.captchaCode)
          this.addingConsumer = true
          setConsumer(params)
            .then(res => {
              this.addingConsumer = false
              if (res.code == 1) {
                this.$refs.registerForm.resetFields()
                this.centerDialogVisible = false
                this.getData()
                this.notify('添加成功', 'success')
              } else {
                this.notify(res.msg || '添加失败', 'error')
                this.refreshCaptcha()
              }
            })
            .catch(err => {
              this.addingConsumer = false
              this.notify((err.data && err.data.msg) || '添加失败，请检查网络后重试', 'error')
              this.refreshCaptcha()
            })
        }
      })

    },
    //弹出编辑页面
    handleEdit (row) {
      this.editVisible = true
      this.form = {
        id: row.id,
        username: row.username,
        nickname: row.nickname,
        password: ''
      }
    },
    //保存编辑页面修改的数据
    editSave () {
      this.$refs['form'].validate(valid => {
        if (valid) {
          let params = new URLSearchParams()
          const {id, nickname} = this.form
          params.append('id', id)
          params.append('nickname', nickname)
          if (this.form.password) params.append('password', this.form.password)
          updateConsumer(params)
            .then(res => {
              if (res.code == 1) {
                if (id === this.$store.state.user.id) this.$store.commit('setNickname', nickname)
                this.getData()
                this.editVisible = false
                this.notify('修改成功', 'success')
              } else {
                this.notify('修改失败', 'error')
              }
            })
            .catch(err => {
              this.notify((err.data && err.data.msg) || '修改失败', 'error')
            })
        }
      })
    },
    //更新图片
    uploadUrl (id) {
      return `${this.$store.state.HOST}/consumer/updateConsumerPic?id=${id}`
    },
    async deleteUsers (rows) {
      const targets = rows.filter(this.canDelete)
      if (!targets.length || this.deleting) return
      this.deleting = true
      try {
        const names = targets.map(row => row.username).join('、')
        await this.$confirm(`确认删除「${names}」？删除后无法恢复。`, '删除用户', {
          type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消'
        })
        for (const row of targets) {
          if (await delConsumer(row.id) !== true) throw new Error('删除失败')
        }
        this.notify('删除成功', 'success')
      } catch (error) {
        if (error === 'cancel' || error === 'close') return
        this.notify((error.data && error.data.msg) || '删除未完成，请核对用户列表', 'error')
      } finally {
        this.deleting = false
      }
      this.getData()
    },
    //转向该用户的收藏列表
    getCollect (id) {
      this.$router.push({path: '/collect', query: {id}})
    }
  }
}
</script>

<style scoped>
.account-value { overflow-wrap: anywhere; cursor: default; }
.account-hint { font-size: 12px; line-height: 18px; color: #606266; }
.identity-options {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 16px;
  margin: 18px 0;
}
.identity-options .el-radio {
  margin-left: 0;
}
.captcha-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
.captcha-row .el-input {
  flex: 1;
  min-width: 0;
}
.captcha-button {
  flex: 0 0 130px;
  height: 40px;
  padding: 0;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #fff;
  overflow: hidden;
}
.captcha-button img {
  display: block;
  width: 100%;
  height: 100%;
}
.captcha-hint {
  font-size: 12px;
  line-height: 20px;
  color: #606266;
}
.consumer-img {
  width: 100%;
  height: 80px;
  border-radius: 5px;
  margin-bottom: 5px;
  overflow: hidden;
}

.pagination {
  display: flex;
  justify-content: center;
}
/* 
.toggle-vip {
  padding-left: 12px;
} */

::v-deep .el-switch__label--right {
  font-weight: 700 !important;
  font-size: 16px;
}
</style>
