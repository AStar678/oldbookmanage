<template>
  <div>
    <el-card>
      <div style="margin-bottom: 16px; display: flex; gap: 12px">
        <el-input v-model="keyword" placeholder="搜索识别码" style="width: 200px" clearable @keyup.enter="loadData" />
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 120px" @change="loadData">
          <el-option label="在库" :value="0" />
          <el-option label="已上架" :value="1" />
          <el-option label="已售出" :value="2" />
          <el-option label="已退货" :value="3" />
        </el-select>
        <el-select v-model="qualityFilter" placeholder="品质" clearable style="width: 120px" @change="loadData">
          <el-option label="优" :value="1" />
          <el-option label="良" :value="2" />
          <el-option label="一般" :value="3" />
        </el-select>
        <el-button @click="loadData">查询</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="code" label="识别码" width="130" />
        <el-table-column prop="bookTitle" label="书名" />
        <el-table-column prop="qualityLabel" label="品质" width="80" />
        <el-table-column prop="statusLabel" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'info' : row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'warning'">
              {{ row.statusLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cost" label="成本" width="100">
          <template #default="{ row }">¥{{ row.cost }}</template>
        </el-table-column>
        <el-table-column prop="salePrice" label="售价" width="100">
          <template #default="{ row }">¥{{ row.salePrice }}</template>
        </el-table-column>
        <el-table-column prop="warehouseName" label="仓库" width="100" />
        <el-table-column prop="shelfName" label="货架" width="100" />
        <el-table-column prop="agentName" label="代理" width="120" />
        <el-table-column prop="creatorName" label="录入人" width="100" />
        <el-table-column prop="inboundTime" label="入库时间" width="160" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" link type="primary" @click="updateStatus(row.id, 1)">上架</el-button>
            <el-button v-if="row.status === 1" link type="warning" @click="updateStatus(row.id, 0)">下架</el-button>
            <el-button v-if="row.status === 1" link type="success" @click="showPriceDialog(row)">定价</el-button>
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

    <el-dialog title="设置售价" v-model="priceDialogVisible" width="400px">
      <el-form label-width="80px">
        <el-form-item label="售价">
          <el-input-number v-model="priceForm.salePrice" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="priceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePrice">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getInventoryList, updateStatus as apiUpdateStatus, updatePrice } from '../../api/inventory'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const statusFilter = ref(null)
const qualityFilter = ref(null)
const priceDialogVisible = ref(false)
const priceForm = reactive({ id: null, salePrice: 0 })

const loadData = async () => {
  loading.value = true
  const res = await getInventoryList({
    current: page.value,
    size: pageSize.value,
    keyword: keyword.value,
    status: statusFilter.value,
    quality: qualityFilter.value
  })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const updateStatus = async (id, status) => {
  await apiUpdateStatus(id, status)
  ElMessage.success('操作成功')
  loadData()
}

const showPriceDialog = (row) => {
  priceForm.id = row.id
  priceForm.salePrice = row.salePrice || 0
  priceDialogVisible.value = true
}

const savePrice = async () => {
  await updatePrice(priceForm.id, priceForm.salePrice)
  ElMessage.success('定价成功')
  priceDialogVisible.value = false
  loadData()
}

onMounted(loadData)
</script>
