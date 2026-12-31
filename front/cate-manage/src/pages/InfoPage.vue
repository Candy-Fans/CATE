<template>
  <div>
    <el-row :gutter="20" class="mgb20">
      <el-col v-if="$store.getters.hasPerm('consumer:list')" :span="6">
        <el-card>
          <div class="grid-content">
            <div class="grid-cont-center">
              <div class="grid-num">{{ consumerCount }}</div>
              <div>用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col v-if="$store.getters.hasPerm('food:list')" :span="6">
        <el-card>
          <div class="grid-content">
            <div class="grid-cont-center">
              <div class="grid-num">{{ foodCount }}</div>
              <div>美食总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="grid-content">
            <div class="grid-cont-center">
              <div class="grid-num">{{ foodWindowCount }}</div>
              <div>窗口数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="grid-content">
            <div class="grid-cont-center">
              <div class="grid-num">{{ foodListCount }}</div>
              <div>美食合集数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="mgb20">
      <el-col v-if="$store.getters.hasPerm('consumer:list')" :span="12">
        <h3 class="mgb20">账号状态分布</h3>
        <div style="background-color:white">
          <ve-pie :data="accountStatus" :theme="options"></ve-pie>
        </div>
      </el-col>
      <el-col :span="12">
        <h3 class="mgb20">美食合集类型分布</h3>
        <div style="background-color:white">
          <ve-histogram :data="foodStyle" :extend="countAxis"></ve-histogram>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="mgb20">
      <el-col :span="12">
        <h3 class="mgb20">窗口餐厅分布比例</h3>
        <div style="background-color:white">
          <ve-pie :data="windowsByCanteen"></ve-pie>
        </div>
      </el-col>
      
    </el-row>
  </div>
</template>
<script>
import {
  getAllConsumer,
  allFood,
  getAllFoodWindow,
  getAllFoodList
} from '../api/index'

export default {
  data () {
    return {
      consumerCount: 0,       // 用户总数
      foodCount: 0,           // 美食总数
      foodWindowCount: 0,         // 窗口数量
      foodListCount: 0,        // 美食合集数量
      accountStatus: {
        columns: ['状态', '总数'],
        rows: [
          {'状态': '正常', '总数': 0},
          {'状态': '停用', '总数': 0}
        ]
      },
      options: {
        color: ['#87cefa', '#ffc0cb']
      },
      countAxis: {yAxis: {min: 0, minInterval: 1}},
      foodStyle: {           //按美食合集风格分类
        columns: ['类别', '总数'],
        rows: [
          {'类别': '饺子馄饨', '总数': 0},
          {'类别': '炸鸡汉堡', '总数': 0},
          {'类别': '特色小吃', '总数': 0},
          {'类别': '米饭快餐', '总数': 0},
          {'类别': '暖胃粉丝汤', '总数': 0},
          {'类别': '麻辣烫冒菜', '总数': 0},
        ]
      },
      windowsByCanteen: {           //按所属餐厅分类的窗口数
        columns: ['窗口餐厅', '总数'],
        rows: [
          {'窗口餐厅': '东餐厅', '总数': 0},
          {'窗口餐厅': '西餐厅', '总数': 0},
        ]
      },
      
    }
  },
  created () {

  },
  mounted () {
    //没有用户管理权限的账号不请求用户列表，避免 403 提示
    if (this.$store.getters.hasPerm('consumer:list')) {
      this.getConsumer()
    }
    if (this.$store.getters.hasPerm('food:list')) this.getFood()
    this.getFoodWindow()
    this.getFoodList()
  },
  methods: {
    getConsumer () {                     //用户总数
      getAllConsumer().then(res => {
        this.consumerCount = res.length
        this.accountStatus.rows[0]['总数'] = res.filter(item => item.status === 0).length
        this.accountStatus.rows[1]['总数'] = res.filter(item => item.status === 1).length
      })
    },
    getFood () {                      //美食总数
      allFood().then(res => {
        this.foodCount = res.length
      })
    },
    getFoodWindow () {                      //窗口数量
      getAllFoodWindow().then(res => {
        this.foodWindowCount = res.length
        this.windowsByCanteen.rows[0]['总数'] = res.filter(item => item.canteenCode === 0).length
        this.windowsByCanteen.rows[1]['总数'] = res.filter(item => item.canteenCode === 1).length
        
      })
    },

    getFoodList () {                    //美食合集数量
      getAllFoodList().then(res => {
        this.foodListCount = res.length
        for (let item of res) {
          this.getByStyle(item.style)
        }
      })
    },
    getByStyle (style) {              //根据美食合集风格获取数量
      for (let item of this.foodStyle.rows) {
        if (style.includes(item['类别'])) {
          item['总数']++
        }
      }
    },
    
  }
}

</script>

<style scoped>
.grid-content {
  display: flex;
  align-items: center;
  height: 50px;
}

.grid-cont-center {
  flex: 1;
  text-align: center;
  font-size: 14px;
  color: darkgray;
}

.grid-num {
  font-size: 30px;
  font-weight: bold;
}
</style>
