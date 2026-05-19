<template>
  <div>
    <el-card>
      <div style="margin-bottom: 16px; display: flex; justify-content: space-between">
        <el-input v-model="keyword" placeholder="搜索书名/ISBN/作者" style="width: 300px" clearable @keyup.enter="loadData">
          <template #append>
            <el-button @click="loadData">搜索</el-button>
          </template>
        </el-input>
        <el-button type="primary" @click="showDialog = true">新增书籍</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="isbn" label="ISBN" width="140" />
        <el-table-column prop="title" label="书名" />
        <el-table-column prop="author" label="作者" />
        <el-table-column prop="publisher" label="出版社" />
        <el-table-column prop="category" label="分类" />
        <el-table-column prop="purchasePrice" label="收购价" width="100">
          <template #default="{ row }">¥{{ row.purchasePrice }}</template>
        </el-table-column>
        <el-table-column prop="salePrice" label="出售价" width="100">
          <template #default="{ row }">¥{{ row.salePrice }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 16px; justify-content: flex-end"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        v-model:current-page="page"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog :title="form.id ? '编辑书籍' : '新增书籍'" v-model="showDialog" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="ISBN">
          <el-input v-model="form.isbn" />
        </el-form-item>
        <el-form-item label="书名">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="form.author" />
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="form.publisher" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="form.category" />
        </el-form-item>
        <el-form-item label="收购价">
          <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="出售价">
          <el-input-number v-model="form.salePrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBookList, addBook, updateBook, deleteBook } from '../../api/book'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const showDialog = ref(false)
const form = reactive({ id: null, isbn: '', title: '', author: '', publisher: '', category: '', purchasePrice: 0, salePrice: 0, remark: '' })

const loadData = async () => {
  loading.value = true
  const res = await getBookList({ current: page.value, size: pageSize.value, keyword: keyword.value })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

const handleEdit = (row) => {
  Object.assign(form, row)
  showDialog.value = true
}

const handleSave = async () => {
  if (form.id) {
    await updateBook(form.id, form)
  } else {
    await addBook(form)
  }
  ElMessage.success('保存成功')
  showDialog.value = false
  resetForm()
  loadData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该书籍？', '提示', { type: 'warning' })
  await deleteBook(id)
  ElMessage.success('删除成功')
  loadData()
}

const resetForm = () => {
  Object.assign(form, { id: null, isbn: '', title: '', author: '', publisher: '', category: '', purchasePrice: 0, salePrice: 0, remark: '' })
}

onMounted(loadData)
</script>
