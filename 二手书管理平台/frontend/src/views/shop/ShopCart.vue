<template>
  <div class="shop-cart">
    <div v-if="cart.length === 0" class="empty">
      <el-empty description="购物车是空的，去首页选购吧" />
      <el-button color="#FF6B6B" @click="$router.push('/shop')">去逛逛</el-button>
    </div>

    <div v-else>
      <div class="cart-list">
        <div v-for="(item, index) in cart" :key="item.id" class="cart-item">
          <div class="item-info">
            <h4>{{ item.bookTitle }}</h4>
            <p class="meta">{{ item.code }} | {{ item.qualityLabel }}</p>
            <p class="price">¥{{ item.salePrice }}</p>
          </div>
          <el-button type="danger" link @click="removeItem(index)">删除</el-button>
        </div>
      </div>

      <div class="total">
        合计：<span class="total-price">¥{{ totalPrice }}</span>
      </div>

      <el-divider />

      <div class="buyer-form">
        <h3>填写收货信息</h3>
        <el-form label-position="top">
          <el-form-item label="收货人">
            <el-input v-model="buyerForm.buyerName" placeholder="请输入姓名" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="buyerForm.buyerPhone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="收货地址">
            <el-input v-model="buyerForm.buyerAddress" type="textarea" placeholder="请输入详细地址" />
          </el-form-item>
        </el-form>
      </div>

      <div class="submit-bar">
        <el-button color="#FF6B6B" size="large" class="submit-btn" @click="submitOrder" :loading="submitting">
          提交订单
        </el-button>
      </div>
    </div>

    <el-dialog v-model="successVisible" title="下单成功" width="90%">
      <p>订单编号：{{ createdOrder?.orderNo }}</p>
      <p>交易码：{{ createdOrder?.transactionCode }}</p>
      <p style="color: #f56c6c; margin-top: 8px">请保存好交易码，用于查询订单</p>
      <template #footer>
        <el-button type="primary" @click="handleSuccess">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createShopOrder } from '../../api/shop'

const router = useRouter()
const cart = ref(JSON.parse(localStorage.getItem('shopCart') || '[]'))
const submitting = ref(false)
const successVisible = ref(false)
const createdOrder = ref(null)

const buyerForm = ref({
  buyerName: '',
  buyerPhone: '',
  buyerAddress: ''
})

const totalPrice = computed(() => {
  return cart.value.reduce((sum, item) => sum + Number(item.salePrice), 0).toFixed(2)
})

const removeItem = (index) => {
  cart.value.splice(index, 1)
  localStorage.setItem('shopCart', JSON.stringify(cart.value))
}

const submitOrder = async () => {
  if (!buyerForm.value.buyerName || !buyerForm.value.buyerPhone || !buyerForm.value.buyerAddress) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  if (cart.value.length === 0) {
    ElMessage.warning('购物车为空')
    return
  }

  submitting.value = true
  try {
    const res = await createShopOrder({
      buyerName: buyerForm.value.buyerName,
      buyerPhone: buyerForm.value.buyerPhone,
      buyerAddress: buyerForm.value.buyerAddress,
      items: cart.value.map(item => ({
        inventoryId: item.id,
        salePrice: item.salePrice
      }))
    })
    // shopRequest 是原始 axios 实例，无拦截器，需解包 Result 包装
    const orderData = res.data.data || res.data
    createdOrder.value = orderData
    successVisible.value = true
  } finally {
    submitting.value = false
  }
}

const handleSuccess = () => {
  localStorage.removeItem('shopCart')
  cart.value = []
  successVisible.value = false
  router.push('/shop/orders')
}
</script>

<style scoped>
.shop-cart {
  padding: 12px;
}
.empty {
  text-align: center;
  padding: 40px 0;
}
.cart-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.cart-item {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.item-info h4 {
  margin: 0 0 4px 0;
}
.meta {
  color: #999;
  font-size: 12px;
  margin: 0 0 4px 0;
}
.price {
  color: #f56c6c;
  font-size: 16px;
  font-weight: bold;
  margin: 0;
}
.total {
  text-align: right;
  padding: 16px;
  font-size: 16px;
}
.total-price {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
}
.buyer-form {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 80px;
}
.submit-bar {
  position: fixed;
  bottom: 56px;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid #eee;
}
.submit-btn {
  width: 100%;
}

@media (min-width: 768px) {
  .submit-bar {
    max-width: 480px;
    margin: 0 auto;
  }
}
</style>
