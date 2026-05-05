import request from '@/utils/request'

export function getEquipmentPage(params) {
  return request.get('/equipment/page', { params })
}

export function getEquipmentById(id) {
  return request.get(`/equipment/${id}`)
}

export function addEquipment(data) {
  return request.post('/equipment', data)
}

export function updateEquipment(data) {
  return request.put('/equipment', data)
}

export function updateEquipmentStatus(id, status) {
  return request.put('/equipment/status', null, { params: { id, status } })
}

export function deleteEquipment(id) {
  return request.delete(`/equipment/${id}`)
}

export function getEquipmentList() {
  return request.get('/equipment/all')
}

export function getEquipmentCategories() {
  return request.get('/equipment/categories')
}
