import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '社区门户', public: true }
  },
  {
    path: '/login',
    redirect: '/home'
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', roles: [1] }
      },
      {
        path: 'building',
        name: 'Building',
        component: () => import('@/views/house/building.vue'),
        meta: { title: '楼栋管理', roles: [1, 2] }
      },
      {
        path: 'house',
        name: 'House',
        component: () => import('@/views/house/index.vue'),
        meta: { title: '房屋管理', roles: [1, 2] }
      },
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('@/views/notice/index.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/index.vue'),
        meta: { title: '消息中心' }
      },
      {
        path: 'repair',
        name: 'Repair',
        component: () => import('@/views/repair/index.vue'),
        meta: { title: '报修管理' }
      },
      {
        path: 'parking',
        name: 'Parking',
        component: () => import('@/views/parking/index.vue'),
        meta: { title: '车位管理', roles: [1, 2] }
      },
      {
        path: 'visitor',
        name: 'Visitor',
        component: () => import('@/views/visitor/index.vue'),
        meta: { title: '访客登记' }
      },
      {
        path: 'fee',
        name: 'Fee',
        component: () => import('@/views/fee/index.vue'),
        meta: { title: '费用管理' }
      },
      {
        path: 'complaint',
        name: 'Complaint',
        component: () => import('@/views/complaint/index.vue'),
        meta: { title: '投诉建议' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: { title: '数据统计', roles: [1, 2] }
      },
      {
        path: 'operations',
        name: 'Operations',
        component: () => import('@/views/operations/index.vue'),
        meta: { title: '运营日志', roles: [1, 2] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 小区物业管理系统` : '小区物业管理系统'
  const token = localStorage.getItem('token')

  if (to.meta.public) {
    next()
    return
  }

  if (!token) {
    next('/home')
    return
  }

  if (to.path === '/') {
    next('/dashboard')
    return
  }

  if (to.meta.roles) {
    const userStore = useUserStore()

    if (!userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch (error) {
        next('/home')
        return
      }
    }

    const roleId = userStore.userInfo?.roleId
    if (!to.meta.roles.includes(roleId)) {
      next('/dashboard')
      return
    }
  }

  next()
})

export default router
