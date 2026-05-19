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
        <div v-for="(item, index) in form.items" :key="index" style="margin-bottom: 16px; padding: 16px; border: 1px solid #dcdfe6; border-radius: 4px">
          <div style="display: flex; gap: 12px; align-items: flex-start">
            <el-select v-model="item.inventoryId" filterable placeholder="选择书籍" style="width: 300px" @change="(val) => handleBookChange(val, item)">
              <el-option
                v-for="book in availableBooks"
                :key="book.id"
                :label="`${book.bookTitle} [${book.code}] (${book.qualityLabel})`"
                :value="book.id"
              />
            </el-select>
            <el-input-number v-model="item.salePrice" :min="0" :precision="2" placeholder="售价" />
            <el-button type="danger" link @click="removeItem(index)">删除</el-button>
          </div>
          <div v-if="item.selectedBook" style="margin-top: 8px; color: #606266; font-size: 13px">
            识别码: {{ item.selectedBook.code }} | 品质: {{ item.selectedBook.qualityLabel }} | 位置: {{ item.selectedBook.warehouseName }} {{ item.selectedBook.shelfName }}
          </div>
        </div>

        <el-button type="primary" link @click="addItem">+ 添加商品</el-button>

        <el-form-item style="margin-top: 24px">
          <el-button type="primary" @click="handleSubmit" :loading="submitting">创建订单</el-button>
          <el-button @click="$router.push('/order')">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>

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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { createOrder } from '../../api/order'
import { getAvailableInventory } from '../../api/inventory'

const availableBooks = ref([])
const submitting = ref(false)
const successVisible = ref(false)
const createdOrder = ref(null)

const form = reactive({
  buyerName: '',
  buyerPhone: '',
  buyerAddress: '',
  remark: '',
  items: [{ inventoryId: null, salePrice: 0, selectedBook: null }]
})

const loadBooks = async () => {
  const res = await getAvailableInventory()
  availableBooks.value = res.data
}

const addItem = () => {
  form.items.push({ inventoryId: null, salePrice: 0, selectedBook: null })
}

const removeItem = (index) => {
  form.items.splice(index, 1)
}

const handleBookChange = (val, item) => {
  item.selectedBook = availableBooks.value.find(b => b.id === val)
  if (item.selectedBook && item.selectedBook.salePrice) {
    item.salePrice = item.selectedBook.salePrice
  }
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
