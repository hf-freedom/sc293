<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #3498db;">
            <el-icon :size="32"><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">今日销售额</div>
            <div class="stat-value">¥{{ stats.todaySales || 0 }}</div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #27ae60;">
            <el-icon :size="32"><Coin /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">待确认提成</div>
            <div class="stat-value">¥{{ stats.pendingCommission || 0 }}</div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #e74c3c;">
            <el-icon :size="32"><Warning /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">异常订单</div>
            <div class="stat-value">{{ stats.abnormalOrders || 0 }}</div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background-color: #f39c12;">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">在职员工</div>
            <div class="stat-value">{{ stats.activeEmployees || 0 }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card class="progress-card">
          <template #header>
            <div class="card-header">
              <span>团队业绩进度</span>
            </div>
          </template>
          <div class="progress-content">
            <p>月度目标: ¥{{ stats.monthlyTarget || 0 }}</p>
            <p>当前完成: ¥{{ stats.monthlySales || 0 }}</p>
            <el-progress
              :percentage="calculateProgress(stats.monthlySales, stats.monthlyTarget)"
              :stroke-width="20"
              color="#3498db"
            />
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="quick-card">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/orders/create')">
              <el-icon><Plus /></el-icon>
              创建订单
            </el-button>
            <el-button type="success" @click="$router.push('/commissions/settle')">
              <el-icon><Coin /></el-icon>
              提成结算
            </el-button>
            <el-button type="warning" @click="$router.push('/reports/daily')">
              <el-icon><DataAnalysis /></el-icon>
              查看报表
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="recent-card">
          <template #header>
            <div class="card-header">
              <span>最近订单</span>
              <el-button type="text" @click="$router.push('/orders')">
                查看更多
              </el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="order_no" label="订单号" width="180" />
            <el-table-column prop="customer_name" label="客户姓名" width="120" />
            <el-table-column prop="employee_name" label="员工" width="120" />
            <el-table-column prop="amount" label="金额" width="120">
              <template #default="{ row }">
                ¥{{ row.amount || 0 }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="created_at" label="创建时间" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardStats } from '@/api'
import { Money, Coin, Warning, User, Plus, DataAnalysis } from '@element-plus/icons-vue'

const stats = ref({
  todaySales: 0,
  pendingCommission: 0,
  abnormalOrders: 0,
  activeEmployees: 0,
  monthlyTarget: 100000,
  monthlySales: 0
})

const recentOrders = ref([])

const fetchDashboardData = async () => {
  try {
    const response = await getDashboardStats()
    stats.value = { ...stats.value, ...response.data || response }
    recentOrders.value = response.recent_orders || []
  } catch (error) {
    console.error('Failed to fetch dashboard data:', error)
  }
}

const calculateProgress = (current, target) => {
  if (!target || target === 0) return 0
  const percentage = (current / target) * 100
  return Math.min(Math.round(percentage), 100)
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    completed: 'success',
    cancelled: 'info'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    pending: '待完成',
    completed: '已完成',
    cancelled: '已取消'
  }
  return texts[status] || status
}

onMounted(() => {
  fetchDashboardData()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1e3a5f;
}

.progress-card,
.quick-card,
.recent-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.progress-content p {
  margin: 0 0 16px 0;
  color: #666;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.quick-actions .el-button {
  width: 100%;
  justify-content: flex-start;
}
</style>
