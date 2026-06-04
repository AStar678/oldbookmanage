<template>
  <div>
    <el-card>
      <div style="margin-bottom: 16px">
        <el-button type="primary" @click="showDialog = true">发起换货</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderId" label="原订单ID" />
        <el-table-column prop="oldInventoryId" label="旧书ID" />
        <el-table-column prop="newInventoryId" label="新书ID" />
        <el-table-column prop="reason" label="换货原因" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">已完成</el-tag>
            <el-tag v-else-if="row.status === 2" type="danger">已驳回</el-tag>
            <el-tag v-else-if="row.status === 3" type="info">待仓库处理</el-tag>
            <el-tag v-else type="warning">待审核</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" link type="primary" @click="handleApprove(row.id)">审批通过</el-button>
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

    <el-dialog title="发起换货" v-model="showDialog" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="原订单ID">
          <el-input-number v-model="form.orderId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="旧书库存ID">
          <el-input-number v-model="form.oldInventoryId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="新书库存ID">
          <el-input-number v-model="form.newInventoryId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="换货原因">
          <el-input v-model="form.reason" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExchangeList, exchange, approveExchange } from '../../api/exchange'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const showDialog = ref(false)
const form = reactive({ orderId: null, oldInventoryId: null, newInventoryId: null, reason: '' })

const loadData = async () => {
  loading.value = true
  const res = await getExchangeList({ current: page.value, size: pageSize.value })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const handleSubmit = async () => {
  await exchange(form)
  ElMessage.success('换货成功')
  showDialog.value = false
  Object.assign(form, { orderId: null, oldInventoryId: null, newInventoryId: null, reason: '' })
  loadData()
}

const handleApprove = async (id) => {
  await ElMessageBox.confirm('确认审批通过？（仓库端收到后将进行退换货处理）', '审批通过', { type: 'warning' })
  await approveExchange(id)
  ElMessage.success('已审批通过，移交仓库处理')
  loadData()
}

onMounted(loadData)
</script>
