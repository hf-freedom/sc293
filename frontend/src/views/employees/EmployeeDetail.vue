<template>
  <div class="employee-detail">
    <el-button @click="$router.push('/employees')" style="margin-bottom: 20px;">
      <el-icon><ArrowLeft /></el-icon>
      返回列表
    </el-button>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="info-card">
          <template #header>
            <span>基本信息</span>
          </template>
          <el-descriptions :column="1" border v-if="employee">
            <el-descriptions-item label="工号">{{ employee.employee_no }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ employee.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ employee.phone }}</el-descriptions-item>
            <el-descriptions-item label="职位">{{ employee.position }}</el-descriptions-item>
            <el-descriptions-item label="部门">{{ employee.department }}</el-descriptions-item>
            <el-descriptions-item label="入职日期">{{ employee.join_date }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(employee.status)">
                {{ getStatusText(employee.status) }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="stats-card">
          <template #header>
            <span>业绩统计</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-label">累计订单</div>
                <div class="stat-value">{{ stats.totalOrders || 0 }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-label">累计销售额</div>
                <div class="stat-value" style="color: #27ae60;">¥{{ stats.totalSales || 0 }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-item">
                <div class="stat-label">累计提成</div>
                <div class="stat-value" style="color: #f39c12;">¥{{ stats.totalCommission || 0 }}</div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <el-card class="table-card" style="margin-top: 20px;">
          <template #header>
            <span>提成记录</span>
          </template>
          <el-table :data="commissions" v-loading="loading" stripe>
            <el-table-column prop="month" label="月份" width="120" />
            <el-table-column prop="order_count" label="订单数" width="100" />
            <el-table-column prop="sales_amount" label="销售额" width="120">
              <template #default="{ row }">
                ¥{{ row.sales_amount }}
              </template>
            </el-table-column>
            <el-table-column prop="commission" label="提成金额" width="120">
              <template #default="{ row }">
                <span style="color: #f39c12; font-weight: 600;">¥{{ row.commission }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getCommissionStatusType(row.status)">
                  {{ getCommissionStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="settle_date" label="结算日期" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useEmployeeStore } from '@/stores/employee'
import { getCommissions } from '@/api'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const employeeStore = useEmployeeStore()

const employee = ref(null)
const commissions = ref([])
const stats = ref({})
const loading = ref(false)

const fetchEmployeeDetail = async () => {
  loading.value = true
  try {
    employee.value = await employeeStore.getEmployeeDetail(route.params.id)
    stats.value = employee.value.stats || {}
  } catch (error) {
    console.error('Failed to fetch employee detail:', error)
  } finally {
    loading.value = false
  }
}

const fetchCommissions = async () => {
  try {
    const response = await getCommissions({ employee_id: route.params.id })
    commissions.value = response.data || response
  } catch (error) {
    console.error('Failed to fetch commissions:', error)
  }
}

const getStatusType = (status) => {
  const types = {
    active: 'success',
    resigned: 'info'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    active: '在职',
    resigned: '离职'
  }
  return texts[status] || status
}

const getCommissionStatusType = (status) => {
  const types = {
    pending: 'warning',
    settled: 'success'
  }
  return types[status] || ''
}

const getCommissionStatusText = (status) => {
  const texts = {
    pending: '待结算',
    settled: '已结算'
  }
  return texts[status] || status
}

onMounted(() => {
  fetchEmployeeDetail()
  fetchCommissions()
})
</script>

<style scoped>
.employee-detail {
  padding: 20px;
}

.info-card,
.stats-card,
.table-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-item {
  text-align: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #1e3a5f;
}
</style>
