<template>
  <div class="requests-page">
    <div class="search-box">
      <el-input v-model="phone" placeholder="输入手机号查询" clearable>
        <template #append><el-button type="success" @click="loadData">查询</el-button></template>
      </el-input>
    </div>

    <div v-if="searched && tableData.length === 0" class="empty">
      <el-empty description="未找到申请记录" />
    </div>

    <div class="request-list">
      <div v-for="item in tableData" :key="item.id" class="request-card">
        <div class="card-header">
          <span class="book-title">{{ item.bookTitle }}</span>
          <el-tag size="small" :type="getStatusType(item.status)">{{ getStatusLabel(item.status) }}</el-tag>
        </div>
        <div class="card-body">
          <p v-if="item.isbn">ISBN：{{ item.isbn }}</p>
          <p>使用情况：{{ item.usageCondition || '无' }}</p>
          <p v-if="item.offerPrice" class="price">平台报价：<strong>¥{{ item.offerPrice }}</strong></p>
          <p v-if="item.reviewComment" class="comment">审核意见：{{ item.reviewComment }}</p>
          <p class="time">{{ item.createTime }}</p>
        </div>
        <div v-if="item.status === 1" class="card-action">
          <el-button type="success" size="small" @click="handleConfirm(item.id)">确认出售</el-button>
        </div>
      </div>
    </div>

    <el-pagination
      v-if="total > pageSize"
      style="margin-top:16px;justify-content:center;display:flex"
      layout="prev, pager, next"
      :total="total" :page-size="pageSize"
      v-model:current-page="page" @current-change="loadData"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyRequests, confirmRequest } from '../../api/seller'

const phone = ref('')
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const searched = ref(false)

const loadData = async () => {
  if (!phone.value) { ElMessage.warning('请输入手机号'); return }
  searched.value = true
  const res = await getMyRequests({ current: page.value, size: pageSize.value, phone: phone.value })
  if (res.data.code === 200 || res.data) {
    const data = res.data.data || res.data
    tableData.value = data.records || []
    total.value = data.total || 0
  }
}

const handleConfirm = async (id) => {
  await confirmRequest(id)
  ElMessage.success('已确认出售，等待平台付款')
  loadData()
}

const getStatusLabel = (s) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回', 3: '已确认', 4: '已付款', 5: '已入库' }
  return map[s] || '未知'
}
const getStatusType = (s) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'danger', 3: 'success', 4: 'success', 5: '' }
  return map[s] || 'info'
}
</script>

<style scoped>
.requests-page { padding: 12px; }
.search-box { margin-bottom: 12px; }
.empty { padding: 40px 0; }
.request-list { display: flex; flex-direction: column; gap: 12px; }
.request-card { background: #fff; border-radius: 8px; padding: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.book-title { font-size: 16px; font-weight: bold; }
.card-body p { margin: 4px 0; font-size: 13px; color: #666; }
.price strong { color: #f56c6c; }
.comment { color: #909399; }
.time { color: #999; font-size: 12px; }
.card-action { margin-top: 12px; text-align: right; }
</style>
