<template>
  <div class="building-container">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="楼栋名称">
          <el-input
            v-model="queryParams.buildingName"
            placeholder="请输入楼栋名称"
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
          <span>楼栋列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增楼栋</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table
        v-loading="loading"
        :data="buildingList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="buildingName" label="楼栋名称" min-width="120" align="center" />
        <el-table-column prop="buildingCode" label="楼栋编码" min-width="100" align="center" />
        <el-table-column prop="totalFloors" label="总楼层" width="100" align="center" />
        <el-table-column prop="totalUnits" label="总单元数" width="100" align="center" />
        <el-table-column prop="description" label="描述" min-width="180" align="center" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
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
        <el-form-item label="楼栋名称" prop="buildingName">
          <el-input v-model="formData.buildingName" placeholder="请输入楼栋名称" />
        </el-form-item>
        <el-form-item label="楼栋编码" prop="buildingCode">
          <el-input v-model="formData.buildingCode" placeholder="请输入楼栋编码" />
        </el-form-item>
        <el-form-item label="总楼层" prop="totalFloors">
          <el-input-number v-model="formData.totalFloors" :min="1" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总单元数" prop="totalUnits">
          <el-input-number v-model="formData.totalUnits" :min="1" :max="50" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入楼栋描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getBuildingList, createBuilding, updateBuilding, deleteBuilding } from '@/api/house'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  buildingName: ''
})

// 数据列表
const buildingList = ref([])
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
  buildingName: '',
  buildingCode: '',
  totalFloors: 1,
  totalUnits: 1,
  description: ''
})

// 表单校验规则
const formRules = {
  buildingName: [
    { required: true, message: '请输入楼栋名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  buildingCode: [
    { required: true, message: '请输入楼栋编码', trigger: 'blur' },
    { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
  ],
  totalFloors: [
    { required: true, message: '请输入总楼层', trigger: 'change' }
  ],
  totalUnits: [
    { required: true, message: '请输入总单元数', trigger: 'change' }
  ]
}

// 获取楼栋列表
const fetchBuildingList = async () => {
  loading.value = true
  try {
    const res = await getBuildingList(queryParams)
    buildingList.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取楼栋列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchBuildingList()
}

// 重置
const handleReset = () => {
  queryParams.buildingName = ''
  queryParams.pageNum = 1
  fetchBuildingList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  queryParams.pageSize = size
  fetchBuildingList()
}

// 当前页变化
const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  fetchBuildingList()
}

// 重置表单
const resetForm = () => {
  formData.buildingName = ''
  formData.buildingCode = ''
  formData.totalFloors = 1
  formData.totalUnits = 1
  formData.description = ''
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增楼栋'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  dialogTitle.value = '编辑楼栋'
  formData.buildingName = row.buildingName
  formData.buildingCode = row.buildingCode
  formData.totalFloors = row.totalFloors
  formData.totalUnits = row.totalUnits
  formData.description = row.description || ''
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除楼栋"${row.buildingName}"吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteBuilding(row.id)
      ElMessage.success('删除成功')
      fetchBuildingList()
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
        buildingName: formData.buildingName,
        buildingCode: formData.buildingCode,
        totalFloors: formData.totalFloors,
        totalUnits: formData.totalUnits,
        description: formData.description
      }
      
      if (isEdit.value) {
        await updateBuilding(editId.value, submitData)
        ElMessage.success('编辑成功')
      } else {
        await createBuilding(submitData)
        ElMessage.success('新增成功')
      }
      
      dialogVisible.value = false
      fetchBuildingList()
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

// 页面加载时获取数据
onMounted(() => {
  fetchBuildingList()
})
</script>

<style scoped>
.building-container {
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
