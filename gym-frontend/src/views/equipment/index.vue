<template>
  <div class="equipment-container">
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="器械名称/型号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="维修中" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="报废" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-container">
      <div class="page-header">
        <div class="title">器械列表</div>
        <div class="actions">
          <el-button type="primary" @click="handleAdd">新增器械</el-button>
        </div>
      </div>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="image" label="图片" width="80">
          <template #default="{ row }">
            <el-image 
              v-if="row.image" 
              :src="row.image" 
              :preview-src-list="[row.image]"
              style="width: 50px; height: 50px"
              fit="cover"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="器械名称" />
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="purchaseDate" label="购买日期">
          <template #default="{ row }">
            {{ formatDate(row.purchaseDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格">
          <template #default="{ row }">
            ¥{{ formatMoney(row.price) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getEquipmentStatusType(row.status)">
              {{ getEquipmentStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleRepair(row)">报修</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="器械名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入器械名称" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="form.model" placeholder="请输入型号" />
        </el-form-item>
        <el-form-item label="购买日期">
          <el-date-picker v-model="form.purchaseDate" type="date" placeholder="请选择购买日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="维修中" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="报废" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            class="image-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <el-image v-if="form.image" :src="form.image" style="width: 150px; height: 100px" fit="cover" />
            <el-icon v-else class="uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="repairDialogVisible" title="器械报修" width="500px">
      <el-form ref="repairFormRef" :model="repairForm" :rules="repairRules" label-width="100px">
        <el-form-item label="器械">
          <span>{{ currentEquipment?.name }}</span>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getEquipmentPage, addEquipment, updateEquipment, deleteEquipment } from '@/api/equipment'
import { addRepair } from '@/api/repair'
import { formatMoney, formatDate, getEquipmentStatusText, getEquipmentStatusType } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  keyword: '',
  status: null
})

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑器械' : '新增器械')
const formRef = ref(null)
const form = reactive({
  id: null,
  name: '',
  model: '',
  purchaseDate: '',
  price: 0,
  status: 1,
  remark: '',
  image: ''
})

const rules = {
  name: [{ required: true, message: '请输入器械名称', trigger: 'blur' }]
}

const repairDialogVisible = ref(false)
const currentEquipment = ref(null)
const repairFormRef = ref(null)
const repairForm = reactive({
  equipmentId: null,
  faultDesc: ''
})

const repairRules = {
  faultDesc: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
}

const uploadUrl = '/api/file/upload'

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const loadData = async () => {
  loading.value = true
  try {
    const res = await getEquipmentPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.status = null
  handleSearch()
}

const handleAdd = () => {
  Object.assign(form, {
    id: null,
    name: '',
    model: '',
    purchaseDate: '',
    price: 0,
    status: 1,
    remark: '',
    image: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    model: row.model,
    purchaseDate: row.purchaseDate,
    price: row.price,
    status: row.status,
    remark: row.remark,
    image: row.image
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateEquipment(form)
          ElMessage.success('修改成功')
        } else {
          await addEquipment(form)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该器械吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteEquipment(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleRepair = (row) => {
  currentEquipment.value = row
  repairForm.equipmentId = row.id
  repairForm.faultDesc = ''
  repairDialogVisible.value = true
}

const handleRepairSubmit = async () => {
  if (!repairFormRef.value) return
  
  await repairFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await addRepair(repairForm)
        ElMessage.success('报修成功')
        repairDialogVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.image = res.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleUploadError = (error) => {
  console.error('上传错误:', error)
  ElMessage.error('文件上传失败，请重试')
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.equipment-container {
  .search-form {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
  }
  
  .table-container {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
  }
  
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}

.image-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    
    &:hover {
      border-color: #409eff;
    }
  }
  
  .uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 150px;
    height: 100px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}
</style>
