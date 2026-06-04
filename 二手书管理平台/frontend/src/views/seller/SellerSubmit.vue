<template>
  <div class="submit-page">
    <el-card>
      <h3>提交回收申请</h3>
      <el-form :model="form" label-position="top" ref="formRef" :rules="rules">
        <el-form-item label="书名" prop="bookTitle">
          <el-input v-model="form.bookTitle" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="ISBN号">
          <el-input v-model="form.isbn" placeholder="选填" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="form.author" placeholder="选填" />
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="form.publisher" placeholder="选填" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="请选择分类" style="width:100%">
            <el-option label="文学" value="文学" />
            <el-option label="计算机" value="计算机" />
            <el-option label="经管" value="经管" />
            <el-option label="教辅" value="教辅" />
            <el-option label="历史" value="历史" />
            <el-option label="科幻" value="科幻" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="书籍使用情况">
          <el-input v-model="form.usageCondition" type="textarea" :rows="3" placeholder="请描述书籍的破损、笔记、缺页等情况" />
        </el-form-item>
        <el-form-item label="照片URL">
          <el-input v-model="form.photoUrl" placeholder="可上传照片链接（选填）" />
        </el-form-item>
        <el-form-item label="您的姓名" prop="sellerName">
          <el-input v-model="form.sellerName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="sellerPhone">
          <el-input v-model="form.sellerPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item>
          <el-button type="success" class="submit-btn" @click="handleSubmit" :loading="submitting">提交申请</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="successVisible" title="提交成功" width="90%">
      <p>您的回收申请已提交，平台将在1-2个工作日内审核。</p>
      <p>请使用手机号在"我的申请"中查看审核进度。</p>
      <template #footer>
        <el-button type="primary" @click="successVisible = false; $router.push('/seller/requests')">查看我的申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { submitRequest } from '../../api/seller'

const formRef = ref()
const submitting = ref(false)
const successVisible = ref(false)

const form = reactive({
  bookTitle: '', isbn: '', author: '', publisher: '', category: '',
  usageCondition: '', photoUrl: '', sellerName: '', sellerPhone: ''
})

const rules = {
  bookTitle: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  sellerName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  sellerPhone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const res = await submitRequest(form)
    if (res.data.code === 200 || res.data) {
      successVisible.value = true
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '提交失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.submit-page { padding: 12px; }
.submit-btn { width: 100%; }
</style>
