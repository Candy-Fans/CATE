<template>
  <div class="table">
    <div class="crumbs"><i class="el-icon-s-check"></i>系统管理 / 角色</div>
    <div class="container">
      <div class="handle-box">
        <el-button type="primary" size="mini" v-perm="'role:add'" @click="openAdd">新增角色</el-button>
      </div>

      <el-table :data="tableData" border size="mini" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" align="center"></el-table-column>
        <el-table-column prop="roleKey" label="角色标识" width="150"></el-table-column>
        <el-table-column prop="roleName" label="角色名称" width="160"></el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'info'" size="mini">
              {{ scope.row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注"></el-table-column>
        <el-table-column label="操作" width="260" align="center">
          <template slot-scope="scope">
            <el-button size="mini" v-perm="'role:edit'" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="primary" v-if="!['user', 'super'].includes(scope.row.roleKey)" v-perm="'role:menu'" @click="openAssign(scope.row)">分配菜单</el-button>
            <el-button size="mini" type="danger" v-if="!['user', 'super'].includes(scope.row.roleKey)" v-perm="'role:remove'" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="editVisible" width="460px" center>
      <el-form :model="form" label-width="90px" size="mini">
        <el-form-item label="角色标识">
          <el-input v-model="form.roleKey" :disabled="isEdit" placeholder="如 operator"></el-input>
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="form.roleName" placeholder="如 运营"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status" :disabled="isEdit && ['user', 'super'].includes(form.roleKey)">
            <el-radio :label="0">正常</el-radio>
            <el-radio :label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button size="mini" @click="editVisible = false">取消</el-button>
        <el-button size="mini" type="primary" :loading="saving" @click="save">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="分配菜单" :visible.sync="assignVisible" width="460px" center>
      <div class="assign-tip">角色：{{ assignRole.roleName }}（超级管理员默认拥有全部权限）</div>
      <el-tree
        ref="menuTree"
        :data="menuTree"
        show-checkbox
        node-key="id"
        default-expand-all
        :props="{label: 'name', children: 'children'}">
      </el-tree>
      <span slot="footer">
        <el-button size="mini" @click="assignVisible = false">取消</el-button>
        <el-button size="mini" type="primary" :loading="saving" @click="saveAssign">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {getAllRole, addRole, updateRole, deleteRole, getAllMenu, getRoleMenuIds, assignRoleMenus} from '../api'

export default {
  name: 'role-page',
  data () {
    return {
      loading: false,
      saving: false,
      tableData: [],
      menuTree: [],
      editVisible: false,
      assignVisible: false,
      isEdit: false,
      dialogTitle: '新增角色',
      form: {
        id: null,
        roleKey: '',
        roleName: '',
        status: 0,
        remark: ''
      },
      assignRole: {id: null, roleName: ''}
    }
  },
  created () {
    this.loadRoles()
    this.loadMenus()
  },
  methods: {
    loadRoles () {
      this.loading = true
      getAllRole()
        .then(res => {
          this.tableData = res.data || []
        })
        .finally(() => {
          this.loading = false
        })
    },
    loadMenus () {
      getAllMenu()
        .then(res => {
          this.menuTree = res.data || []
        })
        .catch(() => {})
    },
    openAdd () {
      this.isEdit = false
      this.dialogTitle = '新增角色'
      this.form = {id: null, roleKey: '', roleName: '', status: 0, remark: ''}
      this.editVisible = true
    },
    openEdit (row) {
      this.isEdit = true
      this.dialogTitle = '编辑角色'
      this.form = {
        id: row.id,
        roleKey: row.roleKey,
        roleName: row.roleName,
        status: row.status,
        remark: row.remark
      }
      this.editVisible = true
    },
    save () {
      if (!this.form.roleKey || !this.form.roleName) {
        this.$message.error('角色标识和名称不能为空')
        return
      }
      this.saving = true
      const params = new URLSearchParams()
      if (this.isEdit) {
        params.append('id', this.form.id)
      }
      params.append('roleKey', this.form.roleKey)
      params.append('roleName', this.form.roleName)
      params.append('status', this.form.status)
      params.append('remark', this.form.remark || '')
      const action = this.isEdit ? updateRole(params) : addRole(params)
      action
        .then(res => {
          if (res.code === 200) {
            this.$message.success(this.isEdit ? '修改成功' : '新增成功')
            this.editVisible = false
            this.loadRoles()
          } else {
            this.$message.error(res.msg)
          }
        })
        .catch(err => {
          this.$message.error((err && err.data && err.data.msg) || '保存失败')
        })
        .finally(() => {
          this.saving = false
        })
    },
    handleDelete (row) {
      this.$confirm('删除后该角色的授权关系一并清除，确定删除？', '提示', {type: 'warning'})
        .then(() => deleteRole(row.id))
        .then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadRoles()
          } else {
            this.$message.error(res.msg)
          }
        })
        .catch(() => {})
    },
    openAssign (row) {
      if (row.roleKey === 'super') {
        this.$message.info('超级管理员默认拥有全部权限，无需分配')
        return
      }
      this.assignRole = {id: row.id, roleName: row.roleName}
      this.assignVisible = true
      this.$nextTick(() => {
        this.$refs.menuTree.setCheckedKeys([])
        getRoleMenuIds(row.id)
          .then(res => {
            const ids = res.data || []
            // 只勾选叶子，父节点由 el-tree 自动联动
            const leafIds = this.collectLeafIds(this.menuTree, ids)
            this.$refs.menuTree.setCheckedKeys(leafIds)
          })
          .catch(() => {})
      })
    },
    collectLeafIds (nodes, allowed) {
      const result = []
      const walk = (list) => {
        (list || []).forEach(node => {
          if (node.children && node.children.length) {
            walk(node.children)
          } else if (allowed.indexOf(node.id) > -1) {
            result.push(node.id)
          }
        })
      }
      walk(nodes)
      return result
    },
    saveAssign () {
      if (!this.assignRole.id) return
      const checked = this.$refs.menuTree.getCheckedKeys()
      const half = this.$refs.menuTree.getHalfCheckedKeys()
      this.saving = true
      assignRoleMenus(this.assignRole.id, checked.concat(half))
        .then(res => {
          if (res.code === 200) {
            this.$message.success('分配成功，刷新页面即可更新菜单')
            this.assignVisible = false
          } else {
            this.$message.error(res.msg)
          }
        })
        .catch(err => {
          this.$message.error((err && err.data && err.data.msg) || '分配失败')
        })
        .finally(() => {
          this.saving = false
        })
    }
  }
}
</script>

<style scoped>
.table {
  width: 100%;
  font-size: 14px;
}
.container {
  padding: 20px;
  background: #fff;
}.assign-tip {
  margin-bottom: 10px;
  color: #606266;
  font-size: 13px;
}
</style>