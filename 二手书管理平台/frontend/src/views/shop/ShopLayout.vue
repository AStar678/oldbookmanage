<template>
  <div class="shop-layout">
    <!-- 顶部标题栏 - 暖橙渐变 -->
    <div class="shop-header">
      <div class="header-inner">
        <span class="header-icon">📚</span>
        <div class="header-text">
          <h1>二手书店</h1>
          <p class="subtitle">好书不贵，知识传承</p>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="shop-content">
      <router-view />
    </div>

    <!-- 底部导航 - 暖橙高亮 -->
    <div class="shop-tabbar">
      <div class="tab-item" :class="{ active: $route.path === '/shop' || $route.path === '/shop/home' }" @click="$router.push('/shop/home')">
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
      <div class="tab-item" :class="{ active: $route.path === '/shop/return' }" @click="$router.push('/shop/return')">
        <el-icon><Switch /></el-icon>
        <span>退换货</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { HomeFilled, ShoppingCart, Document, Switch } from '@element-plus/icons-vue'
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
  background: #FFF5F0;
}
.shop-header {
  background: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%);
  padding: 18px 16px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 12px rgba(255,107,107,0.25);
}
.header-inner {
  display: flex;
  align-items: center;
  gap: 12px;
}
.header-icon {
  font-size: 32px;
  line-height: 1;
}
.header-text h1 {
  margin: 0;
  font-size: 20px;
  color: #fff;
  font-weight: 700;
  letter-spacing: 1px;
}
.subtitle {
  margin: 2px 0 0 0;
  font-size: 12px;
  color: rgba(255,255,255,0.85);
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
  border-top: 1px solid #FFE8E0;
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
  padding: 4px 8px;
  transition: color 0.2s;
}
.tab-item.active {
  color: #FF6B6B;
}
.tab-item .el-icon {
  font-size: 20px;
}
.badge {
  position: absolute;
  top: -2px;
  right: 8px;
  background: #FF6B6B;
  color: #fff;
  font-size: 10px;
  padding: 0 6px;
  border-radius: 10px;
  min-width: 16px;
  text-align: center;
  box-shadow: 0 1px 4px rgba(255,107,107,0.4);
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
