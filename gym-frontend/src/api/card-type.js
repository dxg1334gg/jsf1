import request from '@/utils/request'

export function getCardTypeList() {
  return request.get('/card-type/all')
}

export function getCardTypePage(params) {
  return request.get('/card-type/page', { params })
}

export function getCardTypeById(id) {
  return request.get(`/card-type/${id}`)
}

export function addCardType(data) {
  return request.post('/card-type', data)
}

export function updateCardType(data) {
  return request.put('/card-type', data)
}

export function deleteCardType(id) {
  return request.delete(`/card-type/${id}`)
}
