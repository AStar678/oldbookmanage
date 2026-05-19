<template>
  <div class="shop-home">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索书名"
        clearable
        @keyup.enter="loadBooks"
      >
        <template #append>
          <el-button @click="loadBooks">搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 书籍列表 -->
    <div class="book-list">
      <div
        v-for="book in books"
        :key="book.id"
        class="book-card"
        @click="goDetail(book.id)"
      >
        <div class="book-info">
          <h3 class="book-title">{{ book.bookTitle }}</h3>
          <p class="book-meta">{{ book.author }}</p>
          <div class="book-tags">
            <el-tag size="small" :type="book.quality === 1 ? 'success' : book.quality === 2 ? 'warning' : 'info'">
              {{ book.qualityLabel }}
            </el-tag>
            <el-tag size="small" type="primary">{{ book.code }}</el-tag>
          </div>
          <div class="book-price">
            <span class="price">¥{{ book.salePrice || book.cost }}</span>
            <el-button size="small" type="primary" @click.stop="addToCart(book)">加入购物车</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 加载更多 -->
    <div class="load-more">
      <el-button v-if="hasMore" text @click="loadMore">加载更多</el-button>
      <span v-else class="no-more">没有更多了</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getShopBooks } from '../../api/shop'

const router = useRouter()
const keyword = ref('')
const books = ref([])
const page = ref(1)
const pageSize = ref(10)
const hasMore = ref(true)

const loadBooks = async () => {
  page.value = 1
  const res = await getShopBooks({ current: page.value, size: pageSize.value, keyword: keyword.value })
  books.value = res.data.records
  hasMore.value = books.value.length < res.data.total
}

const loadMore = async () => {
  page.value++
  const res = await getShopBooks({ current: page.value, size: pageSize.value, keyword: keyword.value })
  books.value.push(...res.data.records)
  hasMore.value = books.value.length < res.data.total
}

const goDetail = (id) => {
  router.push(`/shop/book/${id}`)
}

const addToCart = (book) => {
  let cart = JSON.parse(localStorage.getItem('shopCart') || '[]')
  const exist = cart.find(item => item.id === book.id)
  if (exist) {
    ElMessage.warning('该商品已在购物车中')
    return
  }
  cart.push({
    id: book.id,
    bookTitle: book.bookTitle,
    code: book.code,
    quality: book.quality,
    qualityLabel: book.qualityLabel,
    salePrice: book.salePrice || book.cost,
    warehouseName: book.warehouseName,
    shelfName: book.shelfName
  })
  localStorage.setItem('shopCart', JSON.stringify(cart))
  ElMessage.success('已加入购物车')
}

onMounted(loadBooks)
</script>

<style scoped>
.shop-home {
  padding: 12px;
}
.search-bar {
  margin-bottom: 12px;
}
.book-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.book-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
  cursor: pointer;
}
.book-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333;
}
.book-meta {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: #999;
}
.book-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}
.book-price {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}
.load-more {
  text-align: center;
  padding: 20px;
}
.no-more {
  color: #999;
  font-size: 13px;
}
</style>
