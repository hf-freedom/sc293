import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const API_BASE_URL = 'http://localhost:8006/api'

const instance = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

instance.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    if (error.response) {
      if (error.response.status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/login')
        ElMessage.error('登录已过期，请重新登录')
      } else {
        ElMessage.error(error.response.data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export const login = (username, password) => {
  return instance.post('/auth/login', { username, password })
}

export const logout = () => {
  return instance.post('/auth/logout')
}

export const getEmployees = (params) => {
  return instance.get('/employees', { params })
}

export const createEmployee = (data) => {
  return instance.post('/employees', data)
}

export const updateEmployee = (id, data) => {
  return instance.put(`/employees/${id}`, data)
}

export const resignEmployee = (id) => {
  return instance.post(`/employees/${id}/resign`)
}

export const getEmployeeDetail = (id) => {
  return instance.get(`/employees/${id}`)
}

export const getProducts = (params) => {
  return instance.get('/products', { params })
}

export const createProduct = (data) => {
  return instance.post('/products', data)
}

export const updateProduct = (id, data) => {
  return instance.put(`/products/${id}`, data)
}

export const getOrders = (params) => {
  return instance.get('/orders', { params })
}

export const createOrder = (data) => {
  return instance.post('/orders', data)
}

export const completeOrder = (id) => {
  return instance.post(`/orders/${id}/complete`)
}

export const cancelOrder = (id) => {
  return instance.post(`/orders/${id}/cancel`)
}

export const getOrderDetail = (id) => {
  return instance.get(`/orders/${id}`)
}

export const getReturns = (params) => {
  return instance.get('/returns', { params })
}

export const createReturn = (data) => {
  return instance.post('/returns', data)
}

export const approveReturn = (id) => {
  return instance.post(`/returns/${id}/approve`)
}

export const rejectReturn = (id) => {
  return instance.post(`/returns/${id}/reject`)
}

export const getCommissions = (params) => {
  return instance.get('/commissions', { params })
}

export const getPendingCommissions = () => {
  return instance.get('/commissions/pending')
}

export const settleCommissions = (ids) => {
  return instance.post('/commissions/settle', { ids })
}

export const getCommissionDetail = (id) => {
  return instance.get(`/commissions/${id}`)
}

export const getDailyReport = (params) => {
  return instance.get('/reports/daily', { params })
}

export const getActivities = (params) => {
  return instance.get('/activities', { params })
}

export const getMonthlyReport = (params) => {
  return instance.get('/reports/monthly', { params })
}

export const getAbnormalReport = (params) => {
  return instance.get('/reports/abnormal', { params })
}

export const getDashboardStats = () => {
  return instance.get('/dashboard/stats')
}

export default instance
