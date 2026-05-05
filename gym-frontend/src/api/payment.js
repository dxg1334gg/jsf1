import request from '@/utils/request'

export function getPaymentPage(params) {
  return request.get('/payment/page', { params })
}

export function getPaymentById(id) {
  return request.get(`/payment/${id}`)
}

export function addPayment(data) {
  return request.post('/payment', data)
}

export function deletePayment(id) {
  return request.delete(`/payment/${id}`)
}

export function getTodayIncome() {
  return request.get('/payment/sum-today')
}

export function getMonthIncome() {
  return request.get('/payment/sum-month')
}

export function getPaymentByMemberId(memberId) {
  return request.get(`/payment/member/${memberId}`)
}
