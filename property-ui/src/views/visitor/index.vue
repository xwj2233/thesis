<template>
  <div class="visitor-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">{{ isOwner ? '访客预约与审批' : '访客通行工作台' }}</div>
        <p class="page-heading__subtitle">
          {{ isOwner
            ? '集中管理来访预约、审批状态和到访记录，让业主能够完整掌握访客从申请到离场的全过程。'
            : '围绕预约登记、现场来访、审批结果和离场签退组织访客通行管理，提升前台和物业协同效率。' }}
        </p>
      </div>
      <div class="visitor-page__heading-actions">
        <span class="status-pill status-pill--warning">待预约 {{ summary.reservedCount }}</span>
        <el-button plain @click="refreshPageData">
          <el-icon><RefreshRight /></el-icon>
          刷新数据
        </el-button>
        <el-button type="primary" @click="handleReserve">
          <el-icon><Plus /></el-icon>
          访客预约
        </el-button>
        <el-button v-if="!isOwner" type="success" plain @click="handleCheckinCreate">
          <el-icon><Check /></el-icon>
          现场登记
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

    <section class="visitor-page__workspace">
      <div class="visitor-page__content">
        <article class="soft-card visitor-page__search-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">访客筛选</div>
              <div class="soft-card__caption">按访客姓名和到访状态快速筛选通行记录</div>
            </div>
            <div class="visitor-page__search-pills">
              <span class="status-pill status-pill--primary">当前记录 {{ total }}</span>
              <span v-if="selectedVisitor" class="status-pill status-pill--success">已选 {{ selectedVisitor.visitorName }}</span>
            </div>
          </div>

          <el-form ref="queryFormRef" :model="queryParams" inline class="visitor-page__search-form">
            <el-form-item label="访客姓名" prop="visitorName">
              <el-input v-model="queryParams.visitorName" placeholder="请输入姓名" clearable style="width: 180px" />
            </el-form-item>
            <el-form-item label="到访状态" prop="status">
              <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 160px">
                <el-option label="已预约" :value="0" />
                <el-option label="已到访" :value="1" />
                <el-option label="已离场" :value="2" />
                <el-option label="已取消" :value="3" />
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

        <article class="soft-card visitor-page__table-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ isOwner ? '来访我家的记录' : '访客通行记录' }}</div>
              <div class="soft-card__caption">点击任一记录查看右侧审批、到访和离场信息</div>
            </div>
            <span class="status-pill" :class="listTone">{{ listStatusText }}</span>
          </div>

          <el-table
            v-loading="loading"
            :data="visitorList"
            stripe
            highlight-current-row
            style="width: 100%"
            @row-click="handleSelectRow"
          >
            <el-table-column label="访客姓名" prop="visitorName" width="120" align="center" />
            <el-table-column label="手机号" prop="phone" width="140" align="center" />
            <el-table-column label="来访事由" prop="visitReason" min-width="160" show-overflow-tooltip />
            <el-table-column label="被访人" prop="visitUserName" width="120" align="center">
              <template #default="{ row }">
                {{ row.visitUserName || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="房屋 ID" prop="houseId" width="100" align="center" />
            <el-table-column label="到访状态" prop="status" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">{{ getStatusName(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="审批状态" prop="approveStatus" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getApproveStatusTagType(row.approveStatus)">{{ getApproveStatusName(row.approveStatus) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="到访时间" prop="visitTime" width="170" align="center">
              <template #default="{ row }">{{ row.visitTime || '-' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="220" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 1 && !isOwner"
                  type="primary"
                  link
                  @click.stop="handleCheckout(row)"
                >
                  签退
                </el-button>
                <el-button
                  v-if="row.status === 0"
                  type="danger"
                  link
                  @click.stop="handleCancel(row)"
                >
                  取消
                </el-button>
                <el-button
                  v-if="row.approveStatus === 0 && isOwner"
                  type="success"
                  link
                  @click.stop="handleApprove(row)"
                >
                  批准
                </el-button>
                <el-button
                  v-if="row.approveStatus === 0 && isOwner"
                  type="warning"
                  link
                  @click.stop="handleReject(row)"
                >
                  拒绝
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="visitor-page__pagination">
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

      <aside class="soft-card visitor-page__detail-card" v-loading="detailLoading">
        <template v-if="selectedVisitor">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ selectedVisitor.visitorName }}</div>
              <div class="soft-card__caption">{{ selectedVisitor.phone || '无手机号' }}</div>
            </div>
            <el-tag :type="getStatusTagType(selectedVisitor.status)">
              {{ getStatusName(selectedVisitor.status) }}
            </el-tag>
          </div>

          <div class="visitor-page__detail-meta">
            <div>
              <span>被访人</span>
              <strong>{{ selectedVisitor.visitUserName || '-' }}</strong>
            </div>
            <div>
              <span>房屋 ID</span>
              <strong>{{ selectedVisitor.houseId || '-' }}</strong>
            </div>
            <div>
              <span>审批状态</span>
              <strong>{{ getApproveStatusName(selectedVisitor.approveStatus) }}</strong>
            </div>
            <div>
              <span>车牌号码</span>
              <strong>{{ selectedVisitor.carNumber || '未登记' }}</strong>
            </div>
          </div>

          <div class="visitor-page__detail-section">
            <div class="visitor-page__section-title">访客流程</div>
            <el-timeline>
              <el-timeline-item
                v-for="item in visitorTimeline"
                :key="item.title"
                :timestamp="item.time || '待更新'"
                :type="item.done ? 'success' : 'info'"
                :hollow="!item.done"
              >
                <div class="visitor-page__timeline-title">{{ item.title }}</div>
                <p class="visitor-page__timeline-text">{{ item.description }}</p>
              </el-timeline-item>
            </el-timeline>
          </div>

          <div class="visitor-page__detail-section">
            <div class="visitor-page__section-title">来访事由</div>
            <p class="visitor-page__detail-text">{{ selectedVisitor.visitReason || '暂无说明' }}</p>
          </div>

          <div class="visitor-page__detail-section">
            <div class="visitor-page__section-title">证件与时间</div>
            <div class="visitor-page__detail-list">
              <div>
                <span>身份证号</span>
                <strong>{{ selectedVisitor.idCard || '未登记' }}</strong>
              </div>
              <div>
                <span>预约/到访时间</span>
                <strong>{{ selectedVisitor.visitTime || '待登记' }}</strong>
              </div>
              <div>
                <span>离场时间</span>
                <strong>{{ selectedVisitor.leaveTime || '未离场' }}</strong>
              </div>
              <div>
                <span>记录创建</span>
                <strong>{{ selectedVisitor.createTime || '-' }}</strong>
              </div>
            </div>
          </div>
        </template>

        <div v-else class="empty-panel">暂无可展示的访客详情，请先在左侧选择一条记录。</div>
      </aside>
    </section>

    <el-dialog
      v-model="reserveDialogVisible"
      title="访客预约"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetReserveForm"
    >
      <el-form ref="reserveFormRef" :model="reserveForm" :rules="reserveFormRules" label-width="100px">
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
        <el-form-item label="房屋 ID" prop="houseId">
          <el-input v-model.number="reserveForm.houseId" placeholder="请输入被访房屋 ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitReserveForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="checkinDialogVisible"
      title="现场登记"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetCheckinForm"
    >
      <el-form ref="checkinFormRef" :model="checkinForm" :rules="checkinFormRules" label-width="100px">
        <el-form-item label="访客姓名" prop="visitorName">
          <el-input v-model="checkinForm.visitorName" placeholder="请输入访客姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="checkinForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="checkinForm.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="车牌号码" prop="carNumber">
          <el-input v-model="checkinForm.carNumber" placeholder="可选" />
        </el-form-item>
        <el-form-item label="房屋 ID" prop="houseId">
          <el-input v-model.number="checkinForm.houseId" placeholder="请输入被访房屋 ID" />
        </el-form-item>
        <el-form-item label="来访事由" prop="visitReason">
          <el-input v-model="checkinForm.visitReason" type="textarea" :rows="3" placeholder="请输入来访事由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkinDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitCheckinForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  approveVisitor,
  cancelVisitor,
  checkinVisitor,
  checkoutVisitor,
  getMyHouseVisitors,
  getVisitorById,
  getVisitorList,
  rejectVisitor,
  reserveVisitor
} from '@/api/visitor'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

const visitorList = ref([])
const total = ref(0)
const loading = ref(false)
const detailLoading = ref(false)
const selectedVisitor = ref(null)

const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  visitorName: '',
  status: null
})

const summary = reactive({
  totalCount: 0,
  reservedCount: 0,
  checkedInCount: 0,
  checkedOutCount: 0,
  cancelledCount: 0
})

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
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  visitReason: [
    { required: true, message: '请输入来访事由', trigger: 'blur' },
    { min: 2, max: 200, message: '来访事由长度在 2 到 200 个字符', trigger: 'blur' }
  ],
  houseId: [{ required: true, message: '请输入房屋 ID', trigger: 'blur' }]
}

const checkinDialogVisible = ref(false)
const checkinFormRef = ref(null)
const checkinForm = reactive({
  visitorName: '',
  phone: '',
  idCard: '',
  carNumber: '',
  houseId: null,
  visitReason: ''
})
const checkinFormRules = {
  visitorName: [{ required: true, message: '请输入访客姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  houseId: [{ required: true, message: '请输入房屋 ID', trigger: 'blur' }],
  visitReason: [{ required: true, message: '请输入来访事由', trigger: 'blur' }]
}

const submitLoading = ref(false)

const summaryCards = computed(() => [
  {
    label: '访客总数',
    value: summary.totalCount,
    hint: isOwner.value ? '展示来访我家房屋的全部访客记录' : '展示系统累计访客记录'
  },
  {
    label: '已预约',
    value: summary.reservedCount,
    hint: '等待审批、来访或取消的预约记录'
  },
  {
    label: '已到访',
    value: summary.checkedInCount,
    hint: '当前仍在小区内的访客数量'
  },
  {
    label: '已离场',
    value: summary.checkedOutCount,
    hint: '已完成签退的访客记录'
  },
  {
    label: '已取消',
    value: summary.cancelledCount,
    hint: '已撤销的预约或来访记录'
  }
])

const listStatusText = computed(() => {
  if (queryParams.status === null || queryParams.status === '') {
    return isOwner.value ? '来访我家的全部记录' : '全量访客记录'
  }
  return `当前筛选：${getStatusName(queryParams.status)}`
})

const listTone = computed(() => {
  const toneMap = {
    0: 'status-pill--warning',
    1: 'status-pill--success',
    2: 'status-pill--primary',
    3: 'status-pill--danger'
  }
  return toneMap[queryParams.status] || 'status-pill--primary'
})

const visitorTimeline = computed(() => {
  if (!selectedVisitor.value) return []
  const visitor = selectedVisitor.value
  const items = [
    {
      title: '预约/登记',
      time: visitor.createTime,
      description: visitor.status === 1 && !visitor.approveStatus
        ? '前台完成了现场来访登记。'
        : '访客预约或登记流程已创建。',
      done: Boolean(visitor.createTime)
    },
    {
      title: visitor.approveStatus === 1 ? '审批通过' : visitor.approveStatus === 2 ? '审批拒绝' : '等待审批',
      time: visitor.approveStatus === 1 || visitor.approveStatus === 2 ? visitor.updateTime : '',
      description: visitor.approveStatus === 1
        ? '业主已批准本次来访。'
        : visitor.approveStatus === 2
          ? '业主已拒绝本次来访。'
          : '当前仍待业主确认预约申请。',
      done: visitor.approveStatus === 1 || visitor.approveStatus === 2
    },
    {
      title: visitor.status === 1 || visitor.status === 2 ? '访客到访' : '等待到访',
      time: visitor.visitTime,
      description: visitor.visitTime ? '访客已完成现场登记进入小区。' : '当前尚未到访。',
      done: Boolean(visitor.visitTime)
    },
    {
      title: visitor.status === 2 ? '访客离场' : visitor.status === 3 ? '预约取消' : '等待离场',
      time: visitor.status === 2 ? visitor.leaveTime : visitor.status === 3 ? visitor.updateTime : '',
      description: visitor.status === 2
        ? '访客已签退离场。'
        : visitor.status === 3
          ? '当前预约已取消。'
          : '待访客离场后完成签退。',
      done: visitor.status === 2 || visitor.status === 3
    }
  ]

  return items
})

const getStatusName = (status) => {
  const map = {
    0: '已预约',
    1: '已到访',
    2: '已离场',
    3: '已取消'
  }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'danger'
  }
  return map[status] || 'info'
}

const getApproveStatusName = (status) => {
  const map = {
    0: '待审批',
    1: '已批准',
    2: '已拒绝'
  }
  return map[status] ?? '待审批'
}

const getApproveStatusTagType = (status) => {
  const map = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] ?? 'warning'
}

const fetchSummary = async () => {
  const call = isOwner.value ? getMyHouseVisitors : getVisitorList
  const [allRes, reservedRes, checkedInRes, checkedOutRes, cancelledRes] = await Promise.all([
    call({ pageNum: 1, pageSize: 1 }),
    call({ pageNum: 1, pageSize: 1, status: 0 }),
    call({ pageNum: 1, pageSize: 1, status: 1 }),
    call({ pageNum: 1, pageSize: 1, status: 2 }),
    call({ pageNum: 1, pageSize: 1, status: 3 })
  ])

  summary.totalCount = Number(allRes.data?.total || 0)
  summary.reservedCount = Number(reservedRes.data?.total || 0)
  summary.checkedInCount = Number(checkedInRes.data?.total || 0)
  summary.checkedOutCount = Number(checkedOutRes.data?.total || 0)
  summary.cancelledCount = Number(cancelledRes.data?.total || 0)
}

const fetchVisitorList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    if (queryParams.visitorName) params.visitorName = queryParams.visitorName
    if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status

    const res = isOwner.value ? await getMyHouseVisitors(params) : await getVisitorList(params)
    visitorList.value = res.data?.records || res.data?.list || []
    total.value = Number(res.data?.total || 0)
    await syncSelectedVisitor()
  } catch (error) {
    ElMessage.error('获取访客列表失败')
  } finally {
    loading.value = false
  }
}

const fetchVisitorDetail = async (row) => {
  if (!row?.id) {
    selectedVisitor.value = null
    return
  }
  detailLoading.value = true
  try {
    const res = await getVisitorById(row.id)
    selectedVisitor.value = {
      ...row,
      ...(res.data || {}),
      visitUserName: row.visitUserName
    }
  } catch (error) {
    selectedVisitor.value = { ...row }
  } finally {
    detailLoading.value = false
  }
}

const syncSelectedVisitor = async () => {
  if (!visitorList.value.length) {
    selectedVisitor.value = null
    return
  }
  const currentId = selectedVisitor.value?.id
  const target = visitorList.value.find((item) => item.id === currentId) || visitorList.value[0]
  await fetchVisitorDetail(target)
}

const refreshPageData = async () => {
  await Promise.all([fetchSummary(), fetchVisitorList()])
}

const handleQuery = () => {
  queryParams.pageNum = 1
  refreshPageData()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.visitorName = ''
  queryParams.status = null
  refreshPageData()
}

const handleSizeChange = (value) => {
  queryParams.pageSize = value
  queryParams.pageNum = 1
  fetchVisitorList()
}

const handleCurrentChange = (value) => {
  queryParams.pageNum = value
  fetchVisitorList()
}

const handleSelectRow = (row) => {
  fetchVisitorDetail(row)
}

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
    await reserveVisitor({
      visitorName: reserveForm.visitorName,
      phone: reserveForm.phone,
      idCard: reserveForm.idCard,
      visitReason: reserveForm.visitReason,
      houseId: reserveForm.houseId
    })
    ElMessage.success('访客预约成功')
    reserveDialogVisible.value = false
    await refreshPageData()
  } catch (error) {
    ElMessage.error('访客预约失败')
  } finally {
    submitLoading.value = false
  }
}

const handleCheckinCreate = () => {
  checkinDialogVisible.value = true
}

const resetCheckinForm = () => {
  checkinForm.visitorName = ''
  checkinForm.phone = ''
  checkinForm.idCard = ''
  checkinForm.carNumber = ''
  checkinForm.houseId = null
  checkinForm.visitReason = ''
  checkinFormRef.value?.resetFields()
}

const submitCheckinForm = async () => {
  const valid = await checkinFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await checkinVisitor({
      visitorName: checkinForm.visitorName,
      phone: checkinForm.phone,
      idCard: checkinForm.idCard,
      carNumber: checkinForm.carNumber,
      houseId: checkinForm.houseId,
      visitReason: checkinForm.visitReason
    })
    ElMessage.success('现场登记成功')
    checkinDialogVisible.value = false
    await refreshPageData()
  } catch (error) {
    ElMessage.error('现场登记失败')
  } finally {
    submitLoading.value = false
  }
}

const handleCheckout = (row) => {
  ElMessageBox.confirm(`确认访客「${row.visitorName}」离场签退吗？`, '签退确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  })
    .then(async () => {
      try {
        await checkoutVisitor(row.id)
        ElMessage.success('签退成功')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('签退失败')
      }
    })
    .catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`确认取消访客「${row.visitorName}」的预约吗？`, '取消确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await cancelVisitor(row.id)
        ElMessage.success('取消成功')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('取消失败')
      }
    })
    .catch(() => {})
}

const handleApprove = (row) => {
  ElMessageBox.confirm(`确认批准访客「${row.visitorName}」的来访申请吗？`, '审批确认', {
    confirmButtonText: '批准',
    cancelButtonText: '取消',
    type: 'info'
  })
    .then(async () => {
      try {
        await approveVisitor(row.id)
        ElMessage.success('已批准来访')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('审批失败')
      }
    })
    .catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.confirm(`确认拒绝访客「${row.visitorName}」的来访申请吗？`, '拒绝确认', {
    confirmButtonText: '拒绝',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await rejectVisitor(row.id)
        ElMessage.success('已拒绝来访')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('拒绝失败')
      }
    })
    .catch(() => {})
}

onMounted(async () => {
  await refreshPageData()
})
</script>

<style scoped>
.visitor-page {
  gap: 22px;
}

.visitor-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.visitor-page__workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.75fr) minmax(320px, 0.92fr);
  gap: 18px;
  align-items: start;
}

.visitor-page__content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.visitor-page__search-card,
.visitor-page__table-card,
.visitor-page__detail-card {
  padding: 22px;
}

.visitor-page__search-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.visitor-page__search-form {
  margin-top: 4px;
}

.visitor-page__table-card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.visitor-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.visitor-page__detail-card {
  position: sticky;
  top: 24px;
}

.visitor-page__detail-meta,
.visitor-page__detail-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.visitor-page__detail-meta {
  margin-bottom: 18px;
}

.visitor-page__detail-meta div,
.visitor-page__detail-list div {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.visitor-page__detail-meta span,
.visitor-page__detail-list span {
  font-size: 12px;
  color: var(--ink-500);
}

.visitor-page__detail-meta strong,
.visitor-page__detail-list strong {
  font-size: 16px;
  color: var(--ink-900);
}

.visitor-page__detail-section + .visitor-page__detail-section {
  margin-top: 18px;
}

.visitor-page__section-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink-900);
}

.visitor-page__timeline-title {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink-900);
}

.visitor-page__timeline-text,
.visitor-page__detail-text {
  margin: 6px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--ink-600);
}

@media (max-width: 1200px) {
  .visitor-page__workspace {
    grid-template-columns: 1fr;
  }

  .visitor-page__detail-card {
    position: static;
  }
}

@media (max-width: 768px) {
  .visitor-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .visitor-page__detail-meta,
  .visitor-page__detail-list {
    grid-template-columns: 1fr;
  }

  .visitor-page__pagination {
    justify-content: center;
  }
}
</style>
