<template>
  <div class="abnormal-report">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="异常类型">
          <el-select v-model="filterForm.type" placeholder="全部类型" clearable>
            <el-option label="全部" value="" />
            <el-option label="退货" value="return" />
            <el-option label="取消" value="cancelled" />
            <el-option label="超时" value="timeout" />
            <el-option label="异常金额" value="amount" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px;"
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
          <div class="stat-icon" style="background-color: #e74c3c;">
            <el-icon :size="32"><Warning /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">异常总数</div>
            <div class="stat-value">{{ stats.totalAbnormal || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #f39c12;">
            <el-icon :size="32"><RefreshLeft /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">退货异常</div>
            <div class="stat-value">{{ stats.returnAbnormal || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #95a5a6;">
            <el-icon :size="32"><CloseBold /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">取消异常</div>
            <div class="stat-value">{{ stats.cancelAbnormal || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #9b59b6;">
            <el-icon :size="32"><Coin /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">损失金额</div>
            <div class="stat-value">¥{{ stats.lostAmount || 0 }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <template #header>
        <span>异常订单列表</span>
      </template>
      
      <el-table :data="reportData" v-loading="loading" stripe>
        <el-table-column prop="order_no" label="订单号" width="180" />
        <el-table-column prop="employee_name" label="员工" width="120" />
        <el-table-column prop="customer_name" label="客户" width="120" />
        <el-table-column prop="product_name" label="商品" width="150" />
        <el-table-column prop="abnormal_type" label="异常类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getAbnormalTypeColor(row.abnormal_type)">
              {{ getAbnormalTypeText(row.abnormal_type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="order_amount" label="订单金额" width="120">
          <template #default="{ row }">
            <span style="color: #27ae60;">¥{{ row.order_amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="commission" label="提成损失" width="120">
          <template #default="{ row }">
            <span style="color: #e74c3c;">¥{{ row.commission_loss || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" />
        <el-table-column prop="created_at" label="发生时间" width="180" />
        <el-table-column label="操作" fixed="right" width="100">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleView(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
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

    <el-dialog
      v-model="detailDialogVisible"
      title="异常订单详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.order_no }}</el-descriptions-item>
        <el-descriptions-item label="异常类型">
          <el-tag :type="getAbnormalTypeColor(currentOrder.abnormal_type)">
            {{ getAbnormalTypeText(currentOrder.abnormal_type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="员工">{{ currentOrder.employee_name }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ currentOrder.customer_name }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ currentOrder.product_name }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.order_amount }}</el-descriptions-item>
        <el-descriptions-item label="提成损失">¥{{ currentOrder.commission_loss || 0 }}</el-descriptions-item>
        <el-descriptions-item label="发生时间">{{ currentOrder.created_at }}</el-descriptions-item>
        <el-descriptions-item label="原因" :span="2">{{ currentOrder.reason || '无' }}</el-descriptions-item>
        <el-descriptions-item label="处理建议" :span="2">{{ currentOrder.suggestion || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAbnormalReport } from '@/api'
import { Search, Refresh, Download, Warning, RefreshLeft, CloseBold, Coin } from '@element-plus/icons-vue'

const reportData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const stats = ref({})
const dateRange = ref([])
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

const filterForm = reactive({
  type: ''
})

const fetchReport = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ...filterForm
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.start_date = new Date(dateRange.value[0]).toISOString().slice(0, 10)
      params.end_date = new Date(dateRange.value[1]).toISOString().slice(0, 10)
    }
    const response = await getAbnormalReport(params)
    reportData.value = response.data || response
    total.value = response.total || reportData.value.length
    stats.value = response.stats || {}
  } catch (error) {
    console.error('Failed to fetch abnormal report:', error)
  } finally {
    loading.value = false
  }
}

const handleFilter = () => {
  currentPage.value = 1
  fetchReport()
}

const handleReset = () => {
  filterForm.type = ''
  dateRange.value = []
  handleFilter()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchReport()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchReport()
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const handleView = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const getAbnormalTypeColor = (type) => {
  const colors = {
    return: 'warning',
    cancelled: 'info',
    timeout: 'danger',
    amount: 'warning'
  }
  return colors[type] || ''
}

const getAbnormalTypeText = (type) => {
  const texts = {
    return: '退货',
    cancelled: '取消',
    timeout: '超时',
    amount: '异常金额'
  }
  return texts[type] || type
}

onMounted(() => {
  fetchReport()
})
</script>

<style scoped>
.abnormal-report {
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
