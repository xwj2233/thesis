<template>
  <div class="parking-container">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="区域">
          <el-input
            v-model="queryParams.area"
            placeholder="请输入区域"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="queryParams.type"
            placeholder="请选择类型"
            clearable
            style="width: 150px"
          >
            <el-option label="地面" :value="1" />
            <el-option label="地下" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="空闲" :value="0" />
            <el-option label="已出租" :value="1" />
            <el-option label="已出售" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>停车位列表</span>
          <el-button v-if="!isOwner" type="primary" :icon="Plus" @click="handleAdd">新增停车位</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table
        v-loading="loading"
        :data="parkingList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="parkingNo" label="车位编号" min-width="100" align="center" />
        <el-table-column prop="area" label="区域" min-width="100" align="center" />
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="业主姓名" min-width="100" align="center">
          <template #default="{ row }">
            {{ row.ownerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="carNumber" label="车牌号" min-width="120" align="center">
          <template #default="{ row }">
            {{ row.carNumber || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" align="center">
          <template #default="{ row }">
            {{ row.startDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="120" align="center">
          <template #default="{ row }">
            {{ row.endDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="rentPrice" label="月租金" width="100" align="center">
          <template #default="{ row }">
            {{ row.rentPrice ? `￥${row.rentPrice}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="320" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!isOwner" type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0 && !isOwner"
              type="success"
              link
              :icon="Ticket"
              @click="handleRent(row)"
            >出租</el-button>
            <el-button
              v-if="row.status === 0 && !isOwner"
              type="warning"
              link
              :icon="Sell"
              @click="handleSell(row)"
            >出售</el-button>
            <el-button
              v-if="(row.status === 1 || row.status === 2) && !isOwner"
              type="info"
              link
              :icon="RefreshLeft"
              @click="handleReturn(row)"
            >退还</el-button>
            <el-button v-if="!isOwner" type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="车位编号" prop="parkingNo">
          <el-input v-model="formData.parkingNo" placeholder="请输入车位编号" />
        </el-form-item>
        <el-form-item label="区域" prop="area">
          <el-input v-model="formData.area" placeholder="请输入区域" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="地面" :value="1" />
            <el-option label="地下" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="月租金" prop="rentPrice">
          <el-input-number
            v-model="formData.rentPrice"
            :min="0"
            :max="100000"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 出租对话框 -->
    <el-dialog
      v-model="rentDialogVisible"
      title="出租停车位"
      width="500px"
      :close-on-click-modal="false"
      @closed="handleRentDialogClosed"
    >
      <el-form
        ref="rentFormRef"
        :model="rentFormData"
        :rules="rentFormRules"
        label-width="100px"
      >
        <el-form-item label="车位信息">
          <span>{{ currentParking.parkingNo }} - {{ currentParking.area }}</span>
        </el-form-item>
        <el-form-item label="业主ID" prop="ownerId">
          <el-input v-model.number="rentFormData.ownerId" placeholder="请输入业主ID" />
        </el-form-item>
        <el-form-item label="车牌号" prop="carNumber">
          <el-input v-model="rentFormData.carNumber" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="rentFormData.startDate"
            type="date"
            placeholder="请选择开始日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="rentFormData.endDate"
            type="date"
            placeholder="请选择结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="rentLoading" @click="handleRentSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 出售对话框 -->
    <el-dialog
      v-model="sellDialogVisible"
      title="出售停车位"
      width="500px"
      :close-on-click-modal="false"
      @closed="handleSellDialogClosed"
    >
      <el-form
        ref="sellFormRef"
        :model="sellFormData"
        :rules="sellFormRules"
        label-width="100px"
      >
        <el-form-item label="车位信息">
          <span>{{ currentParking.parkingNo }} - {{ currentParking.area }}</span>
        </el-form-item>
        <el-form-item label="业主ID" prop="ownerId">
          <el-input v-model.number="sellFormData.ownerId" placeholder="请输入业主ID" />
        </el-form-item>
        <el-form-item label="车牌号" prop="carNumber">
          <el-input v-model="sellFormData.carNumber" placeholder="请输入车牌号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sellDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="sellLoading" @click="handleSellSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Ticket, Sell, RefreshLeft } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getParkingList,
  createParking,
  updateParking,
  deleteParking,
  rentParking,
  sellParking,
  returnParking
} from '@/api/parking'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  area: '',
  type: '',
  status: ''
})

// 数据列表
const parkingList = ref([])
const total = ref(0)
const loading = ref(false)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)
const isEdit = ref(false)
const editId = ref(null)

// 表单数据
const formData = reactive({
  parkingNo: '',
  area: '',
  type: 1,
  rentPrice: 0
})

// 表单校验规则
const formRules = {
  parkingNo: [
    { required: true, message: '请输入车位编号', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  area: [
    { required: true, message: '请输入区域', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  rentPrice: [
    { required: true, message: '请输入月租金', trigger: 'change' }
  ]
}

// 出租对话框相关
const rentDialogVisible = ref(false)
const rentFormRef = ref(null)
const rentLoading = ref(false)
const currentParking = reactive({
  id: null,
  parkingNo: '',
  area: ''
})

const rentFormData = reactive({
  ownerId: '',
  carNumber: '',
  startDate: '',
  endDate: ''
})

const rentFormRules = {
  ownerId: [
    { required: true, message: '请输入业主ID', trigger: 'blur' }
  ],
  carNumber: [
    { required: true, message: '请输入车牌号', trigger: 'blur' }
  ],
  startDate: [
    { required: true, message: '请选择开始日期', trigger: 'change' }
  ],
  endDate: [
    { required: true, message: '请选择结束日期', trigger: 'change' }
  ]
}

// 出售对话框相关
const sellDialogVisible = ref(false)
const sellFormRef = ref(null)
const sellLoading = ref(false)

const sellFormData = reactive({
  ownerId: '',
  carNumber: ''
})

const sellFormRules = {
  ownerId: [
    { required: true, message: '请输入业主ID', trigger: 'blur' }
  ],
  carNumber: [
    { required: true, message: '请输入车牌号', trigger: 'blur' }
  ]
}

// 获取类型标签类型
const getTypeTagType = (type) => {
  const typeMap = {
    1: '',
    2: 'primary'
  }
  return typeMap[type] || ''
}

// 获取类型文本
const getTypeText = (type) => {
  const typeMap = {
    1: '地面',
    2: '地下'
  }
  return typeMap[type] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const statusMap = {
    0: 'success',
    1: 'warning',
    2: 'danger'
  }
  return statusMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '空闲',
    1: '已出租',
    2: '已出售'
  }
  return statusMap[status] || '未知'
}

// 获取停车位列表
const fetchParkingList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.area === '') delete params.area
    if (params.type === '') delete params.type
    if (params.status === '') delete params.status
    
    const res = await getParkingList(params)
    parkingList.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取停车位列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchParkingList()
}

// 重置
const handleReset = () => {
  queryParams.area = ''
  queryParams.type = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchParkingList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  queryParams.pageSize = size
  fetchParkingList()
}

// 当前页变化
const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  fetchParkingList()
}

// 重置表单
const resetForm = () => {
  formData.parkingNo = ''
  formData.area = ''
  formData.type = 1
  formData.rentPrice = 0
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增停车位'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  dialogTitle.value = '编辑停车位'
  formData.parkingNo = row.parkingNo
  formData.area = row.area
  formData.type = row.type
  formData.rentPrice = row.rentPrice
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除车位"${row.parkingNo}"吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteParking(row.id)
      ElMessage.success('删除成功')
      fetchParkingList()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      const submitData = {
        parkingNo: formData.parkingNo,
        area: formData.area,
        type: formData.type,
        rentPrice: formData.rentPrice
      }
      
      if (isEdit.value) {
        await updateParking(editId.value, submitData)
        ElMessage.success('编辑成功')
      } else {
        await createParking(submitData)
        ElMessage.success('新增成功')
      }
      
      dialogVisible.value = false
      fetchParkingList()
    } catch (error) {
      console.error('提交失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 对话框关闭后重置表单
const handleDialogClosed = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  resetForm()
}

// 出租
const handleRent = (row) => {
  currentParking.id = row.id
  currentParking.parkingNo = row.parkingNo
  currentParking.area = row.area
  rentFormData.ownerId = ''
  rentFormData.carNumber = ''
  rentFormData.startDate = ''
  rentFormData.endDate = ''
  rentDialogVisible.value = true
}

// 提交出租
const handleRentSubmit = async () => {
  if (!rentFormRef.value) return
  
  await rentFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    rentLoading.value = true
    try {
      await rentParking(currentParking.id, {
        ownerId: rentFormData.ownerId,
        carNumber: rentFormData.carNumber,
        startDate: rentFormData.startDate,
        endDate: rentFormData.endDate
      })
      ElMessage.success('出租成功')
      rentDialogVisible.value = false
      fetchParkingList()
    } catch (error) {
      console.error('出租失败:', error)
    } finally {
      rentLoading.value = false
    }
  })
}

// 出租对话框关闭后重置
const handleRentDialogClosed = () => {
  if (rentFormRef.value) {
    rentFormRef.value.resetFields()
  }
  rentFormData.ownerId = ''
  rentFormData.carNumber = ''
  rentFormData.startDate = ''
  rentFormData.endDate = ''
}

// 出售
const handleSell = (row) => {
  currentParking.id = row.id
  currentParking.parkingNo = row.parkingNo
  currentParking.area = row.area
  sellFormData.ownerId = ''
  sellFormData.carNumber = ''
  sellDialogVisible.value = true
}

// 提交出售
const handleSellSubmit = async () => {
  if (!sellFormRef.value) return
  
  await sellFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    sellLoading.value = true
    try {
      await sellParking(currentParking.id, {
        ownerId: sellFormData.ownerId,
        carNumber: sellFormData.carNumber
      })
      ElMessage.success('出售成功')
      sellDialogVisible.value = false
      fetchParkingList()
    } catch (error) {
      console.error('出售失败:', error)
    } finally {
      sellLoading.value = false
    }
  })
}

// 出售对话框关闭后重置
const handleSellDialogClosed = () => {
  if (sellFormRef.value) {
    sellFormRef.value.resetFields()
  }
  sellFormData.ownerId = ''
  sellFormData.carNumber = ''
}

// 退还
const handleReturn = (row) => {
  const statusText = row.status === 1 ? '出租' : '出售'
  ElMessageBox.confirm(
    `确定要退还车位"${row.parkingNo}"吗？当前状态：已${statusText}`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      await returnParking(row.id)
      ElMessage.success('退还成功')
      fetchParkingList()
    } catch (error) {
      console.error('退还失败:', error)
    }
  }).catch(() => {})
}

// 页面加载时获取数据
onMounted(() => {
  fetchParkingList()
})
</script>

<style scoped>
.parking-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}

.table-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
