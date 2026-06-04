<template>
  <div class="shop-orders">
    <div class="search-box">
      <el-input v-model="phone" placeholder="输入手机号查询订单" clearable>
        <template #append>
          <el-button @click="query">查询</el-button>
        </template>
      </el-input>
    </div>

    <div v-if="orders.length === 0 && searched" class="empty">
      <el-empty description="未找到订单" />
    </div>

    <div class="order-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">{{ order.orderNo }}</span>
          <el-tag size="small">{{ getStatusLabel(order.status) }}</el-tag>
        </div>
        <div class="order-info">
          <p>收货人：{{ order.buyerName }}</p>
          <p>手机号：{{ order.buyerPhone }}</p>
          <p>地址：{{ order.buyerAddress }}</p>
          <p>交易码：<span class="code">{{ order.transactionCode }}</span></p>
          <p>总金额：<span class="amount">¥{{ order.totalAmount }}</span></p>
          <p>下单时间：{{ order.createTime }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { queryShopOrders } from '../../api/shop'

const phone = ref('')
const orders = ref([])
const searched = ref(false)

const query = async () => {
  if (!phone.value) {
    ElMessage.warning('请输入手机号')
    return
  }
  searched.value = true
  try {
    const res = await queryShopOrders(phone.value)
    // shopRequest 是原始 axios，需解包 Result 包装
    orders.value = res.data?.data || res.data || []
  } catch (e) {
    orders.value = []
  }
}

const getStatusLabel = (status) => {
  const map = { 0: '待付款', 1: '已付款', 2: '待发货', 3: '已发货', 4: '已完成', 5: '已取消' }
  return map[status] || '未知'
}
</script>

<style scoped>
.shop-orders {
  padding: 12px;
}
.search-box {
  margin-bottom: 16px;
}
.empty {
  padding: 40px 0;
}
.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.order-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
}
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}
.order-no {
  font-size: 13px;
  color: #999;
}
.order-info p {
  margin: 4px 0;
  font-size: 13px;
  color: #666;
}
.code {
  color: #409EFF;
  font-weight: bold;
}
.amount {
  color: #f56c6c;
  font-weight: bold;
}
</style>
