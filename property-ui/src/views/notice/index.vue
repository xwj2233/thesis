<template>
  <div class="notice-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">{{ isOwner ? '公告中心' : '公告发布中心' }}</div>
        <p class="page-heading__subtitle">
          {{ isOwner
            ? '集中查看社区公告、置顶通知和未读提醒，让公告阅读更接近信息门户而不是后台表格。'
            : '围绕公告草稿、发布、置顶和阅读情况组织统一界面，便于物业发布和维护社区通知。' }}
        </p>
      </div>
      <div class="notice-page__heading-actions">
        <span class="status-pill status-pill--primary">未读 {{ summary.unreadCount }}</span>
        <el-button plain @click="refreshPageData">
          <el-icon><RefreshRight /></el-icon>
          刷新数据
        </el-button>
        <el-button v-if="!isOwner" type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增公告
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

    <section class="notice-page__workspace">
      <div class="notice-page__content">
        <article class="soft-card notice-page__search-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">公告筛选</div>
              <div class="soft-card__caption">按标题、类型和状态筛选社区公告记录</div>
            </div>
            <div class="notice-page__search-pills">
              <span class="status-pill status-pill--primary">当前记录 {{ total }}</span>
              <span v-if="selectedNotice?.isTop" class="status-pill status-pill--warning">置顶公告</span>
            </div>
          </div>

          <el-form ref="queryFormRef" :model="queryParams" inline class="notice-page__search-form">
            <el-form-item label="公告标题" prop="title">
              <el-input v-model="queryParams.title" placeholder="请输入标题" clearable style="width: 220px" />
            </el-form-item>
            <el-form-item label="公告类型" prop="type">
              <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width: 160px">
                <el-option label="通知" :value="1" />
                <el-option label="紧急" :value="2" />
                <el-option label="活动" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="!isOwner" label="状态" prop="status">
              <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 160px">
                <el-option label="草稿" :value="0" />
                <el-option label="已发布" :value="1" />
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

        <article class="soft-card notice-page__table-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ isOwner ? '公告列表' : '公告维护列表' }}</div>
              <div class="soft-card__caption">点击左侧公告可在右侧阅读详情，管理端可直接进行发布和置顶操作</div>
            </div>
            <span class="status-pill" :class="listTone">{{ listStatusText }}</span>
          </div>

          <el-table
            v-loading="loading"
            :data="noticeList"
            stripe
            highlight-current-row
            style="width: 100%"
            @row-click="handleSelectRow"
          >
            <el-table-column label="标题" prop="title" min-width="220" show-overflow-tooltip />
            <el-table-column label="类型" prop="type" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)">{{ getTypeName(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" prop="status" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">{{ getStatusName(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="置顶" prop="isTop" width="90" align="center">
              <template #default="{ row }">
                <span>{{ row.isTop ? '是' : '否' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="发布时间" prop="publishTime" width="170" align="center">
              <template #default="{ row }">{{ row.publishTime || '-' }}</template>
            </el-table-column>
            <el-table-column label="浏览次数" prop="viewCount" width="100" align="center">
              <template #default="{ row }">{{ row.viewCount || 0 }}</template>
            </el-table-column>
            <el-table-column v-if="!isOwner" label="操作" width="260" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click.stop="handleEdit(row)">编辑</el-button>
                <el-button v-if="row.status === 0" type="success" link @click.stop="handlePublish(row)">发布</el-button>
                <el-button :type="row.isTop ? 'warning' : 'primary'" link @click.stop="handleToggleTop(row)">
                  {{ row.isTop ? '取消置顶' : '置顶' }}
                </el-button>
                <el-button type="danger" link @click.stop="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="notice-page__pagination">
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

      <aside class="soft-card notice-page__detail-card" v-loading="detailLoading">
        <template v-if="selectedNotice">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ selectedNotice.title }}</div>
              <div class="soft-card__caption">
                {{ getTypeName(selectedNotice.type) }} · {{ selectedNotice.publishTime || '未发布' }}
              </div>
            </div>
            <div class="notice-page__detail-tags">
              <span v-if="selectedNotice.isTop" class="status-pill status-pill--warning">置顶</span>
              <el-tag :type="getStatusTagType(selectedNotice.status)">{{ getStatusName(selectedNotice.status) }}</el-tag>
            </div>
          </div>

          <div class="notice-page__detail-meta">
            <div>
              <span>浏览次数</span>
              <strong>{{ selectedNotice.viewCount || 0 }}</strong>
            </div>
            <div>
              <span>发布时间</span>
              <strong>{{ selectedNotice.publishTime || '未发布' }}</strong>
            </div>
            <div>
              <span>创建时间</span>
              <strong>{{ selectedNotice.createTime || '-' }}</strong>
            </div>
            <div>
              <span>阅读提醒</span>
              <strong>{{ isOwner ? '可标记已读' : '发布端维护' }}</strong>
            </div>
          </div>

          <div class="notice-page__detail-section">
            <div class="notice-page__section-title">公告正文</div>
            <div class="notice-page__content-box">{{ selectedNotice.content || '暂无内容' }}</div>
          </div>

          <div class="notice-page__detail-section">
            <div class="notice-page__section-title">阅读说明</div>
            <p class="notice-page__detail-text">
              {{ noticeHintText }}
            </p>
          </div>

          <div v-if="isOwner" class="notice-page__detail-section">
            <el-button type="primary" @click="handleMarkRead(selectedNotice)">标记为已读</el-button>
          </div>
        </template>

        <div v-else class="empty-panel">暂无可展示的公告详情，请先在左侧选择一条公告。</div>
      </aside>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增公告' : '编辑公告'"
      width="620px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="公告类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择公告类型" style="width: 100%">
            <el-option label="通知" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="活动" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            placeholder="请输入公告内容"
            :rows="8"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  createNotice,
  deleteNotice,
  getNoticeById,
  getNoticeList,
  getUnreadCount,
  markNoticeRead,
  toggleNoticeTop,
  updateNotice,
  updateNoticeStatus
} from '@/api/notice'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

const noticeList = ref([])
const total = ref(0)
const loading = ref(false)
const detailLoading = ref(false)
const selectedNotice = ref(null)

const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  type: null,
  status: null
})

const summary = reactive({
  totalCount: 0,
  publishedCount: 0,
  draftCount: 0,
  topCount: 0,
  unreadCount: 0
})

const dialogVisible = ref(false)
const dialogType = ref('add')
const currentId = ref(null)
const formRef = ref(null)
const submitLoading = ref(false)
const form = reactive({
  title: '',
  type: null,
  content: ''
})
const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  type: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { min: 10, max: 2000, message: '内容长度在 10 到 2000 个字符', trigger: 'blur' }
  ]
}

const summaryCards = computed(() => [
  {
    label: '公告总数',
    value: summary.totalCount,
    hint: isOwner.value ? '当前可浏览的社区公告总数' : '后台维护的公告总量'
  },
  {
    label: '已发布',
    value: summary.publishedCount,
    hint: '当前处于公开可见状态的公告数量'
  },
  {
    label: '草稿数',
    value: summary.draftCount,
    hint: isOwner.value ? '业主侧仅作状态参考' : '尚未发布的公告草稿数量'
  },
  {
    label: '置顶公告',
    value: summary.topCount,
    hint: '用于首页和列表优先展示的公告数量'
  },
  {
    label: '未读提醒',
    value: summary.unreadCount,
    hint: isOwner.value ? '基于当前账号的未读公告统计' : '管理端展示为全局阅读提醒'
  }
])

const listStatusText = computed(() => {
  if (queryParams.status === null || queryParams.status === '') {
    return isOwner.value ? '公开公告' : '全部公告'
  }
  return `当前筛选：${getStatusName(queryParams.status)}`
})

const listTone = computed(() => {
  const toneMap = {
    0: 'status-pill--warning',
    1: 'status-pill--success'
  }
  return toneMap[queryParams.status] || 'status-pill--primary'
})

const noticeHintText = computed(() => {
  if (!selectedNotice.value) return ''
  if (selectedNotice.value.status === 0) {
    return '当前公告仍为草稿状态，仅管理端可见，发布后才会进入门户和业主侧列表。'
  }
  if (selectedNotice.value.isTop) {
    return '该公告已被置顶，会优先出现在门户公告区和公告列表顶部。'
  }
  return '该公告已发布，可在门户和业主端正常查看。'
})

const getTypeName = (type) => {
  const map = {
    1: '通知',
    2: '紧急',
    3: '活动'
  }
  return map[type] || '未知'
}

const getTypeTagType = (type) => {
  const map = {
    1: 'primary',
    2: 'danger',
    3: 'success'
  }
  return map[type] || 'info'
}

const getStatusName = (status) => {
  const map = {
    0: '草稿',
    1: '已发布'
  }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = {
    0: 'info',
    1: 'success'
  }
  return map[status] || 'info'
}

const fetchSummary = async () => {
  const [allRes, publishedRes, draftRes] = await Promise.all([
    getNoticeList({ pageNum: 1, pageSize: 1, ...(isOwner.value ? { status: 1 } : {}) }),
    getNoticeList({ pageNum: 1, pageSize: 1, status: 1 }),
    getNoticeList({ pageNum: 1, pageSize: 1, status: 0 })
  ])

  summary.totalCount = Number(allRes.data?.total || 0)
  summary.publishedCount = Number(publishedRes.data?.total || 0)
  summary.draftCount = Number(draftRes.data?.total || 0)

  const topRes = await getNoticeList({ pageNum: 1, pageSize: 200, status: 1 })
  const topRecords = topRes.data?.records || topRes.data?.list || []
  summary.topCount = topRecords.filter((item) => item.isTop).length

  try {
    const unreadRes = await getUnreadCount()
    summary.unreadCount = Number(unreadRes.data || 0)
  } catch (error) {
    summary.unreadCount = 0
  }
}

const fetchNoticeListData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    if (queryParams.title) params.title = queryParams.title
    if (queryParams.type !== null && queryParams.type !== '') params.type = queryParams.type
    if (!isOwner.value && queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
    if (isOwner.value) params.status = 1

    const res = await getNoticeList(params)
    noticeList.value = res.data?.records || res.data?.list || []
    total.value = Number(res.data?.total || 0)
    await syncSelectedNotice()
  } catch (error) {
    ElMessage.error('获取公告列表失败')
  } finally {
    loading.value = false
  }
}

const fetchNoticeDetail = async (row) => {
  if (!row?.id) {
    selectedNotice.value = null
    return
  }
  detailLoading.value = true
  try {
    const res = await getNoticeById(row.id)
    selectedNotice.value = {
      ...row,
      ...(res.data || {})
    }
  } catch (error) {
    selectedNotice.value = { ...row }
  } finally {
    detailLoading.value = false
  }
}

const syncSelectedNotice = async () => {
  if (!noticeList.value.length) {
    selectedNotice.value = null
    return
  }
  const currentId = selectedNotice.value?.id
  const target = noticeList.value.find((item) => item.id === currentId) || noticeList.value[0]
  await fetchNoticeDetail(target)
}

const refreshPageData = async () => {
  await Promise.all([fetchSummary(), fetchNoticeListData()])
}

const handleQuery = () => {
  queryParams.pageNum = 1
  refreshPageData()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.title = ''
  queryParams.type = null
  queryParams.status = null
  refreshPageData()
}

const handleSizeChange = (value) => {
  queryParams.pageSize = value
  queryParams.pageNum = 1
  fetchNoticeListData()
}

const handleCurrentChange = (value) => {
  queryParams.pageNum = value
  fetchNoticeListData()
}

const handleSelectRow = (row) => {
  fetchNoticeDetail(row)
}

const resetForm = () => {
  form.title = ''
  form.type = null
  form.content = ''
  currentId.value = null
  formRef.value?.resetFields()
}

const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  dialogType.value = 'edit'
  currentId.value = row.id
  form.title = row.title
  form.type = row.type
  form.content = row.content
  dialogVisible.value = true
}

const submitForm = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    const payload = {
      title: form.title,
      type: form.type,
      content: form.content
    }
    if (dialogType.value === 'add') {
      await createNotice(payload)
      ElMessage.success('新增公告成功')
    } else {
      await updateNotice(currentId.value, payload)
      ElMessage.success('编辑公告成功')
    }
    dialogVisible.value = false
    await refreshPageData()
  } catch (error) {
    ElMessage.error('保存公告失败')
  } finally {
    submitLoading.value = false
  }
}

const handlePublish = (row) => {
  ElMessageBox.confirm(`确认发布公告「${row.title}」吗？`, '发布确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  })
    .then(async () => {
      try {
        await updateNoticeStatus(row.id, { status: 1 })
        ElMessage.success('发布成功')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('发布公告失败')
      }
    })
    .catch(() => {})
}

const handleToggleTop = async (row) => {
  try {
    await toggleNoticeTop(row.id)
    ElMessage.success(row.isTop ? '已取消置顶' : '置顶成功')
    await refreshPageData()
  } catch (error) {
    ElMessage.error('置顶操作失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确认删除公告「${row.title}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteNotice(row.id)
        ElMessage.success('删除成功')
        await refreshPageData()
      } catch (error) {
        ElMessage.error('删除公告失败')
      }
    })
    .catch(() => {})
}

const handleMarkRead = async (row) => {
  try {
    await markNoticeRead(row.id)
    ElMessage.success('已标记为已读')
    await fetchSummary()
  } catch (error) {
    ElMessage.error('标记已读失败')
  }
}

onMounted(async () => {
  await refreshPageData()
})
</script>

<style scoped>
.notice-page {
  gap: 22px;
}

.notice-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.notice-page__workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.75fr) minmax(320px, 0.92fr);
  gap: 18px;
  align-items: start;
}

.notice-page__content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.notice-page__search-card,
.notice-page__table-card,
.notice-page__detail-card {
  padding: 22px;
}

.notice-page__search-pills,
.notice-page__detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.notice-page__search-form {
  margin-top: 4px;
}

.notice-page__table-card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.notice-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.notice-page__detail-card {
  position: sticky;
  top: 24px;
}

.notice-page__detail-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.notice-page__detail-meta div {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.notice-page__detail-meta span {
  font-size: 12px;
  color: var(--ink-500);
}

.notice-page__detail-meta strong {
  font-size: 16px;
  color: var(--ink-900);
}

.notice-page__detail-section + .notice-page__detail-section {
  margin-top: 18px;
}

.notice-page__section-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink-900);
}

.notice-page__content-box {
  padding: 18px;
  border-radius: 16px;
  background: #f6f9fb;
  color: var(--ink-700);
  line-height: 1.8;
  white-space: pre-wrap;
}

.notice-page__detail-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--ink-600);
}

@media (max-width: 1200px) {
  .notice-page__workspace {
    grid-template-columns: 1fr;
  }

  .notice-page__detail-card {
    position: static;
  }
}

@media (max-width: 768px) {
  .notice-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .notice-page__detail-meta {
    grid-template-columns: 1fr;
  }

  .notice-page__pagination {
    justify-content: center;
  }
}
</style>
