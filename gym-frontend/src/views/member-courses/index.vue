<template>
  <div class="member-courses-container">
    <div class="page-header">
      <div class="title">课程浏览</div>
    </div>
    
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="课程类型">
          <el-select v-model="searchForm.courseType" placeholder="请选择" clearable>
            <el-option label="瑜伽类" :value="'yoga'" />
            <el-option label="舞蹈类" :value="'dance'" />
            <el-option label="力量类" :value="'strength'" />
            <el-option label="有氧类" :value="'aerobic'" />
            <el-option label="格斗类" :value="'fight'" />
          </el-select>
        </el-form-item>
        <el-form-item label="教练">
          <el-select v-model="searchForm.coachId" placeholder="请选择" clearable>
            <el-option v-for="coach in coaches" :key="coach.id" :label="coach.name" :value="coach.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="searchForm.date"
            type="date"
            placeholder="选择日期"
            clearable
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
        v-if="searchForm.courseType" 
        closable 
        @close="removeCondition('courseType')"
        class="condition-tag"
      >
        课程类型 = {{ getCourseTypeName(searchForm.courseType) }}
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
        v-if="searchForm.date" 
        closable 
        @close="removeCondition('date')"
        class="condition-tag"
      >
        日期 = {{ formatDate(searchForm.date) }}
      </el-tag>
    </div>
    
    <div class="course-list">
      <el-row :gutter="24">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="schedule in schedules" :key="schedule.id">
          <el-card shadow="hover" class="course-card">
            <div class="course-header">
              <div class="course-name">{{ schedule.courseName }}</div>
              <el-tag :type="schedule.status === 1 ? 'success' : 'danger'" size="small">
                {{ schedule.status === 1 ? '可预约' : '已取消' }}
              </el-tag>
            </div>
            <div class="coach-info">
              <el-avatar :size="36" :src="schedule.coachPhoto">{{ schedule.coachName?.charAt(0) }}</el-avatar>
              <span class="coach-name">{{ schedule.coachName }}</span>
            </div>
            <div class="course-info">
              <div class="info-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ schedule.scheduleDate }}</span>
              </div>
              <div class="info-item">
                <el-icon><Clock /></el-icon>
                <span>{{ schedule.startTime }} - {{ schedule.endTime }}</span>
              </div>
              <div class="info-item">
                <el-icon><Location /></el-icon>
                <span>{{ schedule.venue }}</span>
              </div>
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>{{ schedule.currentPeople }}/{{ schedule.maxPeople }}人</span>
              </div>
            </div>
            <div class="course-footer">
              <el-progress :percentage="(schedule.currentPeople / schedule.maxPeople) * 100" :show-text="false" />
              <el-button 
                type="primary" 
                size="small" 
                :disabled="schedule.status !== 1 || schedule.currentPeople >= schedule.maxPeople"
                @click="handleAppointment(schedule)"
                style="width: 100%; margin-top: 12px"
              >
                {{ schedule.status !== 1 ? '已取消' : (schedule.currentPeople >= schedule.maxPeople ? '已满员' : '立即预约') }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div v-if="schedules.length === 0" class="empty-state">
      <el-empty description="暂无课程" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Clock, Location, User } from '@element-plus/icons-vue'
import { getAvailableSchedules, createAppointment } from '@/api/appointment'
import { getAllCoaches } from '@/api/coach'
import { useUserStore } from '@/store/user'
import { getMemberByUserId } from '@/api/member'

const userStore = useUserStore()

const loading = ref(false)
const schedules = ref([])
const coaches = ref([])
const memberId = ref(null)

const searchForm = reactive({
  courseType: '',
  coachId: null,
  date: null
})

const hasSelectedConditions = computed(() => {
  return searchForm.courseType || searchForm.coachId || searchForm.date
})

const getCourseTypeName = (type) => {
  const typeMap = {
    yoga: '瑜伽类',
    dance: '舞蹈类',
    strength: '力量类',
    aerobic: '有氧类',
    fight: '格斗类'
  }
  return typeMap[type] || type
}

const getCoachName = (id) => {
  const coach = coaches.value.find(item => item.id === id)
  return coach ? coach.name : ''
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toISOString().split('T')[0]
}

const removeCondition = (field) => {
  if (field === 'courseType') {
    searchForm.courseType = ''
  } else if (field === 'coachId') {
    searchForm.coachId = null
  } else if (field === 'date') {
    searchForm.date = null
  }
  loadData()
}

const loadData = async () => {
  loading.value = true
  try {
    const [schedulesRes, coachesRes, memberRes] = await Promise.all([
      getAvailableSchedules(),
      getAllCoaches(),
      getMemberByUserId(userStore.userInfo.id).catch(() => ({ data: null }))
    ])
    
    let allSchedules = schedulesRes.data || []
    coaches.value = coachesRes.data || []
    
    // 根据搜索条件过滤数据
    if (searchForm.courseType || searchForm.coachId || searchForm.date) {
      allSchedules = allSchedules.filter(schedule => {
        // 过滤课程类型（基于课程名称进行简单分类）
        if (searchForm.courseType) {
          const courseName = schedule.courseName.toLowerCase()
          switch (searchForm.courseType) {
            case 'yoga':
              return courseName.includes('瑜伽')
            case 'dance':
              return courseName.includes('舞')
            case 'strength':
              return courseName.includes('力量') || courseName.includes('训练')
            case 'aerobic':
              return courseName.includes('有氧') || courseName.includes('单车')
            case 'fight':
              return courseName.includes('拳击') || courseName.includes('格斗')
            default:
              return true
          }
        }
        
        // 过滤教练
        if (searchForm.coachId) {
          if (schedule.coachId !== searchForm.coachId) {
            return false
          }
        }
        
        // 过滤日期
        if (searchForm.date) {
          const searchDate = new Date(searchForm.date).toISOString().split('T')[0]
          if (schedule.scheduleDate !== searchDate) {
            return false
          }
        }
        
        return true
      })
    }
    
    schedules.value = allSchedules
    
    if (memberRes.data) {
      memberId.value = memberRes.data.id
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // 这里可以根据搜索条件过滤数据
  loadData()
}

const handleReset = () => {
  searchForm.courseType = ''
  searchForm.coachId = null
  searchForm.date = null
  loadData()
}

const handleAppointment = async (schedule) => {
  if (!memberId.value) {
    ElMessage.warning('请先完善会员信息')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要预约「${schedule.courseName}」课程吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await createAppointment(memberId.value, schedule.id)
    ElMessage.success('预约成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.member-courses-container {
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
  
  .course-list {
    margin-bottom: 20px;
  }
  
  .course-card {
    height: 100%;
    display: flex;
    flex-direction: column;
    
    .course-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .course-name {
        font-size: 16px;
        font-weight: 600;
        color: #333;
      }
    }
    
    .coach-info {
      display: flex;
      align-items: center;
      margin-bottom: 16px;
      
      .coach-name {
        margin-left: 8px;
        font-size: 14px;
        color: #666;
      }
    }
    
    .course-info {
      flex: 1;
      margin-bottom: 16px;
      
      .info-item {
        display: flex;
        align-items: center;
        margin-bottom: 8px;
        
        .el-icon {
          margin-right: 8px;
          color: #666;
        }
      }
    }
    
    .course-footer {
      margin-top: auto;
    }
  }
  
  .empty-state {
    background: #fff;
    padding: 40px 0;
    border-radius: 8px;
    text-align: center;
  }
}
</style>
