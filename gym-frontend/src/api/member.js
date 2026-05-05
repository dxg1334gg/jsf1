import request from '@/utils/request'

export function getMemberPage(params) {
  return request.get('/member/page', { params })
}

export function getAllMembers() {
  return request.get('/member/all')
}

export function getMemberById(id) {
  return request.get(`/member/${id}`)
}

export function getMemberByUserId(userId) {
  return request.get(`/member/user/${userId}`)
}

export function addMember(data) {
  return request.post('/member', data)
}

export function updateMember(data) {
  return request.put('/member', data)
}

export function updateMemberStatus(id, status) {
  return request.put('/member/status', null, { params: { id, status } })
}

export function renewMember(id, cardTypeId) {
  return request.put('/member/renew', null, { params: { id, cardTypeId } })
}

export function deleteMember(id) {
  return request.delete(`/member/${id}`)
}
