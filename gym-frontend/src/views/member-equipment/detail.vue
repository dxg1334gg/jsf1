<template>
  <div class="equipment-detail-container">
    <el-card shadow="hover" class="detail-card">
      <template #header>
        <div class="card-header">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/member-equipment' }">器械查看</el-breadcrumb-item>
            <el-breadcrumb-item>{{ equipment.name }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </template>
      
      <div class="detail-content">
        <div class="equipment-image">
          <el-image 
            v-if="equipment.image" 
            :src="equipment.image" 
            :preview-src-list="[equipment.image]"
            fit="cover"
          />
          <div class="no-image" v-else>
            <el-icon class="icon"><Box /></el-icon>
            <p>暂无图片</p>
          </div>
        </div>
        
        <div class="equipment-info">
          <h2>{{ equipment.name }}</h2>
          <el-tag :type="getEquipmentStatusType(equipment.status)" class="status-tag">
            {{ getEquipmentStatusText(equipment.status) }}
          </el-tag>
          
          <div class="info-grid">
            <div class="info-item">
              <span class="label">型号：</span>
              <span>{{ equipment.model || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">购买日期：</span>
              <span>{{ equipment.purchaseDate ? formatDate(equipment.purchaseDate) : '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">价格：</span>
              <span>¥{{ formatMoney(equipment.price) }}</span>
            </div>
            <div class="info-item">
              <span class="label">使用年限：</span>
              <span>{{ getUsageYears(equipment.purchaseDate) }}</span>
            </div>
          </div>
          
          <div class="description">
            <h3>备注</h3>
            <p>{{ equipment.remark || '暂无备注信息' }}</p>
          </div>
          
          <div class="usage-guide" v-if="equipment.usageGuide">
            <h3>使用指南</h3>
            <p>{{ equipment.usageGuide }}</p>
          </div>
        </div>
      </div>
      
      <div class="card-footer">
        <el-button type="primary" @click="handleBack">返回列表</el-button>
        <el-button type="success" @click="handleStartUsage" v-if="equipment.status === 1">开始使用</el-button>
        <el-button type="warning" @click="handleRepair" v-if="equipment.status !== 2">报修</el-button>
      </div>
    </el-card>
    
    <!-- 报修弹窗 -->
    <el-dialog v-model="repairDialogVisible" title="器械报修" width="500px">
      <el-form ref="repairFormRef" :model="repairForm" :rules="repairRules" label-width="100px">
        <el-form-item label="器械">
          <span>{{ equipment.name }}</span>
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDesc">
          <el-input v-model="repairForm.faultDesc" type="textarea" :rows="3" placeholder="请输入故障描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repairDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRepairSubmit">提交报修</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Box } from '@element-plus/icons-vue'
import { getEquipmentById } from '@/api/equipment'
import { addRepair } from '@/api/repair'
import { startEquipmentUsage } from '@/api/equipment-usage'
import { formatMoney, formatDate, getEquipmentStatusText, getEquipmentStatusType } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const equipmentId = route.params.id

const equipment = ref({})
const loading = ref(false)

const repairDialogVisible = ref(false)
const repairFormRef = ref(null)
const repairForm = ref({
  equipmentId: null,
  faultDesc: ''
})

const repairRules = {
  faultDesc: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
}

const loadEquipmentDetail = async () => {
  loading.value = true
  try {
    const res = await getEquipmentById(equipmentId)
    equipment.value = res.data || {}
    repairForm.value.equipmentId = equipment.value.id
  } catch (error) {
    console.error('加载器械详情失败:', error)
    ElMessage.error('加载器械详情失败')
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.push('/member-equipment')
}

const handleRepair = () => {
  repairDialogVisible.value = true
}

const handleRepairSubmit = async () => {
  if (!repairFormRef.value) return
  
  await repairFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await addRepair(repairForm.value)
        ElMessage.success('报修成功')
        repairDialogVisible.value = false
        loadEquipmentDetail() // 刷新器械状态
      } catch (error) {
        console.error('报修失败:', error)
        ElMessage.error('报修失败，请重试')
      }
    }
  })
}

const handleStartUsage = async () => {
  try {
    await startEquipmentUsage(equipmentId)
    ElMessage.success('开始使用成功')
    // 可以跳转到使用记录页面或刷新当前页面
  } catch (error) {
    console.error('开始使用失败:', error)
    ElMessage.error('开始使用失败，请重试')
  }
}

const getUsageYears = (purchaseDate) => {
  if (!purchaseDate) return '-'
  
  const purchase = new Date(purchaseDate)
  const now = new Date()
  const years = now.getFullYear() - purchase.getFullYear()
  const months = now.getMonth() - purchase.getMonth()
  
  if (months < 0) {
    return (years - 1) + '年' + (12 + months) + '个月'
  }
  return years + '年' + months + '个月'
}

onMounted(() => {
  loadEquipmentDetail()
})
</script>

<style lang="scss" scoped>
.equipment-detail-container {
  .detail-card {
    .card-header {
      margin-bottom: 20px;
    }
    
    .detail-content {
      display: flex;
      gap: 30px;
      margin-bottom: 30px;
      
      .equipment-image {
        flex: 0 0 400px;
        height: 300px;
        border-radius: 8px;
        overflow: hidden;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
        
        .no-image {
          width: 100%;
          height: 100%;
          background: #f5f7fa;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          
          .icon {
            font-size: 48px;
            color: #c0c4cc;
            margin-bottom: 16px;
          }
          
          p {
            color: #909399;
            font-size: 14px;
          }
        }
      }
      
      .equipment-info {
        flex: 1;
        
        h2 {
          margin: 0 0 16px 0;
          font-size: 24px;
          font-weight: 600;
        }
        
        .status-tag {
          margin-bottom: 24px;
        }
        
        .info-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 16px;
          margin-bottom: 24px;
          
          .info-item {
            display: flex;
            
            .label {
              font-weight: 500;
              color: #606266;
              width: 80px;
            }
          }
        }
        
        .description,
        .usage-guide {
          margin-bottom: 24px;
          
          h3 {
            margin: 0 0 12px 0;
            font-size: 16px;
            font-weight: 600;
            color: #303133;
          }
          
          p {
            margin: 0;
            line-height: 1.6;
            color: #606266;
          }
        }
      }
    }
    
    .card-footer {
      display: flex;
      justify-content: flex-start;
      gap: 12px;
      margin-top: 20px;
    }
  }
}
</style>