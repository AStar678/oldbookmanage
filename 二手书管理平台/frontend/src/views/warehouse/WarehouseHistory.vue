<template>
  <div class="wh-page">
    <el-tabs v-model="activeTab" @tab-change="switchTab">
      <el-tab-pane label="已完成入库" name="inbound" />
      <el-tab-pane label="已完成出库" name="outbound" />
    </el-tabs>

    <div v-if="list.length === 0" class="empty">
      <el-empty :description="activeTab === 'inbound' ? '暂无已完成入库记录' : '暂无已完成出库记录'" />
    </div>

    <div class="card-list">
      <!-- 入库历史卡片 -->
      <div v-for="item in list" :key="item.id" class="wh-card history-card" :class="activeTab === 'inbound' ? 'inbound-card' : 'outbound-card'">
        <template v-if="activeTab === 'inbound'">
          <div class="card-hd">
            <span class="title">{{ item.bookTitle }}</span>
            <el-tag type="success" size="small">已入库</el-tag>
          </div>
          <div class="card-bd">
            <p>卖家：{{ item.sellerName }} | {{ item.sellerPhone }}</p>
            <p>报价：<strong class="price">¥{{ item.offerPrice || 0 }}</strong></p>
            <p class="time">付款时间：{{ item.paymentTime }}</p>
          </div>
        </template>
        <template v-else>
          <div class="card-hd">
            <span class="title">{{ item.orderNo }}</span>
            <el-tag type="success" size="small">{{ item.status === 4 ? '已完成' : '已发货' }}</el-tag>
          </div>
          <div class="card-bd">
            <p>收货人：{{ item.buyerName }} | {{ item.buyerPhone }}</p>
            <p>金额：<strong class="price">¥{{ item.totalAmount }}</strong></p>
            <p class="time">发货时间：{{ item.shipTime }}</p>
          </div>
        </template>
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
import { getCompletedInbound, getCompletedOutbound } from '../../api/warehouse'

const activeTab = ref('inbound')
const list = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  try {
    const api = activeTab.value === 'inbound' ? getCompletedInbound : getCompletedOutbound
    const res = await api({ current: page.value, size: pageSize.value })
    const data = res.data?.data || res.data
    list.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) { list.value = [] }
}

const switchTab = () => {
  page.value = 1
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.wh-page { padding: 12px; }
.empty { padding: 40px 0; }
.card-list { display: flex; flex-direction: column; gap: 12px; }
.wh-card { background: #fff; border-radius: 8px; padding: 16px; }
.inbound-card { border-left: 4px solid #27AE60; }
.outbound-card { border-left: 4px solid #2980B9; }
.card-hd { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.title { font-size: 16px; font-weight: bold; color: #2c3e50; }
.card-bd p { margin: 4px 0; font-size: 13px; color: #666; }
.price { color: #27AE60; }
.time { color: #999; font-size: 12px; }
</style>
