import request from '@/utils/request'

export function getRepairPage(params) {
  return request.get('/equipment-repair/page', { params })
}

export function getRepairById(id) {
  return request.get(`/equipment-repair/${id}`)
}

export function createRepair(data) {
  return request.post('/equipment-repair', data)
}

export function updateRepair(data) {
  return request.put('/equipment-repair', data)
}

export function completeRepair(id) {
  return request.put(`/equipment-repair/complete/${id}`)
}

export function deleteRepair(id) {
  return request.delete(`/equipment-repair/${id}`)
}