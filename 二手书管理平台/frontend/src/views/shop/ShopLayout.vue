<template>
  <div class="shop-layout">
    <!-- 顶部标题栏 -->
    <div class="shop-header">
      <h1>二手书店</h1>
    </div>

    <!-- 主内容区 -->
    <div class="shop-content">
      <router-view />
    </div>

    <!-- 底部导航 -->
    <div class="shop-tabbar">
      <div class="tab-item" :class="{ active: $route.path === '/shop' }" @click="$router.push('/shop')">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="tab-item" :class="{ active: $route.path === '/shop/cart' }" @click="$router.push('/shop/cart')">
        <el-icon><ShoppingCart /></el-icon>
        <span>购物车</span>
        <span v-if="cartCount > 0" class="badge">{{ cartCount }}</span>
      </div>
      <div class="tab-item" :class="{ active: $route.path === '/shop/orders' }" @click="$router.push('/shop/orders')">
        <el-icon><Document /></el-icon>
        <span>我的订单</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { HomeFilled, ShoppingCart, Document } from '@element-plus/icons-vue'
import { computed } from 'vue'

const cartCount = computed(() => {
  const cart = JSON.parse(localStorage.getItem('shopCart') || '[]')
  return cart.length
})
</script>

<style scoped>
.shop-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}
.shop-header {
  background: #fff;
  padding: 12px 16px;
  text-align: center;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 100;
}
.shop-header h1 {
  margin: 0;
  font-size: 18px;
  color: #333;
}
.shop-content {
  flex: 1;
  padding-bottom: 60px;
  overflow-y: auto;
}
.shop-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 56px;
  background: #fff;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: space-around;
  align-items: center;
  z-index: 100;
}
.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  color: #999;
  cursor: pointer;
  position: relative;
  padding: 4px 16px;
}
.tab-item.active {
  color: #409EFF;
}
.tab-item .el-icon {
  font-size: 20px;
}
.badge {
  position: absolute;
  top: -2px;
  right: 8px;
  background: #f56c6c;
  color: #fff;
  font-size: 10px;
  padding: 0 6px;
  border-radius: 10px;
  min-width: 16px;
  text-align: center;
}

@media (min-width: 768px) {
  .shop-layout {
    max-width: 480px;
    margin: 0 auto;
    box-shadow: 0 0 20px rgba(0,0,0,0.1);
  }
  .shop-tabbar {
    max-width: 480px;
    margin: 0 auto;
  }
}
</style>
