<template>
  <div class="book-detail">
    <div v-if="book" class="detail-card">
      <h2>{{ book.bookTitle }}</h2>
      <p class="author">作者：{{ book.author || '未知' }}</p>
      <div class="tags">
        <el-tag :type="book.quality === 1 ? 'success' : book.quality === 2 ? 'warning' : 'info'">
          品质：{{ book.qualityLabel }}
        </el-tag>
        <el-tag type="primary">{{ book.code }}</el-tag>
      </div>
      <div class="info-row">
        <span>位置：{{ book.warehouseName }} {{ book.shelfName }}</span>
      </div>
      <div class="info-row">
        <span>入库时间：{{ book.inboundTime }}</span>
      </div>
      <div class="price-row">
        <span class="price">¥{{ book.salePrice || book.cost }}</span>
      </div>
      <el-button color="#FF6B6B" size="large" class="buy-btn" @click="addToCart">加入购物车</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getShopBook } from '../../api/shop'

const route = useRoute()
const router = useRouter()
const book = ref(null)

const loadBook = async () => {
  const res = await getShopBook(route.params.id)
  if (res.code === 200) {
    book.value = res.data
  } else {
    ElMessage.error(res.message)
    router.back()
  }
}

const addToCart = () => {
  let cart = JSON.parse(localStorage.getItem('shopCart') || '[]')
  const exist = cart.find(item => item.id === book.value.id)
  if (exist) {
    ElMessage.warning('该商品已在购物车中')
    return
  }
  cart.push({
    id: book.value.id,
    bookTitle: book.value.bookTitle,
    code: book.value.code,
    quality: book.value.quality,
    qualityLabel: book.value.qualityLabel,
    salePrice: book.value.salePrice || book.value.cost,
    warehouseName: book.value.warehouseName,
    shelfName: book.value.shelfName
  })
  localStorage.setItem('shopCart', JSON.stringify(cart))
  ElMessage.success('已加入购物车')
}

onMounted(loadBook)
</script>

<style scoped>
.book-detail {
  padding: 12px;
}
.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}
.detail-card h2 {
  margin: 0 0 12px 0;
  font-size: 20px;
}
.author {
  color: #666;
  margin-bottom: 12px;
}
.tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}
.info-row {
  color: #999;
  font-size: 13px;
  margin-bottom: 8px;
}
.price-row {
  margin: 20px 0;
}
.price {
  font-size: 28px;
  color: #f56c6c;
  font-weight: bold;
}
.buy-btn {
  width: 100%;
}
</style>
