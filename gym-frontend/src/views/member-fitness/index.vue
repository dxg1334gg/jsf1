<template>
  <div class="member-fitness-container">
    <div class="page-header">
      <div class="title">健身记录</div>
    </div>
    
    <el-card shadow="hover">
      <div class="fitness-summary">
        <div class="summary-item">
          <div class="summary-value">{{ totalAppointments }}</div>
          <div class="summary-label">总预约次数</div>
        </div>
        <div class="summary-item">
          <div class="summary-value">{{ completedAppointments }}</div>
          <div class="summary-label">已完成次数</div>
        </div>
        <div class="summary-item">
          <div class="summary-value">{{ favoriteCourse }}</div>
          <div class="summary-label">最爱课程</div>
        </div>
        <div class="summary-item">
          <div class="summary-value">{{ favoriteCoach }}</div>
          <div class="summary-label">最爱教练</div>
        </div>
      </div>
    </el-card>
    
    <div class="page-header" style="margin-top: 24px;">
      <div class="title">最近活动</div>
    </div>
    
    <el-card shadow="hover">
      <el-table :data="recentActivities" stripe>
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="coachName" label="教练" />
        <el-table-column prop="scheduleDate" label="日期" />
        <el-table-column prop="startTime" label="时间">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getAppointmentStatusType(row.status)">
              {{ getAppointmentStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <div class="page-header" style="margin-top: 24px;">
      <div class="title">健身统计</div>
    </div>
    
    <div class="chart-container">
      <el-card shadow="hover">
        <div class="chart-title">月度健身次数</div>
        <div class="chart" id="monthlyChart"></div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getAppointmentsByMember } from '@/api/appointment'
import { getMemberByUserId } from '@/api/member'
import { useUserStore } from '@/store/user'
import { getAppointmentStatusText, getAppointmentStatusType } from '@/utils/format'

const userStore = useUserStore()

const recentActivities = ref([])
const totalAppointments = ref(0)
const completedAppointments = ref(0)
const favoriteCourse = ref('暂无')
const favoriteCoach = ref('暂无')

const loadData = async () => {
  try {
    const memberRes = await getMemberByUserId(userStore.userInfo.id).catch(() => ({ data: null }))
    
    if (memberRes.data) {
      const appointmentsRes = await getAppointmentsByMember(memberRes.data.id)
      const appointments = appointmentsRes.data || []
      
      recentActivities.value = appointments.slice(0, 10)
      totalAppointments.value = appointments.length
      completedAppointments.value = appointments.filter(a => a.status === 2).length
      
      // 计算最爱课程和教练
      if (appointments.length > 0) {
        const courseCount = {}
        const coachCount = {}
        
        appointments.forEach(a => {
          if (a.courseName) {
            courseCount[a.courseName] = (courseCount[a.courseName] || 0) + 1
          }
          if (a.coachName) {
            coachCount[a.coachName] = (coachCount[a.coachName] || 0) + 1
          }
        })
        
        favoriteCourse.value = Object.keys(courseCount).reduce((a, b) => courseCount[a] > courseCount[b] ? a : b)
        favoriteCoach.value = Object.keys(coachCount).reduce((a, b) => coachCount[a] > coachCount[b] ? a : b)
      }
    }
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadData()
  
  // 模拟图表数据
  setTimeout(() => {
    const chart = echarts.init(document.getElementById('monthlyChart'))
    const option = {
      title: {
        text: '最近6个月健身次数',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: ['8月', '9月', '10月', '11月', '12月', '1月']
      },
      yAxis: {
        type: 'value'
      },
      series: [{
        data: [5, 8, 12, 10, 15, 20],
        type: 'bar',
        itemStyle: {
          color: '#667eea'
        }
      }]
    }
    chart.setOption(option)
  }, 1000)
})

onUnmounted(() => {
  // 清理图表
  if (window.echarts) {
    const chart = echarts.getInstanceByDom(document.getElementById('monthlyChart'))
    if (chart) {
      chart.dispose()
    }
  }
})
</script>

<style lang="scss" scoped>
.member-fitness-container {
  .fitness-summary {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    
    .summary-item {
      text-align: center;
      padding: 20px;
      background: #f5f7fa;
      border-radius: 8px;
      
      .summary-value {
        font-size: 24px;
        font-weight: 600;
        color: #667eea;
        margin-bottom: 8px;
      }
      
      .summary-label {
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  .chart-container {
    margin-top: 20px;
  }
  
  .chart {
    height: 300px;
  }
}
</style>
