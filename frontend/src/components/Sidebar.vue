<template>
  <div class="sidebar">
    <div class="logo">
      <h2>提成管理系统</h2>
    </div>
    <el-menu
      :default-active="activeMenu"
      class="sidebar-menu"
      background-color="#1e3a5f"
      text-color="#fff"
      active-text-color="#3498db"
      router
    >
      <el-menu-item index="/">
        <el-icon><House /></el-icon>
        <span>首页</span>
      </el-menu-item>
      
      <el-sub-menu index="order">
        <template #title>
          <el-icon><ShoppingCart /></el-icon>
          <span>订单管理</span>
        </template>
        <el-menu-item index="/orders">订单列表</el-menu-item>
        <el-menu-item index="/orders/create">创建订单</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/returns">
        <el-icon><RefreshLeft /></el-icon>
        <span>退货管理</span>
      </el-menu-item>

      <el-sub-menu index="employee">
        <template #title>
          <el-icon><User /></el-icon>
          <span>员工管理</span>
        </template>
        <el-menu-item index="/employees">员工列表</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/products">
        <el-icon><Goods /></el-icon>
        <span>商品管理</span>
      </el-menu-item>

      <el-sub-menu index="commission">
        <template #title>
          <el-icon><Money /></el-icon>
          <span>提成管理</span>
        </template>
        <el-menu-item index="/commissions">提成明细</el-menu-item>
        <el-menu-item index="/commissions/settle">提成结算</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="report">
        <template #title>
          <el-icon><DataAnalysis /></el-icon>
          <span>报表中心</span>
        </template>
        <el-menu-item index="/reports/daily">日报表</el-menu-item>
        <el-menu-item index="/reports/monthly">月报表</el-menu-item>
        <el-menu-item index="/reports/abnormal">异常订单</el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => {
  return route.path
})
</script>

<style scoped>
.sidebar {
  height: 100vh;
  background-color: #1e3a5f;
}

.logo {
  padding: 30px 20px;
  text-align: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo h2 {
  color: #ffffff;
  font-size: 20px;
  margin: 0;
  font-weight: 600;
}

.sidebar-menu {
  border-right: none;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 56px;
  line-height: 56px;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: rgba(52, 152, 219, 0.1);
}
</style>
