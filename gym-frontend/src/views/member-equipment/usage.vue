<template>
  <div class="equipment-usage-container">
    <el-card shadow="hover" class="usage-card">
      <template #header>
        <div class="card-header">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/member-equipment' }">器械查看</el-breadcrumb-item>
            <el-breadcrumb-item>使用记录</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </template>
      
      <div class="search-form">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="开始日期">
            <el-date-picker v-model="searchForm.startDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" clearable />
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker v-model="searchForm.endDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="equipmentName" label="器械名称" />
        <el-table-column prop="startTime" label="开始时间">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间">
          <template #default="{ row }">
            {{ row.endTime ? formatDateTime(row.endTime) : '使用中' }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="使用时长(分钟)" />
        <el-table-column prop="remarks" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button 
              v-if="!row.endTime" 
              type="primary" 
              size="small" 
              @click="handleEndUsage(row.equipmentId)"
            >
              结束使用
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
    
    <!-- 结束使用弹窗 -->
    <el-dialog v-model="endUsageDialogVisible" title="结束使用" width="400px">
      <el-form ref="endUsageFormRef" :model="endUsageForm" :rules="endUsageRules" label-width="80px">
        <el-form-item label="备注">
          <el-input v-model="endUsageForm.remarks" type="textarea" :rows="3" placeholder="请输入备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="endUsageDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEndUsageSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getEquipmentUsagePage, endEquipmentUsage } from '@/api/equipment-usage'
import { formatDateTime } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  startDate: '',
  endDate: ''
})

const endUsageDialogVisible = ref(false)
const endUsageFormRef = ref(null)
const endUsageForm = reactive({
  equipmentId: null,
  remarks: ''
})

const endUsageRules = {}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getEquipmentUsagePage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      userId: userStore.userInfo.id,
      ...searchForm
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载使用记录失败:', error)
    ElMessage.error('加载使用记录失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleReset = () => {
  searchForm.startDate = ''
  searchForm.endDate = ''
  handleSearch()
}

const handleEndUsage = (equipmentId) => {
  endUsageForm.equipmentId = equipmentId
  endUsageForm.remarks = ''
  endUsageDialogVisible.value = true
}

const handleEndUsageSubmit = async () => {
  try {
    await endEquipmentUsage(endUsageForm.equipmentId, endUsageForm.remarks)
    ElMessage.success('结束使用成功')
    endUsageDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('结束使用失败:', error)
    ElMessage.error('结束使用失败，请重试')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.equipment-usage-container {
  .usage-card {
    .card-header {
      margin-bottom: 20px;
    }
    
    .search-form {
      margin-bottom: 20px;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 8px;
    }
    
    .pagination-container {
      display: flex;
      justify-content: flex-end;
      margin-top: 20px;
    }
  }
}
</style>