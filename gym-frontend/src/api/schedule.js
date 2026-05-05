import request from '@/utils/request'

export function getSchedulePage(params) {
  return request.get('/schedule/page', { params })
}

export function getAvailableSchedules() {
  return request.get('/schedule/available')
}

export function getScheduleById(id) {
  return request.get(`/schedule/${id}`)
}

export function addSchedule(data) {
  return request.post('/schedule', data)
}

export function updateSchedule(data) {
  return request.put('/schedule', data)
}

export function cancelSchedule(id) {
  return request.put(`/schedule/cancel/${id}`)
}

export function deleteSchedule(id) {
  return request.delete(`/schedule/${id}`)
}

export function getCoachSchedule(params) {
  return request.get('/schedule/coach', { params })
}
