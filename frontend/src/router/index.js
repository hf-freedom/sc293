import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue')
      },
      {
        path: 'orders',
        name: 'OrderList',
        component: () => import('@/views/orders/OrderList.vue')
      },
      {
        path: 'orders/create',
        name: 'OrderCreate',
        component: () => import('@/views/orders/OrderCreate.vue')
      },
      {
        path: 'returns',
        name: 'ReturnList',
        component: () => import('@/views/returns/ReturnList.vue')
      },
      {
        path: 'employees',
        name: 'EmployeeList',
        component: () => import('@/views/employees/EmployeeList.vue')
      },
      {
        path: 'employees/:id',
        name: 'EmployeeDetail',
        component: () => import('@/views/employees/EmployeeDetail.vue')
      },
      {
        path: 'products',
        name: 'ProductList',
        component: () => import('@/views/products/ProductList.vue')
      },
      {
        path: 'commissions',
        name: 'CommissionDetail',
        component: () => import('@/views/commissions/CommissionDetail.vue')
      },
      {
        path: 'commissions/settle',
        name: 'CommissionSettle',
        component: () => import('@/views/commissions/CommissionSettle.vue')
      },
      {
        path: 'reports/daily',
        name: 'DailyReport',
        component: () => import('@/views/reports/DailyReport.vue')
      },
      {
        path: 'reports/monthly',
        name: 'MonthlyReport',
        component: () => import('@/views/reports/MonthlyReport.vue')
      },
      {
        path: 'reports/abnormal',
        name: 'AbnormalReport',
        component: () => import('@/views/reports/AbnormalReport.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  if (to.meta.requiresAuth !== false && !authStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && authStore.isLoggedIn) {
    next('/')
  } else {
    next()
  }
})

export default router
