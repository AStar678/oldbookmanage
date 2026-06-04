<template>
  <div class="shop-home">
    <!-- 课程搜索区 -->
    <div class="course-bar">
      <el-select v-model="selectedCollegeId" placeholder="选择学院" clearable @change="onCollegeChange" style="width:100%">
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="selectedMajorId" placeholder="选择专业" clearable :disabled="!selectedCollegeId" @change="onMajorChange" style="width:100%">
        <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
      </el-select>
      <el-select v-model="selectedCourseId" placeholder="选择课程" clearable :disabled="!selectedMajorId" @change="onCourseChange" style="width:100%">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </div>

    <!-- 关键词搜索 -->
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索书名" clearable @keyup.enter="loadBooks">
        <template #append>
          <el-button @click="loadBooks">搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 当前筛选提示 -->
    <div v-if="selectedCourseId && currentCourseName" class="filter-tip">
      <el-tag closable @close="clearCourse">{{ currentCourseName }} 教材</el-tag>
    </div>

    <!-- 书籍列表 -->
    <div class="book-list">
      <div v-for="book in books" :key="book.id" class="book-card" @click="goDetail(book.id)">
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
            <el-button size="small" color="#FF6B6B" @click.stop="addToCart(book)">加入购物车</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="!loading && books.length === 0 && searched" class="empty">
      <el-empty description="暂无符合条件的书籍" />
    </div>

    <!-- 加载更多 -->
    <div class="load-more">
      <el-button v-if="hasMore" text @click="loadMore">加载更多</el-button>
      <span v-else-if="books.length > 0" class="no-more">没有更多了</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getShopBooks, getColleges, getMajors, getCourses } from '../../api/shop'

const router = useRouter()
const keyword = ref('')
const books = ref([])
const page = ref(1)
const pageSize = ref(10)
const hasMore = ref(true)
const loading = ref(false)
const searched = ref(false)

// 课程级联选择
const colleges = ref([])
const majors = ref([])
const courses = ref([])
const selectedCollegeId = ref(null)
const selectedMajorId = ref(null)
const selectedCourseId = ref(null)
const currentCourseName = ref('')

const loadColleges = async () => {
  try {
    const res = await getColleges()
    colleges.value = (res.data?.data || res.data) || []
  } catch (e) { /* ignore */ }
}

const onCollegeChange = async (val) => {
  selectedMajorId.value = null
  selectedCourseId.value = null
  currentCourseName.value = ''
  majors.value = []
  courses.value = []
  if (val) {
    try {
      const res = await getMajors(val)
      majors.value = (res.data?.data || res.data) || []
    } catch (e) { /* ignore */ }
  }
  loadBooks()
}

const onMajorChange = async (val) => {
  selectedCourseId.value = null
  currentCourseName.value = ''
  courses.value = []
  if (val) {
    try {
      const res = await getCourses(val)
      courses.value = (res.data?.data || res.data) || []
    } catch (e) { /* ignore */ }
  }
  loadBooks()
}

const onCourseChange = (val) => {
  if (val) {
    const c = courses.value.find(item => item.id === val)
    currentCourseName.value = c?.name || ''
  } else {
    currentCourseName.value = ''
  }
  loadBooks()
}

const clearCourse = () => {
  selectedCourseId.value = null
  currentCourseName.value = ''
  loadBooks()
}

const loadBooks = async () => {
  loading.value = true
  searched.value = true
  page.value = 1
  try {
    const params = { current: page.value, size: pageSize.value, keyword: keyword.value }
    if (selectedCourseId.value) {
      params.courseId = selectedCourseId.value
    }
    const res = await getShopBooks(params)
    const data = res.data?.data || res.data
    books.value = data?.records || []
    hasMore.value = books.value.length < (data?.total || 0)
  } catch (e) {
    books.value = []
  } finally {
    loading.value = false
  }
}

const loadMore = async () => {
  page.value++
  try {
    const params = { current: page.value, size: pageSize.value, keyword: keyword.value }
    if (selectedCourseId.value) {
      params.courseId = selectedCourseId.value
    }
    const res = await getShopBooks(params)
    const data = res.data?.data || res.data
    const newRecords = data?.records || []
    books.value.push(...newRecords)
    hasMore.value = books.value.length < (data?.total || 0)
  } catch (e) { /* ignore */ }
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

onMounted(() => {
  loadColleges()
  loadBooks()
})
</script>

<style scoped>
.shop-home {
  padding: 12px;
}
.course-bar {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}
.search-bar {
  margin-bottom: 12px;
}
.filter-tip {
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
.empty {
  padding: 40px 0;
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
