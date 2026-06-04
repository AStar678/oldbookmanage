<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header><span>学院管理</span><el-button link type="primary" style="float:right" @click="showAddCollege=true">+新增</el-button></template>
          <div v-for="c in colleges" :key="c.id" class="tree-item" :class="{active:selectedCollegeId===c.id}" @click="selectCollege(c.id)">
            {{ c.name }}<el-button link type="danger" size="small" @click.stop="delCollege(c.id)">删除</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>专业管理</span><el-button v-if="selectedCollegeId" link type="primary" style="float:right" @click="showAddMajor=true">+新增</el-button></template>
          <div v-for="m in majors" :key="m.id" class="tree-item" :class="{active:selectedMajorId===m.id}" @click="selectMajor(m.id)">
            {{ m.name }}<el-button link type="danger" size="small" @click.stop="delMajor(m.id)">删除</el-button>
          </div>
          <el-empty v-if="!selectedCollegeId" description="请先选择学院" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>课程管理</span><el-button v-if="selectedMajorId" link type="primary" style="float:right" @click="showAddCourse=true">+新增</el-button></template>
          <div v-for="c in courses" :key="c.id" class="tree-item" :class="{active:selectedCourseId===c.id}" @click="selectCourse(c.id)">
            {{ c.name }}
            <div style="font-size:11px;color:#999">{{ c.teacher||'' }} {{ c.semester||'' }}</div>
          </div>
          <el-empty v-if="!selectedMajorId" description="请先选择专业" />
        </el-card>
      </el-col>
    </el-row>

    <el-card v-if="selectedCourseId" style="margin-top:20px">
      <template #header>
        <span>教材关联</span>
        <el-button link type="primary" style="float:right" @click="showLinkBook=true">+关联教材</el-button>
      </template>
      <el-table :data="courseBooks" size="small">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="书名">
          <template #default="{row}">{{ getBookTitle(row.bookInfoId) }}</template>
        </el-table-column>
        <el-table-column prop="isRequired" label="必修" width="60">
          <template #default="{row}">{{ row.isRequired===1?'是':'否' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{row}">
            <el-button link type="danger" @click="delCourseBook(row.id)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增学院 -->
    <el-dialog title="新增学院" v-model="showAddCollege" width="400px">
      <el-input v-model="newCollegeName" placeholder="学院名称" />
      <template #footer><el-button @click="showAddCollege=false">取消</el-button><el-button type="primary" @click="addCollege">确定</el-button></template>
    </el-dialog>
    <!-- 新增专业 -->
    <el-dialog title="新增专业" v-model="showAddMajor" width="400px">
      <el-input v-model="newMajorName" placeholder="专业名称" />
      <template #footer><el-button @click="showAddMajor=false">取消</el-button><el-button type="primary" @click="addMajor">确定</el-button></template>
    </el-dialog>
    <!-- 新增课程 -->
    <el-dialog title="新增课程" v-model="showAddCourse" width="400px">
      <el-form label-width="80px">
        <el-form-item label="课程名称"><el-input v-model="newCourse.name" /></el-form-item>
        <el-form-item label="任课教师"><el-input v-model="newCourse.teacher" /></el-form-item>
        <el-form-item label="学期"><el-input v-model="newCourse.semester" placeholder="如 2025-2026-1" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="showAddCourse=false">取消</el-button><el-button type="primary" @click="addCourse">确定</el-button></template>
    </el-dialog>
    <!-- 关联教材 -->
    <el-dialog title="关联教材" v-model="showLinkBook" width="500px">
      <el-select v-model="selectedBookId" filterable placeholder="搜索书籍" style="width:100%">
        <el-option v-for="b in allBooks" :key="b.id" :label="`${b.title} (${b.isbn||'无ISBN'})`" :value="b.id" />
      </el-select>
      <el-checkbox v-model="isRequiredBook" style="margin-top:12px">必修教材</el-checkbox>
      <template #footer><el-button @click="showLinkBook=false">取消</el-button><el-button type="primary" @click="linkBook">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as courseApi from '../../api/course'
import { getBookList } from '../../api/book'

const colleges = ref([])
const majors = ref([])
const courses = ref([])
const courseBooks = ref([])
const allBooks = ref([])

const selectedCollegeId = ref(null)
const selectedMajorId = ref(null)
const selectedCourseId = ref(null)

const showAddCollege = ref(false); const newCollegeName = ref('')
const showAddMajor = ref(false); const newMajorName = ref('')
const showAddCourse = ref(false); const newCourse = reactive({ name: '', teacher: '', semester: '' })
const showLinkBook = ref(false); const selectedBookId = ref(null); const isRequiredBook = ref(true)

const loadColleges = async () => { const r = await courseApi.getColleges(); colleges.value = r.data?.data || r.data || [] }
const loadMajors = async (cid) => { if(!cid) return; const r = await courseApi.getMajors(cid); majors.value = r.data?.data || r.data || [] }
const loadCourses = async (mid) => { if(!mid) return; const r = await courseApi.getCourses(mid); courses.value = r.data?.data || r.data || [] }
const loadCourseBooks = async (cid) => { if(!cid) return; const r = await courseApi.getCourseBooks(cid); courseBooks.value = r.data?.data || r.data || [] }
const loadAllBooks = async () => { const r = await getBookList({ current:1, size:999 }); allBooks.value = r.data?.records || r.data?.data?.records || [] }

const selectCollege = (id) => { selectedCollegeId.value = id; selectedMajorId.value = null; selectedCourseId.value = null; courseBooks.value = []; loadMajors(id) }
const selectMajor = (id) => { selectedMajorId.value = id; selectedCourseId.value = null; courseBooks.value = []; loadCourses(id) }
const selectCourse = (id) => { selectedCourseId.value = id; loadCourseBooks(id) }

const addCollege = async () => { await courseApi.addCollege({ name: newCollegeName.value }); ElMessage.success('新增成功'); showAddCollege.value = false; newCollegeName.value = ''; loadColleges() }
const addMajor = async () => { await courseApi.addMajor({ name: newMajorName.value, collegeId: selectedCollegeId.value }); ElMessage.success('新增成功'); showAddMajor.value = false; newMajorName.value = ''; loadMajors(selectedCollegeId.value) }
const addCourse = async () => { await courseApi.addCourse({ ...newCourse, majorId: selectedMajorId.value }); ElMessage.success('新增成功'); showAddCourse.value = false; Object.assign(newCourse, { name:'',teacher:'',semester:'' }); loadCourses(selectedMajorId.value) }
const delCollege = async (id) => { await courseApi.deleteCollege(id); ElMessage.success('已删除'); loadColleges(); if(selectedCollegeId.value===id) selectCollege(null) }
const delMajor = async (id) => { await courseApi.deleteMajor(id); ElMessage.success('已删除'); loadMajors(selectedCollegeId.value) }
const delCourseBook = async (id) => { await courseApi.deleteCourseBook(id); ElMessage.success('已移除'); loadCourseBooks(selectedCourseId.value) }
const linkBook = async () => { await courseApi.addCourseBook({ courseId: selectedCourseId.value, bookInfoId: selectedBookId.value, isRequired: isRequiredBook.value?1:0 }); ElMessage.success('关联成功'); showLinkBook.value = false; loadCourseBooks(selectedCourseId.value) }

const getBookTitle = (id) => allBooks.value.find(b => b.id === id)?.title || '未知'

onMounted(() => { loadColleges(); loadAllBooks() })
</script>

<style scoped>
.tree-item { padding: 8px 12px; border-radius: 4px; cursor: pointer; display: flex; justify-content: space-between; align-items: center; }
.tree-item:hover { background: #f0f2f5; }
.tree-item.active { background: #ecf5ff; color: #409EFF; font-weight: bold; }
</style>
