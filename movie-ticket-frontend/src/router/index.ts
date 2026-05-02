import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/auth/ForgotPassword.vue'),
    meta: { title: '忘记密码', requiresAuth: false }
  },
  {
    path: '/films',
    name: 'FilmList',
    component: () => import('@/views/film/FilmList.vue'),
    meta: { title: '影片列表' }
  },
  {
    path: '/films/:id',
    name: 'FilmDetail',
    component: () => import('@/views/film/FilmDetail.vue'),
    meta: { title: '影片详情' }
  },
  {
    path: '/cinemas',
    name: 'CinemaList',
    component: () => import('@/views/cinema/CinemaList.vue'),
    meta: { title: '影院列表' }
  },
  {
    path: '/cinemas/:id',
    name: 'CinemaDetail',
    component: () => import('@/views/cinema/CinemaDetail.vue'),
    meta: { title: '影院详情' }
  },
  {
    path: '/schedules',
    name: 'ScheduleList',
    component: () => import('@/views/seat/ScheduleList.vue'),
    meta: { title: '排片列表' }
  },
  {
    path: '/seat/:scheduleId',
    name: 'SeatSelection',
    component: () => import('@/views/seat/SeatSelection.vue'),
    meta: { title: '选座', requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('@/views/order/OrderList.vue'),
    meta: { title: '我的订单', requiresAuth: true }
  },
  {
    path: '/orders/confirm',
    name: 'OrderConfirm',
    component: () => import('@/views/order/OrderConfirm.vue'),
    meta: { title: '确认订单', requiresAuth: true }
  },
  {
    path: '/orders/result',
    name: 'PaymentResult',
    component: () => import('@/views/order/PaymentResult.vue'),
    meta: { title: '支付结果', requiresAuth: true }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('@/views/order/OrderDetail.vue'),
    meta: { title: '订单详情', requiresAuth: true }
  },
  {
    path: '/refund/apply',
    name: 'RefundApply',
    component: () => import('@/views/order/RefundApply.vue'),
    meta: { title: '申请退票', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/user/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/password',
    name: 'ChangePassword',
    component: () => import('@/views/user/ChangePassword.vue'),
    meta: { title: '修改密码', requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/user/Favorites.vue'),
    meta: { title: '我的收藏', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth

  if (requiresAuth !== false && !userStore.token) {
    next('/login')
  } else if (
    (to.path === '/login' || to.path === '/register' || to.path === '/forgot-password') &&
    userStore.token
  ) {
    next('/')
  } else if (userStore.token) {
    const isValid = userStore.checkTokenExpiry()
    if (!isValid && requiresAuth !== false) {
      next('/login')
    } else {
      next()
    }
  } else {
    next()
  }
})

router.afterEach(to => {
  document.title = `${to.meta.title || '电影票务系统'} - 电影票务系统`
})

export default router
