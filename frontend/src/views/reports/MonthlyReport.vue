<template>
  <div class="monthly-report">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="月份">
          <el-date-picker
            v-model="filterForm.month"
            type="month"
            placeholder="选择月份"
            style="width: 150px;"
          />
        </el-form-item>
        <el-form-item label="员工">
          <el-select v-model="filterForm.employee_id" placeholder="全部员工" clearable style="width: 200px;">
            <el-option
              v-for="employee in employees"
              :key="employee.id"
              :label="employee.name"
              :value="employee.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleFilter">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #3498db;">
            <el-icon :size="32"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">总订单数</div>
            <div class="stat-value">{{ stats.totalOrders || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #27ae60;">
            <el-icon :size="32"><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">月销售额</div>
            <div class="stat-value">¥{{ stats.totalSales || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #f39c12;">
            <el-icon :size="32"><Coin /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">月提成总额</div>
            <div class="stat-value">¥{{ stats.totalCommission || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #9b59b6;">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">员工数</div>
            <div class="stat-value">{{ stats.employeeCount || 0 }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <template #header>
        <span>月度提成报表</span>
      </template>
      
      <el-table :data="reportData" v-loading="loading" stripe>
        <el-table-column prop="employee_name" label="员工" width="120" />
        <el-table-column prop="month" label="月份" width="120" />
        <el-table-column prop="order_count" label="订单数" width="100" />
        <el-table-column prop="sales_amount" label="销售额" width="120">
          <template #default="{ row }">
            <span style="color: #27ae60; font-weight: 600;">¥{{ row.sales_amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="commission" label="提成" width="120">
          <template #default="{ row }">
            <span style="color: #f39c12; font-weight: 600;">¥{{ row.commission }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deduct_amount" label="扣除" width="120">
          <template #default="{ row }">
            <span style="color: #e74c3c;">¥{{ row.deduct_amount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="final_commission" label="实发" width="120">
          <template #default="{ row }">
            <span style="color: #3498db; font-weight: 600;">¥{{ row.final_commission }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="settle_date" label="结算日期" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMonthlyReport, getEmployees } from '@/api'
import { Search, Refresh, Download, ShoppingCart, Money, Coin, User } from '@element-plus/icons-vue'

const reportData = ref([])
const employees = ref([])
const loading = ref(false)
const stats = ref({})

const filterForm = reactive({
  month: new Date(),
  employee_id: ''
})

const fetchReport = async () => {
  loading.value = true
  try {
    const params = {}
    if (filterForm.month) {
      params.month = new Date(filterForm.month).toISOString().slice(0, 7)
    }
    if (filterForm.employee_id) {
      params.employee_id = filterForm.employee_id
    }
    const response = await getMonthlyReport(params)
    reportData.value = response.data || response
    stats.value = response.stats || {}
  } catch (error) {
    console.error('Failed to fetch monthly report:', error)
  } finally {
    loading.value = false
  }
}

const fetchEmployees = async () => {
  try {
    const response = await getEmployees({ status: 'active' })
    employees.value = response.data || response
  } catch (error) {
    console.error('Failed to fetch employees:', error)
  }
}

const handleFilter = () => {
  fetchReport()
}

const handleReset = () => {
  filterForm.month = new Date()
  filterForm.employee_id = ''
  handleFilter()
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    settled: 'success'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    pending: '待结算',
    settled: '已结算'
  }
  return texts[status] || status
}

onMounted(() => {
  fetchReport()
  fetchEmployees()
})
</script>

<style scoped>
.monthly-report {
  padding: 20px;
}

.filter-card,
.table-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.stat-card {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  margin-right: 16px;
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #1e3a5f;
}
</style>
