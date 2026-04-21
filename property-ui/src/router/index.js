import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: 'XX小区', public: true }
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
        meta: { title: '首页' }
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
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard - public access + login check + role check
router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 小区物业管理系统` : '小区物业管理系统'
  const token = localStorage.getItem('token')

  // 公共页面直接放行
  if (to.meta.public) {
    next()
    return
  }

  // 未登录用户跳转到公共首页
  if (!token) {
    next('/home')
    return
  }

  // 根路径重定向到 dashboard
  if (to.path === '/') {
    next('/dashboard')
    return
  }

  // 角色守卫：检查路由是否需要特定角色
  if (to.meta.roles) {
    const userStore = useUserStore()

    // 刷新场景下 userInfo 可能尚未加载
    if (!userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch (e) {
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
