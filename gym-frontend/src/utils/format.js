export function formatDateTime(dateTime) {
  if (!dateTime) return ''
  if (typeof dateTime === 'string') return dateTime
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

export function formatDate(dateTime) {
  if (!dateTime) return ''
  if (typeof dateTime === 'string') {
    return dateTime.split(' ')[0] || dateTime
  }
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function formatTime(dateTime) {
  if (!dateTime) return ''
  if (typeof dateTime === 'string') return dateTime
  const date = new Date(dateTime)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${hours}:${minutes}:${seconds}`
}

export function formatMoney(amount) {
  if (amount === null || amount === undefined) return '0.00'
  return Number(amount).toFixed(2)
}

export function getMemberStatusText(status) {
  const statusMap = {
    0: '冻结',
    1: '正常',
    2: '过期'
  }
  return statusMap[status] || '未知'
}

export function getMemberStatusType(status) {
  const typeMap = {
    0: 'danger',
    1: 'success',
    2: 'info'
  }
  return typeMap[status] || 'info'
}

export function getEquipmentStatusText(status) {
  const statusMap = {
    0: '维修中',
    1: '正常',
    2: '报废'
  }
  return statusMap[status] || '未知'
}

export function getEquipmentStatusType(status) {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return typeMap[status] || 'info'
}

export function getAppointmentStatusText(status) {
  const statusMap = {
    0: '已取消',
    1: '已预约',
    2: '已签到',
    3: '爽约'
  }
  return statusMap[status] || '未知'
}

export function getAppointmentStatusType(status) {
  const typeMap = {
    0: 'info',
    1: 'primary',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

export function getPaymentTypeText(type) {
  const typeMap = {
    card: '办卡',
    renew: '续费',
    private: '私教课',
    product: '商品购买'
  }
  return typeMap[type] || '其他'
}

export function getPaymentMethodText(method) {
  const methodMap = {
    cash: '现金',
    wechat: '微信',
    alipay: '支付宝',
    card: '银行卡'
  }
  return methodMap[method] || '其他'
}

export function getRoleText(role) {
  const roleMap = {
    admin: '管理员',
    staff: '前台员工',
    coach: '教练',
    member: '会员'
  }
  return roleMap[role] || '未知'
}
