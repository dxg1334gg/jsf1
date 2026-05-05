import request from '@/utils/request'

export function getCoachPage(params) {
  return request.get('/coach/page', { params })
}

export function getAllCoaches() {
  return request.get('/coach/all')
}

export function getCoachById(id) {
  return request.get(`/coach/${id}`)
}

export function getCoachByUserId(userId) {
  return request.get(`/coach/user/${userId}`)
}

export function addCoach(data) {
  return request.post('/coach', data)
}

export function updateCoach(data) {
  return request.put('/coach', data)
}

export function deleteCoach(id) {
  return request.delete(`/coach/${id}`)
}

export function updateCoachStatus(id, status) {
  return request.put(`/coach/status/${id}`, null, { params: { status } })
}
