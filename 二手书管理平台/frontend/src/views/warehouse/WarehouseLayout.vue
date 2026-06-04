<template>
  <div class="wh-layout">
    <!-- 顶部标题栏 -->
    <div class="wh-header">
      <div class="header-inner">
        <span class="header-icon">🏭</span>
        <div class="header-text">
          <h1>仓库管理</h1>
          <p class="subtitle">入库 · 出库 · 退换</p>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="wh-content">
      <router-view />
    </div>

    <!-- 底部导航 -->
    <div class="wh-tabbar">
      <div class="tab-item" :class="{ active: $route.path === '/warehouse' || $route.path === '/warehouse/inbound' }" @click="$router.push('/warehouse/inbound')">
        <el-icon><Box /></el-icon>
        <span>待入库</span>
        <span v-if="inboundCount > 0" class="badge">{{ inboundCount }}</span>
      </div>
      <div class="tab-item" :class="{ active: $route.path === '/warehouse/outbound' }" @click="$router.push('/warehouse/outbound')">
        <el-icon><Van /></el-icon>
        <span>待出库</span>
        <span v-if="outboundCount > 0" class="badge">{{ outboundCount }}</span>
      </div>
      <div class="tab-item" :class="{ active: $route.path === '/warehouse/returns' }" @click="$router.push('/warehouse/returns')">
        <el-icon><Switch /></el-icon>
        <span>退换货</span>
        <span v-if="returnCount > 0" class="badge">{{ returnCount }}</span>
      </div>
      <div class="tab-item" :class="{ active: $route.path === '/warehouse/history' }" @click="$router.push('/warehouse/history')">
        <el-icon><Clock /></el-icon>
        <span>已完成</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Box, Van, Switch, Clock } from '@element-plus/icons-vue'
import { getPendingInbound, getPendingOutbound, getPendingReturns } from '../../api/warehouse'

const inboundCount = ref(0)
const outboundCount = ref(0)
const returnCount = ref(0)

const loadCounts = async () => {
  try {
    const [iRes, oRes, rRes] = await Promise.all([
      getPendingInbound({ current: 1, size: 1 }),
      getPendingOutbound({ current: 1, size: 1 }),
      getPendingReturns({ current: 1, size: 1 })
    ])
    inboundCount.value = iRes.data?.data?.total || iRes.data?.total || 0
    outboundCount.value = oRes.data?.data?.total || oRes.data?.total || 0
    returnCount.value = rRes.data?.data?.total || rRes.data?.total || 0
  } catch (e) { /* ignore */ }
}

onMounted(loadCounts)
</script>

<style scoped>
.wh-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #F5F7FA;
}
.wh-header {
  background: linear-gradient(135deg, #1a5276 0%, #2980b9 100%);
  padding: 18px 16px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 12px rgba(26,82,118,0.3);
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
  color: rgba(255,255,255,0.8);
}
.wh-content {
  flex: 1;
  padding-bottom: 60px;
  overflow-y: auto;
}
.wh-tabbar {
  position: fixed;
  bottom: 0; left: 0; right: 0;
  height: 56px;
  background: #fff;
  border-top: 1px solid #D6E4F0;
  display: flex;
  justify-content: space-around;
  align-items: center;
  z-index: 100;
}
.tab-item {
  display: flex; flex-direction: column; align-items: center; gap: 2px;
  font-size: 12px; color: #999; cursor: pointer; padding: 4px 8px;
  position: relative;
  transition: color 0.2s;
}
.tab-item.active { color: #2980b9; }
.tab-item .el-icon { font-size: 20px; }
.badge {
  position: absolute;
  top: -2px; right: 2px;
  background: #E74C3C;
  color: #fff;
  font-size: 10px;
  padding: 0 6px;
  border-radius: 10px;
  min-width: 16px;
  text-align: center;
  box-shadow: 0 1px 4px rgba(231,76,60,0.4);
}
@media (min-width: 768px) {
  .wh-layout { max-width: 480px; margin: 0 auto; box-shadow: 0 0 20px rgba(0,0,0,0.1); }
  .wh-tabbar { max-width: 480px; margin: 0 auto; }
}
</style>
