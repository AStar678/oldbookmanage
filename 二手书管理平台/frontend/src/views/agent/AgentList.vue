<template>
  <div>
    <el-card>
      <div style="margin-bottom: 16px; display: flex; justify-content: space-between">
        <el-input v-model="keyword" placeholder="搜索代理名称/联系人/电话" style="width: 300px" clearable @keyup.enter="loadData">
          <template #append>
            <el-button @click="loadData">搜索</el-button>
          </template>
        </el-input>
        <el-button type="primary" @click="showDialog = true">新增代理</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="name" label="代理名称" />
        <el-table-column prop="contact" label="联系人" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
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

    <el-dialog :title="form.id ? '编辑代理' : '新增代理'" v-model="showDialog" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="代理名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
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
import { getAgentList, addAgent, updateAgent, deleteAgent } from '../../api/agent'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const showDialog = ref(false)
const form = reactive({ id: null, name: '', contact: '', phone: '', address: '', remark: '' })

const loadData = async () => {
  loading.value = true
  const res = await getAgentList({ current: page.value, size: pageSize.value, keyword: keyword.value })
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
    await updateAgent(form.id, form)
  } else {
    await addAgent(form)
  }
  ElMessage.success('保存成功')
  showDialog.value = false
  resetForm()
  loadData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该代理？', '提示', { type: 'warning' })
  await deleteAgent(id)
  ElMessage.success('删除成功')
  loadData()
}

const resetForm = () => {
  Object.assign(form, { id: null, name: '', contact: '', phone: '', address: '', remark: '' })
}

onMounted(loadData)
</script>
