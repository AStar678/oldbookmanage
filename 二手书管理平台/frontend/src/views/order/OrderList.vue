<template>
  <div>
    <el-card>
      <div style="margin-bottom: 16px; display: flex; gap: 12px">
        <el-input v-model="keyword" placeholder="搜索订单号/买家/电话/交易码" style="width: 300px" clearable @keyup.enter="loadData" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 160px" @change="loadData">
          <el-option label="待付款" :value="0" />
          <el-option label="已付款" :value="1" />
          <el-option label="已批准(待发货)" :value="2" />
          <el-option label="已发货" :value="3" />
          <el-option label="已完成" :value="4" />
          <el-option label="已取消" :value="5" />
        </el-select>
        <el-button @click="loadData">查询</el-button>
        <el-button type="primary" @click="$router.push('/order/create')">创建订单</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="orderNo" label="订单编号" width="160" />
        <el-table-column prop="buyerName" label="买家" />
        <el-table-column prop="buyerPhone" label="电话" />
        <el-table-column prop="buyerAddress" label="地址" show-overflow-tooltip />
        <el-table-column prop="transactionCode" label="交易码" width="100" />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 4 ? 'success' : row.status === 5 ? 'info' : row.status === 2 ? 'warning' : 'primary'" size="small">
              {{ row.statusLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" link type="warning" @click="handleApproveWarehouse(row.id)">移交仓库</el-button>
            <el-button v-if="row.status === 3" link type="success" @click="handleComplete(row.id)">完成</el-button>
            <el-button v-if="row.status < 3" link type="danger" @click="handleCancel(row.id)">取消</el-button>
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 16px; justify-content: flex-end"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        v-model:current-page="page"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog title="订单详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="交易码">{{ currentOrder.transactionCode }}</el-descriptions-item>
        <el-descriptions-item label="买家">{{ currentOrder.buyerName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentOrder.buyerPhone }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ currentOrder.buyerAddress }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ currentOrder.statusLabel }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin-top: 16px">商品明细</h4>
      <el-table :data="currentOrder?.items" size="small" border>
        <el-table-column prop="bookTitle" label="书名" />
        <el-table-column prop="code" label="识别码" />
        <el-table-column prop="qualityLabel" label="品质" />
        <el-table-column prop="salePrice" label="售价">
          <template #default="{ row }">¥{{ row.salePrice }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, approveWarehouse, completeOrder, cancelOrder } from '../../api/order'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const statusFilter = ref(null)
const detailVisible = ref(false)
const currentOrder = ref(null)

const loadData = async () => {
  loading.value = true
  const res = await getOrderList({
    current: page.value,
    size: pageSize.value,
    keyword: keyword.value,
    status: statusFilter.value
  })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const handleApproveWarehouse = async (id) => {
  await ElMessageBox.confirm('确认移交仓库？（仓库端收到后将进行发货操作）', '移交仓库', { type: 'warning' })
  await approveWarehouse(id)
  ElMessage.success('已移交仓库，仓库端可发货')
  loadData()
}

const handleComplete = async (id) => {
  await ElMessageBox.confirm('确认完成订单？', '提示')
  await completeOrder(id)
  ElMessage.success('订单已完成')
  loadData()
}

const handleCancel = async (id) => {
  await ElMessageBox.confirm('确认取消订单？', '提示', { type: 'warning' })
  await cancelOrder(id)
  ElMessage.success('订单已取消')
  loadData()
}

const showDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

onMounted(loadData)
</script>
