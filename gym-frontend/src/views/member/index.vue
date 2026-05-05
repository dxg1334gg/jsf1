<template>
  <div class="member-container">
    <!-- 子路由内容 -->
    <router-view v-if="$route.path.includes('/member/card-type')" />
    
    <!-- 会员列表内容 -->
    <div v-else>
      <div class="search-form">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="会员编号/姓名/手机号" clearable />
          </el-form-item>
          <el-form-item label="会员卡类型">
            <el-select v-model="searchForm.cardTypeId" placeholder="请选择" clearable>
              <el-option v-for="item in cardTypes" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择" clearable>
              <el-option label="冻结" :value="0" />
              <el-option label="正常" :value="1" />
              <el-option label="过期" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <div class="selected-conditions" v-if="hasSelectedConditions">
        <span class="label">已选条件：</span>
        <el-tag 
          v-if="searchForm.keyword" 
          closable 
          @close="removeCondition('keyword')"
          class="condition-tag"
        >
          关键词 = {{ searchForm.keyword }}
        </el-tag>
        <el-tag 
          v-if="searchForm.cardTypeId" 
          closable 
          @close="removeCondition('cardTypeId')"
          class="condition-tag"
        >
          会员卡类型 = {{ getCardTypeName(searchForm.cardTypeId) }}
        </el-tag>
        <el-tag 
          v-if="searchForm.status !== null && searchForm.status !== ''" 
          closable 
          @close="removeCondition('status')"
          class="condition-tag"
        >
          状态 = {{ getMemberStatusText(searchForm.status) }}
        </el-tag>
      </div>
      
      <div class="table-container">
        <div class="page-header">
          <div class="title">会员列表</div>
          <div class="actions">
            <el-button 
              type="default" 
              @click="toggleSort"
              :icon="sortOrder === 'ASC' ? ArrowDown : ArrowUp"
            >
              {{ sortField === 'endDate' ? '按到期日期' : '按创建时间' }}排序
            </el-button>
            <el-button type="primary" @click="handleAdd">新增会员</el-button>
          </div>
        </div>
        
        <el-table :data="tableData" v-loading="loading" stripe>
          <el-table-column prop="memberNo" label="会员编号" />
          <el-table-column prop="name" label="姓名" />
          <el-table-column prop="gender" label="性别" />
          <el-table-column prop="phone" label="手机号" />
          <el-table-column prop="cardTypeName" label="会员卡类型" />
          <el-table-column prop="endDate" label="到期日期">
            <template #default="{ row }">
              {{ formatDate(row.endDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="balance" label="余额">
            <template #default="{ row }">
              ¥{{ formatMoney(row.balance) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="getMemberStatusType(row.status)">
                {{ getMemberStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="320">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button type="success" link @click="handleRenew(row)">续费</el-button>
              <el-button 
                :type="row.status === 1 ? 'warning' : 'success'" 
                link 
                @click="handleStatusChange(row)"
              >
                {{ row.status === 1 ? '冻结' : '解冻' }}
              </el-button>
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
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入姓名" />
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio label="男">男</el-radio>
              <el-radio label="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="会员卡类型" prop="cardTypeId">
            <el-select v-model="form.cardTypeId" placeholder="请选择会员卡类型" style="width: 100%">
              <el-option v-for="item in cardTypes" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="头像">
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <img v-if="form.avatar" :src="form.avatar" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </template>
      </el-dialog>
      
      <el-dialog v-model="renewDialogVisible" title="会员续费" width="400px">
        <el-form :model="renewForm" label-width="100px">
          <el-form-item label="会员">
            <span>{{ currentMember?.name }}</span>
          </el-form-item>
          <el-form-item label="会员卡类型">
            <el-select v-model="renewForm.cardTypeId" placeholder="请选择会员卡类型" style="width: 100%">
              <el-option v-for="item in cardTypes" :key="item.id" :label="`${item.name} - ¥${item.price}`" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="renewDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleRenewSubmit">确定续费</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import { getMemberPage, addMember, updateMember, updateMemberStatus, deleteMember, renewMember } from '@/api/member'
import { getAllCardTypes } from '@/api/cardType'
import { formatMoney, formatDate, getMemberStatusText, getMemberStatusType } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const cardTypes = ref([])

const sortField = ref('endDate')
const sortOrder = ref('ASC')

const searchForm = reactive({
  keyword: '',
  cardTypeId: null,
  status: null
})

const hasSelectedConditions = computed(() => {
  return searchForm.keyword || searchForm.cardTypeId || (searchForm.status !== null && searchForm.status !== '')
})

const getCardTypeName = (id) => {
  const cardType = cardTypes.value.find(item => item.id === id)
  return cardType ? cardType.name : ''
}

const removeCondition = (field) => {
  if (field === 'keyword') {
    searchForm.keyword = ''
  } else if (field === 'cardTypeId') {
    searchForm.cardTypeId = null
  } else if (field === 'status') {
    searchForm.status = null
  }
  handleSearch()
}

const dialogVisible = ref(false)
const dialogTitle = computed(() => form.id ? '编辑会员' : '新增会员')
const formRef = ref(null)
const form = reactive({
  id: null,
  name: '',
  gender: '男',
  phone: '',
  cardTypeId: null,
  avatar: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const renewDialogVisible = ref(false)
const currentMember = ref(null)
const renewForm = reactive({
  cardTypeId: null
})

const uploadUrl = '/api/file/upload'

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const toggleSort = () => {
  if (sortField.value === 'endDate') {
    sortField.value = 'createTime'
  } else {
    sortField.value = 'endDate'
  }
  sortOrder.value = sortOrder.value === 'ASC' ? 'DESC' : 'ASC'
  loadData()
}

const loadCardTypes = async () => {
  try {
    const res = await getAllCardTypes()
    cardTypes.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMemberPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sortField: sortField.value,
      sortOrder: sortOrder.value,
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
  searchForm.cardTypeId = null
  searchForm.status = null
  handleSearch()
}

const handleAdd = () => {
  Object.assign(form, {
    id: null,
    name: '',
    gender: '男',
    phone: '',
    cardTypeId: null,
    avatar: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    gender: row.gender,
    phone: row.phone,
    cardTypeId: row.cardTypeId,
    avatar: row.avatar
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateMember(form)
          ElMessage.success('修改成功')
        } else {
          await addMember(form)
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

const handleStatusChange = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '冻结' : '解冻'
  
  try {
    await ElMessageBox.confirm(`确定要${action}该会员吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateMemberStatus(row.id, newStatus)
    ElMessage.success(`${action}成功`)
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该会员吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMember(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleRenew = (row) => {
  currentMember.value = row
  renewForm.cardTypeId = row.cardTypeId
  renewDialogVisible.value = true
}

const handleRenewSubmit = async () => {
  if (!renewForm.cardTypeId) {
    ElMessage.warning('请选择会员卡类型')
    return
  }
  
  try {
    await renewMember(currentMember.value.id, renewForm.cardTypeId)
    ElMessage.success('续费成功')
    renewDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.avatar = response.data.url
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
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
  loadCardTypes()
  loadData()
})
</script>

<style lang="scss" scoped>
.member-container {
  .search-form {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
  }
  
  .selected-conditions {
    background: #fff;
    padding: 12px 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    
    .label {
      color: #606266;
      font-size: 14px;
      font-weight: 500;
    }
    
    .condition-tag {
      margin-right: 8px;
    }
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

.avatar-uploader {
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
  
  .avatar {
    width: 100px;
    height: 100px;
    display: block;
    object-fit: cover;
  }
  
  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 100px;
    height: 100px;
    text-align: center;
    line-height: 100px;
  }
}
</style>
