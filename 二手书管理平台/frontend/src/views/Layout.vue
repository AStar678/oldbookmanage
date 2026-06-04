<template>
  <el-container class="layout">
    <el-aside width="200px" class="aside">
      <div class="logo">二手书管理</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/agent">
          <el-icon><User /></el-icon>
          <span>代理管理</span>
        </el-menu-item>
        <el-menu-item index="/book">
          <el-icon><Collection /></el-icon>
          <span>书籍价格</span>
        </el-menu-item>
        <el-menu-item index="/inbound">
          <el-icon><Box /></el-icon>
          <span>收书入库</span>
        </el-menu-item>
        <el-menu-item index="/inventory">
          <el-icon><Goods /></el-icon>
          <span>库存管理</span>
        </el-menu-item>
        <el-menu-item index="/order">
          <el-icon><ShoppingCart /></el-icon>
          <span>销售订单</span>
        </el-menu-item>
        <el-menu-item index="/order/create">
          <el-icon><Plus /></el-icon>
          <span>创建订单</span>
        </el-menu-item>
        <el-menu-item index="/exchange">
          <el-icon><Refresh /></el-icon>
          <span>换货管理</span>
        </el-menu-item>
        <el-menu-item index="/recycle">
          <el-icon><CircleCheck /></el-icon>
          <span>回收审核</span>
        </el-menu-item>
        <el-menu-item index="/course-manage">
          <el-icon><Reading /></el-icon>
          <span>课程教材</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-right">
          <span>{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
          <el-button link @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store/user'
import { DataLine, User, Collection, Box, Goods, ShoppingCart, Plus, Refresh, CircleCheck, Reading } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background: #304156;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #1f2d3d;
}
.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  justify-content: flex-end;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.main {
  background: #f0f2f5;
}
</style>
