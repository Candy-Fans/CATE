<template>
  <div class="table">
    <div class="crumbs"><i class="el-icon-s-operation"></i>系统管理 / 菜单</div>
    <div class="container">
      <div class="handle-box">
        <el-button type="primary" size="mini" v-perm="'menu:add'" @click="openAdd(0)">新增菜单</el-button>
        <div class="handle-right">
          <el-button size="mini" @click="loadMenus">刷新</el-button>
        </div>
      </div>

      <el-table
        :data="menuTree"
        size="mini"
        border
        row-key="id"
        :tree-props="{children: 'children'}"
        v-loading="loading">
        <el-table-column prop="name" label="菜单名称" width="200"></el-table-column>
        <el-table-column label="类型" width="90" align="center">
          <template slot-scope="scope">
            <el-tag size="mini" :type="typeTag(scope.row.menuType)">{{ typeText(scope.row.menuType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由" width="150"></el-table-column>
        <el-table-column prop="component" label="组件" width="150"></el-table-column>
        <el-table-column prop="perms" label="权限标识" width="170"></el-table-column>
        <el-table-column prop="icon" label="图标" width="170"></el-table-column>
        <el-table-column prop="orderNum" label="排序" width="70" align="center"></el-table-column>
        <el-table-column label="显示" width="70" align="center">
          <template slot-scope="scope">{{ scope.row.visible === 0 ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center">
          <template slot-scope="scope">
            <el-button size="mini" v-perm="'menu:add'" @click="openAdd(scope.row.id)">新增</el-button>
            <el-button size="mini" v-perm="'menu:edit'" @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" v-perm="'menu:remove'" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="editVisible" width="520px" center>
      <el-form :model="form" label-width="90px" size="mini">
        <el-form-item label="上级菜单">
          <el-select v-model="form.parentId" placeholder="顶级菜单" style="width: 100%">
            <el-option :value="0" label="顶级菜单"></el-option>
            <el-option v-for="item in parentOptions" :key="item.id" :value="item.id" :label="item.label"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称">
          <el-input v-model="form.name" placeholder="如 窗口管理"></el-input>
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.menuType">
            <el-radio label="M">目录</el-radio>
            <el-radio label="C">菜单</el-radio>
            <el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由地址">
          <el-input v-model="form.path" placeholder="如 /FoodWindow，按钮留空"></el-input>
        </el-form-item>
        <el-form-item label="组件名">
          <el-input v-model="form.component" placeholder="如 FoodWindowPage"></el-input>
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="如 el-icon-document"></el-input>
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.perms" placeholder="如 foodWindow:add"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" :max="999"></el-input-number>
        </el-form-item>
        <el-form-item label="是否显示">
          <el-radio-group v-model="form.visible">
            <el-radio :label="0">显示</el-radio>
            <el-radio :label="1">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">正常</el-radio>
            <el-radio :label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button size="mini" @click="editVisible = false">取消</el-button>
        <el-button size="mini" type="primary" :loading="saving" @click="save">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {getAllMenu, addMenu, updateMenu, deleteMenu} from '../api'

export default {
  name: 'menu-page',
  data () {
    return {
      loading: false,
      saving: false,
      menuTree: [],
      editVisible: false,
      isEdit: false,
      dialogTitle: '新增菜单',
      form: this.emptyForm()
    }
  },
  computed: {
    //上级菜单只能是目录或菜单
    parentOptions () {
      const options = []
      const walk = (list, prefix) => {
        (list || []).forEach(item => {
          if (item.menuType !== 'F') {
            options.push({id: item.id, label: prefix + item.name})
          }
          if (item.children && item.children.length) {
            walk(item.children, prefix + item.name + ' / ')
          }
        })
      }
      walk(this.menuTree, '')
      return options
    }
  },
  created () {
    this.loadMenus()
  },
  methods: {
    emptyForm () {
      return {
        id: null,
        parentId: 0,
        name: '',
        menuType: 'C',
        path: '',
        component: '',
        icon: '',
        perms: '',
        orderNum: 0,
        visible: 0,
        status: 0
      }
    },
    loadMenus () {
      this.loading = true
      getAllMenu()
        .then(res => {
          this.menuTree = res.data || []
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    typeText (type) {
      return type === 'M' ? '目录' : (type === 'F' ? '按钮' : '菜单')
    },
    typeTag (type) {
      return type === 'M' ? 'warning' : (type === 'F' ? 'info' : 'success')
    },
    openAdd (parentId) {
      this.isEdit = false
      this.dialogTitle = '新增菜单'
      this.form = this.emptyForm()
      this.form.parentId = parentId || 0
      this.editVisible = true
    },
    openEdit (row) {
      this.isEdit = true
      this.dialogTitle = '编辑菜单'
      this.form = {
        id: row.id,
        parentId: row.parentId,
        name: row.name,
        menuType: row.menuType,
        path: row.path,
        component: row.component,
        icon: row.icon,
        perms: row.perms,
        orderNum: row.orderNum,
        visible: row.visible,
        status: row.status
      }
      this.editVisible = true
    },
    save () {
      if (!this.form.name) {
        this.$message.error('菜单名称不能为空')
        return
      }
      const params = new URLSearchParams()
      if (this.isEdit) {
        params.append('id', this.form.id)
      }
      params.append('parentId', this.form.parentId || 0)
      params.append('name', this.form.name)
      params.append('menuType', this.form.menuType)
      params.append('path', this.form.path || '')
      params.append('component', this.form.component || '')
      params.append('icon', this.form.icon || '')
      params.append('perms', this.form.perms || '')
      params.append('orderNum', this.form.orderNum || 0)
      params.append('visible', this.form.visible)
      params.append('status', this.form.status)
      this.saving = true
      const action = this.isEdit ? updateMenu(params) : addMenu(params)
      action
        .then(res => {
          if (res.code === 200) {
            this.$message.success(this.isEdit ? '修改成功' : '新增成功')
            this.editVisible = false
            this.loadMenus()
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
      this.$confirm('删除菜单会同时清除角色上的授权，确定删除？', '提示', {type: 'warning'})
        .then(() => deleteMenu(row.id))
        .then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadMenus()
          } else {
            this.$message.error(res.msg)
          }
        })
        .catch(() => {})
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
}</style>