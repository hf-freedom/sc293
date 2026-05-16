import { defineStore } from 'pinia'
import { ref } from 'vue'
import { 
  getOrders as apiGetOrders, 
  createOrder as apiCreateOrder, 
  completeOrder as apiCompleteOrder,
  cancelOrder as apiCancelOrder,
  getOrderDetail as apiGetOrderDetail
} from '@/api'

export const useOrderStore = defineStore('order', () => {
  const orders = ref([])
  const currentOrder = ref(null)
  const loading = ref(false)

  const getOrders = async (params) => {
    loading.value = true
    try {
      const response = await apiGetOrders(params)
      orders.value = response.data || response
      return orders.value
    } catch (error) {
      console.error('Failed to get orders:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const createOrder = async (orderData) => {
    loading.value = true
    try {
      const response = await apiCreateOrder(orderData)
      return response
    } catch (error) {
      console.error('Failed to create order:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const completeOrder = async (orderId) => {
    loading.value = true
    try {
      const response = await apiCompleteOrder(orderId)
      const index = orders.value.findIndex(o => o.id === orderId)
      if (index !== -1) {
        orders.value[index] = { ...orders.value[index], status: 'completed' }
      }
      return response
    } catch (error) {
      console.error('Failed to complete order:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const cancelOrder = async (orderId) => {
    loading.value = true
    try {
      const response = await apiCancelOrder(orderId)
      const index = orders.value.findIndex(o => o.id === orderId)
      if (index !== -1) {
        orders.value[index] = { ...orders.value[index], status: 'cancelled' }
      }
      return response
    } catch (error) {
      console.error('Failed to cancel order:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const getOrderDetail = async (orderId) => {
    loading.value = true
    try {
      const response = await apiGetOrderDetail(orderId)
      currentOrder.value = response.data || response
      return currentOrder.value
    } catch (error) {
      console.error('Failed to get order detail:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  return {
    orders,
    currentOrder,
    loading,
    getOrders,
    createOrder,
    completeOrder,
    cancelOrder,
    getOrderDetail
  }
})
