import request from '@/utils/request'

export function getUserPage(params) {
  return request.get('/user/page', { params })
}

export function getUserById(id) {
  return request.get(`/user/${id}`)
}

export function addUser(data) {
  return request.post('/user', data)
}

export function updateUser(data) {
  return request.put('/user', data)
}

export function updatePassword(id, oldPassword, newPassword) {
  return request.put('/user/password', null, { params: { id, oldPassword, newPassword } })
}

export function resetPassword(id) {
  return request.put(`/user/reset-password/${id}`)
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

export function getUserInfo() {
  return request.get('/auth/info')
}

export function updateUserInfo(data) {
  return request.put('/user', data)
}

export function changePassword(data) {
  return request.put('/user/password', data)
}