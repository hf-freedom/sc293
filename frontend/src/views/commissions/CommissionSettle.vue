<template>
  <div class="commission-settle">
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
        <el-form-item label="结算月份">
          <el-date-picker
            v-model="filterForm.month"
            type="month"
            placeholder="选择月份"
            style="width: 150px;"
          />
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
          <span>待结算提成</span>
          <el-button
            type="success"
            :disabled="selectedCommissions.length === 0"
            @click="handleBatchSettle"
          >
            <el-icon><Coin /></el-icon>
            批量结算 ({{ selectedCommissions.length }})
          </el-button>
        </div>
      </template>
      
      <el-table
        :data="commissions"
        v-loading="loading"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="employee_name" label="员工" width="120" />
        <el-table-column prop="month" label="月份" width="120" />
        <el-table-column prop="order_count" label="订单数" width="100" />
        <el-table-column prop="total_sales" label="总销售额" width="120">
          <template #default="{ row }">
            <span style="color: #27ae60; font-weight: 600;">¥{{ row.total_sales }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="total_commission" label="总提成" width="120">
          <template #default="{ row }">
            <span style="color: #f39c12; font-weight: 600;">¥{{ row.total_commission }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="total_deduct" label="总扣除" width="120">
          <template #default="{ row }">
            <span style="color: #e74c3c;">¥{{ row.total_deduct || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="final_commission" label="实发金额" width="120">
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
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending' || row.status === 'confirmed'"
              type="success"
              size="small"
              @click="handleSettle(row)"
            >
              结算
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="handleViewDetail(row)"
            >
              明细
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="detailDialogVisible"
      title="提成明细"
      width="800px"
    >
      <el-table :data="detailList" stripe v-if="currentCommission">
        <el-table-column prop="order_no" label="订单号" width="180" />
        <el-table-column prop="product_name" label="商品" width="150" />
        <el-table-column prop="order_amount" label="订单金额" width="120">
          <template #default="{ row }">
            ¥{{ row.order_amount }}
          </template>
        </el-table-column>
        <el-table-column prop="commission" label="提成" width="100">
          <template #default="{ row }">
            ¥{{ row.commission }}
          </template>
        </el-table-column>
        <el-table-column prop="deduct_amount" label="扣除" width="100">
          <template #default="{ row }">
            ¥{{ row.deduct_amount || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="final_commission" label="实发">
          <template #default="{ row }">
            <span style="color: #3498db; font-weight: 600;">¥{{ row.final_commission }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useCommissionStore } from '@/stores/commission'
import { getEmployees, getCommissions } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Coin } from '@element-plus/icons-vue'

const commissionStore = useCommissionStore()

const commissions = ref([])
const employees = ref([])
const loading = ref(false)
const selectedCommissions = ref([])
const detailDialogVisible = ref(false)
const currentCommission = ref(null)
const detailList = ref([])

const filterForm = reactive({
  employee_id: '',
  month: ''
})

const fetchCommissions = async () => {
  loading.value = true
  try {
    const params = {
      status: 'pending,confirmed',
      ...filterForm
    }
    if (filterForm.month) {
      params.month = new Date(filterForm.month).toISOString().slice(0, 7)
    }
    if (filterForm.employee_id) {
      params.employee_id = filterForm.employee_id
    }
    const response = await getCommissions(params)
    commissions.value = response.data || response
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
  fetchCommissions()
}

const handleReset = () => {
  filterForm.employee_id = ''
  filterForm.month = ''
  handleFilter()
}

const handleSelectionChange = (selection) => {
  selectedCommissions.value = selection
}

const handleSettle = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认结算 ${row.employee_name} 的提成 ¥${row.final_commission}?`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await commissionStore.settleCommissions([row.id])
    ElMessage.success('结算成功')
    fetchCommissions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to settle commission:', error)
    }
  }
}

const handleBatchSettle = async () => {
  try {
    await ElMessageBox.confirm(
      `确认结算选中的 ${selectedCommissions.value.length} 条提成记录?`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const ids = selectedCommissions.value.map(c => c.id)
    await commissionStore.settleCommissions(ids)
    ElMessage.success('批量结算成功')
    selectedCommissions.value = []
    fetchCommissions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to batch settle commissions:', error)
    }
  }
}

const handleViewDetail = async (row) => {
  try {
    currentCommission.value = row
    const response = await getCommissions({ employee_id: row.employee_id, month: row.month })
    detailList.value = response.data || response
    detailDialogVisible.value = true
  } catch (error) {
    console.error('Failed to fetch commission detail:', error)
  }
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
.commission-settle {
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
