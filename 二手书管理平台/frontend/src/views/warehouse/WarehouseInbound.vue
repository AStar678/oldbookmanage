<template>
  <div class="wh-page">
    <div class="search-box">
      <el-input v-model="keyword" placeholder="搜索书名/卖家" clearable @keyup.enter="loadData" />
    </div>

    <div v-if="list.length === 0" class="empty">
      <el-empty description="暂无待入库书籍" />
    </div>

    <div class="card-list">
      <div v-for="item in list" :key="item.id" class="wh-card inbound-card">
        <div class="card-hd">
          <span class="title">{{ item.bookTitle }}</span>
          <el-tag type="warning" size="small">待入库</el-tag>
        </div>
        <div class="card-bd">
          <p>卖家：{{ item.sellerName }} | {{ item.sellerPhone }}</p>
          <p v-if="item.isbn">ISBN：{{ item.isbn }}</p>
          <p>报价：<strong class="price">¥{{ item.offerPrice || 0 }}</strong></p>
          <p class="time">付款时间：{{ item.paymentTime }}</p>
        </div>
        <div class="card-ft">
          <el-button type="primary" size="small" @click="openInbound(item)">确认入库</el-button>
        </div>
      </div>
    </div>

    <el-pagination
      v-if="total > pageSize"
      style="justify-content:center;display:flex;margin-top:16px"
      layout="prev, pager, next" :total="total" :page-size="pageSize"
      v-model:current-page="page" @current-change="loadData"
    />

    <!-- 入库对话框 -->
    <el-dialog v-model="dialogVisible" title="确认入库" width="90%">
      <el-form v-if="currentItem" :model="form" label-position="top">
        <el-form-item label="品质">
          <el-select v-model="form.quality" style="width:100%">
            <el-option label="优" :value="1" />
            <el-option label="良" :value="2" />
            <el-option label="一般" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="入库成本">
          <el-input-number v-model="form.cost" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="货架">
          <el-select v-model="form.shelfKey" placeholder="选择货架" style="width:100%">
            <el-option v-for="s in shelves" :key="s.warehouseCode + '-' + s.shelfCode"
              :label="`${s.warehouseName} ${s.shelfName} (${s.warehouseCode}-${s.shelfCode})`"
              :value="s.warehouseCode + '-' + s.shelfCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="存放位置">
          <el-input v-model="form.location" placeholder="如 A-3-5" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirm" :loading="submitting">确认入库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingInbound, confirmInbound, getShelves } from '../../api/warehouse'

const keyword = ref('')
const list = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const shelves = ref([])
const dialogVisible = ref(false)
const currentItem = ref(null)
const submitting = ref(false)
const form = ref({ quality: 2, cost: 0, shelfKey: '', location: '', remark: '' })

const loadData = async () => {
  try {
    const res = await getPendingInbound({ current: page.value, size: pageSize.value, keyword: keyword.value })
    const data = res.data?.data || res.data
    list.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) { list.value = [] }
}

const openInbound = async (item) => {
  currentItem.value = item
  form.value = { quality: 2, cost: Number(item.offerPrice || 0), shelfKey: '', location: '', remark: '' }
  if (shelves.value.length === 0) {
    try {
      const res = await getShelves()
      shelves.value = res.data?.data || res.data || []
    } catch (e) { /* ignore */ }
  }
  dialogVisible.value = true
}

const handleConfirm = async () => {
  if (!form.value.shelfKey) {
    ElMessage.warning('请选择货架')
    return
  }
  const [warehouseCode, shelfCode] = form.value.shelfKey.split('-')
  submitting.value = true
  try {
    await confirmInbound(currentItem.value.id, {
      quality: form.value.quality,
      cost: form.value.cost,
      warehouseCode,
      shelfCode,
      location: form.value.location,
      remark: form.value.remark
    })
    ElMessage.success('入库成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '入库失败')
  } finally {
    submitting.value = false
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
.inbound-card { border-left: 4px solid #E67E22; }
.card-hd { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.title { font-size: 16px; font-weight: bold; }
.card-bd p { margin: 4px 0; font-size: 13px; color: #666; }
.price { color: #E67E22; }
.time { color: #999; font-size: 12px; }
.card-ft { margin-top: 12px; text-align: right; }
</style>
