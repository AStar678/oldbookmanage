<template>
  <div class="seller-layout">
    <!-- 顶部标题栏 - 青绿深色 -->
    <div class="seller-header">
      <div class="header-inner">
        <span class="header-icon">♻️</span>
        <div class="header-text">
          <h1>二手书回收</h1>
          <p class="subtitle">闲置变现 · 绿色循环</p>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="seller-content">
      <router-view />
    </div>

    <!-- 底部导航 - 青绿高亮 -->
    <div class="seller-tabbar">
      <div class="tab-item" :class="{ active: $route.path === '/seller' || $route.path === '/seller/submit' }" @click="$router.push('/seller/submit')">
        <el-icon><Plus /></el-icon>
        <span>提交申请</span>
      </div>
      <div class="tab-item" :class="{ active: $route.path === '/seller/requests' }" @click="$router.push('/seller/requests')">
        <el-icon><List /></el-icon>
        <span>我的申请</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Plus, List } from '@element-plus/icons-vue'
</script>

<style scoped>
.seller-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #F0FFF4;
}
.seller-header {
  background: linear-gradient(135deg, #059669 0%, #10B981 100%);
  padding: 18px 16px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 12px rgba(5,150,105,0.25);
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
.seller-content {
  flex: 1;
  padding-bottom: 60px;
  overflow-y: auto;
}
.seller-tabbar {
  position: fixed;
  bottom: 0; left: 0; right: 0;
  height: 56px;
  background: #fff;
  border-top: 1px solid #D1FAE5;
  display: flex;
  justify-content: space-around;
  align-items: center;
  z-index: 100;
}
.tab-item {
  display: flex; flex-direction: column; align-items: center; gap: 2px;
  font-size: 12px; color: #999; cursor: pointer; padding: 4px 16px;
  transition: color 0.2s;
}
.tab-item.active { color: #059669; }
.tab-item .el-icon { font-size: 20px; }
@media (min-width: 768px) {
  .seller-layout { max-width: 480px; margin: 0 auto; box-shadow: 0 0 20px rgba(0,0,0,0.1); }
  .seller-tabbar { max-width: 480px; margin: 0 auto; }
}
</style>
