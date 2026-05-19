<template>
  <div>
    <el-card title="收书入库">
      <el-form :model="form" label-width="100px" style="max-width: 600px">
        <el-form-item label="选择书籍">
          <el-select v-model="form.bookInfoId" filterable placeholder="请选择或搜索书籍" style="width: 100%">
            <el-option
              v-for="book in bookList"
              :key="book.id"
              :label="`${book.title} (${book.isbn || '无ISBN'})`"
              :value="book.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择代理">
          <el-select v-model="form.agentId" filterable placeholder="请选择代理" style="width: 100%">
            <el-option
              v-for="agent in agentList"
              :key="agent.id"
              :label="agent.name"
              :value="agent.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="品质评定">
          <el-radio-group v-model="form.quality">
            <el-radio-button :label="1">优</el-radio-button>
            <el-radio-button :label="2">良</el-radio-button>
            <el-radio-button :label="3">一般</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="收购成本">
          <el-input-number v-model="form.cost" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="仓库货架">
          <el-select v-model="selectedShelf" placeholder="选择货架" style="width: 100%" @change="handleShelfChange">
            <el-option
              v-for="shelf in shelfList"
              :key="`${shelf.warehouseCode}-${shelf.shelfCode}`"
              :label="`${shelf.warehouseName} - ${shelf.shelfName}`"
              :value="`${shelf.warehouseCode}-${shelf.shelfCode}`"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="位置描述">
          <el-input v-model="form.location" placeholder="可选，补充位置信息" />
        </el-form-item>
        <el-form-item label="内容标注">
          <el-input v-model="form.remark" type="textarea" placeholder="可选，记录书籍的特殊情况" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确认入库</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="result" style="margin-top: 16px">
      <h3>入库成功</h3>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="识别码">{{ result.code }}</el-descriptions-item>
        <el-descriptions-item label="品质">{{ result.quality === 1 ? '优' : result.quality === 2 ? '良' : '一般' }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 16px">
        <el-button type="primary" @click="printLabel">打印入库标签</el-button>
      </div>
    </el-card>

    <!-- 标签打印预览 -->
    <div v-show="false" id="print-area">
      <div style="width: 300px; padding: 16px; border: 1px solid #000">
        <h2 style="text-align: center; margin-bottom: 8px">入库标签</h2>
        <p><strong>编号：</strong>{{ result?.code }}</p>
        <p><strong>书名：</strong>{{ bookTitle }}</p>
        <p><strong>品质：</strong>{{ result?.quality === 1 ? '优' : result?.quality === 2 ? '良' : '一般' }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { inbound } from '../../api/inventory'
import { getAllAgents } from '../../api/agent'
import { getBookList } from '../../api/book'
import { getShelfList } from '../../api/shelf'

const form = reactive({
  bookInfoId: null,
  agentId: null,
  quality: 1,
  cost: 0,
  warehouseCode: '',
  shelfCode: '',
  location: '',
  remark: ''
})

const agentList = ref([])
const bookList = ref([])
const shelfList = ref([])
const selectedShelf = ref('')
const submitting = ref(false)
const result = ref(null)

const bookTitle = computed(() => {
  const book = bookList.value.find(b => b.id === form.bookInfoId)
  return book ? book.title : ''
})

const loadOptions = async () => {
  const [agentsRes, booksRes, shelvesRes] = await Promise.all([
    getAllAgents(),
    getBookList({ current: 1, size: 999 }),
    getShelfList()
  ])
  agentList.value = agentsRes.data
  bookList.value = booksRes.data.records
  shelfList.value = shelvesRes.data
}

const handleShelfChange = (val) => {
  if (val) {
    const [warehouseCode, shelfCode] = val.split('-')
    form.warehouseCode = warehouseCode
    form.shelfCode = shelfCode
  }
}

const handleSubmit = async () => {
  if (!form.bookInfoId) {
    ElMessage.warning('请选择书籍')
    return
  }
  if (!form.warehouseCode) {
    ElMessage.warning('请选择货架')
    return
  }
  submitting.value = true
  try {
    const res = await inbound(form)
    result.value = res.data
    ElMessage.success('入库成功，识别码：' + res.data.code)
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  Object.assign(form, { bookInfoId: null, agentId: null, quality: 1, cost: 0, warehouseCode: '', shelfCode: '', location: '', remark: '' })
  selectedShelf.value = ''
  result.value = null
}

const printLabel = () => {
  const printContent = document.getElementById('print-area').innerHTML
  const win = window.open('', '_blank')
  win.document.write('<html><body>' + printContent + '</body></html>')
  win.document.close()
  win.print()
}

onMounted(loadOptions)
</script>
