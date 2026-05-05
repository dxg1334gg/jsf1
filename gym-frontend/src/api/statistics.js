import request from '@/utils/request'

export function getDashboardData() {
  return request.get('/statistics/dashboard')
}

export function getMemberGrowth() {
  return request.get('/statistics/member-growth')
}

export function getCourseAppointment() {
  return request.get('/statistics/course-appointment')
}

export function getIncomeStatistics() {
  return request.get('/statistics/income')
}

export function getCardTypeDistribution() {
  return request.get('/statistics/card-type-distribution')
}

export function getCoachSchedule() {
  return request.get('/statistics/coach-schedule')
}

export function getEquipmentStatus() {
  return request.get('/statistics/equipment-status')
}

export function getWeeklyAppointmentRank() {
  return request.get('/statistics/weekly-rank')
}

// 会员端统计数据
export function getMemberStatistics() {
  return request.get('/statistics/member')
}

// 教练端统计数据
export function getCoachStatistics() {
  return request.get('/statistics/coach')
}
