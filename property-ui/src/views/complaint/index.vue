<template>
  <div class="complaint-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" ref="queryFormRef" :inline="true">
        <el-form-item label="投诉类型" prop="type">
          <el-select
            v-model="queryParams.type"
            placeholder="请选择类型"
            clearable
            style="width: 150px"
          >
            <el-option label="态度" :value="1" />
            <el-option label="卫生" :value="2" />
            <el-option label="设施" :value="3" />
            <el-option label="噪音" :value="4" />
            <el-option label="安全" :value="5" />
            <el-option label="建议" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>投诉建议列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增投诉</el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="complaintList"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="投诉单号" prop="complaintNo" width="160" align="center" />
        <el-table-column label="投诉类型" prop="type" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip />
        <el-table-column label="投诉内容" prop="content" min-width="180" show-overflow-tooltip />
        <el-table-column label="投诉人" prop="userName" width="100" align="center" />
        <el-table-column label="处理人" prop="handlerName" width="100" align="center">
          <template #default="{ row }">
            {{ row.handlerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="满意度" prop="rating" width="140" align="center">
          <template #default="{ row }">
            <el-rate
              v-if="row.rating"
              v-model="row.rating"
              disabled
              :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
        <el-table-column label="操作" width="300" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0 && !isOwner"
              type="primary"
              link
              :icon="Check"
              @click="handleAccept(row)"
            >
              受理
            </el-button>
            <el-button
              v-if="row.status === 1 && !isOwner"
              type="success"
              link
              :icon="Edit"
              @click="handleProcess(row)"
            >
              处理
            </el-button>
            <el-button
              v-if="row.status === 2 && !isOwner"
              type="warning"
              link
              :icon="Close"
              @click="handleClose(row)"
            >
              关闭
            </el-button>
            <el-button
              v-if="row.status === 2 && isOwner"
              type="info"
              link
              :icon="StarIcon"
              @click="handleRate(row)"
            >
              评价
            </el-button>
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
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增投诉对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="新增投诉"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetAddForm"
    >
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="addFormRules"
        label-width="100px"
      >
        <el-form-item label="投诉类型" prop="type">
          <el-select v-model="addForm.type" placeholder="请选择投诉类型" style="width: 100%">
            <el-option label="态度" :value="1" />
            <el-option label="卫生" :value="2" />
            <el-option label="设施" :value="3" />
            <el-option label="噪音" :value="4" />
            <el-option label="安全" :value="5" />
            <el-option label="建议" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="投诉标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入投诉标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="投诉内容" prop="content">
          <el-input
            v-model="addForm.content"
            type="textarea"
            placeholder="请详细描述投诉内容"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAddForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 处理对话框 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理投诉"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetHandleForm"
    >
      <el-form
        ref="handleFormRef"
        :model="handleForm"
        :rules="handleFormRules"
        label-width="100px"
      >
        <el-form-item label="处理结果" prop="handleResult">
          <el-input
            v-model="handleForm.handleResult"
            type="textarea"
            placeholder="请输入处理结果"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitHandleForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="rateDialogVisible"
      title="评价投诉处理"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetRateForm"
    >
      <el-form
        ref="rateFormRef"
        :model="rateForm"
        :rules="rateFormRules"
        label-width="100px"
      >
        <el-form-item label="满意度" prop="rating">
          <el-rate
            v-model="rateForm.rating"
            :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
            show-text
            :texts="['很差', '较差', '一般', '满意', '非常满意']"
          />
        </el-form-item>
        <el-form-item label="评价内容" prop="ratingComment">
          <el-input
            v-model="rateForm.ratingComment"
            type="textarea"
            placeholder="请输入评价内容"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitRateForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Check, Edit, Close } from '@element-plus/icons-vue'
import { Star as StarIcon } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getComplaintList,
  getMyComplaints,
  createComplaint,
  acceptComplaint,
  handleComplaint,
  closeComplaint,
  rateComplaint
} from '@/api/complaint'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

// 列表数据
const complaintList = ref([])
const total = ref(0)
const loading = ref(false)

// 查询参数
const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  type: null,
  status: null
})

// 新增对话框
const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  type: null,
  title: '',
  content: ''
})
const addFormRules = {
  type: [
    { required: true, message: '请选择投诉类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入投诉标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入投诉内容', trigger: 'blur' },
    { min: 10, max: 500, message: '内容长度在 10 到 500 个字符', trigger: 'blur' }
  ]
}

// 处理对话框
const handleDialogVisible = ref(false)
const handleFormRef = ref(null)
const currentHandleId = ref(null)
const handleForm = reactive({
  handleResult: ''
})
const handleFormRules = {
  handleResult: [
    { required: true, message: '请输入处理结果', trigger: 'blur' },
    { min: 5, max: 500, message: '处理结果长度在 5 到 500 个字符', trigger: 'blur' }
  ]
}

// 评价对话框
const rateDialogVisible = ref(false)
const rateFormRef = ref(null)
const currentRateId = ref(null)
const rateForm = reactive({
  rating: 5,
  ratingComment: ''
})
const rateFormRules = {
  rating: [
    { required: true, message: '请选择满意度', trigger: 'change' }
  ]
}

// 提交loading
const submitLoading = ref(false)

// 获取类型名称
const getTypeName = (type) => {
  const typeMap = {
    1: '态度',
    2: '卫生',
    3: '设施',
    4: '噪音',
    5: '安全',
    6: '建议'
  }
  return typeMap[type] || '未知'
}

// 获取类型标签类型
const getTypeTagType = (type) => {
  const typeMap = {
    1: 'warning',
    2: 'primary',
    3: 'danger',
    4: 'info',
    5: 'danger',
    6: 'success'
  }
  return typeMap[type] || 'info'
}

// 获取状态名称
const getStatusName = (status) => {
  const statusMap = {
    0: '待处理',
    1: '处理中',
    2: '已处理',
    3: '已关闭'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

// 获取投诉列表
const fetchComplaintList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    if (queryParams.type !== null && queryParams.type !== '') {
      params.type = queryParams.type
    }
    if (queryParams.status !== null && queryParams.status !== '') {
      params.status = queryParams.status
    }
    // 业主只查看自己的投诉
    const res = isOwner.value ? await getMyComplaints(params) : await getComplaintList(params)
    complaintList.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取投诉列表失败:', error)
    ElMessage.error('获取投诉列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchComplaintList()
}

// 重置查询
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.type = null
  queryParams.status = null
  fetchComplaintList()
}

// 分页
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  fetchComplaintList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  fetchComplaintList()
}

// 新增投诉
const handleAdd = () => {
  addDialogVisible.value = true
}

const resetAddForm = () => {
  addForm.type = null
  addForm.title = ''
  addForm.content = ''
  addFormRef.value?.resetFields()
}

const submitAddForm = async () => {
  const valid = await addFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = {
      type: addForm.type,
      title: addForm.title,
      content: addForm.content
    }
    await createComplaint(data)
    ElMessage.success('新增投诉成功')
    addDialogVisible.value = false
    fetchComplaintList()
  } catch (error) {
    console.error('新增投诉失败:', error)
    ElMessage.error('新增投诉失败')
  } finally {
    submitLoading.value = false
  }
}

// 受理投诉
const handleAccept = (row) => {
  ElMessageBox.confirm(`确认受理投诉单「${row.complaintNo}」吗？`, '受理确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await acceptComplaint(row.id, {})
      ElMessage.success('受理成功')
      fetchComplaintList()
    } catch (error) {
      console.error('受理失败:', error)
      ElMessage.error('受理失败')
    }
  }).catch(() => {})
}

// 处理投诉
const handleProcess = (row) => {
  currentHandleId.value = row.id
  handleDialogVisible.value = true
}

const resetHandleForm = () => {
  handleForm.handleResult = ''
  currentHandleId.value = null
  handleFormRef.value?.resetFields()
}

const submitHandleForm = async () => {
  const valid = await handleFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await handleComplaint(currentHandleId.value, { handleResult: handleForm.handleResult })
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    fetchComplaintList()
  } catch (error) {
    console.error('处理失败:', error)
    ElMessage.error('处理失败')
  } finally {
    submitLoading.value = false
  }
}

// 关闭投诉
const handleClose = (row) => {
  ElMessageBox.confirm(`确认关闭投诉单「${row.complaintNo}」吗？`, '关闭确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await closeComplaint(row.id)
      ElMessage.success('关闭成功')
      fetchComplaintList()
    } catch (error) {
      console.error('关闭失败:', error)
      ElMessage.error('关闭失败')
    }
  }).catch(() => {})
}

// 评价投诉
const handleRate = (row) => {
  currentRateId.value = row.id
  rateDialogVisible.value = true
}

const resetRateForm = () => {
  rateForm.rating = 5
  rateForm.ratingComment = ''
  currentRateId.value = null
  rateFormRef.value?.resetFields()
}

const submitRateForm = async () => {
  const valid = await rateFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await rateComplaint(currentRateId.value, {
      rating: rateForm.rating,
      ratingComment: rateForm.ratingComment
    })
    ElMessage.success('评价成功')
    rateDialogVisible.value = false
    fetchComplaintList()
  } catch (error) {
    console.error('评价失败:', error)
    ElMessage.error('评价失败')
  } finally {
    submitLoading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchComplaintList()
})
</script>

<style scoped>
.complaint-container {
  padding: 0;
}

.search-card {
  margin-bottom: 16px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}

.table-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
