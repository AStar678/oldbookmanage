<template>
  <div class="wh-page">
    <div class="search-box">
      <el-input v-model="keyword" placeholder="搜索订单号/买家" clearable @keyup.enter="loadData" />
    </div>

    <div v-if="list.length === 0" class="empty">
      <el-empty description="暂无待出库订单" />
    </div>

    <div class="card-list">
      <div v-for="item in list" :key="item.id" class="wh-card outbound-card">
        <div class="card-hd">
          <span class="title">{{ item.orderNo }}</span>
          <el-tag type="danger" size="small">待发货</el-tag>
        </div>
        <div class="card-bd">
          <p>收货人：{{ item.buyerName }} | {{ item.buyerPhone }}</p>
          <p>地址：{{ item.buyerAddress }}</p>
          <p>金额：<strong class="price">¥{{ item.totalAmount }}</strong></p>
          <p class="time">付款时间：{{ item.payTime }}</p>
        </div>
        <div class="card-bd" v-if="item._items">
          <p style="color:#2980b9;font-weight:bold;margin-top:8px">商品明细：</p>
          <p v-for="oi in item._items" :key="oi.id">• {{ oi.bookTitle }} ({{ oi.code }}) x1</p>
        </div>
        <div class="card-ft">
          <el-button size="small" @click="toggleItems(item)">查看明细</el-button>
          <el-button type="primary" size="small" @click="handleShip(item.id)">确认发货</el-button>
        </div>
      </div>
    </div>

    <el-pagination
      v-if="total > pageSize"
      style="justify-content:center;display:flex;margin-top:16px"
      layout="prev, pager, next" :total="total" :page-size="pageSize"
      v-model:current-page="page" @current-change="loadData"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingOutbound, confirmOutbound, getOrderItems } from '../../api/warehouse'

const keyword = ref('')
const list = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  try {
    const res = await getPendingOutbound({ current: page.value, size: pageSize.value, keyword: keyword.value })
    const data = res.data?.data || res.data
    list.value = (data?.records || []).map(r => ({ ...r, _items: null }))
    total.value = data?.total || 0
  } catch (e) { list.value = [] }
}

const toggleItems = async (item) => {
  if (item._items) {
    item._items = null
    return
  }
  try {
    const res = await getOrderItems(item.id)
    item._items = res.data?.data || res.data || []
  } catch (e) { /* ignore */ }
}

const handleShip = async (orderId) => {
  try {
    await ElMessageBox.confirm('确认已按订单要求发货？', '确认发货', { type: 'warning' })
  } catch { return }
  try {
    await confirmOutbound(orderId)
    ElMessage.success('发货成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '发货失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
.wh-page { padding: 12px; }
.search-box { margin-bottom: 12px; }
.empty { padding: 40px 0; }
.card-list { display: flex; flex-direction: column; gap: 12px; }
.wh-card { background: #fff; border-radius: 8px; padding: 16px; }
.outbound-card { border-left: 4px solid #E74C3C; }
.card-hd { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.title { font-size: 16px; font-weight: bold; color: #2c3e50; }
.card-bd p { margin: 4px 0; font-size: 13px; color: #666; }
.price { color: #E74C3C; }
.time { color: #999; font-size: 12px; }
.card-ft { margin-top: 12px; display: flex; gap: 8px; justify-content: flex-end; }
</style>
