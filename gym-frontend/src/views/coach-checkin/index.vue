<template>
  <div class="checkin-container">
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
        <el-form-item label="签到状态">
          <el-select v-model="searchForm.checkInStatus" placeholder="请选择" clearable>
            <el-option label="未签到" :value="0" />
            <el-option label="已签到" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-container">
      <div class="page-header">
        <div class="title">签到确认</div>
      </div>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="memberName" label="会员姓名" />
        <el-table-column prop="memberPhone" label="手机号" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="scheduleDate" label="日期">
          <template #default="{ row }">
            {{ formatDate(row.scheduleDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="timeRange" label="时间">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="checkInStatus" label="签到状态">
          <template #default="{ row }">
            <el-tag :type="row.checkInStatus === 1 ? 'success' : 'warning'">
              {{ row.checkInStatus === 1 ? '已签到' : '未签到' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button 
              v-if="row.checkInStatus !== 1" 
              type="success" 
              link 
              @click="handleCheckIn(row)"
            >
              确认签到
            </el-button>
            <span v-else class="checked-text">已确认</span>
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
import { getCoachAppointments, checkInAppointment } from '@/api/appointment'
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
  date: '',
  checkInStatus: null
})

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
    const res = await getCoachAppointments({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      coachId: coachId.value,
      date: searchForm.date,
      checkInStatus: searchForm.checkInStatus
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
  searchForm.checkInStatus = null
  handleSearch()
}

const handleCheckIn = async (row) => {
  try {
    await ElMessageBox.confirm('确认该会员已签到？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await checkInAppointment(row.id)
    ElMessage.success('签到成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadCoachInfo()
})
</script>

<style lang="scss" scoped>
.checkin-container {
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
  
  .checked-text {
    color: #67c23a;
    font-size: 12px;
  }
}
</style>
