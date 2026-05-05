import request from '@/utils/request'

export function getLogPage(params) {
  return request.get('/log/page', { params })
}

export function getLogById(id) {
  return request.get(`/log/${id}`)
}

export function deleteLog(id) {
  return request.delete(`/log/${id}`)
}
