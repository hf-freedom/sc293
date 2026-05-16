<template>
  <div class="employee-list">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="员工状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
            <el-option label="全部" value="" />
            <el-option label="在职" value="active" />
            <el-option label="离职" value="resigned" />
          </el-select>
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input v-model="filterForm.name" placeholder="请输入员工姓名" clearable />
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
          <span>员工列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            添加员工
          </el-button>
        </div>
      </template>
      
      <el-table :data="employees" v-loading="loading" stripe>
        <el-table-column prop="employee_no" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="position" label="职位" width="120" />
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column prop="join_date" label="入职日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleDetail(row)"
            >
              详情
            </el-button>
            <el-button
              type="warning"
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'active'"
              type="danger"
              size="small"
              @click="handleResign(row)"
            >
              离职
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
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form
        ref="employeeFormRef"
        :model="employeeForm"
        :rules="employeeRules"
        label-width="100px"
      >
        <el-form-item label="工号" prop="employee_no">
          <el-input v-model="employeeForm.employee_no" placeholder="请输入工号" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="employeeForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="employeeForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="employeeForm.position" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="部门" prop="department">
          <el-input v-model="employeeForm.department" placeholder="请输入部门" />
        </el-form-item>
        <el-form-item label="入职日期" prop="join_date">
          <el-date-picker
            v-model="employeeForm.join_date"
            type="date"
            placeholder="选择入职日期"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="employeeForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useEmployeeStore } from '@/stores/employee'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const employeeStore = useEmployeeStore()

const employees = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('添加员工')
const isEdit = ref(false)

const filterForm = reactive({
  status: '',
  name: ''
})

const employeeFormRef = ref(null)
const employeeForm = reactive({
  employee_no: '',
  name: '',
  phone: '',
  position: '',
  department: '',
  join_date: '',
  remark: ''
})

const employeeRules = {
  employee_no: [
    { required: true, message: '请输入工号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' }
  ],
  position: [
    { required: true, message: '请输入职位', trigger: 'blur' }
  ],
  department: [
    { required: true, message: '请输入部门', trigger: 'blur' }
  ],
  join_date: [
    { required: true, message: '请选择入职日期', trigger: 'change' }
  ]
}

const fetchEmployees = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ...filterForm
    }
    const result = await employeeStore.getEmployees(params)
    employees.value = result.data || result
    total.value = result.total || employees.value.length
  } catch (error) {
    console.error('Failed to fetch employees:', error)
  } finally {
    loading.value = false
  }
}

const handleFilter = () => {
  currentPage.value = 1
  fetchEmployees()
}

const handleReset = () => {
  filterForm.status = ''
  filterForm.name = ''
  handleFilter()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchEmployees()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchEmployees()
}

const handleCreate = () => {
  dialogTitle.value = '添加员工'
  isEdit.value = false
  Object.keys(employeeForm).forEach(key => {
    employeeForm[key] = ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑员工'
  isEdit.value = true
  Object.assign(employeeForm, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!employeeFormRef.value) return

  await employeeFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value) {
          await employeeStore.updateEmployee(employeeForm.id, employeeForm)
          ElMessage.success('员工信息更新成功')
        } else {
          await employeeStore.createEmployee(employeeForm)
          ElMessage.success('员工添加成功')
        }
        dialogVisible.value = false
        fetchEmployees()
      } catch (error) {
        console.error('Failed to save employee:', error)
        ElMessage.error('操作失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleDetail = (row) => {
  router.push(`/employees/${row.id}`)
}

const handleResign = async (row) => {
  try {
    await ElMessageBox.confirm('确认办理该员工离职?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await employeeStore.resignEmployee(row.id)
    ElMessage.success('离职办理成功')
    fetchEmployees()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to resign employee:', error)
    }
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

onMounted(() => {
  fetchEmployees()
})
</script>

<style scoped>
.employee-list {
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
