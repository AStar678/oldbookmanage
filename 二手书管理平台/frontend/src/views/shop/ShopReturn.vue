<template>
  <div class="return-page">
    <!-- 提交退换货申请 -->
    <el-card style="margin-bottom:16px">
      <h4>提交退换货申请</h4>
      <el-form :model="form" label-position="top" ref="formRef" :rules="rules">
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="下单时填写的手机号" />
        </el-form-item>
        <el-form-item label="交易码" prop="transactionCode">
          <el-input v-model="form.transactionCode" placeholder="下单后获得的交易码" />
        </el-form-item>
        <el-form-item label="退换货原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请描述退换货原因（如：书籍破损、发错书等）" />
        </el-form-item>
        <el-form-item>
          <el-button color="#FF6B6B" class="submit-btn" @click="handleSubmit" :loading="submitting">提交申请</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 查询已有退换货记录 -->
    <el-card>
      <h4>我的退换货记录</h4>
      <div style="margin-bottom:12px">
        <el-input v-model="queryPhone" placeholder="输入手机号查询" clearable>
          <template #append><el-button @click="loadReturns">查询</el-button></template>
        </el-input>
      </div>

      <div v-if="returnList.length > 0">
        <div v-for="r in returnList" :key="r.id" class="return-card">
          <div class="card-header">
            <span class="order-id">订单ID: {{ r.orderId }}</span>
            <el-tag size="small" :type="r.status === 0 ? 'warning' : r.status === 1 ? 'success' : 'info'">
              {{ r.status === 0 ? '待处理' : r.status === 1 ? '已完成' : '已驳回' }}
            </el-tag>
          </div>
          <div class="card-body">
            <p>原因：{{ r.reason || '无' }}</p>
            <p>时间：{{ r.createTime }}</p>
          </div>
        </div>
      </div>
      <el-empty v-else-if="searchedReturns" description="暂无退换货记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { submitReturn, queryReturns } from '../../api/shop'

const formRef = ref()
const submitting = ref(false)
const form = reactive({ phone: '', transactionCode: '', reason: '' })

const rules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  transactionCode: [{ required: true, message: '请输入交易码', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入退换货原因', trigger: 'blur' }]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const res = await submitReturn(form)
    const record = res.data?.data || res.data
    ElMessage.success('退换货申请已提交，ID: ' + (record?.id || ''))
    form.phone = ''
    form.transactionCode = ''
    form.reason = ''
    // 自动查询记录
    queryPhone.value = form.phone || queryPhone.value
    if (queryPhone.value) loadReturns()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

// 查询退换货记录
const queryPhone = ref('')
const returnList = ref([])
const searchedReturns = ref(false)

const loadReturns = async () => {
  if (!queryPhone.value) { ElMessage.warning('请输入手机号'); return }
  searchedReturns.value = true
  try {
    const res = await queryReturns(queryPhone.value)
    returnList.value = res.data?.data || res.data || []
  } catch (e) {
    returnList.value = []
  }
}
</script>

<style scoped>
.return-page { padding: 12px; }
.submit-btn { width: 100%; }
.return-card { background: #f9f9f9; border-radius: 8px; padding: 12px; margin-bottom: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.order-id { font-size: 13px; color: #666; }
.card-body p { margin: 4px 0; font-size: 13px; color: #666; }
</style>
