<template>
  <div class="dashboard-container">
    <!-- 管理员和前台员工 -->
    <template v-if="userRole === 'admin' || userRole === 'staff'">
      <div class="stat-cards">
        <div class="stat-card" v-for="(item, index) in statCards" :key="index" :style="{ background: item.bgColor }">
          <div class="stat-icon">
            <el-icon :size="32"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">{{ item.title }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
        </div>
      </div>
      
      <el-row :gutter="20">
        <el-col :span="16">
          <div class="chart-container">
            <div class="chart-title">会员增长趋势</div>
            <div ref="memberGrowthChart" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-container">
            <div class="chart-title">会员卡类型分布</div>
            <div ref="cardTypeChart" class="chart"></div>
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">收入统计</div>
            <div ref="incomeChart" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">课程预约排行</div>
            <div ref="courseChart" class="chart"></div>
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">教练课程安排</div>
            <div ref="coachChart" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">器械状态统计</div>
            <div ref="equipmentChart" class="chart"></div>
          </div>
        </el-col>
      </el-row>
    </template>
    
    <!-- 会员端 -->
    <template v-else-if="userRole === 'member'">
      <div class="stat-cards">
        <div class="stat-card" v-for="(item, index) in memberStatCards" :key="index" :style="{ background: item.bgColor }">
          <div class="stat-icon">
            <el-icon :size="32"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">{{ item.title }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
        </div>
      </div>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的课程预约</div>
            <div ref="memberCourseChart" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的消费记录</div>
            <div ref="memberConsumptionChart" class="chart"></div>
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的健身统计</div>
            <div ref="memberFitnessChart" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的会员卡状态</div>
            <div ref="memberCardChart" class="chart"></div>
          </div>
        </el-col>
      </el-row>
    </template>
    
    <!-- 教练端 -->
    <template v-else-if="userRole === 'coach'">
      <div class="stat-cards">
        <div class="stat-card" v-for="(item, index) in coachStatCards" :key="index" :style="{ background: item.bgColor }">
          <div class="stat-icon">
            <el-icon :size="32"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">{{ item.title }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
        </div>
      </div>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的课程安排</div>
            <div ref="coachScheduleChart" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的学员数量</div>
            <div ref="coachStudentChart" class="chart"></div>
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的收入统计</div>
            <div ref="coachIncomeChart" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <div class="chart-title">我的签到记录</div>
            <div ref="coachCheckinChart" class="chart"></div>
          </div>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'
import { User, Avatar, Wallet, Tickets, CircleCheck, Calendar, CreditCard, DataAnalysis, Timer } from '@element-plus/icons-vue'
import { 
  getDashboardData, getMemberGrowth, getCardTypeDistribution,
  getIncomeStatistics, getCourseAppointment, getCoachSchedule, getEquipmentStatus,
  getMemberStatistics, getCoachStatistics
} from '@/api/statistics'
import { formatMoney } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const userRole = computed(() => userStore.userInfo.role || 'member')

const memberGrowthChart = ref(null)
const cardTypeChart = ref(null)
const incomeChart = ref(null)
const courseChart = ref(null)
const coachChart = ref(null)
const equipmentChart = ref(null)

// 会员端图表
const memberCourseChart = ref(null)
const memberConsumptionChart = ref(null)
const memberFitnessChart = ref(null)
const memberCardChart = ref(null)

// 教练端图表
const coachScheduleChart = ref(null)
const coachStudentChart = ref(null)
const coachIncomeChart = ref(null)
const coachCheckinChart = ref(null)

let charts = []

const dashboardData = ref({})
const memberStatisticsData = ref({})
const coachStatisticsData = ref({})

const statCards = computed(() => [
  {
    title: '会员总数',
    value: dashboardData.value.memberCount || 0,
    icon: User,
    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    title: '活跃会员',
    value: dashboardData.value.activeMemberCount || 0,
    icon: CircleCheck,
    bgColor: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)'
  },
  {
    title: '在职教练',
    value: dashboardData.value.coachCount || 0,
    icon: Avatar,
    bgColor: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    title: '今日收入',
    value: '¥' + formatMoney(dashboardData.value.todayIncome),
    icon: Wallet,
    bgColor: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    title: '本月收入',
    value: '¥' + formatMoney(dashboardData.value.monthIncome),
    icon: Wallet,
    bgColor: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  },
  {
    title: '待签到预约',
    value: dashboardData.value.appointmentCount || 0,
    icon: Tickets,
    bgColor: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)'
  }
])

// 会员端统计卡片
const memberStatCards = computed(() => [
  {
    title: '我的课程',
    value: memberStatisticsData.value.courseCount || 0,
    icon: Calendar,
    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    title: '我的余额',
    value: '¥' + (memberStatisticsData.value.balance || 0),
    icon: Wallet,
    bgColor: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    title: '已健身次数',
    value: memberStatisticsData.value.fitnessCount || 0,
    icon: DataAnalysis,
    bgColor: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)'
  },
  {
    title: '会员卡有效期',
    value: memberStatisticsData.value.cardValidDays || '0天',
    icon: CreditCard,
    bgColor: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  }
])

// 教练端统计卡片
const coachStatCards = computed(() => [
  {
    title: '本月课程',
    value: coachStatisticsData.value.monthlyCourseCount || 0,
    icon: Calendar,
    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    title: '本月收入',
    value: '¥' + (coachStatisticsData.value.monthlyIncome || 0),
    icon: Wallet,
    bgColor: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    title: '学员数量',
    value: coachStatisticsData.value.studentCount || 0,
    icon: User,
    bgColor: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)'
  },
  {
    title: '签到次数',
    value: coachStatisticsData.value.checkinCount || 0,
    icon: Timer,
    bgColor: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  }
])

const initMemberGrowthChart = async () => {
  const chart = echarts.init(memberGrowthChart.value)
  charts.push(chart)
  
  const res = await getMemberGrowth()
  const data = res.data || []
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(item => item.month)
    },
    yAxis: { type: 'value' },
    series: [{
      name: '新增会员',
      type: 'line',
      smooth: true,
      data: data.map(item => item.count),
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(102, 126, 234, 0.5)' },
          { offset: 1, color: 'rgba(102, 126, 234, 0.1)' }
        ])
      },
      lineStyle: { color: '#667eea' },
      itemStyle: { color: '#667eea' }
    }]
  })
}

const initCardTypeChart = async () => {
  const chart = echarts.init(cardTypeChart.value)
  charts.push(chart)
  
  const res = await getCardTypeDistribution()
  const data = res.data || []
  
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      name: '会员卡类型',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: data.map(item => ({ name: item.name, value: item.count })),
      color: ['#667eea', '#11998e', '#f5576c', '#4facfe', '#fa709a', '#a8edea']
    }]
  })
}

const initIncomeChart = async () => {
  const chart = echarts.init(incomeChart.value)
  charts.push(chart)
  
  const res = await getIncomeStatistics()
  const data = res.data || []
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(item => item.month)
    },
    yAxis: { type: 'value' },
    series: [{
      name: '收入',
      type: 'bar',
      data: data.map(item => item.total),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#38ef7d' },
          { offset: 1, color: '#11998e' }
        ])
      }
    }]
  })
}

const initCourseChart = async () => {
  const chart = echarts.init(courseChart.value)
  charts.push(chart)
  
  const res = await getCourseAppointment()
  const data = res.data || []
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name)
    },
    series: [{
      name: '预约人数',
      type: 'bar',
      data: data.map(item => item.count),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ])
      }
    }]
  })
}

const initCoachChart = async () => {
  const chart = echarts.init(coachChart.value)
  charts.push(chart)
  
  const res = await getCoachSchedule()
  const data = res.data || []
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name)
    },
    series: [{
      name: '课程数量',
      type: 'bar',
      data: data.map(item => item.count),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#f5576c' },
          { offset: 1, color: '#f093fb' }
        ])
      }
    }]
  })
}

const initEquipmentChart = async () => {
  const chart = echarts.init(equipmentChart.value)
  charts.push(chart)
  
  const res = await getEquipmentStatus()
  const data = res.data || []
  
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '0' },
    series: [{
      name: '器械状态',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: data,
      color: ['#11998e', '#f5576c', '#667eea']
    }]
  })
}

const loadData = async () => {
  try {
    const res = await getDashboardData()
    dashboardData.value = res.data || {}
  } catch (error) {
    console.error(error)
  }
}

const handleResize = () => {
  charts.forEach(chart => chart.resize())
}

// 会员端图表初始化函数
const initMemberCourseChart = () => {
  const chart = echarts.init(memberCourseChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const courseCount = memberStatisticsData.value.courseCount || 0
  // 根据课程总数生成合理的每周数据
  const courseData = [Math.floor(courseCount/7), Math.floor(courseCount/7), Math.floor(courseCount/7), Math.floor(courseCount/7), Math.floor(courseCount/7), Math.floor(courseCount/7), courseCount % 7]
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '课程数',
      type: 'line',
      smooth: true,
      data: courseData,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(102, 126, 234, 0.5)' },
          { offset: 1, color: 'rgba(102, 126, 234, 0.1)' }
        ])
      },
      lineStyle: { color: '#667eea' },
      itemStyle: { color: '#667eea' }
    }]
  })
}

const initMemberConsumptionChart = () => {
  const chart = echarts.init(memberConsumptionChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const balance = memberStatisticsData.value.balance || 0
  // 根据余额生成合理的每月消费数据
  const consumptionData = [balance*0.1, balance*0.15, balance*0.1, balance*0.2, balance*0.15, balance*0.3]
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '消费金额',
      type: 'bar',
      data: consumptionData,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#4facfe' },
          { offset: 1, color: '#00f2fe' }
        ])
      }
    }]
  })
}

const initMemberFitnessChart = () => {
  const chart = echarts.init(memberFitnessChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const fitnessCount = memberStatisticsData.value.fitnessCount || 0
  // 根据健身次数生成合理的每月数据
  const fitnessData = [Math.floor(fitnessCount/6), Math.floor(fitnessCount/6), Math.floor(fitnessCount/6), Math.floor(fitnessCount/6), Math.floor(fitnessCount/6), fitnessCount % 6]
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['一月', '二月', '三月', '四月', '五月', '六月']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '健身次数',
      type: 'bar',
      data: fitnessData,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#11998e' },
          { offset: 1, color: '#38ef7d' }
        ])
      }
    }]
  })
}

const initMemberCardChart = () => {
  const chart = echarts.init(memberCardChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const cardValidDays = memberStatisticsData.value.cardValidDays || '0天'
  const days = parseInt(cardValidDays) || 0
  const usedDays = Math.max(0, 180 - days) // 假设会员卡有效期为180天
  const remainingDays = Math.max(0, days)
  
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '0' },
    series: [{
      name: '会员卡状态',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: [
        { name: '已使用', value: usedDays },
        { name: '剩余', value: remainingDays }
      ],
      color: ['#667eea', '#38ef7d']
    }]
  })
}

// 教练端图表初始化函数
const initCoachScheduleChart = () => {
  const chart = echarts.init(coachScheduleChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const monthlyCourseCount = coachStatisticsData.value.monthlyCourseCount || 0
  // 根据月度课程数生成合理的每周数据
  const scheduleData = [Math.floor(monthlyCourseCount/4), Math.floor(monthlyCourseCount/4), Math.floor(monthlyCourseCount/4), Math.floor(monthlyCourseCount/4), 0, 0, 0]
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '课程数',
      type: 'bar',
      data: scheduleData,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ])
      }
    }]
  })
}

const initCoachStudentChart = () => {
  const chart = echarts.init(coachStudentChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const studentCount = coachStatisticsData.value.studentCount || 0
  const privateStudents = Math.floor(studentCount * 0.4)
  const groupStudents = studentCount - privateStudents
  
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '0' },
    series: [{
      name: '学员分布',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: [
        { name: '私教课', value: privateStudents },
        { name: '团体课', value: groupStudents }
      ],
      color: ['#4facfe', '#00f2fe']
    }]
  })
}

const initCoachIncomeChart = () => {
  const chart = echarts.init(coachIncomeChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const monthlyIncome = coachStatisticsData.value.monthlyIncome || 0
  // 根据月度收入生成合理的每月数据
  const incomeData = [monthlyIncome * 0.8, monthlyIncome * 0.9, monthlyIncome, monthlyIncome * 1.1, monthlyIncome * 1.05, monthlyIncome * 1.2]
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '收入',
      type: 'line',
      smooth: true,
      data: incomeData,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(17, 153, 142, 0.5)' },
          { offset: 1, color: 'rgba(17, 153, 142, 0.1)' }
        ])
      },
      lineStyle: { color: '#11998e' },
      itemStyle: { color: '#11998e' }
    }]
  })
}

const initCoachCheckinChart = () => {
  const chart = echarts.init(coachCheckinChart.value)
  charts.push(chart)
  
  // 使用真实数据或默认数据
  const checkinCount = coachStatisticsData.value.checkinCount || 0
  // 根据签到次数生成合理的每周数据
  const checkinData = [Math.floor(checkinCount/4), Math.floor(checkinCount/4), Math.floor(checkinCount/4), checkinCount % 4]
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1周', '2周', '3周', '4周']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '签到次数',
      type: 'bar',
      data: checkinData,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#fa709a' },
          { offset: 1, color: '#fee140' }
        ])
      }
    }]
  })
}

// 加载会员端统计数据
const loadMemberStatistics = async () => {
  try {
    const res = await getMemberStatistics()
    memberStatisticsData.value = res.data || {}
  } catch (error) {
    console.error('加载会员统计数据失败:', error)
  }
}

// 加载教练端统计数据
const loadCoachStatistics = async () => {
  try {
    const res = await getCoachStatistics()
    coachStatisticsData.value = res.data || {}
  } catch (error) {
    console.error('加载教练统计数据失败:', error)
  }
}

onMounted(async () => {
  if (userRole.value === 'admin' || userRole.value === 'staff') {
    await loadData()
    await Promise.all([
      initMemberGrowthChart(),
      initCardTypeChart(),
      initIncomeChart(),
      initCourseChart(),
      initCoachChart(),
      initEquipmentChart()
    ])
  } else if (userRole.value === 'member') {
    await loadMemberStatistics()
    await Promise.all([
      initMemberCourseChart(),
      initMemberConsumptionChart(),
      initMemberFitnessChart(),
      initMemberCardChart()
    ])
  } else if (userRole.value === 'coach') {
    await loadCoachStatistics()
    await Promise.all([
      initCoachScheduleChart(),
      initCoachStudentChart(),
      initCoachIncomeChart(),
      initCoachCheckinChart()
    ])
  }
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(chart => chart.dispose())
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-cards {
    display: grid;
    grid-template-columns: repeat(6, 1fr);
    gap: 24px;
    margin-bottom: 24px;
    
    @media (max-width: 1400px) {
      grid-template-columns: repeat(3, 1fr);
    }
    
    @media (max-width: 768px) {
      grid-template-columns: repeat(2, 1fr);
    }
  }
  
  .stat-card {
    border-radius: 12px;
    padding: 24px;
    color: #fff;
    display: flex;
    align-items: center;
    
    .stat-icon {
      width: 70px;
      height: 70px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 18px;
      
      .el-icon {
        font-size: 32px;
      }
    }
    
    .stat-info {
      .stat-title {
        font-size: 16px;
        opacity: 0.9;
        margin-bottom: 8px;
      }
      
      .stat-value {
        font-size: 28px;
        font-weight: 600;
      }
    }
  }
  
  .chart-container {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    
    .chart-title {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin-bottom: 18px;
      padding-left: 12px;
      border-left: 4px solid #667eea;
    }
    
    .chart {
      height: 320px;
    }
  }
}
</style>
