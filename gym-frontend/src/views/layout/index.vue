<template>
  <div class="layout-container">
    <el-container>
      <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
        <div class="logo">
          <el-icon :size="28"><Trophy /></el-icon>
          <span v-show="!isCollapse">健身房管理</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          :default-openeds="defaultOpeneds"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#f8f9fa"
          text-color="#495057"
          active-text-color="#007bff"
          router
        >
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          
          <el-sub-menu index="member-mgmt" v-if="hasPermission(['admin'])">
            <template #title>
              <el-icon><User /></el-icon>
              <span>会员管理</span>
            </template>
            <el-menu-item index="/member">会员列表</el-menu-item>
            <el-menu-item index="/member/card-type">会员卡类型</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/member" v-if="hasPermission(['staff'])">
            <el-icon><User /></el-icon>
            <template #title>会员管理</template>
          </el-menu-item>
          
          <el-sub-menu index="course-mgmt" v-if="hasPermission(['admin', 'staff'])">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span>课程管理</span>
            </template>
            <el-menu-item index="/course">课程列表</el-menu-item>
            <el-menu-item index="/schedule">排课管理</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/coach" v-if="hasPermission(['admin', 'staff'])">
            <el-icon><Avatar /></el-icon>
            <template #title>教练管理</template>
          </el-menu-item>
          
          <el-sub-menu index="equipment-mgmt" v-if="hasPermission(['admin', 'staff'])">
            <template #title>
              <el-icon><Box /></el-icon>
              <span>器械管理</span>
            </template>
            <el-menu-item index="/equipment">器械列表</el-menu-item>
            <el-menu-item index="/equipment-repair">维修记录</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/appointment" v-if="hasPermission(['admin', 'staff'])">
            <el-icon><Tickets /></el-icon>
            <template #title>预约管理</template>
          </el-menu-item>
          
          <el-menu-item index="/my-appointment" v-if="hasPermission(['member'])">
            <el-icon><List /></el-icon>
            <template #title>我的预约</template>
          </el-menu-item>
          
          <el-sub-menu index="member-center" v-if="hasPermission(['member'])">
            <template #title>
              <el-icon><UserFilled /></el-icon>
              <span>会员中心</span>
            </template>
            <el-menu-item index="/member-courses">课程预约</el-menu-item>
            <el-menu-item index="/member-card">我的会员卡</el-menu-item>
            <el-menu-item index="/member-equipment">器械查看</el-menu-item>
            <el-menu-item index="/member-equipment/usage">使用记录</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/coach-schedule" v-if="hasPermission(['coach'])">
            <el-icon><Calendar /></el-icon>
            <template #title>我的课程</template>
          </el-menu-item>
          
          <el-menu-item index="/coach-checkin" v-if="hasPermission(['coach'])">
            <el-icon><CircleCheck /></el-icon>
            <template #title>签到确认</template>
          </el-menu-item>
          
          <el-menu-item index="/member-equipment" v-if="hasPermission(['coach'])">
            <el-icon><Box /></el-icon>
            <template #title>器械查看</template>
          </el-menu-item>
          <el-menu-item index="/member-equipment/usage" v-if="hasPermission(['coach'])">
            <el-icon><Timer /></el-icon>
            <template #title>使用记录</template>
          </el-menu-item>
          
          <el-menu-item index="/payment" v-if="hasPermission(['admin', 'staff'])">
            <el-icon><Wallet /></el-icon>
            <template #title>收费管理</template>
          </el-menu-item>
          
          <el-sub-menu index="system-mgmt" v-if="hasPermission(['admin'])">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/user">用户管理</el-menu-item>
            <el-menu-item index="/log">操作日志</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      
      <el-container>
        <el-header class="layout-header">
          <div class="header-left">
            <el-icon 
              class="collapse-btn" 
              @click="toggleCollapse"
            >
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
            <el-breadcrumb separator="/">
              <!-- 管理员端页面 -->
              <template v-if="hasPermission(['admin']) || hasPermission(['staff'])">
                <!-- 会员管理相关页面 -->
                <template v-if="$route.path.includes('/member')">
                  <el-breadcrumb-item :to="{ path: '/member' }">会员管理</el-breadcrumb-item>
                  <el-breadcrumb-item v-if="$route.path.includes('/member/card-type')">会员卡类型</el-breadcrumb-item>
                  <el-breadcrumb-item v-else-if="$route.path === '/member'">会员列表</el-breadcrumb-item>
                </template>
                <!-- 课程管理相关页面 -->
                <template v-else-if="$route.path.includes('/course') || $route.path.includes('/schedule')">
                  <el-breadcrumb-item :to="{ path: '/course' }">课程管理</el-breadcrumb-item>
                  <el-breadcrumb-item v-if="$route.path.includes('/schedule')">排课管理</el-breadcrumb-item>
                  <el-breadcrumb-item v-else-if="$route.path === '/course'">课程列表</el-breadcrumb-item>
                </template>
                <!-- 器械管理相关页面 -->
                <template v-else-if="$route.path.includes('/equipment') && !$route.path.includes('/member-equipment')">
                  <el-breadcrumb-item :to="{ path: '/equipment' }">器械管理</el-breadcrumb-item>
                  <el-breadcrumb-item v-if="$route.path.includes('/equipment-repair')">维修记录</el-breadcrumb-item>
                  <el-breadcrumb-item v-else-if="$route.path === '/equipment'">器械列表</el-breadcrumb-item>
                </template>
                <!-- 系统管理相关页面 -->
                <template v-else-if="$route.path.includes('/user') || $route.path.includes('/log')">
                  <el-breadcrumb-item :to="{ path: '/user' }">系统管理</el-breadcrumb-item>
                  <el-breadcrumb-item v-if="$route.path.includes('/log')">操作日志</el-breadcrumb-item>
                  <el-breadcrumb-item v-else-if="$route.path === '/user'">用户管理</el-breadcrumb-item>
                </template>
                <!-- 其他管理员页面 -->
                <template v-else>
                  <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
                </template>
              </template>
              
              <!-- 会员端页面 -->
              <template v-else-if="hasPermission(['member'])">
                <!-- 会员中心相关页面 -->
                <template v-if="$route.path.includes('/member-courses') || $route.path.includes('/member-card') || $route.path.includes('/member-equipment')">
                  <el-breadcrumb-item :to="{ path: '/member-courses' }">会员中心</el-breadcrumb-item>
                  <el-breadcrumb-item v-if="$route.path.includes('/member-card')">我的会员卡</el-breadcrumb-item>
                  <el-breadcrumb-item v-else-if="$route.path.includes('/member-courses')">课程预约</el-breadcrumb-item>
                  <el-breadcrumb-item v-else-if="$route.path.includes('/member-equipment')">
                    <template v-if="$route.path.includes('/member-equipment/usage')">
                      <el-breadcrumb-item :to="{ path: '/member-equipment' }">器械查看</el-breadcrumb-item>
                      <el-breadcrumb-item>使用记录</el-breadcrumb-item>
                    </template>
                    <template v-else-if="$route.path.includes('/member-equipment/detail')">
                      <el-breadcrumb-item :to="{ path: '/member-equipment' }">器械查看</el-breadcrumb-item>
                      <el-breadcrumb-item>器械详情</el-breadcrumb-item>
                    </template>
                    <template v-else>
                      器械查看
                    </template>
                  </el-breadcrumb-item>
                </template>
                <!-- 我的预约 -->
                <template v-else-if="$route.path.includes('/my-appointment')">
                  <el-breadcrumb-item :to="{ path: '/my-appointment' }">我的预约</el-breadcrumb-item>
                </template>
                <!-- 其他会员页面 -->
                <template v-else>
                  <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
                </template>
              </template>
              
              <!-- 教练端页面 -->
              <template v-else-if="hasPermission(['coach'])">
                <!-- 我的课程 -->
                <template v-if="$route.path.includes('/coach-schedule')">
                  <el-breadcrumb-item :to="{ path: '/coach-schedule' }">我的课程</el-breadcrumb-item>
                </template>
                <!-- 签到确认 -->
                <template v-else-if="$route.path.includes('/coach-checkin')">
                  <el-breadcrumb-item :to="{ path: '/coach-checkin' }">签到确认</el-breadcrumb-item>
                </template>
                <!-- 器械相关页面 -->
                <template v-else-if="$route.path.includes('/member-equipment')">
                  <el-breadcrumb-item :to="{ path: '/member-equipment' }">器械查看</el-breadcrumb-item>
                  <el-breadcrumb-item v-if="$route.path.includes('/member-equipment/usage')">使用记录</el-breadcrumb-item>
                  <el-breadcrumb-item v-else-if="$route.path.includes('/member-equipment/detail')">器械详情</el-breadcrumb-item>
                </template>
                <!-- 其他教练页面 -->
                <template v-else>
                  <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
                </template>
              </template>
              
              <!-- 其他页面 -->
              <template v-else>
                <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
              </template>
            </el-breadcrumb>
          </div>
          
          <div class="header-right">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="36" :src="userInfo.avatar || defaultAvatar">
                  {{ userInfo.realName?.charAt(0) || 'U' }}
                </el-avatar>
                <span class="username">{{ userInfo.realName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><UserFilled /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="layout-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { 
  Trophy, HomeFilled, User, Reading, Avatar, Box, Tickets, 
  Wallet, Setting, Fold, Expand, ArrowDown, UserFilled, 
  SwitchButton, List, Calendar, CircleCheck, DataAnalysis, CreditCard
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { logout } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI1MCIgZmlsbD0iIzY2N2VlYSIvPjx0ZXh0IHg9IjUwIiB5PSI2NSIgZm9udC1zaXplPSI0MCIgZmlsbD0iI2ZmZiIgdGV4dC1hbmNob3I9Im1pZGRsZSI+VTwvdGV4dD48L3N2Zz4='

const activeMenu = computed(() => route.path)
const userInfo = computed(() => userStore.userInfo)

const defaultOpeneds = computed(() => {
  const path = route.path
  const openedMenus = []
  if (path.includes('/member')) {
    openedMenus.push('member-mgmt')
  }
  if (path.includes('/course') || path.includes('/schedule')) {
    openedMenus.push('course-mgmt')
  }
  if (path.includes('/equipment') && !path.includes('/member-equipment')) {
    openedMenus.push('equipment-mgmt')
  }
  if (path.includes('/user') || path.includes('/log')) {
    openedMenus.push('system-mgmt')
  }
  if (path.includes('/member-courses') || path.includes('/member-card') || path.includes('/member-equipment')) {
    openedMenus.push('member-center')
  }
  return openedMenus
})

const hasPermission = (roles) => {
  return roles.includes(userInfo.value.role)
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await logout()
      userStore.logout()
      router.push('/login')
    } catch (error) {
      if (error !== 'cancel') {
        console.error(error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
  
  .el-container {
    height: 100%;
  }
}

.layout-aside {
  background-color: #f8f9fa;
  transition: width 0.3s;
  border-right: 1px solid #e9ecef;
  
  .logo {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #495057;
    font-size: 20px;
    font-weight: 600;
    border-bottom: 1px solid #e9ecef;
    
    .el-icon {
      color: #007bff;
      font-size: 26px;
    }
    
    span {
      margin-left: 12px;
      white-space: nowrap;
    }
  }
  
  .el-menu {
    border-right: none;
  }
  
  .el-menu-item.is-active {
    background: linear-gradient(90deg, #e3f2fd 0%, #bbdefb 100%) !important;
  }
  
  .el-sub-menu .el-menu-item {
    min-width: auto;
  }
}

.layout-header {
  background: #f8f9fa;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  height: 64px;
  border-bottom: 1px solid #e9ecef;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .collapse-btn {
      font-size: 22px;
      cursor: pointer;
      margin-right: 18px;
      color: #6c757d;
      
      &:hover {
        color: #007bff;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      
      .username {
        margin: 0 10px;
        color: #495057;
        font-size: 16px;
      }
    }
  }
}

.layout-main {
  background: #fafbfc;
  padding: 24px;
  overflow-y: auto;
}
</style>
