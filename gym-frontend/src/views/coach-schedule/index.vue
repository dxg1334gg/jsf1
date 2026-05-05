<template>
  <div class="coach-schedule-container">
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="日期">
          <el-date-picker
            v-model="searchForm.date"
            type="date"
            placeholder="请选择日期"
            value-format="YYYY-MM-DD"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-container">
      <div class="page-header">
        <div class="title">我的课程安排</div>
      </div>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="scheduleDate" label="日期">
          <template #default="{ row }">
            {{ formatDate(row.scheduleDate) }}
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
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button 
              v-if="Number(row.status) === 0 || Number(row.status) === 2" 
              type="danger" 
              link 
              @click="handleDelete(row)"
            >
              删除
            </el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCoachSchedule, deleteSchedule } from '@/api/schedule'
import { getCoachByUserId } from '@/api/coach'
import { useUserStore } from '@/store/user'
import { formatDate } from '@/utils/format'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const coachId = ref(null)

const searchForm = reactive({
  date: ''
})

const getStatusText = (status) => {
  const statusNum = Number(status)
  if (statusNum === 1) return '正常'
  if (statusNum === 0) return '已取消'
  if (statusNum === 2) return '已结束'
  return '未知'
}

const getStatusType = (status) => {
  const statusNum = Number(status)
  if (statusNum === 1) return 'success'
  if (statusNum === 0) return 'danger'
  if (statusNum === 2) return 'warning'
  return 'info'
}

const loadCoachInfo = async () => {
  try {
    const res = await getCoachByUserId(userStore.userInfo.id)
    if (res.code === 200 && res.data) {
      coachId.value = res.data.id
      loadData()
    }
  } catch (error) {
    console.error(error)
  }
}

const loadData = async () => {
  if (!coachId.value) return
  loading.value = true
  try {
    const res = await getCoachSchedule({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      coachId: coachId.value,
      date: searchForm.date
    })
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
  searchForm.date = ''
  handleSearch()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条课程安排吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteSchedule(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadCoachInfo()
})
</script>

<style lang="scss" scoped>
.coach-schedule-container {
  .search-form {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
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
