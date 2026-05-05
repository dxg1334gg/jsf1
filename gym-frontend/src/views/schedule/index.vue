<template>
  <div class="schedule-container">
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="课程">
          <el-select v-model="searchForm.courseId" placeholder="请选择" clearable>
            <el-option v-for="item in courses" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教练">
          <el-select v-model="searchForm.coachId" placeholder="请选择" clearable>
            <el-option v-for="item in coaches" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="selected-conditions" v-if="hasSelectedConditions">
      <span class="label">已选条件：</span>
      <el-tag 
        v-if="searchForm.courseId" 
        closable 
        @close="removeCondition('courseId')"
        class="condition-tag"
      >
        课程 = {{ getCourseName(searchForm.courseId) }}
      </el-tag>
      <el-tag 
        v-if="searchForm.coachId" 
        closable 
        @close="removeCondition('coachId')"
        class="condition-tag"
      >
        教练 = {{ getCoachName(searchForm.coachId) }}
      </el-tag>
      <el-tag 
        v-if="dateRange && dateRange.length === 2" 
        closable 
        @close="removeCondition('dateRange')"
        class="condition-tag"
      >
        日期范围 = {{ dateRange[0] }} 至 {{ dateRange[1] }}
      </el-tag>
    </div>
    
    <div class="table-container">
      <div class="page-header">
        <div class="title">排课列表</div>
        <div class="actions">
          <el-button type="primary" @click="handleAdd">新增排课</el-button>
        </div>
      </div>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="coachName" label="教练" />
        <el-table-column prop="scheduleDate" label="日期">
          <template #default="{ row }">
            {{ row.scheduleDate }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="时间">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="venue" label="场地" />
        <el-table-column prop="currentPeople" label="预约情况">
          <template #default="{ row }">
            {{ row.currentPeople }} / {{ row.maxPeople }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 1" type="warning" link @click="handleCancel(row)">取消</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option v-for="item in courses" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教练" prop="coachId">
          <el-select v-model="form.coachId" placeholder="请选择教练" style="width: 100%">
            <el-option v-for="item in coaches" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="scheduleDate">
          <el-date-picker 
            v-model="form.scheduleDate" 
            type="date" 
            placeholder="请选择日期" 
            value-format="YYYY-MM-DD" 
            style="width: 100%" 
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker v-model="form.startTime" placeholder="请选择开始时间" format="HH:mm" value-format="HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker v-model="form.endTime" placeholder="请选择结束时间" format="HH:mm" value-format="HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="场地" prop="venue">
          <el-input v-model="form.venue" placeholder="请输入场地" />
        </el-form-item>
        <el-form-item label="最大人数" prop="maxPeople">
          <el-input-number v-model="form.maxPeople" :min="1" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSchedulePage, addSchedule, updateSchedule, cancelSchedule, deleteSchedule } from '@/api/schedule'
import { getAllCourses } from '@/api/course'
import { getAllCoaches } from '@/api/coach'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const courses = ref([])
const coaches = ref([])
const dateRange = ref([])

const searchForm = reactive({
  courseId: null,
  coachId: null
})

const hasSelectedConditions = computed(() => {
  return searchForm.courseId || searchForm.coachId || (dateRange.value && dateRange.value.length === 2)
})

const getCourseName = (id) => {
  const course = courses.value.find(item => item.id === id)
  return course ? course.name : ''
}

const getCoachName = (id) => {
  const coach = coaches.value.find(item => item.id === id)
  return coach ? coach.name : ''
}

const removeCondition = (field) => {
  if (field === 'courseId') {
    searchForm.courseId = null
  } else if (field === 'coachId') {
    searchForm.coachId = null
  } else if (field === 'dateRange') {
    dateRange.value = []
  }
  handleSearch()
}

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑排课' : '新增排课')
const formRef = ref(null)
const form = reactive({
  id: null,
  courseId: null,
  coachId: null,
  scheduleDate: '',
  startTime: '',
  endTime: '',
  venue: '',
  maxPeople: 20
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  coachId: [{ required: true, message: '请选择教练', trigger: 'change' }],
  scheduleDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  venue: [{ required: true, message: '请输入场地', trigger: 'blur' }]
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

const loadCourses = async () => {
  try {
    const res = await getAllCourses()
    courses.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadCoaches = async () => {
  try {
    const res = await getAllCoaches()
    coaches.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getSchedulePage(params)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleReset = () => {
  searchForm.courseId = null
  searchForm.coachId = null
  dateRange.value = []
  handleSearch()
}

const handleAdd = () => {
  Object.assign(form, {
    id: null,
    courseId: null,
    coachId: null,
    scheduleDate: '',
    startTime: '',
    endTime: '',
    venue: '',
    maxPeople: 20
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    courseId: row.courseId,
    coachId: row.coachId,
    scheduleDate: row.scheduleDate,
    startTime: row.startTime,
    endTime: row.endTime,
    venue: row.venue,
    maxPeople: row.maxPeople
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateSchedule(form)
          ElMessage.success('修改成功')
        } else {
          await addSchedule(form)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该排课吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelSchedule(row.id)
    ElMessage.success('取消成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该排课吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSchedule(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadCourses()
  loadCoaches()
  loadData()
})
</script>

<style lang="scss" scoped>
.schedule-container {
  .search-form {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
  }
  
  .selected-conditions {
    background: #fff;
    padding: 12px 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    
    .label {
      color: #606266;
      font-size: 14px;
      font-weight: 500;
    }
    
    .condition-tag {
      margin-right: 8px;
    }
  }
  
  .table-container {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
  }
  
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
