<template>
  <div>
    <el-card title="创建销售订单">
      <el-form :model="form" label-width="100px" style="max-width: 800px">
        <h4>买家信息</h4>
        <el-form-item label="买家名称">
          <el-input v-model="form.buyerName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.buyerPhone" />
        </el-form-item>
        <el-form-item label="送货地址">
          <el-input v-model="form.buyerAddress" type="textarea" />
        </el-form-item>

        <h4>商品信息</h4>
        <div v-for="(item, index) in form.items" :key="index" class="item-row">
          <div class="item-main">
            <div style="flex: 1; min-width: 0">
              <div v-if="item.selectedBook" class="selected-book" @click="openPicker(index)">
                <span class="book-title">{{ item.selectedBook.bookTitle }}</span>
                <span class="book-meta">{{ item.selectedBook.code }} · {{ item.selectedBook.qualityLabel }} · {{ item.selectedBook.warehouseName }} {{ item.selectedBook.shelfName }}</span>
                <el-icon class="swap-icon"><EditPen /></el-icon>
              </div>
              <el-button v-else @click="openPicker(index)" style="width: 100%">
                <el-icon style="margin-right:4px"><Search /></el-icon>点击选择书籍
              </el-button>
            </div>
            <el-input-number v-model="item.salePrice" :min="0" :precision="2" placeholder="售价" style="width:130px" />
            <el-button type="danger" link @click="removeItem(index)">删除</el-button>
          </div>
        </div>

        <el-button type="primary" link @click="addItem">+ 添加商品</el-button>

        <el-form-item style="margin-top: 24px">
          <el-button type="primary" @click="handleSubmit" :loading="submitting">创建订单</el-button>
          <el-button @click="$router.push('/order')">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 选书弹窗 -->
    <el-dialog v-model="pickerVisible" title="选择书籍" width="750px" :close-on-click-modal="false">
      <div class="picker-toolbar">
        <el-input v-model="searchKeyword" placeholder="搜索书名 / 识别码 / 货架…" clearable @input="filterBooks" style="width: 100%">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>
      <el-table
        :data="filteredBooks"
        highlight-current-row
        @row-click="pickBook"
        max-height="380"
        style="cursor: pointer; margin-top: 12px"
        :row-class-name="(row) => row.id === tempSelectedId ? 'picker-row-selected' : ''"
      >
        <el-table-column prop="bookTitle" label="书名" min-width="160" />
        <el-table-column prop="code" label="识别码" width="120" />
        <el-table-column label="品质" width="70">
          <template #default="{ row }">
            <el-tag :type="row.quality === 1 ? 'success' : row.quality === 2 ? 'warning' : 'info'" size="small">
              {{ row.qualityLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="货架" width="130">
          <template #default="{ row }">
            {{ row.warehouseName }} {{ row.shelfName }}
          </template>
        </el-table-column>
        <el-table-column label="售价" width="80">
          <template #default="{ row }">
            <span v-if="row.salePrice > 0" style="color:#E67E22;font-weight:bold">¥{{ row.salePrice }}</span>
            <span v-else style="color:#999">未定价</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="picker-footer">
        <span v-if="tempSelectedBook" style="color:#2980b9">
          已选：{{ tempSelectedBook.bookTitle }} [{{ tempSelectedBook.code }}]
        </span>
        <span v-else style="color:#999">点击行选择，或双击直接确认</span>
      </div>
      <template #footer>
        <el-button @click="pickerVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPick" :disabled="!tempSelectedId">确认选择</el-button>
      </template>
    </el-dialog>

    <el-dialog title="订单创建成功" v-model="successVisible" width="500px">
      <el-descriptions :column="1" border v-if="createdOrder">
        <el-descriptions-item label="订单编号">{{ createdOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="交易码">{{ createdOrder.transactionCode }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="handlePrint">打印销售单</el-button>
        <el-button @click="successVisible = false; $router.push('/order')">关闭</el-button>
      </template>
    </el-dialog>

    <div v-show="false" id="print-area">
      <div style="width: 400px; padding: 20px; border: 1px solid #000" v-if="createdOrder">
        <h2 style="text-align: center">销售单</h2>
        <p><strong>订单编号：</strong>{{ createdOrder.orderNo }}</p>
        <p><strong>购书时间：</strong>{{ createdOrder.createTime }}</p>
        <p><strong>买家：</strong>{{ createdOrder.buyerName }}</p>
        <p><strong>电话：</strong>{{ createdOrder.buyerPhone }}</p>
        <p><strong>地址：</strong>{{ createdOrder.buyerAddress }}</p>
        <hr />
        <p><strong>书名：</strong>{{ createdOrder.items?.[0]?.bookTitle }}</p>
        <p><strong>品质：</strong>{{ createdOrder.items?.[0]?.qualityLabel }}</p>
        <p><strong>识别码：</strong>{{ createdOrder.items?.[0]?.code }}</p>
        <hr />
        <p><strong>交易码：</strong>{{ createdOrder.transactionCode }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, EditPen } from '@element-plus/icons-vue'
import { createOrder } from '../../api/order'
import { getAvailableInventory } from '../../api/inventory'

const availableBooks = ref([])
const submitting = ref(false)
const successVisible = ref(false)
const createdOrder = ref(null)

const pickerVisible = ref(false)
const pickerTargetIndex = ref(-1)
const searchKeyword = ref('')
const tempSelectedId = ref(null)

const tempSelectedBook = computed(() =>
  availableBooks.value.find(b => b.id === tempSelectedId.value) || null
)

const filteredBooks = computed(() => {
  const kw = searchKeyword.value?.toLowerCase() || ''
  if (!kw) return availableBooks.value
  return availableBooks.value.filter(b =>
    (b.bookTitle || '').toLowerCase().includes(kw) ||
    (b.code || '').toLowerCase().includes(kw) ||
    (b.warehouseName || '').toLowerCase().includes(kw) ||
    (b.shelfName || '').toLowerCase().includes(kw) ||
    (b.qualityLabel || '').includes(kw)
  )
})

const form = reactive({
  buyerName: '',
  buyerPhone: '',
  buyerAddress: '',
  remark: '',
  items: [{ inventoryId: null, salePrice: 0, selectedBook: null }]
})

const loadBooks = async () => {
  const res = await getAvailableInventory()
  availableBooks.value = res.data || []
}

const addItem = () => {
  form.items.push({ inventoryId: null, salePrice: 0, selectedBook: null })
}

const removeItem = (index) => {
  form.items.splice(index, 1)
}

const openPicker = (index) => {
  pickerTargetIndex.value = index
  searchKeyword.value = ''
  tempSelectedId.value = form.items[index]?.inventoryId || null
  pickerVisible.value = true
}

const pickBook = (row) => {
  tempSelectedId.value = row.id
}

const confirmPick = () => {
  if (!tempSelectedId.value) return
  const book = availableBooks.value.find(b => b.id === tempSelectedId.value)
  if (!book) return
  const item = form.items[pickerTargetIndex.value]
  item.inventoryId = book.id
  item.selectedBook = book
  if (book.salePrice && book.salePrice > 0) {
    item.salePrice = book.salePrice
  }
  pickerVisible.value = false
}

const handleSubmit = async () => {
  if (!form.buyerName || !form.buyerPhone) {
    ElMessage.warning('请填写买家信息')
    return
  }
  const validItems = form.items.filter(i => i.inventoryId && i.salePrice > 0)
  if (validItems.length === 0) {
    ElMessage.warning('请至少选择一个商品')
    return
  }

  submitting.value = true
  try {
    const payload = {
      buyerName: form.buyerName,
      buyerPhone: form.buyerPhone,
      buyerAddress: form.buyerAddress,
      remark: form.remark,
      items: validItems.map(i => ({ inventoryId: i.inventoryId, salePrice: i.salePrice }))
    }
    const res = await createOrder(payload)
    createdOrder.value = res.data
    successVisible.value = true
  } finally {
    submitting.value = false
  }
}

const handlePrint = () => {
  const printContent = document.getElementById('print-area').innerHTML
  const win = window.open('', '_blank')
  win.document.write('<html><body>' + printContent + '</body></html>')
  win.document.close()
  win.print()
}

onMounted(loadBooks)
</script>

<style scoped>
.item-row {
  margin-bottom: 16px;
  padding: 16px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}
.item-main {
  display: flex;
  gap: 12px;
  align-items: center;
}
.selected-book {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  border: 1px solid #2980b9;
  border-radius: 6px;
  background: #EBF5FB;
  cursor: pointer;
  transition: background 0.2s;
}
.selected-book:hover {
  background: #D6EAF8;
}
.book-title {
  font-weight: 600;
  color: #2c3e50;
  white-space: nowrap;
}
.book-meta {
  font-size: 12px;
  color: #666;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.swap-icon {
  color: #2980b9;
  flex-shrink: 0;
}
.picker-toolbar {
  margin-bottom: 4px;
}
.picker-footer {
  margin-top: 8px;
  font-size: 13px;
}
:deep(.picker-row-selected) {
  background-color: #EBF5FB !important;
}
:deep(.picker-row-selected td) {
  background-color: transparent !important;
}
</style>
