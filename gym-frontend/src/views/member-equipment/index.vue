<template>
  <div class="member-equipment-container">
    <!-- 子路由内容 -->
    <router-view v-if="$route.path.includes('/member-equipment/detail') || $route.path.includes('/member-equipment/usage')" />
    
    <!-- 主页面内容 -->
    <div v-else>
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
          <el-form-item label="分类">
            <el-select v-model="searchForm.category" placeholder="请选择" clearable>
              <el-option v-for="category in categories" :key="category" :label="category" :value="category" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <div class="equipment-list">
        <el-card 
          v-for="equipment in tableData" 
          :key="equipment.id"
          shadow="hover"
          class="equipment-card"
          @click="handleEquipmentClick(equipment.id)"
        >
          <template #header>
            <div class="card-header">
              <span class="equipment-name">{{ equipment.name }}</span>
              <el-tag :type="getEquipmentStatusType(equipment.status)">
                {{ getEquipmentStatusText(equipment.status) }}
              </el-tag>
            </div>
          </template>
          <div class="card-body">
            <div class="equipment-image" v-if="equipment.image">
              <el-image 
                :src="equipment.image" 
                :preview-src-list="[equipment.image]"
                fit="cover"
              />
            </div>
            <div class="equipment-info">
              <p><span class="label">型号：</span>{{ equipment.model || '-' }}</p>
              <p><span class="label">购买日期：</span>{{ equipment.purchaseDate ? formatDate(equipment.purchaseDate) : '-' }}</p>
              <p><span class="label">价格：</span>¥{{ formatMoney(equipment.price) }}</p>
              <p><span class="label">备注：</span>{{ equipment.remark || '-' }}</p>
            </div>
          </div>
        </el-card>
      </div>
      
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getEquipmentPage, getEquipmentCategories } from '@/api/equipment'
import { formatMoney, formatDate, getEquipmentStatusText, getEquipmentStatusType } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const categories = ref([])

const searchForm = reactive({
  keyword: '',
  status: null,
  category: null
})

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
  searchForm.category = null
  handleSearch()
}

const handleEquipmentClick = (id) => {
  router.push(`/member-equipment/detail/${id}`)
}

const loadCategories = async () => {
  try {
    const res = await getEquipmentCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载器械分类失败:', error)
    // 即使加载分类失败，也不影响其他功能
    categories.value = []
  }
}

onMounted(() => {
  loadCategories()
  loadData()
})
</script>

<style lang="scss" scoped>
.member-equipment-container {
  .search-form {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
  }
  
  .equipment-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
    margin-bottom: 20px;
  }
  
  .equipment-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .equipment-name {
        font-size: 16px;
        font-weight: 600;
      }
    }
    
    .card-body {
      display: flex;
      flex-direction: column;
      
      .equipment-image {
        margin-bottom: 16px;
        
        img {
          width: 100%;
          height: 200px;
          object-fit: cover;
          border-radius: 8px;
        }
      }
      
      .equipment-info {
        p {
          margin-bottom: 8px;
          
          .label {
            font-weight: 500;
            color: #606266;
          }
        }
      }
    }
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>