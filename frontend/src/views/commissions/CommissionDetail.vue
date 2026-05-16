<template>
  <div class="commission-detail">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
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
        <el-form-item label="月份">
          <el-date-picker
            v-model="filterForm.month"
            type="month"
            placeholder="选择月份"
            style="width: 150px;"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
            <el-option label="全部" value="" />
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已结算" value="settled" />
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
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>提成明细</span>
          <el-button type="success" @click="$router.push('/commissions/settle')">
            <el-icon><Coin /></el-icon>
            结算
          </el-button>
        </div>
      </template>
      
      <el-table :data="commissions" v-loading="loading" stripe>
        <el-table-column prop="employee_name" label="员工" width="120" />
        <el-table-column prop="order_no" label="订单号" width="180" />
        <el-table-column prop="product_name" label="商品" width="150" />
        <el-table-column prop="order_amount" label="订单金额" width="120">
          <template #default="{ row }">
            <span style="color: #27ae60; font-weight: 600;">¥{{ row.order_amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="commission_rate" label="提成比例" width="100">
          <template #default="{ row }">
            {{ row.commission_rate }}%
          </template>
        </el-table-column>
        <el-table-column prop="commission" label="提成金额" width="120">
          <template #default="{ row }">
            <span style="color: #f39c12; font-weight: 600;">¥{{ row.commission }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deduct_amount" label="扣除金额" width="120">
          <template #default="{ row }">
            <span style="color: #e74c3c;">¥{{ row.deduct_amount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="final_commission" label="实际提成" width="120">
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
        <el-table-column prop="created_at" label="创建时间" width="180" />
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useCommissionStore } from '@/stores/commission'
import { getEmployees } from '@/api'
import { Search, Refresh, Coin } from '@element-plus/icons-vue'

const commissionStore = useCommissionStore()

const commissions = ref([])
const employees = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filterForm = reactive({
  employee_id: '',
  month: '',
  status: ''
})

const fetchCommissions = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ...filterForm
    }
    if (filterForm.month) {
      params.month = new Date(filterForm.month).toISOString().slice(0, 7)
    }
    const result = await commissionStore.getCommissions(params)
    commissions.value = result.data || result
    total.value = result.total || commissions.value.length
  } catch (error) {
    console.error('Failed to fetch commissions:', error)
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
  currentPage.value = 1
  fetchCommissions()
}

const handleReset = () => {
  filterForm.employee_id = ''
  filterForm.month = ''
  filterForm.status = ''
  handleFilter()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchCommissions()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchCommissions()
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    confirmed: 'primary',
    settled: 'success'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    pending: '待确认',
    confirmed: '已确认',
    settled: '已结算'
  }
  return texts[status] || status
}

onMounted(() => {
  fetchCommissions()
  fetchEmployees()
})
</script>

<style scoped>
.commission-detail {
  padding: 20px;
}

.filter-card,
.table-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
