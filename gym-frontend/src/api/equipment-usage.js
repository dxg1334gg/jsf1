import request from '@/utils/request'

export function getEquipmentUsagePage(params) {
  return request.get('/equipment-usage/page', { params })
}

export function startEquipmentUsage(equipmentId) {
  return request.post('/equipment-usage/start', null, { params: { equipmentId } })
}

export function endEquipmentUsage(equipmentId, remarks) {
  return request.post('/equipment-usage/end', null, { params: { equipmentId, remarks } })
}

export function getEquipmentUsageByEquipmentId(equipmentId) {
  return request.get(`/equipment-usage/equipment/${equipmentId}`)
}

export function getEquipmentUsageByUserId(userId) {
  return request.get(`/equipment-usage/user/${userId}`)
}
