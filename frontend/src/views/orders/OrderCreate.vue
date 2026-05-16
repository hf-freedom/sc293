<template>
  <div class="order-create">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span>创建订单</span>
          <el-button @click="$router.push('/orders')">
            <el-icon><ArrowLeft /></el-icon>
            返回列表
          </el-button>
        </div>
      </template>

      <el-form
        ref="orderFormRef"
        :model="orderForm"
        :rules="orderRules"
        label-width="120px"
        class="order-form"
      >
        <el-form-item label="客户姓名" prop="customer_name">
          <el-input v-model="orderForm.customer_name" placeholder="请输入客户姓名" />
        </el-form-item>

        <el-form-item label="联系电话" prop="customer_phone">
          <el-input v-model="orderForm.customer_phone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="负责员工" prop="employee_id">
          <el-select v-model="orderForm.employee_id" placeholder="请选择负责员工" style="width: 100%;">
            <el-option
              v-for="employee in employees"
              :key="employee.id"
              :label="employee.name"
              :value="employee.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="促销活动" prop="activity_id">
          <el-select v-model="orderForm.activity_id" placeholder="请选择促销活动（可选）" style="width: 100%;">
            <el-option
              v-for="activity in activities"
              :key="activity.id"
              :label="`${activity.name} (${activity.bonusMultiplier}倍加成)`"
              :value="activity.id"
            />
          </el-select>
          <span class="optional-hint">* 选择活动可获得额外提成加成</span>
        </el-form-item>

        <el-form-item label="商品" prop="product_id">
          <el-select v-model="orderForm.product_id" placeholder="请选择商品" style="width: 100%;" @change="handleProductChange">
            <el-option
              v-for="product in products"
              :key="product.id"
              :label="`${product.name} - ¥${product.sellPrice} (提成${product.commissionRate}%)`"
              :value="product.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="数量" prop="quantity">
          <el-input-number
            v-model="orderForm.quantity"
            :min="1"
            :max="999"
            style="width: 100%;"
            placeholder="请输入数量"
          />
        </el-form-item>

        <el-form-item label="单价" prop="unit_price">
          <el-input-number
            v-model="orderForm.unit_price"
            :min="0"
            :precision="2"
            style="width: 100%;"
            placeholder="请输入单价"
          />
        </el-form-item>

        <el-form-item label="订单金额" prop="amount">
          <span style="color: #3498db; font-weight: 600; font-size: 18px;">
            ¥{{ orderForm.amount.toFixed(2) }}
          </span>
        </el-form-item>

        <el-card class="commission-card" v-if="commissionBreakdown.totalCommission > 0">
          <template #header>
            <span style="color: #1e3a5f; font-weight: 600;">提成计算明细</span>
          </template>
          <div class="commission-detail">
            <div class="detail-row">
              <span class="label">订单金额：</span>
              <span class="value">¥{{ orderForm.amount.toFixed(2) }}</span>
            </div>
            <div class="detail-row">
              <span class="label">商品提成比例：</span>
              <span class="value">{{ currentProduct?.commissionRate || 0 }}%</span>
            </div>
            <div class="detail-row">
              <span class="label">基础提成：</span>
              <span class="value">¥{{ commissionBreakdown.baseCommission.toFixed(2) }}</span>
            </div>
            <div class="detail-row" v-if="currentActivity">
              <span class="label">活动加成({{ currentActivity.bonusMultiplier }}倍)：</span>
              <span class="value highlight">+¥{{ commissionBreakdown.activityBonus.toFixed(2) }}</span>
            </div>
            <div class="detail-row tier-bonus" v-if="commissionBreakdown.tierBonus > 0">
              <span class="label">阶梯奖励：</span>
              <span class="value highlight">+¥{{ commissionBreakdown.tierBonus.toFixed(2) }}</span>
            </div>
            <div class="detail-row total">
              <span class="label">预计提成合计：</span>
              <span class="value total-value">¥{{ commissionBreakdown.totalCommission.toFixed(2) }}</span>
            </div>
          </div>
        </el-card>

        <el-form-item label="备注">
          <el-input
            v-model="orderForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入备注信息"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            提交订单
          </el-button>
          <el-button @click="handleReset">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useOrderStore } from '@/stores/order'
import { getEmployees, getProducts, getActivities, createOrder } from '@/api'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const orderStore = useOrderStore()

const orderFormRef = ref(null)
const loading = ref(false)
const employees = ref([])
const products = ref([])
const activities = ref([])

const orderForm = reactive({
  customer_name: '',
  customer_phone: '',
  employee_id: '',
  activity_id: '',
  product_id: '',
  quantity: 1,
  unit_price: 0,
  amount: 0,
  remark: ''
})

const orderRules = {
  customer_name: [
    { required: true, message: '请输入客户姓名', trigger: 'blur' }
  ],
  customer_phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  employee_id: [
    { required: true, message: '请选择负责员工', trigger: 'change' }
  ],
  product_id: [
    { required: true, message: '请选择商品', trigger: 'change' }
  ],
  quantity: [
    { required: true, message: '请输入数量', trigger: 'blur' }
  ],
  unit_price: [
    { required: true, message: '请输入单价', trigger: 'blur' }
  ]
}

const currentProduct = computed(() => {
  return products.value.find(p => p.id === orderForm.product_id)
})

const currentActivity = computed(() => {
  if (!orderForm.activity_id) return null
  return activities.value.find(a => a.id === orderForm.activity_id)
})

const commissionBreakdown = computed(() => {
  const product = currentProduct.value
  if (!product || orderForm.amount <= 0) {
    return { baseCommission: 0, activityBonus: 0, tierBonus: 0, totalCommission: 0 }
  }
  
  const commissionRate = product.commissionRate || 0
  const baseCommission = orderForm.amount * commissionRate / 100
  
  let activityBonus = 0
  if (currentActivity.value) {
    activityBonus = baseCommission * (currentActivity.value.bonusMultiplier - 1)
  }
  
  const tierBonus = calculateTierBonus(baseCommission)
  
  return {
    baseCommission,
    activityBonus,
    tierBonus,
    totalCommission: baseCommission + activityBonus + tierBonus
  }
})

const calculateTierBonus = (baseCommission) => {
  const achievementRate = 0.8
  if (achievementRate >= 0.8) {
    return baseCommission * 0.2
  } else if (achievementRate >= 0.6) {
    return baseCommission * 0.1
  }
  return 0
}

const updateAmount = () => {
  orderForm.amount = (orderForm.quantity * orderForm.unit_price)
}

watch([() => orderForm.quantity, () => orderForm.unit_price], updateAmount)

const fetchEmployees = async () => {
  try {
    const response = await getEmployees({ status: 'active' })
    employees.value = response.data || response
  } catch (error) {
    console.error('Failed to fetch employees:', error)
  }
}

const fetchProducts = async () => {
  try {
    const response = await getProducts()
    products.value = response.data || response
  } catch (error) {
    console.error('Failed to fetch products:', error)
  }
}

const fetchActivities = async () => {
  try {
    const response = await getActivities()
    activities.value = response.data || response
  } catch (error) {
    console.error('Failed to fetch activities:', error)
  }
}

const handleProductChange = (productId) => {
  const product = products.value.find(p => p.id === productId)
  if (product) {
    orderForm.unit_price = product.sellPrice
    updateAmount()
  }
}

const handleSubmit = async () => {
  if (!orderFormRef.value) return

  await orderFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const orderData = {
          customerName: orderForm.customer_name,
          customerPhone: orderForm.customer_phone,
          employeeId: orderForm.employee_id,
          activityId: orderForm.activity_id || null,
          items: [{
            productId: orderForm.product_id,
            quantity: orderForm.quantity,
            unitPrice: orderForm.unit_price
          }],
          remark: orderForm.remark
        }
        
        await createOrder(orderData)
        ElMessage.success('订单创建成功')
        router.push('/orders')
      } catch (error) {
        console.error('Failed to create order:', error)
        ElMessage.error('订单创建失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleReset = () => {
  if (orderFormRef.value) {
    orderFormRef.value.resetFields()
  }
  orderForm.quantity = 1
  orderForm.unit_price = 0
  orderForm.amount = 0
  orderForm.activity_id = ''
  orderForm.remark = ''
}

onMounted(() => {
  fetchEmployees()
  fetchProducts()
  fetchActivities()
})
</script>

<style scoped>
.order-create {
  padding: 20px;
}

.form-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  max-width: 800px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-form {
  max-width: 600px;
  margin: 0 auto;
}

.optional-hint {
  display: block;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.commission-card {
  margin-top: 20px;
  border: 1px solid #e8f5e9;
  background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e9 100%);
}

.commission-detail {
  padding: 15px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px dashed #d0e6c6;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-row .label {
  color: #666;
  font-size: 14px;
}

.detail-row .value {
  color: #333;
  font-weight: 500;
}

.detail-row .highlight {
  color: #27ae60;
}

.detail-row.tier-bonus {
  background: rgba(39, 174, 96, 0.1);
  margin: 5px -15px;
  padding: 8px 15px;
}

.detail-row.total {
  margin-top: 10px;
  padding-top: 15px;
  border-top: 2px solid #27ae60;
}

.detail-row.total .label {
  font-size: 16px;
  font-weight: 600;
  color: #1e3a5f;
}

.detail-row.total .total-value {
  font-size: 20px;
  font-weight: 700;
  color: #27ae60;
}
</style>