<template>
  <div>
    <el-card>
      <div style="margin-bottom:16px;display:flex;gap:12px">
        <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width:140px" @change="loadData">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
          <el-option label="已确认" :value="3" />
          <el-option label="已付款" :value="4" />
          <el-option label="待入库" :value="6" />
          <el-option label="已入库" :value="5" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索书名/卖家/电话" style="width:250px" clearable @keyup.enter="loadData" />
        <el-button @click="loadData">查询</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="sellerName" label="卖家" width="80" />
        <el-table-column prop="sellerPhone" label="电话" width="120" />
        <el-table-column prop="bookTitle" label="书名" />
        <el-table-column prop="usageCondition" label="使用情况" show-overflow-tooltip />
        <el-table-column prop="offerPrice" label="报价" width="80">
          <template #default="{row}">¥{{row.offerPrice||'-'}}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column label="操作" width="180">
          <template #default="{row}">
            <el-button v-if="row.status===0" link type="primary" @click="showReviewDialog(row)">审核</el-button>
            <el-button v-if="row.status===3" link type="success" @click="handlePay(row.id)">标记付款</el-button>
            <el-button v-if="row.status===4" link type="warning" @click="handleApproveWarehouse(row.id)">移交仓库</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:16px;justify-content:flex-end"
        layout="total,prev,pager,next" :total="total" :page-size="pageSize"
        v-model:current-page="page" @current-change="loadData" />
    </el-card>

    <el-dialog title="审核回收申请" v-model="reviewVisible" width="500px">
      <el-descriptions :column="1" border v-if="currentRequest">
        <el-descriptions-item label="书名">{{currentRequest.bookTitle}}</el-descriptions-item>
        <el-descriptions-item label="ISBN">{{currentRequest.isbn||'无'}}</el-descriptions-item>
        <el-descriptions-item label="卖家">{{currentRequest.sellerName}}</el-descriptions-item>
        <el-descriptions-item label="电话">{{currentRequest.sellerPhone}}</el-descriptions-item>
        <el-descriptions-item label="使用情况">{{currentRequest.usageCondition||'无'}}</el-descriptions-item>
      </el-descriptions>
      <el-form :model="reviewForm" label-width="80px" style="margin-top:16px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.status">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="回收报价" v-if="reviewForm.status===1">
          <el-input-number v-model="reviewForm.offerPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="reviewForm.comment" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible=false">取消</el-button>
        <el-button type="primary" @click="handleReview" :loading="submitting">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRecycleList, reviewRecycle, markPaid, approveWarehouse } from '../../api/recycle'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const statusFilter = ref(null)
const keyword = ref('')
const reviewVisible = ref(false)
const submitting = ref(false)
const currentRequest = ref(null)
const reviewForm = reactive({ status: 1, offerPrice: 0, comment: '' })

const loadData = async () => {
  loading.value = true
  const res = await getRecycleList({ current: page.value, size: pageSize.value, status: statusFilter.value, keyword: keyword.value })
  const data = res.data?.data || res.data
  tableData.value = data.records || []
  total.value = data.total || 0
  loading.value = false
}

const statusLabel = (s) => ({0:'待审核',1:'已通过',2:'已驳回',3:'已确认',4:'已付款',6:'待入库',5:'已入库'})[s]||'未知'
const statusType = (s) => ({0:'warning',1:'primary',2:'danger',3:'success',4:'success',6:'info',5:'info'})[s]||'info'

const showReviewDialog = (row) => {
  currentRequest.value = row
  reviewForm.status = 1
  reviewForm.offerPrice = 0
  reviewForm.comment = ''
  reviewVisible.value = true
}

const handleReview = async () => {
  submitting.value = true
  try {
    await reviewRecycle(currentRequest.value.id, reviewForm)
    ElMessage.success('审核完成')
    reviewVisible.value = false
    loadData()
  } finally { submitting.value = false }
}

const handlePay = async (id) => {
  await ElMessageBox.confirm('确认标记为已付款？', '提示')
  await markPaid(id)
  ElMessage.success('已标记付款')
  loadData()
}

const handleApproveWarehouse = async (id) => {
  await ElMessageBox.confirm('确认移交仓库？（仓库端收到后将进行入库操作）', '移交仓库', { type: 'warning' })
  await approveWarehouse(id)
  ElMessage.success('已移交仓库，仓库端可入库')
  loadData()
}

onMounted(loadData)
</script>
