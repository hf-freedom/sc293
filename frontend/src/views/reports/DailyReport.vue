<template>
  <div class="daily-report">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="日期">
          <el-date-picker
            v-model="filterForm.date"
            type="date"
            placeholder="选择日期"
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
            <div class="stat-label">订单数</div>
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
            <div class="stat-label">总销售额</div>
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
            <div class="stat-label">总提成</div>
            <div class="stat-value">¥{{ stats.totalCommission || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #e74c3c;">
            <el-icon :size="32"><RefreshLeft /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">退货数</div>
            <div class="stat-value">{{ stats.totalReturns || 0 }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <template #header>
        <span>日业绩明细</span>
      </template>
      
      <el-table :data="reportData" v-loading="loading" stripe>
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="employee_name" label="员工" width="120" />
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
        <el-table-column prop="return_count" label="退货数" width="100" />
        <el-table-column prop="return_amount" label="退货金额" width="120">
          <template #default="{ row }">
            <span style="color: #e74c3c;">¥{{ row.return_amount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="net_sales" label="净销售额">
          <template #default="{ row }">
            <span style="color: #3498db; font-weight: 600;">¥{{ row.net_sales }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getDailyReport, getEmployees } from '@/api'
import { Search, Refresh, Download, ShoppingCart, Money, Coin, RefreshLeft } from '@element-plus/icons-vue'

const reportData = ref([])
const employees = ref([])
const loading = ref(false)
const stats = ref({})

const filterForm = reactive({
  date: new Date(),
  employee_id: ''
})

const fetchReport = async () => {
  loading.value = true
  try {
    const params = {}
    if (filterForm.date) {
      params.date = new Date(filterForm.date).toISOString().slice(0, 10)
    }
    if (filterForm.employee_id) {
      params.employee_id = filterForm.employee_id
    }
    const response = await getDailyReport(params)
    reportData.value = response.data || response
    stats.value = response.stats || {}
  } catch (error) {
    console.error('Failed to fetch daily report:', error)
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
  filterForm.date = new Date()
  filterForm.employee_id = ''
  handleFilter()
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

onMounted(() => {
  fetchReport()
  fetchEmployees()
})
</script>

<style scoped>
.daily-report {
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
