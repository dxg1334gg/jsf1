<template>
  <div class="my-appointment-container">
    <div class="page-header">
      <div class="title">已预约课程</div>
    </div>
    
    <div class="table-wrapper">
      <el-table :data="upcomingAppointments" v-loading="loading" stripe style="width: 100%;">
        <el-table-column prop="courseName" label="课程" min-width="150" show-overflow-tooltip />
        <el-table-column prop="coachName" label="教练" min-width="80" />
        <el-table-column prop="scheduleDate" label="日期" width="120" />
        <el-table-column prop="startTime" label="时间" width="140">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="venue" label="场地" min-width="120" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getAppointmentStatusType(row.status)">
              {{ getAppointmentStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button 
                v-if="row.status === 1" 
                type="primary" 
                link 
                size="small"
                @click="handleCheckin(row)"
                :disabled="!canCheckin(row)"
              >
                签到
              </el-button>
              <el-button 
                v-if="row.status === 1" 
                type="warning" 
                link 
                size="small"
                @click="handleCancel(row)"
                :disabled="!canCancel(row)"
              >
                取消
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div class="page-header" style="margin-top: 30px;">
      <div class="title">历史预约记录</div>
    </div>
    
    <div class="table-wrapper">
      <el-table :data="historyAppointments" v-loading="loading" stripe style="width: 100%;">
        <el-table-column prop="courseName" label="课程" min-width="150" show-overflow-tooltip />
        <el-table-column prop="coachName" label="教练" min-width="80" />
        <el-table-column prop="scheduleDate" label="日期" width="120" />
        <el-table-column prop="startTime" label="时间" width="140">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="venue" label="场地" min-width="120" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getAppointmentStatusType(row.status)">
              {{ getAppointmentStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAppointmentsByMember, cancelAppointment, checkInAppointment, deleteAppointment } from '@/api/appointment'
import { getMemberByUserId } from '@/api/member'
import { useUserStore } from '@/store/user'
import { getAppointmentStatusText, getAppointmentStatusType } from '@/utils/format'

const userStore = useUserStore()
const loading = ref(false)
const allAppointments = ref([])
const memberId = ref(null)

// 计算属性：已预约课程（可取消）
const upcomingAppointments = computed(() => {
  return allAppointments.value.filter(item => {
    // 状态为1（已预约）
    if (item.status !== 1) return false
    
    // 检查课程是否已开始
    const now = new Date()
    const scheduleDate = new Date(item.scheduleDate)
    const [startHour, startMinute] = item.startTime.split(':')
    scheduleDate.setHours(startHour, startMinute, 0, 0)
    
    // 开课前30分钟内无法取消
    const cancelDeadline = new Date(scheduleDate.getTime() - 30 * 60 * 1000)
    return now < cancelDeadline
  })
})

// 计算属性：历史预约记录
const historyAppointments = computed(() => {
  return allAppointments.value.filter(item => {
    // 所有已结束的课程预约（包括已签到、未签到、已取消、爽约等）
    if (item.status === 0 || item.status === 2 || item.status === 3) return true
    
    // 对于状态为1的预约，检查课程是否已结束
    if (item.status === 1) {
      const now = new Date()
      const scheduleDate = new Date(item.scheduleDate)
      const [endHour, endMinute] = item.endTime.split(':')
      scheduleDate.setHours(endHour, endMinute, 0, 0)
      return now > scheduleDate
    }
    
    return false
  })
})

const loadData = async () => {
  loading.value = true
  try {
    const memberRes = await getMemberByUserId(userStore.userInfo.id).catch(() => ({ data: null }))
    
    if (memberRes.data) {
      memberId.value = memberRes.data.id
      const appointmentsRes = await getAppointmentsByMember(memberId.value).catch(() => ({ data: [] }))
      allAppointments.value = appointmentsRes.data || []
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败，请刷新重试')
  } finally {
    loading.value = false
  }
}

const canCancel = (row) => {
  // 检查课程是否已开始
  const now = new Date()
  const scheduleDate = new Date(row.scheduleDate)
  const [startHour, startMinute] = row.startTime.split(':')
  scheduleDate.setHours(startHour, startMinute, 0, 0)
  
  // 开课前30分钟内无法取消
  const cancelDeadline = new Date(scheduleDate.getTime() - 30 * 60 * 1000)
  return now < cancelDeadline
}

const canCheckin = (row) => {
  // 检查课程是否在签到时间范围内（开始前15分钟至结束后15分钟）
  const now = new Date()
  const scheduleDate = new Date(row.scheduleDate)
  const [startHour, startMinute] = row.startTime.split(':')
  const [endHour, endMinute] = row.endTime.split(':')
  
  const startTime = new Date(scheduleDate)
  startTime.setHours(startHour, startMinute, 0, 0)
  
  const endTime = new Date(scheduleDate)
  endTime.setHours(endHour, endMinute, 0, 0)
  
  // 开始前15分钟
  const checkinStart = new Date(startTime.getTime() - 15 * 60 * 1000)
  // 结束后15分钟
  const checkinEnd = new Date(endTime.getTime() + 15 * 60 * 1000)
  
  return now >= checkinStart && now <= checkinEnd
}

const handleCancel = async (row) => {
  if (!canCancel(row)) {
    ElMessage.warning('开课前30分钟内无法取消预约')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelAppointment(row.id)
    ElMessage.success('取消成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleCheckin = async (row) => {
  if (!canCheckin(row)) {
    ElMessage.warning('不在签到时间范围内')
    return
  }
  
  try {
    await checkInAppointment(row.id)
    ElMessage.success('签到成功')
    loadData()
  } catch (error) {
    console.error('签到失败:', error)
    ElMessage.error('签到失败，请稍后重试')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该预约记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAppointment(row.id)
    ElMessage.success('删除成功')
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
.my-appointment-container {
  padding: 0;
  
  .page-header {
    margin-bottom: 20px;
    padding: 0 20px;
    
    .title {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }
  }
  
  .table-wrapper {
    background: #fff;
    border-radius: 0;
    padding: 0;
    box-shadow: none;
    margin-bottom: 20px;
    border: 1px solid #ebeef5;
    border-radius: 4px;
  }
  
  .action-buttons {
    display: flex;
    gap: 12px;
  }
}
</style>
