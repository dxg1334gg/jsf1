<template>
  <div class="member-card-container">
    <div class="page-header">
      <div class="title">我的会员卡</div>
    </div>
    
    <el-card shadow="hover" class="card-info">
      <div class="card-header">
        <el-avatar :size="60" :src="userStore.userInfo.avatar">{{ memberInfo.name?.charAt(0) }}</el-avatar>
        <div class="card-title">
          <h3>{{ memberInfo.name }}</h3>
          <p>{{ memberInfo.memberNo }}</p>
        </div>
      </div>
      
      <div class="card-details">
        <div class="detail-item">
          <span class="label">会员卡号</span>
          <span class="value">{{ memberInfo.cardNo || '暂无' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">会员卡类型</span>
          <span class="value">{{ memberInfo.cardTypeName || '暂无' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">有效期</span>
          <span class="value">{{ memberInfo.endDate ? (memberInfo.startDate ? `${memberInfo.startDate} 至 ${memberInfo.endDate}` : `至 ${memberInfo.endDate}`) : '暂无' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">账户余额</span>
          <span class="value balance">{{ memberInfo.balance || 0 }} 元</span>
        </div>
        <div class="detail-item">
          <span class="label">会员卡状态</span>
          <span class="value">
            <el-tag :type="getMemberStatusType(memberInfo.status)">
              {{ getMemberStatusText(memberInfo.status) }}
            </el-tag>
          </span>
        </div>
      </div>
      
      <div class="card-actions">
        <el-button type="primary" @click="handleRenew">立即续费</el-button>
        <el-button @click="handleRecharge">充值</el-button>
      </div>
    </el-card>
    
    <div class="page-header" style="margin-top: 30px;">
      <div class="title">续费记录</div>
    </div>
    
    <el-card shadow="hover">
      <el-table :data="renewRecords" stripe>
        <el-table-column prop="createTime" label="续费时间" />
        <el-table-column prop="amount" label="续费金额" />
      </el-table>
      <div v-if="renewRecords.length === 0" class="empty-state">
        <el-empty description="暂无续费记录" />
      </div>
    </el-card>
    
    <div class="page-header" style="margin-top: 30px;">
      <div class="title">消费明细</div>
    </div>
    
    <el-card shadow="hover">
      <el-table :data="consumptionRecords" stripe>
        <el-table-column prop="createTime" label="消费时间" />
        <el-table-column prop="type" label="消费类型" />
        <el-table-column prop="amount" label="消费金额" />
        <el-table-column prop="description" label="消费描述" />
      </el-table>
      <div v-if="consumptionRecords.length === 0" class="empty-state">
        <el-empty description="暂无消费记录" />
      </div>
    </el-card>
    
    <!-- 续费弹窗 -->
    <el-dialog v-model="renewDialogVisible" title="会员卡续费" width="500px">
      <el-form :model="renewForm" label-width="100px">
        <el-form-item label="续费类型">
          <el-select v-model="renewForm.cardTypeId" placeholder="请选择会员卡类型" @change="handleCardTypeChange">
            <el-option v-for="cardType in cardTypes" :key="cardType.id" :label="cardType.name" :value="cardType.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="续费金额">
          <el-input v-model.number="renewForm.amount" type="number" placeholder="请输入续费金额" disabled />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="renewForm.paymentMethod" placeholder="请选择支付方式">
            <el-option label="微信支付" value="wechat" />
            <el-option label="支付宝" value="alipay" />
            <el-option label="现金" value="cash" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="renewDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRenew">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 充值弹窗 -->
    <el-dialog v-model="rechargeDialogVisible" title="账户充值" width="500px">
      <el-form :model="rechargeForm" label-width="100px">
        <el-form-item label="充值金额">
          <el-input v-model.number="rechargeForm.amount" type="number" placeholder="请输入充值金额" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="rechargeForm.paymentMethod" placeholder="请选择支付方式">
            <el-option label="微信支付" value="wechat" />
            <el-option label="支付宝" value="alipay" />
            <el-option label="现金" value="cash" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rechargeDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRecharge">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getMemberByUserId, renewMember } from '@/api/member'
import { getPaymentByMemberId, addPayment } from '@/api/payment'
import { getCardTypeList } from '@/api/card-type'

const userStore = useUserStore()
const loading = ref(false)
const memberInfo = ref({})
const renewRecords = ref([])
const consumptionRecords = ref([])
const cardTypes = ref([])

// 弹窗状态
const renewDialogVisible = ref(false)
const rechargeDialogVisible = ref(false)

// 表单数据
const renewForm = ref({
  cardTypeId: '',
  amount: 0,
  paymentMethod: 'wechat'
})

const rechargeForm = ref({
  amount: 0,
  paymentMethod: 'wechat'
})

const loadData = async () => {
  loading.value = true
  try {
    // 获取会员信息
    const memberRes = await getMemberByUserId(userStore.userInfo.id).catch(() => ({ data: null }))
    if (memberRes.data) {
      memberInfo.value = memberRes.data
      console.log('会员信息:', memberRes.data)
      
      // 获取续费记录和消费明细
      const paymentRes = await getPaymentByMemberId(memberRes.data.id).catch(() => ({ data: [] }))
      const payments = paymentRes.data || []
      
      // 过滤续费记录
      renewRecords.value = payments.filter(payment => payment.type === 'card' || payment.type === 'renew')
      
      // 过滤消费明细
      consumptionRecords.value = payments.filter(payment => payment.type !== 'card' && payment.type !== 'renew')
    }
    
    // 获取会员卡类型
    const cardTypeRes = await getCardTypeList().catch(() => ({ data: [] }))
    cardTypes.value = cardTypeRes.data || []
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败，请刷新重试')
  } finally {
    loading.value = false
  }
}

const getMemberStatusText = (status) => {
  const statusMap = {
    0: '冻结',
    1: '正常',
    2: '过期'
  }
  return statusMap[status] || '未知'
}

const getMemberStatusType = (status) => {
  const typeMap = {
    0: 'danger',
    1: 'success',
    2: 'warning'
  }
  return typeMap[status] || 'info'
}

const handleRenew = () => {
  // 打开续费弹窗
  const defaultCardType = cardTypes.value.find(ct => ct.id === memberInfo.value.cardTypeId) || cardTypes.value[0]
  renewForm.value = {
    cardTypeId: defaultCardType?.id || '',
    amount: defaultCardType?.price || 0,
    paymentMethod: 'wechat'
  }
  renewDialogVisible.value = true
}

const handleRecharge = () => {
  // 打开充值弹窗
  rechargeForm.value = {
    amount: 0,
    paymentMethod: 'wechat'
  }
  rechargeDialogVisible.value = true
}

// 监听会员卡类型变化，自动更新金额
const handleCardTypeChange = (cardTypeId) => {
  const selectedCardType = cardTypes.value.find(ct => ct.id === cardTypeId)
  if (selectedCardType) {
    renewForm.value.amount = selectedCardType.price
  }
}

const submitRenew = async () => {
  if (!renewForm.value.cardTypeId) {
    ElMessage.warning('请选择会员卡类型')
    return
  }
  if (!renewForm.value.amount || renewForm.value.amount <= 0) {
    ElMessage.warning('请输入有效的续费金额')
    return
  }
  
  try {
    const selectedCardType = cardTypes.value.find(ct => ct.id === renewForm.value.cardTypeId)
    const paymentData = {
      memberId: memberInfo.value.id,
      type: 'renew',
      amount: renewForm.value.amount,
      paymentMethod: renewForm.value.paymentMethod,
      description: `会员卡续费 - ${selectedCardType?.name || '未知类型'}`,
      operatorId: userStore.userInfo.id
    }
    
    // 先添加支付记录
    await addPayment(paymentData)
    // 然后更新会员有效期
    await renewMember(memberInfo.value.id, renewForm.value.cardTypeId)
    ElMessage.success('续费成功')
    renewDialogVisible.value = false
    loadData() // 重新加载数据
  } catch (error) {
    console.error('续费失败:', error)
    ElMessage.error('续费失败，请稍后重试')
  }
}

const submitRecharge = async () => {
  if (!rechargeForm.value.amount || rechargeForm.value.amount <= 0) {
    ElMessage.warning('请输入有效的充值金额')
    return
  }
  
  try {
    const paymentData = {
      memberId: memberInfo.value.id,
      type: 'recharge',
      amount: rechargeForm.value.amount,
      paymentMethod: rechargeForm.value.paymentMethod,
      description: '账户充值',
      operatorId: userStore.userInfo.id
    }
    
    await addPayment(paymentData)
    ElMessage.success('充值成功')
    rechargeDialogVisible.value = false
    loadData() // 重新加载数据
  } catch (error) {
    console.error('充值失败:', error)
    ElMessage.error('充值失败，请稍后重试')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.member-card-container {
  .card-info {
    .card-header {
      display: flex;
      align-items: center;
      margin-bottom: 20px;
      
      .card-title {
        margin-left: 20px;
        
        h3 {
          margin: 0;
          font-size: 18px;
          font-weight: 600;
        }
        
        p {
          margin: 5px 0 0 0;
          color: #666;
          font-size: 14px;
        }
      }
    }
    
    .card-details {
      margin-bottom: 20px;
      
      .detail-item {
        display: flex;
        justify-content: space-between;
        margin-bottom: 12px;
        
        .label {
          color: #666;
        }
        
        .value {
          font-weight: 500;
        }
        
        .balance {
          color: #409eff;
          font-size: 18px;
        }
      }
    }
    
    .card-actions {
      display: flex;
      gap: 10px;
      justify-content: flex-end;
    }
  }
  
  .empty-state {
    padding: 40px 0;
    text-align: center;
  }
}
</style>
