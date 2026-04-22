<template>
  <div class="complaint-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">{{ isOwner ? '我的投诉与建议' : '投诉工单工作台' }}</div>
        <p class="page-heading__subtitle">
          {{ isOwner
            ? '集中查看投诉受理、处理结果和满意度评价，让业主侧能够看到问题从提交到关闭的完整闭环。'
            : '围绕待受理、处理中、已处理和已关闭阶段组织投诉协同，便于物业快速定位需要跟进的服务问题。' }}
        </p>
      </div>
      <div class="complaint-page__heading-actions">
        <span class="status-pill status-pill--danger">待处理 {{ overview.pendingCount }}</span>
        <el-button plain @click="refreshPageData">
          <el-icon><RefreshRight /></el-icon>
          刷新数据
        </el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增投诉
        </el-button>
      </div>
    </section>

    <section class="metric-grid">
      <article v-for="card in summaryCards" :key="card.label" class="metric-card">
        <span class="metric-card__eyebrow">{{ card.label }}</span>
        <div class="metric-card__value">{{ card.value }}</div>
        <p class="metric-card__hint">{{ card.hint }}</p>
      </article>
    </section>

    <section class="complaint-page__workspace">
      <div class="complaint-page__content">
        <article class="soft-card complaint-page__search-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">工单筛选</div>
              <div class="soft-card__caption">按投诉类型和处理状态聚焦需要跟进的服务问题</div>
            </div>
            <div class="complaint-page__search-pills">
              <span class="status-pill status-pill--primary">当前记录 {{ total }}</span>
              <span v-if="selectedComplaint" class="status-pill status-pill--success">
                已选 {{ selectedComplaint.complaintNo }}
              </span>
            </div>
          </div>

          <el-form ref="queryFormRef" :model="queryParams" inline class="complaint-page__search-form">
            <el-form-item label="投诉类型" prop="type">
              <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width: 160px">
                <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="处理状态" prop="status">
              <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 160px">
                <el-option label="待处理" :value="0" />
                <el-option label="处理中" :value="1" />
                <el-option label="已处理" :value="2" />
                <el-option label="已关闭" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleQuery">
                <el-icon><Search /></el-icon>
                查询
              </el-button>
              <el-button @click="resetQuery">
                <el-icon><RefreshRight /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </article>

        <article class="soft-card complaint-page__table-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ isOwner ? '我的投诉记录' : '投诉工单池' }}</div>
              <div class="soft-card__caption">点击左侧记录可查看右侧的流程时间线、处理结果与满意度信息</div>
            </div>
            <span class="status-pill" :class="listTone">{{ listStatusText }}</span>
          </div>

          <el-table
            v-loading="loading"
            :data="complaintList"
            stripe
            highlight-current-row
            style="width: 100%"
            @row-click="handleSelectRow"
          >
            <el-table-column label="工单编号" prop="complaintNo" min-width="150" />
            <el-table-column label="类型" prop="type" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)">{{ getTypeName(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip />
            <el-table-column label="投诉人" prop="userName" width="100" align="center" />
            <el-table-column label="处理人" prop="handlerName" width="110" align="center">
              <template #default="{ row }">
                {{ row.handlerName || '待受理' }}
              </template>
            </el-table-column>
            <el-table-column label="状态" prop="status" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">{{ getStatusName(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="满意度" prop="rating" width="120" align="center">
              <template #default="{ row }">
                <span>{{ row.rating ? `${row.rating} 星` : '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
            <el-table-column label="操作" width="260" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 0 && !isOwner"
                  type="primary"
                  link
                  @click.stop="handleAccept(row)"
                >
                  受理
                </el-button>
                <el-button
                  v-if="row.status === 1 && !isOwner"
                  type="success"
                  link
                  @click.stop="handleProcess(row)"
                >
                  处理
                </el-button>
                <el-button
                  v-if="row.status === 2 && !isOwner"
                  type="warning"
                  link
                  @click.stop="handleClose(row)"
                >
                  关闭
                </el-button>
                <el-button
                  v-if="row.status === 2 && isOwner"
                  type="info"
                  link
                  @click.stop="handleRate(row)"
                >
                  评价
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="complaint-page__pagination">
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
        </article>
      </div>

      <aside class="soft-card complaint-page__detail-card" v-loading="detailLoading">
        <template v-if="selectedComplaint">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ selectedComplaint.title }}</div>
              <div class="soft-card__caption">{{ selectedComplaint.complaintNo }}</div>
            </div>
            <el-tag :type="getStatusTagType(selectedComplaint.status)">
              {{ getStatusName(selectedComplaint.status) }}
            </el-tag>
          </div>

          <div class="complaint-page__detail-meta">
            <div>
              <span>投诉人</span>
              <strong>{{ selectedComplaint.userName || '业主' }}</strong>
            </div>
            <div>
              <span>处理人</span>
              <strong>{{ selectedComplaint.handlerName || '待受理' }}</strong>
            </div>
            <div>
              <span>投诉类型</span>
              <strong>{{ getTypeName(selectedComplaint.type) }}</strong>
            </div>
            <div>
              <span>满意度</span>
              <strong>{{ selectedComplaint.rating ? `${selectedComplaint.rating} 星` : '待评价' }}</strong>
            </div>
          </div>

          <div class="complaint-page__detail-section">
            <div class="complaint-page__section-title">处理时间线</div>
            <el-timeline>
              <el-timeline-item
                v-for="item in complaintTimeline"
                :key="item.title"
                :timestamp="item.time || '待更新'"
                :type="item.done ? 'success' : 'info'"
                :hollow="!item.done"
              >
                <div class="complaint-page__timeline-title">{{ item.title }}</div>
                <p class="complaint-page__timeline-text">{{ item.description }}</p>
              </el-timeline-item>
            </el-timeline>
          </div>

          <div class="complaint-page__detail-section">
            <div class="complaint-page__section-title">投诉内容</div>
            <p class="complaint-page__detail-text">{{ selectedComplaint.content || '暂无描述' }}</p>
          </div>

          <div class="complaint-page__detail-section">
            <div class="complaint-page__section-title">处理结果</div>
            <p class="complaint-page__detail-text">
              {{ selectedComplaint.handleResult || '当前尚未填写处理结果。' }}
            </p>
          </div>

          <div class="complaint-page__detail-section">
            <div class="complaint-page__section-title">满意度回访</div>
            <div v-if="selectedComplaint.rating" class="complaint-page__rating-box">
              <el-rate v-model="selectedComplaint.rating" disabled text-color="#d88c2d" />
              <p class="complaint-page__detail-text">
                {{ selectedComplaint.ratingComment || '业主已完成评分，暂无文字反馈。' }}
              </p>
            </div>
            <p v-else class="complaint-page__detail-text">当前尚未收到满意度评价。</p>
          </div>
        </template>

        <div v-else class="empty-panel">暂无可展示的投诉详情，请先在左侧选择一条记录。</div>
      </aside>
    </section>

    <el-dialog
      v-model="addDialogVisible"
      title="新增投诉"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetAddForm"
    >
      <el-form ref="addFormRef" :model="addForm" :rules="addFormRules" label-width="100px">
        <el-form-item label="投诉类型" prop="type">
          <el-select v-model="addForm.type" placeholder="请选择投诉类型" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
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

    <el-dialog
      v-model="handleDialogVisible"
      title="处理投诉"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetHandleForm"
    >
      <el-form ref="handleFormRef" :model="handleForm" :rules="handleFormRules" label-width="100px">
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

    <el-dialog
      v-model="rateDialogVisible"
      title="评价处理结果"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetRateForm"
    >
      <el-form ref="rateFormRef" :model="rateForm" :rules="rateFormRules" label-width="100px">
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getComplaintStats } from '@/api/statistics'
import {
  acceptComplaint,
  closeComplaint,
  createComplaint,
  getComplaintById,
  getComplaintList,
  handleComplaint,
  rateComplaint
} from '@/api/complaint'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

const typeOptions = [
  { label: '态度', value: 1 },
  { label: '卫生', value: 2 },
  { label: '设施', value: 3 },
  { label: '噪音', value: 4 },
  { label: '安全', value: 5 },
  { label: '建议', value: 6 }
]

const complaintList = ref([])
const total = ref(0)
const loading = ref(false)
const detailLoading = ref(false)
const selectedComplaint = ref(null)

const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  type: null,
  status: null
})

const overview = reactive({
  totalCount: 0,
  pendingCount: 0,
  processingCount: 0,
  completedCount: 0,
  closedCount: 0
})

const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  type: null,
  title: '',
  content: ''
})
const addFormRules = {
  type: [{ required: true, message: '请选择投诉类型', trigger: 'change' }],
  title: [
    { required: true, message: '请输入投诉标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入投诉内容', trigger: 'blur' },
    { min: 10, max: 500, message: '内容长度在 10 到 500 个字符', trigger: 'blur' }
  ]
}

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

const rateDialogVisible = ref(false)
const rateFormRef = ref(null)
const currentRateId = ref(null)
const rateForm = reactive({
  rating: 5,
  ratingComment: ''
})
const rateFormRules = {
  rating: [{ required: true, message: '请选择满意度', trigger: 'change' }]
}

const submitLoading = ref(false)

const summaryCards = computed(() => [
  {
    label: '投诉总量',
    value: overview.totalCount,
    hint: isOwner.value ? '展示当前账号提交的全部投诉记录' : '展示系统累计投诉工单总量'
  },
  {
    label: '待处理',
    value: overview.pendingCount,
    hint: isOwner.value ? '等待物业受理或分配处理人' : '当前需要优先响应的投诉'
  },
  {
    label: '处理中',
    value: overview.processingCount,
    hint: '已进入跟进或反馈阶段'
  },
  {
    label: '已处理',
    value: overview.completedCount,
    hint: '已给出处理结果，可继续跟进满意度'
  },
  {
    label: '已关闭',
    value: overview.closedCount,
    hint: '流程已结束的投诉工单'
  }
])

const listStatusText = computed(() => {
  if (queryParams.status === null || queryParams.status === '') {
    return isOwner.value ? '我的全部投诉' : '全量投诉'
  }
  return `当前筛选：${getStatusName(queryParams.status)}`
})

const listTone = computed(() => {
  const toneMap = {
    0: 'status-pill--danger',
    1: 'status-pill--warning',
    2: 'status-pill--success',
    3: 'status-pill--primary'
  }
  return toneMap[queryParams.status] || 'status-pill--primary'
})

const complaintTimeline = computed(() => {
  if (!selectedComplaint.value) return []
  const complaint = selectedComplaint.value
  const items = [
    {
      title: '工单提交',
      time: complaint.createTime,
      description: `${complaint.userName || '业主'} 提交了投诉工单。`,
      done: Boolean(complaint.createTime)
    },
    {
      title: complaint.handleTime ? '工单受理' : '等待受理',
      time: complaint.handleTime,
      description: complaint.handleTime
        ? `${complaint.handlerName || '物业人员'} 已受理并开始跟进。`
        : '当前仍待物业受理。',
      done: Boolean(complaint.handleTime)
    },
    {
      title: complaint.completeTime ? '处理完成' : '处理中',
      time: complaint.completeTime,
      description: complaint.completeTime
        ? complaint.handleResult || '当前投诉已完成处理。'
        : '当前仍在处理中，尚未形成最终结果。',
      done: Boolean(complaint.completeTime)
    },
    {
      title: complaint.status === 3 ? '工单关闭' : '等待关闭',
      time: complaint.status === 3 ? complaint.updateTime : '',
      description: complaint.status === 3
        ? '投诉流程已关闭。'
        : '待处理完成后由物业关闭工单。',
      done: complaint.status === 3
    },
    {
      title: complaint.rating ? '满意度评价' : '等待评价',
      time: complaint.rating ? complaint.updateTime || complaint.completeTime : '',
      description: complaint.rating
        ? `业主已给出 ${complaint.rating} 星评价。${complaint.ratingComment ? ` ${complaint.ratingComment}` : ''}`
        : '处理完成后可由业主补充满意度反馈。',
      done: Boolean(complaint.rating)
    }
  ]

  return items
})

const ensureUserLoaded = async () => {
  if (!userStore.userInfo && userStore.token) {
    await userStore.fetchUserInfo()
  }
}

const getTypeName = (type) => {
  const option = typeOptions.find((item) => item.value === type)
  return option?.label || '未知'
}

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

const getStatusName = (status) => {
  const statusMap = {
    0: '待处理',
    1: '处理中',
    2: '已处理',
    3: '已关闭'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

const fetchOverview = async () => {
  if (isOwner.value) {
    const userId = userStore.userInfo?.id
    if (!userId) return

    const [allRes, pendingRes, processingRes, completedRes, closedRes] = await Promise.all([
      getComplaintList({ pageNum: 1, pageSize: 1, userId }),
      getComplaintList({ pageNum: 1, pageSize: 1, userId, status: 0 }),
      getComplaintList({ pageNum: 1, pageSize: 1, userId, status: 1 }),
      getComplaintList({ pageNum: 1, pageSize: 1, userId, status: 2 }),
      getComplaintList({ pageNum: 1, pageSize: 1, userId, status: 3 })
    ])

    overview.totalCount = Number(allRes.data?.total || 0)
    overview.pendingCount = Number(pendingRes.data?.total || 0)
    overview.processingCount = Number(processingRes.data?.total || 0)
    overview.completedCount = Number(completedRes.data?.total || 0)
    overview.closedCount = Number(closedRes.data?.total || 0)
    return
  }

  const res = await getComplaintStats()
  overview.totalCount = Number(res.data?.totalCount || 0)
  overview.pendingCount = Number(res.data?.pendingCount || 0)
  overview.processingCount = Number(res.data?.processingCount || 0)
  overview.completedCount = Number(res.data?.completedCount || 0)
  overview.closedCount = Number(res.data?.countByStatus?.[3] || 0)
}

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
    if (isOwner.value && userStore.userInfo?.id) {
      params.userId = userStore.userInfo.id
    }

    const res = await getComplaintList(params)
    complaintList.value = res.data?.records || res.data?.list || []
    total.value = Number(res.data?.total || 0)
    await syncSelectedComplaint()
  } catch (error) {
    ElMessage.error('获取投诉列表失败')
  } finally {
    loading.value = false
  }
}

const fetchComplaintDetail = async (row) => {
  if (!row?.id) {
    selectedComplaint.value = null
    return
  }

  detailLoading.value = true
  try {
    const res = await getComplaintById(row.id)
    selectedComplaint.value = {
      ...row,
      ...(res.data || {}),
      userName: row.userName,
      handlerName: row.handlerName
    }
  } catch (error) {
    selectedComplaint.value = { ...row }
  } finally {
    detailLoading.value = false
  }
}

const syncSelectedComplaint = async () => {
  if (!complaintList.value.length) {
    selectedComplaint.value = null
    return
  }
  const currentId = selectedComplaint.value?.id
  const target = complaintList.value.find((item) => item.id === currentId) || complaintList.value[0]
  await fetchComplaintDetail(target)
}

const refreshPageData = async () => {
  await ensureUserLoaded()
  await Promise.all([fetchOverview(), fetchComplaintList()])
}

const handleQuery = () => {
  queryParams.pageNum = 1
  refreshPageData()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.type = null
  queryParams.status = null
  refreshPageData()
}

const handleSizeChange = (value) => {
  queryParams.pageSize = value
  queryParams.pageNum = 1
  fetchComplaintList()
}

const handleCurrentChange = (value) => {
  queryParams.pageNum = value
  fetchComplaintList()
}

const handleSelectRow = (row) => {
  fetchComplaintDetail(row)
}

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
    await createComplaint({
      type: addForm.type,
      title: addForm.title,
      content: addForm.content
    })
    ElMessage.success('新增投诉成功')
    addDialogVisible.value = false
    await refreshPageData()
  } catch (error) {
    ElMessage.error('新增投诉失败')
  } finally {
    submitLoading.value = false
  }
}

const handleAccept = (row) => {
  ElMessageBox.confirm(`确认受理投诉单「${row.complaintNo}」吗？`, '受理确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await acceptComplaint(row.id, {})
        ElMessage.success('受理成功')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('受理失败')
      }
    })
    .catch(() => {})
}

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
    await refreshPageData()
  } catch (error) {
    ElMessage.error('处理失败')
  } finally {
    submitLoading.value = false
  }
}

const handleClose = (row) => {
  ElMessageBox.confirm(`确认关闭投诉单「${row.complaintNo}」吗？`, '关闭确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await closeComplaint(row.id)
        ElMessage.success('关闭成功')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('关闭失败')
      }
    })
    .catch(() => {})
}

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
    await refreshPageData()
  } catch (error) {
    ElMessage.error('评价失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(async () => {
  await refreshPageData()
})
</script>

<style scoped>
.complaint-page {
  gap: 22px;
}

.complaint-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.complaint-page__workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(320px, 0.95fr);
  gap: 18px;
  align-items: start;
}

.complaint-page__content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.complaint-page__search-card,
.complaint-page__table-card,
.complaint-page__detail-card {
  padding: 22px;
}

.complaint-page__search-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.complaint-page__search-form {
  margin-top: 4px;
}

.complaint-page__table-card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.complaint-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.complaint-page__detail-card {
  position: sticky;
  top: 24px;
}

.complaint-page__detail-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.complaint-page__detail-meta div {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.complaint-page__detail-meta span {
  font-size: 12px;
  color: var(--ink-500);
}

.complaint-page__detail-meta strong {
  font-size: 16px;
  color: var(--ink-900);
}

.complaint-page__detail-section + .complaint-page__detail-section {
  margin-top: 18px;
}

.complaint-page__section-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink-900);
}

.complaint-page__timeline-title {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink-900);
}

.complaint-page__timeline-text,
.complaint-page__detail-text {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--ink-600);
}

.complaint-page__rating-box {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
}

@media (max-width: 1200px) {
  .complaint-page__workspace {
    grid-template-columns: 1fr;
  }

  .complaint-page__detail-card {
    position: static;
  }
}

@media (max-width: 768px) {
  .complaint-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .complaint-page__detail-meta {
    grid-template-columns: 1fr;
  }

  .complaint-page__pagination {
    justify-content: center;
  }
}
</style>
