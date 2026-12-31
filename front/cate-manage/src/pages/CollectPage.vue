<template>
  <div class="table">
    <div class="crumbs">
      <i class="el-icon-tickets"></i>收藏信息
    </div>
    <div class="container">
      <div class="handle-box">
        <el-button type="danger" plain size="mini" v-perm="'collect:remove'" @click="delAll">批量删除</el-button>
        <el-input v-model="select_word" size="mini" placeholder="筛选菜品名称"
                  class="handle-input"></el-input>
      </div>
      <el-table size="mini" ref="multipleTable" border style="width:100%"
                height="680px" :data="tableData"
                @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="40"></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="90" align="center"
                         v-if="!userId"></el-table-column>
        <el-table-column prop="name" label="窗口-美食名"
                         align="center"></el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template slot-scope="scope">
            <el-button size="mini" type="danger" v-perm="'collect:remove'" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog title="删除美食" :visible.sync="delVisible" width="300px" center>
        <div align="center">删除不可恢复，是否确定删除？</div>
        <span slot="footer">
                  <el-button size="mini"
                             @click="delVisible = false">取消</el-button>
                  <el-button size="mini" @click="deleteRow">确定</el-button>
              </span>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import {mixin} from '../mixins/index'
import {foodOfFoodId, getCollectOfUserId, getAllCollect, deleteCollection} from '../api/index'

export default {
  mixins: [mixin],
  props: ['id'],
  data () {
    return {
      userId: null,               //为空表示查看全部用户的收藏
      delVisible: false,          //删除弹窗是否显示
      tableData: [],
      tempData: [],
      select_word: '',
      idx: -1,          //当前选择项
      multipleSelection: [],   //哪些项已经打勾
    }
  },
  watch: {
    //侧边栏再次点进来时组件会被复用，这里重新按新的 query 取数
    '$route.query.id': function () {
      this.userId = this.$route.query.id ? parseInt(this.$route.query.id) : null
      this.getData()
    },
    //搜索框里面的内容发生变化的时候，搜索结果table列表的内容跟着它的内容发生变化
    select_word: function () {
      if (this.select_word === '') {
        this.tableData = this.tempData
      } else {
        this.tableData = []
        for (let item of this.tempData) {
          if (item.name.includes(this.select_word)) {
            this.tableData.push(item)
          }
        }
      }
    }
  },
  created () {
    //从用户页点进来带 userId，直接进来则展示全部收藏
    this.userId = this.$route.query.id ? parseInt(this.$route.query.id) : null
    this.getData()
  },
  methods: {
    //查询收藏的美食：指定用户走用户收藏，否则走全部收藏
    getData () {
      this.tempData = []
      this.tableData = []
      const req = this.userId ? getCollectOfUserId(this.userId) : getAllCollect()
      req.then(res => {
        for (let item of (res || [])) {
          this.getFood(item)
        }
      })
    },
    //根据收藏记录查美食对象，放到tempData和tableData里面
    getFood (item) {
      foodOfFoodId(item.foodId)
        .then(res => {
          //删除时要按收藏记录里的用户来删，全部收藏视图下每行用户不同
          res.userId = item.userId
          this.tempData.push(res)
          this.tableData.push(res)
        })
        .catch(err => {
          console.log(err)
        })
    },
    //删除一条美食
    deleteRow () {
      deleteCollection(this.userId || this.idx.userId, this.idx.id)
        .then(res => {
          if (res) {
            this.getData()
            this.notify('删除成功', 'success')
          } else {
            this.notify('删除失败', 'error')
          }
        })
        .catch(err => {
          console.log(err)
        })
      this.delVisible = false
    },
    //批量删除已经选择的项
    delAll () {
      for (let item of this.multipleSelection) {
        this.handleDelete(item)
        this.deleteRow()
      }
      this.multipleSelection = []
    }
  }
}
</script>

<style scoped>
.handle-input {
  width: 300px;
  display: inline-block;
}
</style>
