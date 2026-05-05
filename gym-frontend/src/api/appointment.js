import request from '@/utils/request'

export function getAppointmentPage(params) {
  return request.get('/appointment/page', { params })
}

export function getAppointmentsByMember(memberId) {
  return request.get(`/appointment/member/${memberId}`)
}

export function getAppointmentById(id) {
  return request.get(`/appointment/${id}`)
}

export function getAvailableSchedules() {
  return request.get('/schedule/available')
}

export function createAppointment(memberId, scheduleId) {
  return request.post('/appointment/appointment', null, { params: { memberId, scheduleId } })
}

export function cancelAppointment(id) {
  return request.put(`/appointment/cancel/${id}`)
}

export function signInAppointment(id) {
  return request.put(`/appointment/sign-in/${id}`)
}

export function getCoachAppointments(params) {
  return request.get('/appointment/coach', { params })
}

export function checkInAppointment(id) {
  return request.put(`/appointment/check-in/${id}`)
}

export function deleteAppointment(id) {
  return request.delete(`/appointment/${id}`)
}
