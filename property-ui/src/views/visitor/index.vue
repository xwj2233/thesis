<template>
  <div class="visitor-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" ref="queryFormRef" :inline="true">
        <el-form-item label="访客姓名" prop="visitorName">
          <el-input
            v-model="queryParams.visitorName"
            placeholder="请输入访客姓名"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="访客状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="已预约" :value="0" />
            <el-option label="已到访" :value="1" />
            <el-option label="已离开" :value="2" />
            <el-option label="已取消" :value="3" />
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
          <span>访客列表</span>
          <el-button type="primary" :icon="Plus" @click="handleReserve">访客预约</el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="visitorList"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="访客姓名" prop="visitorName" width="120" align="center" />
        <el-table-column label="访客电话" prop="phone" width="140" align="center" />
        <el-table-column label="来访事由" prop="visitReason" min-width="150" show-overflow-tooltip />
        <el-table-column label="被访人ID" prop="visitUserId" width="100" align="center" />
        <el-table-column label="被访人姓名" prop="visitUserName" width="120" align="center">
          <template #default="{ row }">
            {{ row.visitUserName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="房屋ID" prop="houseId" width="100" align="center" />
        <el-table-column label="状态" prop="status" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审批状态" prop="approveStatus" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getApproveStatusTagType(row.approveStatus)">
              {{ getApproveStatusName(row.approveStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="到访时间" prop="visitTime" width="170" align="center">
          <template #default="{ row }">
            {{ row.visitTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="离开时间" prop="leaveTime" width="170" align="center">
          <template #default="{ row }">
            {{ row.leaveTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0 && !isOwner"
              type="success"
              link
              :icon="Check"
              @click="handleCheckin(row)"
            >
              签到
            </el-button>
            <el-button
              v-if="row.status === 1 && !isOwner"
              type="primary"
              link
              :icon="SwitchButton"
              @click="handleCheckout(row)"
            >
              签退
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
            <el-button
              v-if="row.approveStatus === 0 && isOwner"
              type="success"
              link
              :icon="Check"
              @click="handleApprove(row)"
            >
              批准
            </el-button>
            <el-button
              v-if="row.approveStatus === 0 && isOwner"
              type="danger"
              link
              :icon="Close"
              @click="handleReject(row)"
            >
              拒绝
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

    <!-- 访客预约对话框 -->
    <el-dialog
      v-model="reserveDialogVisible"
      title="访客预约"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetReserveForm"
    >
      <el-form
        ref="reserveFormRef"
        :model="reserveForm"
        :rules="reserveFormRules"
        label-width="100px"
      >
        <el-form-item label="访客姓名" prop="visitorName">
          <el-input v-model="reserveForm.visitorName" placeholder="请输入访客姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="访客电话" prop="phone">
          <el-input v-model="reserveForm.phone" placeholder="请输入访客电话" maxlength="11" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="reserveForm.idCard" placeholder="请输入身份证号" maxlength="18" />
        </el-form-item>
        <el-form-item label="来访事由" prop="visitReason">
          <el-input
            v-model="reserveForm.visitReason"
            type="textarea"
            placeholder="请输入来访事由"
            :rows="3"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="房屋ID" prop="houseId">
          <el-input v-model.number="reserveForm.houseId" placeholder="请输入被访房屋ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitReserveForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Check, Close, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getVisitorList,
  getMyHouseVisitors,
  reserveVisitor,
  checkinVisitor,
  checkoutVisitor,
  cancelVisitor,
  approveVisitor,
  rejectVisitor
} from '@/api/visitor'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

// 列表数据
const visitorList = ref([])
const total = ref(0)
const loading = ref(false)

// 查询参数
const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  visitorName: '',
  status: null
})

// 预约对话框
const reserveDialogVisible = ref(false)
const reserveFormRef = ref(null)
const reserveForm = reactive({
  visitorName: '',
  phone: '',
  idCard: '',
  visitReason: '',
  houseId: null
})
const reserveFormRules = {
  visitorName: [
    { required: true, message: '请输入访客姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入访客电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  visitReason: [
    { required: true, message: '请输入来访事由', trigger: 'blur' },
    { min: 2, max: 200, message: '来访事由长度在 2 到 200 个字符', trigger: 'blur' }
  ],
  houseId: [
    { required: true, message: '请输入被访房屋ID', trigger: 'blur' },
    { type: 'number', message: '房屋ID必须是数字', trigger: 'blur' }
  ]
}

// 提交loading
const submitLoading = ref(false)

// 获取状态名称
const getStatusName = (status) => {
  const statusMap = {
    0: '已预约',
    1: '已到访',
    2: '已离开',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取审批状态名称
const getApproveStatusName = (status) => {
  const statusMap = {
    0: '待审批',
    1: '已批准',
    2: '已拒绝'
  }
  return statusMap[status] ?? '待审批'
}

// 获取审批状态标签类型
const getApproveStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return typeMap[status] ?? 'warning'
}

// 获取访客列表
const fetchVisitorList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    if (queryParams.visitorName) {
      params.visitorName = queryParams.visitorName
    }
    if (queryParams.status !== null && queryParams.status !== '') {
      params.status = queryParams.status
    }
    // 业主查看来访自己房屋的访客
    const res = isOwner.value ? await getMyHouseVisitors(params) : await getVisitorList(params)
    visitorList.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取访客列表失败:', error)
    ElMessage.error('获取访客列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchVisitorList()
}

// 重置查询
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.visitorName = ''
  queryParams.status = null
  fetchVisitorList()
}

// 分页
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  fetchVisitorList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  fetchVisitorList()
}

// 访客预约
const handleReserve = () => {
  reserveDialogVisible.value = true
}

const resetReserveForm = () => {
  reserveForm.visitorName = ''
  reserveForm.phone = ''
  reserveForm.idCard = ''
  reserveForm.visitReason = ''
  reserveForm.houseId = null
  reserveFormRef.value?.resetFields()
}

const submitReserveForm = async () => {
  const valid = await reserveFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = {
      visitorName: reserveForm.visitorName,
      phone: reserveForm.phone,
      idCard: reserveForm.idCard,
      visitReason: reserveForm.visitReason,
      houseId: reserveForm.houseId
    }
    await reserveVisitor(data)
    ElMessage.success('访客预约成功')
    reserveDialogVisible.value = false
    fetchVisitorList()
  } catch (error) {
    console.error('访客预约失败:', error)
    ElMessage.error('访客预约失败')
  } finally {
    submitLoading.value = false
  }
}

// 访客签到
const handleCheckin = (row) => {
  ElMessageBox.confirm(`确认访客「${row.visitorName}」签到吗？`, '签到确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await checkinVisitor({ id: row.id })
      ElMessage.success('签到成功')
      fetchVisitorList()
    } catch (error) {
      console.error('签到失败:', error)
      ElMessage.error('签到失败')
    }
  }).catch(() => {})
}

// 访客签退
const handleCheckout = (row) => {
  ElMessageBox.confirm(`确认访客「${row.visitorName}」签退吗？`, '签退确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await checkoutVisitor(row.id)
      ElMessage.success('签退成功')
      fetchVisitorList()
    } catch (error) {
      console.error('签退失败:', error)
      ElMessage.error('签退失败')
    }
  }).catch(() => {})
}

// 取消预约
const handleCancel = (row) => {
  ElMessageBox.confirm(`确认取消访客「${row.visitorName}」的预约吗？`, '取消确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelVisitor(row.id)
      ElMessage.success('取消预约成功')
      fetchVisitorList()
    } catch (error) {
      console.error('取消预约失败:', error)
      ElMessage.error('取消预约失败')
    }
  }).catch(() => {})
}

// 业主审批通过
const handleApprove = (row) => {
  ElMessageBox.confirm(`确认批准访客「${row.visitorName}」的来访申请吗？`, '审批确认', {
    confirmButtonText: '批准',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await approveVisitor(row.id)
      ElMessage.success('已批准访客来访')
      fetchVisitorList()
    } catch (error) {
      console.error('审批失败:', error)
      ElMessage.error('审批失败')
    }
  }).catch(() => {})
}

// 业主拒绝访客
const handleReject = (row) => {
  ElMessageBox.confirm(`确认拒绝访客「${row.visitorName}」的来访申请吗？`, '拒绝确认', {
    confirmButtonText: '拒绝',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await rejectVisitor(row.id)
      ElMessage.success('已拒绝访客来访')
      fetchVisitorList()
    } catch (error) {
      console.error('拒绝失败:', error)
      ElMessage.error('拒绝失败')
    }
  }).catch(() => {})
}

// 页面加载时获取数据
onMounted(() => {
  fetchVisitorList()
})
</script>

<style scoped>
.visitor-container {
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
