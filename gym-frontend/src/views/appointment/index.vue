<template>
  <div class="appointment-container">
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="会员姓名/手机号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="已取消" :value="0" />
            <el-option label="已预约" :value="1" />
            <el-option label="已签到" :value="2" />
            <el-option label="爽约" :value="3" />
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
        v-if="searchForm.status !== null && searchForm.status !== ''" 
        closable 
        @close="removeCondition('status')"
        class="condition-tag"
      >
        状态 = {{ getAppointmentStatusText(searchForm.status) }}
      </el-tag>
    </div>
    
    <div class="table-container">
      <div class="page-header">
        <div class="title">预约列表</div>
        <el-button type="primary" @click="handleAdd">代会员预约</el-button>
      </div>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="memberName" label="会员" />
        <el-table-column prop="memberPhone" label="手机号" />
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="coachName" label="教练" />
        <el-table-column prop="scheduleDate" label="日期" />
        <el-table-column prop="startTime" label="时间">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="venue" label="场地" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getAppointmentStatusType(row.status)">
              {{ getAppointmentStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="warning" link @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status === 0 || row.status === 3" type="danger" link @click="handleDelete(row)">删除</el-button>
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
    
    <el-dialog v-model="dialogVisible" title="代会员预约" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="会员" prop="memberId">
          <el-select v-model="form.memberId" filterable placeholder="请选择会员" style="width: 100%">
            <el-option 
              v-for="member in memberList" 
              :key="member.id" 
              :label="`${member.name} (${member.phone})`" 
              :value="member.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="scheduleId">
          <el-select v-model="form.scheduleId" filterable placeholder="请选择课程" style="width: 100%">
            <el-option 
              v-for="schedule in scheduleList" 
              :key="schedule.id" 
              :label="`${schedule.courseName} - ${schedule.scheduleDate} ${schedule.startTime}`" 
              :value="schedule.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAppointmentPage, cancelAppointment, createAppointment, getAvailableSchedules, deleteAppointment } from '@/api/appointment'
import { getAllMembers } from '@/api/member'
import { getAppointmentStatusText, getAppointmentStatusType } from '@/utils/format'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  keyword: '',
  status: null
})

const hasSelectedConditions = computed(() => {
  return searchForm.keyword || (searchForm.status !== null && searchForm.status !== '')
})

const removeCondition = (field) => {
  if (field === 'keyword') {
    searchForm.keyword = ''
  } else if (field === 'status') {
    searchForm.status = null
  }
  handleSearch()
}

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  memberId: null,
  scheduleId: null
})

const rules = {
  memberId: [{ required: true, message: '请选择会员', trigger: 'change' }],
  scheduleId: [{ required: true, message: '请选择课程', trigger: 'change' }]
}

const memberList = ref([])
const scheduleList = ref([])

const loadMembers = async () => {
  try {
    const res = await getAllMembers()
    memberList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadSchedules = async () => {
  try {
    const res = await getAvailableSchedules()
    scheduleList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAppointmentPage({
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
  form.memberId = null
  form.scheduleId = null
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await createAppointment(form.memberId, form.scheduleId)
        ElMessage.success('预约成功')
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelAppointment(row.id)
    ElMessage.success('取消成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该预约记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAppointment(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadData()
  loadMembers()
  loadSchedules()
})
</script>

<style lang="scss" scoped>
.appointment-container {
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
</style>
