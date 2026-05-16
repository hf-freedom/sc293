<template>
  <div class="return-list">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="退货状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
            <el-option label="全部" value="" />
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item label="退货单号">
          <el-input v-model="filterForm.return_no" placeholder="请输入退货单号" clearable />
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
          <span>退货列表</span>
        </div>
      </template>
      
      <el-table :data="returns" v-loading="loading" stripe>
        <el-table-column prop="return_no" label="退货单号" width="180" />
        <el-table-column prop="order_no" label="原订单号" width="180" />
        <el-table-column prop="customer_name" label="客户姓名" width="120" />
        <el-table-column prop="employee_name" label="负责员工" width="120" />
        <el-table-column prop="product_name" label="商品" width="150" />
        <el-table-column prop="return_amount" label="退货金额" width="120">
          <template #default="{ row }">
            <span style="color: #e74c3c; font-weight: 600;">¥{{ row.return_amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="commission_deduct" label="扣除提成" width="120">
          <template #default="{ row }">
            <span style="color: #f39c12; font-weight: 600;">¥{{ row.commission_deduct || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="申请时间" width="180" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending'"
              type="success"
              size="small"
              @click="handleApprove(row)"
            >
              审核通过
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              type="danger"
              size="small"
              @click="handleReject(row)"
            >
              拒绝
            </el-button>
            <el-button
              type="info"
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
      title="退货详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentReturn">
        <el-descriptions-item label="退货单号">{{ currentReturn.return_no }}</el-descriptions-item>
        <el-descriptions-item label="原订单号">{{ currentReturn.order_no }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentReturn.status)">
            {{ getStatusText(currentReturn.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="客户姓名">{{ currentReturn.customer_name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentReturn.customer_phone }}</el-descriptions-item>
        <el-descriptions-item label="负责员工">{{ currentReturn.employee_name }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ currentReturn.product_name }}</el-descriptions-item>
        <el-descriptions-item label="退货金额">¥{{ currentReturn.return_amount }}</el-descriptions-item>
        <el-descriptions-item label="扣除提成">¥{{ currentReturn.commission_deduct || 0 }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentReturn.created_at }}</el-descriptions-item>
        <el-descriptions-item label="退货原因" :span="2">{{ currentReturn.reason || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReturns, approveReturn, rejectReturn } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'

const returns = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const currentReturn = ref(null)

const filterForm = reactive({
  status: '',
  return_no: ''
})

const fetchReturns = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ...filterForm
    }
    const response = await getReturns(params)
    returns.value = response.data || response
    total.value = response.total || returns.value.length
  } catch (error) {
    console.error('Failed to fetch returns:', error)
  } finally {
    loading.value = false
  }
}

const handleFilter = () => {
  currentPage.value = 1
  fetchReturns()
}

const handleReset = () => {
  filterForm.status = ''
  filterForm.return_no = ''
  handleFilter()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchReturns()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchReturns()
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确认审核通过该退货申请?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await approveReturn(row.id)
    ElMessage.success('审核通过')
    fetchReturns()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to approve return:', error)
    }
  }
}

const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm('确认拒绝该退货申请?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await rejectReturn(row.id)
    ElMessage.success('已拒绝')
    fetchReturns()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to reject return:', error)
    }
  }
}

const handleView = (row) => {
  currentReturn.value = row
  detailDialogVisible.value = true
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return texts[status] || status
}

onMounted(() => {
  fetchReturns()
})
</script>

<style scoped>
.return-list {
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
