<template>
  <div class="house-container">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="所属楼栋">
          <el-select
            v-model="queryParams.buildingId"
            placeholder="请选择楼栋"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="item in buildingOptions"
              :key="item.id"
              :label="item.buildingName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="空置" :value="0" />
            <el-option label="已入住" :value="1" />
            <el-option label="已出租" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="业主姓名">
          <el-input
            v-model="queryParams.ownerName"
            placeholder="请输入业主姓名"
            clearable
            @keyup.enter="handleQuery"
          />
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
          <span>房屋列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增房屋</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table
        v-loading="loading"
        :data="houseList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="buildingName" label="所属楼栋" min-width="120" align="center" />
        <el-table-column prop="roomNumber" label="房间号" min-width="100" align="center" />
        <el-table-column prop="area" label="面积(㎡)" width="100" align="center" />
        <el-table-column prop="ownerName" label="业主姓名" min-width="100" align="center">
          <template #default="{ row }">
            {{ row.ownerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="ownerPhone" label="业主电话" min-width="120" align="center">
          <template #default="{ row }">
            {{ row.ownerPhone || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="250" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link :icon="User" @click="handleBindOwner(row)">绑定业主</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
        <el-form-item label="所属楼栋" prop="buildingId">
          <el-select
            v-model="formData.buildingId"
            placeholder="请选择楼栋"
            style="width: 100%"
          >
            <el-option
              v-for="item in buildingOptions"
              :key="item.id"
              :label="item.buildingName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="formData.roomNumber" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="面积(㎡)" prop="area">
          <el-input-number
            v-model="formData.area"
            :min="1"
            :max="10000"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="空置" :value="0" />
            <el-option label="已入住" :value="1" />
            <el-option label="已出租" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 绑定业主对话框 -->
    <el-dialog
      v-model="bindDialogVisible"
      title="绑定业主"
      width="450px"
      :close-on-click-modal="false"
      @closed="handleBindDialogClosed"
    >
      <el-form
        ref="bindFormRef"
        :model="bindFormData"
        :rules="bindFormRules"
        label-width="100px"
      >
        <el-form-item label="房屋信息">
          <span>{{ currentHouse.buildingName }} - {{ currentHouse.roomNumber }}</span>
        </el-form-item>
        <el-form-item label="业主ID" prop="ownerId">
          <el-input v-model.number="bindFormData.ownerId" placeholder="请输入业主ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="bindLoading" @click="handleBindSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, User } from '@element-plus/icons-vue'
import {
  getHouseList,
  createHouse,
  updateHouse,
  deleteHouse,
  bindOwner,
  getAllBuildings
} from '@/api/house'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  buildingId: '',
  status: '',
  ownerName: ''
})

// 数据列表
const houseList = ref([])
const total = ref(0)
const loading = ref(false)
const buildingOptions = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)
const isEdit = ref(false)
const editId = ref(null)

// 表单数据
const formData = reactive({
  buildingId: '',
  roomNumber: '',
  area: 100,
  status: 0
})

// 表单校验规则
const formRules = {
  buildingId: [
    { required: true, message: '请选择所属楼栋', trigger: 'change' }
  ],
  roomNumber: [
    { required: true, message: '请输入房间号', trigger: 'blur' },
    { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
  ],
  area: [
    { required: true, message: '请输入面积', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 绑定业主对话框相关
const bindDialogVisible = ref(false)
const bindFormRef = ref(null)
const bindLoading = ref(false)
const currentHouse = reactive({
  id: null,
  buildingName: '',
  roomNumber: ''
})

const bindFormData = reactive({
  ownerId: ''
})

const bindFormRules = {
  ownerId: [
    { required: true, message: '请输入业主ID', trigger: 'blur' }
  ]
}

// 获取状态类型
const getStatusType = (status) => {
  const statusMap = {
    0: 'info',
    1: 'success',
    2: 'warning'
  }
  return statusMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '空置',
    1: '已入住',
    2: '已出租'
  }
  return statusMap[status] || '未知'
}

// 获取楼栋选项
const fetchBuildingOptions = async () => {
  try {
    const res = await getAllBuildings()
    buildingOptions.value = res.data || []
  } catch (error) {
    console.error('获取楼栋列表失败:', error)
  }
}

// 获取房屋列表
const fetchHouseList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.buildingId === '') delete params.buildingId
    if (params.status === '') delete params.status
    if (params.ownerName === '') delete params.ownerName
    
    const res = await getHouseList(params)
    const records = res.data.records || res.data.list || []
    // 映射楼栋名称
    const buildingMap = {}
    buildingOptions.value.forEach(b => { buildingMap[b.id] = b.buildingName })
    records.forEach(item => {
      item.buildingName = buildingMap[item.buildingId] || ''
    })
    houseList.value = records
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取房屋列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchHouseList()
}

// 重置
const handleReset = () => {
  queryParams.buildingId = ''
  queryParams.status = ''
  queryParams.ownerName = ''
  queryParams.pageNum = 1
  fetchHouseList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  queryParams.pageSize = size
  fetchHouseList()
}

// 当前页变化
const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  fetchHouseList()
}

// 重置表单
const resetForm = () => {
  formData.buildingId = ''
  formData.roomNumber = ''
  formData.area = 100
  formData.status = 0
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增房屋'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  dialogTitle.value = '编辑房屋'
  formData.buildingId = row.buildingId
  formData.roomNumber = row.roomNumber
  formData.area = row.area
  formData.status = row.status
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除房屋"${row.roomNumber}"吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteHouse(row.id)
      ElMessage.success('删除成功')
      fetchHouseList()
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
        buildingId: formData.buildingId,
        roomNumber: formData.roomNumber,
        area: formData.area,
        status: formData.status
      }
      
      if (isEdit.value) {
        await updateHouse(editId.value, submitData)
        ElMessage.success('编辑成功')
      } else {
        await createHouse(submitData)
        ElMessage.success('新增成功')
      }
      
      dialogVisible.value = false
      fetchHouseList()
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

// 绑定业主
const handleBindOwner = (row) => {
  currentHouse.id = row.id
  currentHouse.buildingName = row.buildingName
  currentHouse.roomNumber = row.roomNumber
  bindFormData.ownerId = ''
  bindDialogVisible.value = true
}

// 提交绑定业主
const handleBindSubmit = async () => {
  if (!bindFormRef.value) return
  
  await bindFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    bindLoading.value = true
    try {
      await bindOwner(currentHouse.id, { ownerId: bindFormData.ownerId })
      ElMessage.success('绑定成功')
      bindDialogVisible.value = false
      fetchHouseList()
    } catch (error) {
      console.error('绑定失败:', error)
    } finally {
      bindLoading.value = false
    }
  })
}

// 绑定业主对话框关闭后重置
const handleBindDialogClosed = () => {
  if (bindFormRef.value) {
    bindFormRef.value.resetFields()
  }
  bindFormData.ownerId = ''
}

// 页面加载时获取数据
onMounted(async () => {
  await fetchBuildingOptions()
  fetchHouseList()
})
</script>

<style scoped>
.house-container {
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
