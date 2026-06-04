<template>
  <div class="wh-page">
    <div v-if="list.length === 0" class="empty">
      <el-empty description="暂无退换货申请" />
    </div>

    <div class="card-list">
      <div v-for="item in list" :key="item.id" class="wh-card return-card">
        <div class="card-hd">
          <span class="title">{{ item.oldBookTitle || '未知图书' }}</span>
          <el-tag type="warning" size="small">待处理</el-tag>
        </div>
        <div class="card-bd">
          <p>订单号：{{ item.orderNo }}</p>
          <p>买家：{{ item.buyerName }} | {{ item.buyerPhone }}</p>
          <p v-if="item.oldCode">库存编号：{{ item.oldCode }}</p>
          <p>原因：<span class="reason">{{ item.reason }}</span></p>
          <p class="time">申请时间：{{ item.createTime }}</p>
        </div>
        <div class="card-ft">
          <el-button type="danger" size="small" plain @click="handleReject(item)">驳回</el-button>
          <el-button type="success" size="small" @click="handleApproveReturn(item)">确认退回</el-button>
          <el-button type="primary" size="small" @click="openExchange(item)">换货</el-button>
        </div>
      </div>
    </div>

    <el-pagination
      v-if="total > pageSize"
      style="justify-content:center;display:flex;margin-top:16px"
      layout="prev, pager, next" :total="total" :page-size="pageSize"
      v-model:current-page="page" @current-change="loadData"
    />

    <!-- 换货对话框：选择替换库存 -->
    <el-dialog v-model="exchangeVisible" title="选择替换书籍" width="90%">
      <el-input v-model="invKeyword" placeholder="搜索库存编号" clearable @keyup.enter="searchInventory" style="margin-bottom:12px">
        <template #append>
          <el-button @click="searchInventory">搜索</el-button>
        </template>
      </el-input>
      <div class="inv-list">
        <div v-for="inv in availableInv" :key="inv.id"
          class="inv-item"
          :class="{ selected: selectedInvId === inv.id }"
          @click="selectedInvId = inv.id">
          <p><strong>{{ inv.code }}</strong></p>
          <p>品质：{{ ['','优','良','一般'][inv.quality] || '未知' }} | 货架：{{ inv.warehouseCode }}-{{ inv.shelfCode }}</p>
        </div>
        <el-empty v-if="availableInv.length === 0 && searched" description="无可用库存" />
      </div>
      <template #footer>
        <el-button @click="exchangeVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmExchange" :loading="submitting" :disabled="!selectedInvId">确认换货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingReturns, handleReturn, getAvailableInventory } from '../../api/warehouse'

const list = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const exchangeVisible = ref(false)
const currentItem = ref(null)
const invKeyword = ref('')
const availableInv = ref([])
const searched = ref(false)
const selectedInvId = ref(null)
const submitting = ref(false)

const loadData = async () => {
  try {
    const res = await getPendingReturns({ current: page.value, size: pageSize.value })
    const data = res.data?.data || res.data
    list.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) { list.value = [] }
}

const searchInventory = async () => {
  searched.value = true
  try {
    const res = await getAvailableInventory(invKeyword.value || undefined)
    availableInv.value = res.data?.data || res.data || []
  } catch (e) { availableInv.value = [] }
}

const handleApproveReturn = async (item) => {
  try {
    await ElMessageBox.confirm(`确认退回图书「${item.oldBookTitle || ''}」？旧书将重新上架。`, '确认退回', { type: 'warning' })
  } catch { return }
  submitting.value = true
  try {
    await handleReturn(item.id, { approved: true })
    ElMessage.success('已确认退回，旧书已重新上架')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '处理失败')
  } finally {
    submitting.value = false
  }
}

const handleReject = async (item) => {
  try {
    await ElMessageBox.confirm(`确认驳回退换货申请？`, '驳回申请', { type: 'error' })
  } catch { return }
  submitting.value = true
  try {
    await handleReturn(item.id, { approved: false })
    ElMessage.success('已驳回')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '处理失败')
  } finally {
    submitting.value = false
  }
}

const openExchange = (item) => {
  currentItem.value = item
  selectedInvId.value = null
  invKeyword.value = ''
  availableInv.value = []
  searched.value = false
  exchangeVisible.value = true
  searchInventory()
}

const confirmExchange = async () => {
  if (!selectedInvId.value || !currentItem.value) return
  submitting.value = true
  try {
    await handleReturn(currentItem.value.id, { approved: true, newInventoryId: selectedInvId.value })
    ElMessage.success('换货完成，新书已出库')
    exchangeVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '换货失败')
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.wh-page { padding: 12px; }
.empty { padding: 40px 0; }
.card-list { display: flex; flex-direction: column; gap: 12px; }
.wh-card { background: #fff; border-radius: 8px; padding: 16px; }
.return-card { border-left: 4px solid #F39C12; }
.card-hd { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.title { font-size: 16px; font-weight: bold; color: #2c3e50; }
.card-bd p { margin: 4px 0; font-size: 13px; color: #666; }
.reason { color: #E74C3C; font-weight: 500; }
.time { color: #999; font-size: 12px; }
.card-ft { margin-top: 12px; display: flex; gap: 8px; justify-content: flex-end; }
.inv-list { max-height: 300px; overflow-y: auto; }
.inv-item {
  padding: 10px 12px; border: 1px solid #E0E0E0; border-radius: 6px;
  margin-bottom: 8px; cursor: pointer; transition: all 0.2s;
}
.inv-item p { margin: 2px 0; font-size: 13px; color: #555; }
.inv-item:hover { border-color: #2980b9; background: #EBF5FB; }
.inv-item.selected { border-color: #2980b9; background: #D6EAF8; }
</style>
