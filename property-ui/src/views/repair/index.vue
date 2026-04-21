<template>
  <div class="repair-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" ref="queryFormRef" :inline="true">
        <el-form-item label="报修状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="报修类型" prop="type">
          <el-select
            v-model="queryParams.type"
            placeholder="请选择类型"
            clearable
            style="width: 150px"
          >
            <el-option label="水电" :value="1" />
            <el-option label="门窗" :value="2" />
            <el-option label="墙面" :value="3" />
            <el-option label="电梯" :value="4" />
            <el-option label="公共设施" :value="5" />
            <el-option label="其他" :value="6" />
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
          <span>报修列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增报修</el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="repairList"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="报修单号" prop="repairNo" width="160" align="center" />
        <el-table-column label="报修类型" prop="type" width="100" align="center">
          <template #default="{ row }">
            <span>{{ getTypeName(row.type) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip />
        <el-table-column label="问题描述" prop="description" min-width="180" show-overflow-tooltip />
        <el-table-column label="报修人" prop="userName" width="100" align="center" />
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
        <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0 && !isOwner"
              type="primary"
              link
              :icon="User"
              @click="handleAssign(row)"
            >
              指派
            </el-button>
            <el-button
              v-if="row.status === 1 && !isOwner"
              type="success"
              link
              :icon="Check"
              @click="handleComplete(row)"
            >
              完成
            </el-button>
            <el-button
              v-if="row.status === 2 && isOwner"
              type="warning"
              link
              :icon="StarIcon"
              @click="handleRate(row)"
            >
              评价
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              :icon="Close"
              @click="handleCancel(row)"
            >
              取消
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

    <!-- 新增报修对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="新增报修"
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
        <el-form-item label="报修类型" prop="type">
          <el-select v-model="addForm.type" placeholder="请选择报修类型" style="width: 100%">
            <el-option label="水电" :value="1" />
            <el-option label="门窗" :value="2" />
            <el-option label="墙面" :value="3" />
            <el-option label="电梯" :value="4" />
            <el-option label="公共设施" :value="5" />
            <el-option label="其他" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="报修标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入报修标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="问题描述" prop="description">
          <el-input
            v-model="addForm.description"
            type="textarea"
            placeholder="请详细描述报修问题"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="图片链接" prop="images">
          <el-input
            v-model="addForm.images"
            placeholder="请输入图片链接，多个链接用逗号分隔"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAddForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 指派对话框 -->
    <el-dialog
      v-model="assignDialogVisible"
      title="指派处理人"
      width="450px"
      :close-on-click-modal="false"
      @closed="resetAssignForm"
    >
      <el-form
        ref="assignFormRef"
        :model="assignForm"
        :rules="assignFormRules"
        label-width="100px"
      >
        <el-form-item label="处理人ID" prop="handlerId">
          <el-input v-model.number="assignForm.handlerId" placeholder="请输入处理人ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAssignForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 完成对话框 -->
    <el-dialog
      v-model="completeDialogVisible"
      title="完成报修"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetCompleteForm"
    >
      <el-form
        ref="completeFormRef"
        :model="completeForm"
        :rules="completeFormRules"
        label-width="100px"
      >
        <el-form-item label="处理反馈" prop="feedback">
          <el-input
            v-model="completeForm.feedback"
            type="textarea"
            placeholder="请输入处理反馈"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitCompleteForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="rateDialogVisible"
      title="评价报修"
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
        <el-form-item label="服务评分" prop="rating">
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
import { Search, Refresh, Plus, User, Check, Close } from '@element-plus/icons-vue'
import { Star as StarIcon } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getRepairList,
  getMyRepairs,
  createRepair,
  assignRepair,
  completeRepair,
  rateRepair,
  cancelRepair
} from '@/api/repair'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

// 列表数据
const repairList = ref([])
const total = ref(0)
const loading = ref(false)

// 查询参数
const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null,
  type: null
})

// 新增对话框
const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  type: null,
  title: '',
  description: '',
  images: ''
})
const addFormRules = {
  type: [
    { required: true, message: '请选择报修类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入报修标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入问题描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ]
}

// 指派对话框
const assignDialogVisible = ref(false)
const assignFormRef = ref(null)
const currentAssignId = ref(null)
const assignForm = reactive({
  handlerId: null
})
const assignFormRules = {
  handlerId: [
    { required: true, message: '请输入处理人ID', trigger: 'blur' },
    { type: 'number', message: '处理人ID必须是数字', trigger: 'blur' }
  ]
}

// 完成对话框
const completeDialogVisible = ref(false)
const completeFormRef = ref(null)
const currentCompleteId = ref(null)
const completeForm = reactive({
  feedback: ''
})
const completeFormRules = {
  feedback: [
    { required: true, message: '请输入处理反馈', trigger: 'blur' },
    { min: 5, max: 500, message: '反馈长度在 5 到 500 个字符', trigger: 'blur' }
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
    { required: true, message: '请选择评分', trigger: 'change' }
  ]
}

// 提交loading
const submitLoading = ref(false)

// 获取类型名称
const getTypeName = (type) => {
  const typeMap = {
    1: '水电',
    2: '门窗',
    3: '墙面',
    4: '电梯',
    5: '公共设施',
    6: '其他'
  }
  return typeMap[type] || '未知'
}

// 获取状态名称
const getStatusName = (status) => {
  const statusMap = {
    0: '待处理',
    1: '处理中',
    2: '已完成',
    3: '已取消'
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

// 获取报修列表
const fetchRepairList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    if (queryParams.status !== null && queryParams.status !== '') {
      params.status = queryParams.status
    }
    if (queryParams.type !== null && queryParams.type !== '') {
      params.type = queryParams.type
    }
    // 业主只查看自己的报修
    const res = isOwner.value ? await getMyRepairs(params) : await getRepairList(params)
    repairList.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取报修列表失败:', error)
    ElMessage.error('获取报修列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchRepairList()
}

// 重置查询
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.status = null
  queryParams.type = null
  fetchRepairList()
}

// 分页
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  fetchRepairList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  fetchRepairList()
}

// 新增报修
const handleAdd = () => {
  addDialogVisible.value = true
}

const resetAddForm = () => {
  addForm.type = null
  addForm.title = ''
  addForm.description = ''
  addForm.images = ''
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
      description: addForm.description,
      images: addForm.images || null
    }
    await createRepair(data)
    ElMessage.success('新增报修成功')
    addDialogVisible.value = false
    fetchRepairList()
  } catch (error) {
    console.error('新增报修失败:', error)
    ElMessage.error('新增报修失败')
  } finally {
    submitLoading.value = false
  }
}

// 指派处理人
const handleAssign = (row) => {
  currentAssignId.value = row.id
  assignDialogVisible.value = true
}

const resetAssignForm = () => {
  assignForm.handlerId = null
  currentAssignId.value = null
  assignFormRef.value?.resetFields()
}

const submitAssignForm = async () => {
  const valid = await assignFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await assignRepair(currentAssignId.value, { handlerId: assignForm.handlerId })
    ElMessage.success('指派成功')
    assignDialogVisible.value = false
    fetchRepairList()
  } catch (error) {
    console.error('指派失败:', error)
    ElMessage.error('指派失败')
  } finally {
    submitLoading.value = false
  }
}

// 完成报修
const handleComplete = (row) => {
  currentCompleteId.value = row.id
  completeDialogVisible.value = true
}

const resetCompleteForm = () => {
  completeForm.feedback = ''
  currentCompleteId.value = null
  completeFormRef.value?.resetFields()
}

const submitCompleteForm = async () => {
  const valid = await completeFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await completeRepair(currentCompleteId.value, { feedback: completeForm.feedback })
    ElMessage.success('完成报修成功')
    completeDialogVisible.value = false
    fetchRepairList()
  } catch (error) {
    console.error('完成报修失败:', error)
    ElMessage.error('完成报修失败')
  } finally {
    submitLoading.value = false
  }
}

// 评价报修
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
    await rateRepair(currentRateId.value, {
      rating: rateForm.rating,
      ratingComment: rateForm.ratingComment
    })
    ElMessage.success('评价成功')
    rateDialogVisible.value = false
    fetchRepairList()
  } catch (error) {
    console.error('评价失败:', error)
    ElMessage.error('评价失败')
  } finally {
    submitLoading.value = false
  }
}

// 取消报修
const handleCancel = (row) => {
  ElMessageBox.confirm(`确认取消报修单「${row.repairNo}」吗？`, '取消确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelRepair(row.id)
      ElMessage.success('取消成功')
      fetchRepairList()
    } catch (error) {
      console.error('取消报修失败:', error)
      ElMessage.error('取消失败')
    }
  }).catch(() => {})
}

// 页面加载时获取数据
onMounted(() => {
  fetchRepairList()
})
</script>

<style scoped>
.repair-container {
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
