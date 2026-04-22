<template>
  <div class="repair-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">{{ isOwner ? '我的报修事务' : '报修工单工作台' }}</div>
        <p class="page-heading__subtitle">
          {{ isOwner
            ? '集中查看个人报修进度、处理反馈和服务评价，弱化单纯表格录入感，突出流程状态与服务体验。'
            : '围绕待受理、处理中、已完成工单建立统一操作界面，列表与详情联动，便于值班物业快速跟进。' }}
        </p>
      </div>
      <div class="repair-page__heading-actions">
        <span class="status-pill status-pill--warning">待处理 {{ overview.pendingCount }}</span>
        <el-button plain @click="refreshPageData">
          <el-icon><RefreshRight /></el-icon>
          刷新数据
        </el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ isOwner ? '提交报修' : '新增报修' }}
        </el-button>
      </div>
    </section>

    <section class="metric-grid">
      <article
        v-for="card in summaryCards"
        :key="card.label"
        class="metric-card"
      >
        <span class="metric-card__eyebrow">{{ card.label }}</span>
        <div class="metric-card__value">{{ card.value }}</div>
        <p class="metric-card__hint">{{ card.hint }}</p>
      </article>
    </section>

    <section class="repair-page__workspace">
      <div class="repair-page__content">
        <article class="soft-card repair-page__search-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">工单筛选</div>
              <div class="soft-card__caption">按状态和类型快速定位需要跟进的报修记录</div>
            </div>
            <div class="repair-page__search-pills">
              <span class="status-pill status-pill--primary">当前记录 {{ total }}</span>
              <span v-if="selectedRepair" class="status-pill status-pill--success">
                已选 {{ selectedRepair.repairNo }}
              </span>
            </div>
          </div>

          <el-form ref="queryFormRef" :model="queryParams" inline class="repair-page__search-form">
            <el-form-item label="报修状态" prop="status">
              <el-select
                v-model="queryParams.status"
                placeholder="全部状态"
                clearable
                style="width: 160px"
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
                placeholder="全部类型"
                clearable
                style="width: 160px"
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

        <article class="soft-card repair-page__table-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ isOwner ? '我的报修记录' : '报修工单池' }}</div>
              <div class="soft-card__caption">点击任一工单查看右侧详细节点、处理反馈和服务评价</div>
            </div>
            <span class="status-pill" :class="listTone">{{ listStatusText }}</span>
          </div>

          <el-table
            v-loading="loading"
            :data="repairList"
            stripe
            highlight-current-row
            style="width: 100%"
            @row-click="handleSelectRow"
            :row-class-name="getRowClassName"
          >
            <el-table-column label="工单编号" prop="repairNo" min-width="150" />
            <el-table-column label="类型" prop="type" width="110" align="center">
              <template #default="{ row }">
                <span>{{ getTypeName(row.type) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip />
            <el-table-column label="报修人" prop="userName" width="100" align="center" />
            <el-table-column label="处理人" prop="handlerName" width="110" align="center">
              <template #default="{ row }">
                {{ row.handlerName || '待分派' }}
              </template>
            </el-table-column>
            <el-table-column label="状态" prop="status" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">
                  {{ getStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
            <el-table-column label="操作" width="260" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 0 && !isOwner"
                  type="primary"
                  link
                  @click.stop="handleAssign(row)"
                >
                  指派
                </el-button>
                <el-button
                  v-if="row.status === 1 && !isOwner"
                  type="success"
                  link
                  @click.stop="handleComplete(row)"
                >
                  完成
                </el-button>
                <el-button
                  v-if="row.status === 2 && isOwner"
                  type="warning"
                  link
                  @click.stop="handleRate(row)"
                >
                  评价
                </el-button>
                <el-button
                  v-if="row.status === 0"
                  type="danger"
                  link
                  @click.stop="handleCancel(row)"
                >
                  取消
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="repair-page__pagination">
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

      <aside class="soft-card repair-page__detail-card" v-loading="detailLoading">
        <template v-if="selectedRepair">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ selectedRepair.title }}</div>
              <div class="soft-card__caption">{{ selectedRepair.repairNo }}</div>
            </div>
            <el-tag :type="getStatusTagType(selectedRepair.status)">
              {{ getStatusName(selectedRepair.status) }}
            </el-tag>
          </div>

          <div class="repair-page__detail-meta">
            <div>
              <span>报修人</span>
              <strong>{{ selectedRepair.userName || '业主' }}</strong>
            </div>
            <div>
              <span>处理人</span>
              <strong>{{ selectedRepair.handlerName || '待分派' }}</strong>
            </div>
            <div>
              <span>类型</span>
              <strong>{{ getTypeName(selectedRepair.type) }}</strong>
            </div>
            <div>
              <span>超时提醒</span>
              <strong>{{ selectedRepair.isTimeout === 1 ? '已超时' : '正常' }}</strong>
            </div>
          </div>

          <div class="repair-page__detail-section">
            <div class="repair-page__section-title">流程时间线</div>
            <el-timeline>
              <el-timeline-item
                v-for="item in repairTimeline"
                :key="item.title"
                :timestamp="item.time || '待更新'"
                :type="item.done ? 'success' : 'info'"
                :hollow="!item.done"
              >
                <div class="repair-page__timeline-title">{{ item.title }}</div>
                <p class="repair-page__timeline-text">{{ item.description }}</p>
              </el-timeline-item>
            </el-timeline>
          </div>

          <div class="repair-page__detail-section">
            <div class="repair-page__section-title">问题描述</div>
            <p class="repair-page__detail-text">{{ selectedRepair.description || '暂无描述' }}</p>
          </div>

          <div v-if="repairImages.length" class="repair-page__detail-section">
            <div class="repair-page__section-title">现场图片</div>
            <div class="repair-page__image-grid">
              <el-image
                v-for="item in repairImages"
                :key="item"
                :src="item"
                fit="cover"
                :preview-src-list="repairImages"
                preview-teleported
              />
            </div>
          </div>

          <div class="repair-page__detail-section">
            <div class="repair-page__section-title">处理反馈</div>
            <p class="repair-page__detail-text">
              {{ selectedRepair.feedback || '当前尚未填写处理反馈。' }}
            </p>
          </div>

          <div class="repair-page__detail-section">
            <div class="repair-page__section-title">服务评价</div>
            <div v-if="selectedRepair.rating" class="repair-page__rating-box">
              <el-rate v-model="selectedRepair.rating" disabled text-color="#d88c2d" />
              <p class="repair-page__detail-text">
                {{ selectedRepair.ratingComment || '业主已完成评分，暂无文字评价。' }}
              </p>
            </div>
            <p v-else class="repair-page__detail-text">当前尚未收到服务评价。</p>
          </div>
        </template>

        <div v-else class="empty-panel">
          暂无可展示的报修详情，请先在左侧选择一条工单记录。
        </div>
      </aside>
    </section>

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
            placeholder="请输入图片链接，多个链接用英文逗号分隔"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAddForm">确定</el-button>
      </template>
    </el-dialog>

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
        <el-form-item label="处理人 ID" prop="handlerId">
          <el-input v-model.number="assignForm.handlerId" placeholder="请输入处理人 ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAssignForm">确定</el-button>
      </template>
    </el-dialog>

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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getRepairStats } from '@/api/statistics'
import {
  assignRepair,
  cancelRepair,
  completeRepair,
  createRepair,
  getRepairById,
  getRepairList,
  rateRepair
} from '@/api/repair'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

const repairList = ref([])
const total = ref(0)
const loading = ref(false)
const detailLoading = ref(false)
const selectedRepair = ref(null)

const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null,
  type: null
})

const overview = reactive({
  totalCount: 0,
  pendingCount: 0,
  processingCount: 0,
  completedCount: 0,
  cancelledCount: 0
})

const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  type: null,
  title: '',
  description: '',
  images: ''
})
const addFormRules = {
  type: [{ required: true, message: '请选择报修类型', trigger: 'change' }],
  title: [
    { required: true, message: '请输入报修标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入问题描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ]
}

const assignDialogVisible = ref(false)
const assignFormRef = ref(null)
const currentAssignId = ref(null)
const assignForm = reactive({
  handlerId: null
})
const assignFormRules = {
  handlerId: [
    { required: true, message: '请输入处理人 ID', trigger: 'blur' },
    { type: 'number', message: '处理人 ID 必须是数字', trigger: 'blur' }
  ]
}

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

const rateDialogVisible = ref(false)
const rateFormRef = ref(null)
const currentRateId = ref(null)
const rateForm = reactive({
  rating: 5,
  ratingComment: ''
})
const rateFormRules = {
  rating: [{ required: true, message: '请选择评分', trigger: 'change' }]
}

const submitLoading = ref(false)

const summaryCards = computed(() => [
  {
    label: '报修总量',
    value: overview.totalCount,
    hint: isOwner.value ? '展示当前账号全部报修记录' : '展示系统累计报修工单量'
  },
  {
    label: '待处理',
    value: overview.pendingCount,
    hint: isOwner.value ? '等待物业受理或指派' : '当前需要优先处理的工单'
  },
  {
    label: '处理中',
    value: overview.processingCount,
    hint: '已进入维修或跟进阶段'
  },
  {
    label: '已完成',
    value: overview.completedCount,
    hint: '已完成处理，可继续跟进评价'
  },
  {
    label: '已取消',
    value: overview.cancelledCount,
    hint: '用户撤销或不再继续处理的工单'
  }
])

const listStatusText = computed(() => {
  if (queryParams.status === null || queryParams.status === '') {
    return isOwner.value ? '我的全部工单' : '全量工单'
  }
  return `当前筛选：${getStatusName(queryParams.status)}`
})

const listTone = computed(() => {
  const toneMap = {
    0: 'status-pill--warning',
    1: 'status-pill--primary',
    2: 'status-pill--success',
    3: 'status-pill--danger'
  }
  return toneMap[queryParams.status] || 'status-pill--primary'
})

const repairImages = computed(() => {
  const value = selectedRepair.value?.images
  if (!value) return []
  return value
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
})

const repairTimeline = computed(() => {
  if (!selectedRepair.value) return []
  const repair = selectedRepair.value
  const items = [
    {
      title: '工单提交',
      time: repair.createTime,
      description: `${repair.userName || '业主'} 提交了报修工单。`,
      done: Boolean(repair.createTime)
    }
  ]

  if (repair.status === 3) {
    items.push({
      title: '工单取消',
      time: repair.updateTime,
      description: '当前工单已取消，不再继续流转。',
      done: true
    })
    return items
  }

  items.push({
    title: repair.handleTime ? '工单受理' : '等待受理',
    time: repair.handleTime,
    description: repair.handleTime
      ? `${repair.handlerName || '物业人员'} 已接单处理。`
      : '当前仍待物业受理或指派处理人。',
    done: Boolean(repair.handleTime)
  })

  items.push({
    title: repair.completeTime ? '处理完成' : '处理中',
    time: repair.completeTime,
    description: repair.completeTime
      ? repair.feedback || '工单已完成处理。'
      : '当前仍在处理中，尚未形成最终反馈。',
    done: Boolean(repair.completeTime)
  })

  items.push({
    title: repair.rating ? '服务评价' : '等待评价',
    time: repair.rating ? repair.updateTime || repair.completeTime : '',
    description: repair.rating
      ? `业主已给出 ${repair.rating} 星评价。${repair.ratingComment ? ` ${repair.ratingComment}` : ''}`
      : '处理完成后可由业主进行服务评分。',
    done: Boolean(repair.rating)
  })

  return items
})

const ensureUserLoaded = async () => {
  if (!userStore.userInfo && userStore.token) {
    await userStore.fetchUserInfo()
  }
}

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

const getStatusName = (status) => {
  const statusMap = {
    0: '待处理',
    1: '处理中',
    2: '已完成',
    3: '已取消'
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

    const [allRes, pendingRes, processingRes, completedRes, cancelledRes] = await Promise.all([
      getRepairList({ pageNum: 1, pageSize: 1, userId }),
      getRepairList({ pageNum: 1, pageSize: 1, userId, status: 0 }),
      getRepairList({ pageNum: 1, pageSize: 1, userId, status: 1 }),
      getRepairList({ pageNum: 1, pageSize: 1, userId, status: 2 }),
      getRepairList({ pageNum: 1, pageSize: 1, userId, status: 3 })
    ])

    overview.totalCount = Number(allRes.data?.total || 0)
    overview.pendingCount = Number(pendingRes.data?.total || 0)
    overview.processingCount = Number(processingRes.data?.total || 0)
    overview.completedCount = Number(completedRes.data?.total || 0)
    overview.cancelledCount = Number(cancelledRes.data?.total || 0)
    return
  }

  const res = await getRepairStats()
  overview.totalCount = Number(res.data?.totalCount || 0)
  overview.pendingCount = Number(res.data?.pendingCount || 0)
  overview.processingCount = Number(res.data?.processingCount || 0)
  overview.completedCount = Number(res.data?.completedCount || 0)
  overview.cancelledCount = Number(res.data?.countByStatus?.[3] || 0)
}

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
    if (isOwner.value && userStore.userInfo?.id) {
      params.userId = userStore.userInfo.id
    }

    const res = await getRepairList(params)
    repairList.value = res.data?.records || res.data?.list || []
    total.value = Number(res.data?.total || 0)
    await syncSelectedRepair()
  } catch (error) {
    ElMessage.error('获取报修列表失败')
  } finally {
    loading.value = false
  }
}

const fetchRepairDetail = async (row) => {
  if (!row?.id) {
    selectedRepair.value = null
    return
  }

  detailLoading.value = true
  try {
    const res = await getRepairById(row.id)
    selectedRepair.value = {
      ...row,
      ...(res.data || {}),
      userName: row.userName,
      handlerName: row.handlerName
    }
  } catch (error) {
    selectedRepair.value = { ...row }
  } finally {
    detailLoading.value = false
  }
}

const syncSelectedRepair = async () => {
  if (!repairList.value.length) {
    selectedRepair.value = null
    return
  }

  const currentId = selectedRepair.value?.id
  const target = repairList.value.find((item) => item.id === currentId) || repairList.value[0]
  await fetchRepairDetail(target)
}

const refreshPageData = async () => {
  await ensureUserLoaded()
  await Promise.all([fetchOverview(), fetchRepairList()])
}

const handleQuery = () => {
  queryParams.pageNum = 1
  refreshPageData()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.status = null
  queryParams.type = null
  refreshPageData()
}

const handleSizeChange = (value) => {
  queryParams.pageSize = value
  queryParams.pageNum = 1
  fetchRepairList()
}

const handleCurrentChange = (value) => {
  queryParams.pageNum = value
  fetchRepairList()
}

const handleSelectRow = (row) => {
  fetchRepairDetail(row)
}

const getRowClassName = ({ row }) => {
  return row.isTimeout === 1 ? 'repair-row--timeout' : ''
}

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
    await createRepair({
      type: addForm.type,
      title: addForm.title,
      description: addForm.description,
      images: addForm.images || null
    })
    ElMessage.success('新增报修成功')
    addDialogVisible.value = false
    await refreshPageData()
  } catch (error) {
    ElMessage.error('新增报修失败')
  } finally {
    submitLoading.value = false
  }
}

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
    await refreshPageData()
  } catch (error) {
    ElMessage.error('指派失败')
  } finally {
    submitLoading.value = false
  }
}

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
    await refreshPageData()
  } catch (error) {
    ElMessage.error('完成报修失败')
  } finally {
    submitLoading.value = false
  }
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
    await rateRepair(currentRateId.value, {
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

const handleCancel = (row) => {
  ElMessageBox.confirm(`确认取消报修单「${row.repairNo}」吗？`, '取消确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await cancelRepair(row.id)
        ElMessage.success('取消成功')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('取消失败')
      }
    })
    .catch(() => {})
}

onMounted(async () => {
  await refreshPageData()
})
</script>

<style scoped>
.repair-page {
  gap: 22px;
}

.repair-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.repair-page__workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(320px, 0.95fr);
  gap: 18px;
  align-items: start;
}

.repair-page__content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.repair-page__search-card,
.repair-page__table-card,
.repair-page__detail-card {
  padding: 22px;
}

.repair-page__search-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.repair-page__search-form {
  margin-top: 4px;
}

.repair-page__table-card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.repair-page__table-card :deep(.repair-row--timeout) {
  --el-table-tr-bg-color: rgba(244, 167, 85, 0.12);
}

.repair-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.repair-page__detail-card {
  position: sticky;
  top: 24px;
}

.repair-page__detail-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.repair-page__detail-meta div {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.repair-page__detail-meta span {
  font-size: 12px;
  color: var(--ink-500);
}

.repair-page__detail-meta strong {
  font-size: 16px;
  color: var(--ink-900);
}

.repair-page__detail-section + .repair-page__detail-section {
  margin-top: 18px;
}

.repair-page__section-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink-900);
}

.repair-page__timeline-title {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink-900);
}

.repair-page__timeline-text,
.repair-page__detail-text {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--ink-600);
}

.repair-page__image-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.repair-page__image-grid :deep(.el-image) {
  width: 100%;
  height: 120px;
  border-radius: 14px;
  overflow: hidden;
  background: #f6f9fb;
}

.repair-page__rating-box {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
}

@media (max-width: 1200px) {
  .repair-page__workspace {
    grid-template-columns: 1fr;
  }

  .repair-page__detail-card {
    position: static;
  }
}

@media (max-width: 768px) {
  .repair-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .repair-page__detail-meta,
  .repair-page__image-grid {
    grid-template-columns: 1fr;
  }

  .repair-page__pagination {
    justify-content: center;
  }
}
</style>
