<template>
  <div class="sidebar">
    <el-menu
      class="sidebar-el-menu"
      :default-active="onRoutes"
      :collapse="collapse"
      background-color="#334256"
      text-color="#ffffff"
      active-text-color="#20a0ff"
      router
    >
      <template v-for="item in menus">
        <el-submenu v-if="item.children && item.children.length" :index="item.path || String(item.id)" :key="'dir-' + item.id">
          <template slot="title">
            <i :class="item.icon" style="font-size: 26px"></i>
            <span slot="title">{{ item.name }}</span>
          </template>
          <el-menu-item v-for="child in item.children" :index="child.path" :key="child.id">
            <i :class="child.icon"></i>
            {{ child.name }}
          </el-menu-item>
        </el-submenu>
        <el-menu-item v-else :index="item.path" :key="item.id">
          <i :class="item.icon" style="font-size: 30px"></i>
          {{ item.name }}
        </el-menu-item>
      </template>
    </el-menu>
  </div>
</template>

<script>
import bus from '../assets/js/bus'

export default {
  data () {
    return {
      collapse: false
    }
  },
  computed: {
    //菜单由后端按「用户 → 角色 → 菜单」下发
    menus () {
      return this.$store.state.menus || []
    },
    onRoutes () {
      return this.$route.path
    }
  },
  created () {
    //通过Bus进行组件间的通信，来折叠侧边栏
    bus.$on('collapse', msg => {
      this.collapse = msg
    })
  }
}
</script>

<style scoped>
.sidebar {
  display: block;
  position: absolute;
  left: 0;
  top: 70px;
  bottom: 0;
  background-color: #334256;
  overflow-y: scroll;
}

.sidebar::-webkit-scrollbar {
  width: 0;
}

.sidebar-el-menu:not(.el-menu--collapse) {
  width: 150px;
}

.sidebar > ul {
  height: 100%;
}
</style>