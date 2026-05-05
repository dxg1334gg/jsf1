import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'member',
        name: 'Member',
        component: () => import('@/views/member/index.vue'),
        meta: { title: '会员管理', icon: 'User' },
        children: [
          {
            path: 'card-type',
            name: 'CardType',
            component: () => import('@/views/card-type/index.vue'),
            meta: { title: '会员卡类型', icon: 'Postcard' }
          }
        ]
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('@/views/course/index.vue'),
        meta: { title: '课程管理', icon: 'Reading' }
      },
      {
        path: 'schedule',
        name: 'Schedule',
        component: () => import('@/views/schedule/index.vue'),
        meta: { title: '排课管理', icon: 'Calendar' }
      },
      {
        path: 'coach',
        name: 'Coach',
        component: () => import('@/views/coach/index.vue'),
        meta: { title: '教练管理', icon: 'Avatar' }
      },
      {
        path: 'equipment',
        name: 'Equipment',
        component: () => import('@/views/equipment/index.vue'),
        meta: { title: '器械管理', icon: 'Box' }
      },
      {
        path: 'equipment-repair',
        name: 'EquipmentRepair',
        component: () => import('@/views/equipment-repair/index.vue'),
        meta: { title: '维修记录', icon: 'Tools' }
      },
      {
        path: 'appointment',
        name: 'Appointment',
        component: () => import('@/views/appointment/index.vue'),
        meta: { title: '预约管理', icon: 'Tickets' }
      },
      {
        path: 'my-appointment',
        name: 'MyAppointment',
        component: () => import('@/views/my-appointment/index.vue'),
        meta: { title: '我的预约', icon: 'List' }
      },
      {
        path: 'coach-schedule',
        name: 'CoachSchedule',
        component: () => import('@/views/coach-schedule/index.vue'),
        meta: { title: '我的课程', icon: 'Calendar' }
      },
      {
        path: 'coach-checkin',
        name: 'CoachCheckin',
        component: () => import('@/views/coach-checkin/index.vue'),
        meta: { title: '签到确认', icon: 'CircleCheck' }
      },
      {
        path: 'payment',
        name: 'Payment',
        component: () => import('@/views/payment/index.vue'),
        meta: { title: '收费管理', icon: 'Wallet' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('@/views/log/index.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'UserFilled' }
      },
      {
        path: 'member-courses',
        name: 'MemberCourses',
        component: () => import('@/views/member-courses/index.vue'),
        meta: { title: '课程预约', icon: 'Reading' }
      },
      {
        path: 'member-card',
        name: 'MemberCard',
        component: () => import('@/views/member-card/index.vue'),
        meta: { title: '我的会员卡', icon: 'CreditCard' }
      },
      {
        path: 'member-equipment',
        name: 'MemberEquipment',
        component: () => import('@/views/member-equipment/index.vue'),
        meta: { title: '器械查看', icon: 'Box' },
        children: [
          {
            path: 'detail/:id',
            name: 'MemberEquipmentDetail',
            component: () => import('@/views/member-equipment/detail.vue'),
            meta: { title: '器械详情' }
          },
          {
            path: 'usage',
            name: 'MemberEquipmentUsage',
            component: () => import('@/views/member-equipment/usage.vue'),
            meta: { title: '使用记录' }
          }
        ]
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 健身房管理系统` : '健身房管理系统'
  
  const userStore = useUserStore()
  const token = userStore.token || localStorage.getItem('token')
  
  if (!token && to.path !== '/login' && to.path !== '/register') {
    next('/login')
  } else {
    next()
  }
})

export default router
