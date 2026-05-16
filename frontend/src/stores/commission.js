import { defineStore } from 'pinia'
import { ref } from 'vue'
import { 
  getCommissions as apiGetCommissions, 
  getPendingCommissions as apiGetPendingCommissions,
  settleCommissions as apiSettleCommissions,
  getCommissionDetail as apiGetCommissionDetail
} from '@/api'

export const useCommissionStore = defineStore('commission', () => {
  const commissions = ref([])
  const pendingCommissions = ref([])
  const currentCommission = ref(null)
  const loading = ref(false)

  const getCommissions = async (params) => {
    loading.value = true
    try {
      const response = await apiGetCommissions(params)
      commissions.value = response.data || response
      return commissions.value
    } catch (error) {
      console.error('Failed to get commissions:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const getPendingCommissions = async () => {
    loading.value = true
    try {
      const response = await apiGetPendingCommissions()
      pendingCommissions.value = response.data || response
      return pendingCommissions.value
    } catch (error) {
      console.error('Failed to get pending commissions:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const settleCommissions = async (commissionIds) => {
    loading.value = true
    try {
      const response = await apiSettleCommissions(commissionIds)
      return response
    } catch (error) {
      console.error('Failed to settle commissions:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const getCommissionDetail = async (commissionId) => {
    loading.value = true
    try {
      const response = await apiGetCommissionDetail(commissionId)
      currentCommission.value = response.data || response
      return currentCommission.value
    } catch (error) {
      console.error('Failed to get commission detail:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  return {
    commissions,
    pendingCommissions,
    currentCommission,
    loading,
    getCommissions,
    getPendingCommissions,
    settleCommissions,
    getCommissionDetail
  }
})
