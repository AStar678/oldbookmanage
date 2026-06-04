<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <div class="stat-title">总库存</div>
          <div class="stat-value">{{ stats.totalInventory }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-title">已上架</div>
          <div class="stat-value">{{ stats.onShelf }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-title">总订单</div>
          <div class="stat-value">{{ stats.totalOrders }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-title">总销售额</div>
          <div class="stat-value">¥{{ fmt(stats.totalSales) }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card>
          <div class="stat-title">净销售额</div>
          <div class="stat-value" style="color: #27AE60">¥{{ fmt(stats.netSales) }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-title">总成本</div>
          <div class="stat-value" style="color: #E67E22">¥{{ fmt(stats.totalCost) }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card title="库存状态">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="在库">{{ stats.inStock }}</el-descriptions-item>
            <el-descriptions-item label="已上架">{{ stats.onShelf }}</el-descriptions-item>
            <el-descriptions-item label="已售出">{{ stats.sold }}</el-descriptions-item>
            <el-descriptions-item label="已退货">{{ stats.returned }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="订单状态">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="待发货">{{ stats.pendingShip }}</el-descriptions-item>
            <el-descriptions-item label="已发货">{{ stats.shipped }}</el-descriptions-item>
            <el-descriptions-item label="已完成">{{ stats.completed }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <!-- AI 助手浮动按钮 -->
    <div class="ai-fab" @click="showAi = true">
      <el-icon :size="24"><ChatDotRound /></el-icon>
    </div>

    <!-- AI 对话面板 -->
    <el-drawer v-model="showAi" title="AI 数据助手" direction="rtl" size="420px">
      <div class="ai-chat">
        <div class="ai-messages" ref="msgBox">
          <div class="ai-msg system">
            👋 你好！我是数据助手，可以用自然语言帮你查询数据库信息。<br/>
            试试问：<em>"最近一周的销售额是多少"</em>、<em>"库存最多的书是哪本"</em>
          </div>
          <div v-for="(m, i) in messages" :key="i" :class="['ai-msg', m.role]">
            <div v-if="m.role === 'user'">{{ m.text }}</div>
            <div v-else>
              <div v-if="m.loading"><el-icon class="is-loading"><Loading /></el-icon> 查询中...</div>
              <div v-else-if="m.error" style="color:#E74C3C">{{ m.error }}</div>
              <div v-else>
                <div style="margin-bottom:6px;color:#666;font-size:12px">{{ m.summary }}</div>
                <el-table v-if="m.rows && m.rows.length" :data="m.rows" size="small" border max-height="260">
                  <el-table-column v-for="col in m.columns" :key="col" :prop="col" :label="col" show-overflow-tooltip />
                </el-table>
                <div v-else style="color:#999">无数据</div>
              </div>
            </div>
          </div>
        </div>
        <div class="ai-input">
          <el-input v-model="question" placeholder="输入问题，如：本月销售额..." @keyup.enter="ask" :disabled="loading">
            <template #append>
              <el-button @click="ask" :loading="loading">发送</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Loading } from '@element-plus/icons-vue'
import { getDashboard } from '../../api/statistics'
import request from '../../api/request'

const stats = ref({})
const showAi = ref(false)
const question = ref('')
const messages = ref([])
const loading = ref(false)
const msgBox = ref(null)

const fmt = (v) => {
  if (v === undefined || v === null) return '0.00'
  return Number(v).toFixed(2)
}

const loadData = async () => {
  const res = await getDashboard()
  stats.value = res.data
}

const scrollBottom = async () => {
  await nextTick()
  if (msgBox.value) msgBox.value.scrollTop = msgBox.value.scrollHeight
}

const ask = async () => {
  const q = question.value.trim()
  if (!q || loading.value) return
  question.value = ''

  messages.value.push({ role: 'user', text: q })
  const aiMsg = { role: 'ai', loading: true, text: '', summary: '', columns: [], rows: [], error: '' }
  messages.value.push(aiMsg)
  await scrollBottom()

  loading.value = true
  try {
    const res = await request.post('/ai-agent/query', { question: q })
    const d = res.data?.data || res.data
    aiMsg.loading = false
    aiMsg.summary = d.summary || ''
    aiMsg.columns = d.columns || []
    aiMsg.rows = d.rows || []
  } catch (e) {
    aiMsg.loading = false
    aiMsg.error = e.response?.data?.message || '查询失败，请稍后重试'
  }
  loading.value = false
  await scrollBottom()
}

onMounted(loadData)
</script>

<style scoped>
.stat-title { color: #909399; font-size: 14px; }
.stat-value { font-size: 28px; font-weight: bold; color: #303133; margin-top: 8px; }

.ai-fab {
  position: fixed; bottom: 30px; right: 30px;
  width: 56px; height: 56px; border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff; display: flex; align-items: center; justify-content: center;
  cursor: pointer; box-shadow: 0 4px 16px rgba(102,126,234,0.4);
  z-index: 999; transition: transform 0.2s;
}
.ai-fab:hover { transform: scale(1.1); }

.ai-chat { display: flex; flex-direction: column; height: 100%; }
.ai-messages { flex: 1; overflow-y: auto; padding: 8px 0; }
.ai-msg { margin-bottom: 12px; padding: 10px 14px; border-radius: 8px; font-size: 14px; line-height: 1.6; }
.ai-msg.system { background: #EBF5FB; color: #2980b9; }
.ai-msg.user { background: #667eea; color: #fff; margin-left: 20px; }
.ai-msg.ai { background: #f5f7fa; margin-right: 20px; }
.ai-input { padding: 12px 0 0; border-top: 1px solid #eee; }
</style>
