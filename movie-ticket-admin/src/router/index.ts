import { createRouter, createWebHistory } from 'vue-router'
import { useAdminStore } from '@/store/admin'

const routes = [
  {
    path: '/login',
    name: 'AdminLogin',
    component: () => import('@/views/Login.vue'),
    meta: { title: '管理员登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    meta: { title: '管理员后台', requiresAuth: true },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'films',
        name: 'AdminFilms',
        component: () => import('@/views/Films.vue'),
        meta: { title: '影片管理' }
      },
      {
        path: 'cinemas',
        name: 'AdminCinemas',
        component: () => import('@/views/Cinemas.vue'),
        meta: { title: '影院管理' }
      },
      {
        path: 'halls',
        name: 'AdminHalls',
        component: () => import('@/views/Halls.vue'),
        meta: { title: '影厅管理' }
      },
      {
        path: 'system',
        name: 'AdminSystem',
        component: () => import('@/views/System.vue'),
        meta: { title: '系统配置' }
      },
      {
        path: 'schedules',
        name: 'AdminSchedules',
        component: () => import('@/views/Schedules.vue'),
        meta: { title: '排片管理' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/Orders.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'refunds',
        name: 'AdminRefunds',
        component: () => import('@/views/Refunds.vue'),
        meta: { title: '退票管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'admins',
        name: 'Admins',
        component: () => import('@/views/Admins.vue'),
        meta: { title: '管理员管理' }
      },
      {
        path: 'banners',
        name: 'AdminBanners',
        component: () => import('@/views/Banners.vue'),
        meta: { title: '轮播图管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const adminStore = useAdminStore()
  const requiresAuth = to.meta.requiresAuth

  if (requiresAuth !== false && !adminStore.token) {
    return '/login'
  } else if (to.path === '/login' && adminStore.token) {
    return '/dashboard'
  } else if (adminStore.token) {
    const isValid = adminStore.checkTokenExpiry()
    if (!isValid && requiresAuth !== false) {
      return '/login'
    }
  }
  return true
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '电影票务系统'} - 管理员后台`
})

export default router
