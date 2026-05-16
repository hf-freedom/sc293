import { defineStore } from 'pinia'
import { ref } from 'vue'
import { 
  getEmployees as apiGetEmployees, 
  createEmployee as apiCreateEmployee, 
  updateEmployee as apiUpdateEmployee,
  resignEmployee as apiResignEmployee,
  getEmployeeDetail as apiGetEmployeeDetail
} from '@/api'

export const useEmployeeStore = defineStore('employee', () => {
  const employees = ref([])
  const currentEmployee = ref(null)
  const loading = ref(false)

  const getEmployees = async (params) => {
    loading.value = true
    try {
      const response = await apiGetEmployees(params)
      employees.value = response.data || response
      return employees.value
    } catch (error) {
      console.error('Failed to get employees:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const createEmployee = async (employeeData) => {
    loading.value = true
    try {
      const response = await apiCreateEmployee(employeeData)
      return response
    } catch (error) {
      console.error('Failed to create employee:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const updateEmployee = async (employeeId, employeeData) => {
    loading.value = true
    try {
      const response = await apiUpdateEmployee(employeeId, employeeData)
      const index = employees.value.findIndex(e => e.id === employeeId)
      if (index !== -1) {
        employees.value[index] = { ...employees.value[index], ...employeeData }
      }
      return response
    } catch (error) {
      console.error('Failed to update employee:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const resignEmployee = async (employeeId) => {
    loading.value = true
    try {
      const response = await apiResignEmployee(employeeId)
      const index = employees.value.findIndex(e => e.id === employeeId)
      if (index !== -1) {
        employees.value[index] = { ...employees.value[index], status: 'resigned' }
      }
      return response
    } catch (error) {
      console.error('Failed to resign employee:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const getEmployeeDetail = async (employeeId) => {
    loading.value = true
    try {
      const response = await apiGetEmployeeDetail(employeeId)
      currentEmployee.value = response.data || response
      return currentEmployee.value
    } catch (error) {
      console.error('Failed to get employee detail:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  return {
    employees,
    currentEmployee,
    loading,
    getEmployees,
    createEmployee,
    updateEmployee,
    resignEmployee,
    getEmployeeDetail
  }
})
