<template>
  <div class="message-page page-container" v-loading="loading">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">{{ isOwner ? '我的消息中心' : '协同消息中心' }}</div>
        <p class="page-heading__subtitle">
          {{ isOwner
            ? '集中查看公告提醒、报修进度、投诉处理、账单待办和访客审批消息，避免事务分散在多个页面。'
            : '围绕公告、工单、收费和访客形成统一提醒流，帮助值班人员先处理最紧急的待办事项。' }}
        </p>
      </div>
      <div class="message-page__heading-actions">
        <span class="status-pill status-pill--primary">消息 {{ filteredMessages.length }}</span>
        <el-button type="primary" plain @click="loadMessages">
          <el-icon><RefreshRight /></el-icon>
          刷新消息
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

    <section class="message-page__workspace">
      <article class="soft-card message-page__filters">
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">消息筛选</div>
            <div class="soft-card__caption">按来源模块快速定位需要优先处理的事务。</div>
          </div>
          <span class="status-pill status-pill--success">待办优先</span>
        </div>

        <div class="message-page__filter-bar">
          <el-radio-group v-model="activeType" size="large">
            <el-radio-button v-for="tab in tabs" :key="tab.value" :label="tab.value">
              {{ tab.label }}
            </el-radio-button>
          </el-radio-group>
        </div>

        <div class="compact-list">
          <button
            v-for="item in filteredMessages"
            :key="`${item.type}-${item.id}`"
            type="button"
            class="message-page__item"
            :class="`message-page__item--${item.level}`"
            @click="openTarget(item)"
          >
            <div class="message-page__item-main">
              <div class="message-page__item-top">
                <span class="message-page__item-type">{{ item.typeLabel }}</span>
                <span class="status-pill" :class="levelClass(item.level)">{{ item.statusText }}</span>
              </div>
              <div class="compact-list__title">{{ item.title }}</div>
              <div class="compact-list__meta">{{ item.summary }}</div>
            </div>
            <div class="message-page__item-side">
              <span>{{ item.timeText }}</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </button>
        </div>

        <div v-if="!filteredMessages.length" class="empty-panel">当前筛选条件下暂无消息。</div>
      </article>

      <aside class="soft-card message-page__insight">
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">消息总览</div>
            <div class="soft-card__caption">优先关注高风险和未完成事项。</div>
          </div>
        </div>

        <div class="message-page__insight-grid">
          <div class="message-page__insight-item">
            <span>高优先级</span>
            <strong>{{ priorityCount }}</strong>
          </div>
          <div class="message-page__insight-item">
            <span>公告提醒</span>
            <strong>{{ unreadNoticeCount }}</strong>
          </div>
          <div class="message-page__insight-item">
            <span>工单处理中</span>
            <strong>{{ workingCount }}</strong>
          </div>
          <div class="message-page__insight-item">
            <span>财务待办</span>
            <strong>{{ feeTodoCount }}</strong>
          </div>
        </div>

        <div class="message-page__focus">
          <div class="message-page__focus-title">推荐处理顺序</div>
          <ol class="message-page__focus-list">
            <li>先处理超时风险和待审批事项。</li>
            <li>再跟进报修、投诉等服务工单。</li>
            <li>最后处理公告阅读和一般性信息确认。</li>
          </ol>
        </div>
      </aside>
    </section>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, RefreshRight } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getNoticeList, getUnreadCount } from '@/api/notice'
import { getRepairList, getMyRepairs } from '@/api/repair'
import { getComplaintList, getMyComplaints } from '@/api/complaint'
import { getFeeBillList, getMyBills } from '@/api/fee'
import { getVisitorList, getMyHouseVisitors } from '@/api/visitor'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeType = ref('all')
const messages = ref([])
const summary = reactive({
  unreadNoticeCount: 0,
  repairTodoCount: 0,
  complaintTodoCount: 0,
  visitorTodoCount: 0,
  feeTodoCount: 0
})

const isOwner = computed(() => userStore.userInfo?.roleId === 3)
const currentUserId = computed(() => userStore.userInfo?.id)

const tabs = [
  { label: '全部', value: 'all' },
  { label: '公告', value: 'notice' },
  { label: '报修', value: 'repair' },
  { label: '投诉', value: 'complaint' },
  { label: '访客', value: 'visitor' },
  { label: '费用', value: 'fee' }
]

const filteredMessages = computed(() => (
  activeType.value === 'all'
    ? messages.value
    : messages.value.filter(item => item.type === activeType.value)
))

const unreadNoticeCount = computed(() => summary.unreadNoticeCount)
const feeTodoCount = computed(() => summary.feeTodoCount)
const workingCount = computed(() => summary.repairTodoCount + summary.complaintTodoCount + summary.visitorTodoCount)
const priorityCount = computed(() => messages.value.filter(item => item.level === 'danger' || item.level === 'warning').length)

const summaryCards = computed(() => [
  {
    label: '公告提醒',
    value: unreadNoticeCount.value,
    hint: isOwner.value ? '未读通知与社区公告。' : '待确认与最新发布公告。'
  },
  {
    label: isOwner.value ? '我的服务进度' : '服务工单待办',
    value: summary.repairTodoCount + summary.complaintTodoCount,
    hint: isOwner.value ? '报修、投诉仍在处理中的事项。' : '待处理报修与投诉工单。'
  },
  {
    label: '访客协同',
    value: summary.visitorTodoCount,
    hint: isOwner.value ? '待审批或待到访的访客预约。' : '待登记、待确认的访客记录。'
  },
  {
    label: '费用待办',
    value: summary.feeTodoCount,
    hint: isOwner.value ? '待缴费和逾期账单。' : '待催缴与未收款账单。'
  }
])

function getRecords(payload) {
  if (Array.isArray(payload)) return payload
  return payload?.records || payload?.list || []
}

function toTimeText(value) {
  return value || '刚刚更新'
}

function pushMessage(target, item) {
  target.push({
    level: 'primary',
    statusText: '待处理',
    ...item
  })
}

function levelClass(level) {
  return {
    'status-pill--primary': level === 'primary',
    'status-pill--success': level === 'success',
    'status-pill--warning': level === 'warning',
    'status-pill--danger': level === 'danger'
  }
}

function normalizeNoticeItems(notices) {
  return notices.map(item => ({
    id: item.id,
    type: 'notice',
    typeLabel: '公告',
    level: 'primary',
    title: item.title,
    summary: item.content?.slice(0, 64) || '请及时查看公告详情。',
    statusText: item.isTop === 1 ? '置顶公告' : '最新公告',
    timeText: toTimeText(item.publishTime || item.createTime),
    route: '/notice'
  }))
}

function normalizeRepairItems(records) {
  return records
    .filter(item => [0, 1].includes(Number(item.status)))
    .map(item => ({
      id: item.id,
      type: 'repair',
      typeLabel: '报修',
      level: Number(item.status) === 0 ? 'warning' : 'primary',
      title: item.title || item.repairNo,
      summary: `${item.repairNo || '工单'} · ${item.handlerName || '待指派'} · ${item.description || item.content || '等待处理反馈'}`,
      statusText: Number(item.status) === 0 ? '待处理' : '处理中',
      timeText: toTimeText(item.createTime),
      route: '/repair'
    }))
}

function normalizeComplaintItems(records) {
  return records
    .filter(item => [0, 1].includes(Number(item.status)))
    .map(item => ({
      id: item.id,
      type: 'complaint',
      typeLabel: '投诉',
      level: Number(item.status) === 0 ? 'danger' : 'warning',
      title: item.title || item.complaintNo,
      summary: `${item.complaintNo || '投诉单'} · ${item.handlerName || '待处理'} · ${item.content || '等待受理'}`,
      statusText: Number(item.status) === 0 ? '待受理' : '处理中',
      timeText: toTimeText(item.createTime),
      route: '/complaint'
    }))
}

function normalizeVisitorItems(records) {
  return records
    .filter(item => [0, 1].includes(Number(item.status)))
    .map(item => ({
      id: item.id,
      type: 'visitor',
      typeLabel: '访客',
      level: Number(item.status) === 0 ? 'warning' : 'success',
      title: `${item.visitorName || '访客'} 来访提醒`,
      summary: `${item.visitReason || '访客预约'} · ${item.houseInfo || item.houseId || '待确认房屋'} · ${item.phone || '无电话信息'}`,
      statusText: Number(item.status) === 0 ? '待审批' : '已通过',
      timeText: toTimeText(item.appointmentTime || item.createTime),
      route: '/visitor'
    }))
}

function normalizeFeeItems(records) {
  return records
    .filter(item => [0, 2].includes(Number(item.status)))
    .map(item => ({
      id: item.id,
      type: 'fee',
      typeLabel: '费用',
      level: Number(item.status) === 2 ? 'danger' : 'warning',
      title: item.feeTypeName || '费用账单提醒',
      summary: `${item.billNo || '账单'} · 应收 ${item.amount ?? 0} 元 · 实收 ${item.paidAmount ?? 0} 元`,
      statusText: Number(item.status) === 2 ? '已逾期' : '待缴费',
      timeText: toTimeText(item.billMonth || item.createTime),
      route: '/fee'
    }))
}

function sortMessages(items) {
  return items.sort((a, b) => String(b.timeText).localeCompare(String(a.timeText)))
}

async function loadMessages() {
  loading.value = true

  try {
    const requests = isOwner.value
      ? [
          getNoticeList({ pageNum: 1, pageSize: 6, status: 1 }),
          getUnreadCount(),
          getMyRepairs({ pageNum: 1, pageSize: 50, userId: currentUserId.value }),
          getMyComplaints({ pageNum: 1, pageSize: 50, userId: currentUserId.value }),
          getMyHouseVisitors({ pageNum: 1, pageSize: 50 }),
          getMyBills({ pageNum: 1, pageSize: 50, userId: currentUserId.value })
        ]
      : [
          getNoticeList({ pageNum: 1, pageSize: 6, status: 1 }),
          getUnreadCount(),
          getRepairList({ pageNum: 1, pageSize: 50, status: 0 }),
          getComplaintList({ pageNum: 1, pageSize: 50, status: 0 }),
          getVisitorList({ pageNum: 1, pageSize: 50, status: 0 }),
          getFeeBillList({ pageNum: 1, pageSize: 50, status: 0 })
        ]

    const [
      noticeResult,
      unreadResult,
      repairResult,
      complaintResult,
      visitorResult,
      feeResult
    ] = await Promise.allSettled(requests)

    const noticeRecords = noticeResult.status === 'fulfilled' && noticeResult.value.code === 200
      ? getRecords(noticeResult.value.data)
      : []
    const repairRecords = repairResult.status === 'fulfilled' && repairResult.value.code === 200
      ? getRecords(repairResult.value.data)
      : []
    const complaintRecords = complaintResult.status === 'fulfilled' && complaintResult.value.code === 200
      ? getRecords(complaintResult.value.data)
      : []
    const visitorRecords = visitorResult.status === 'fulfilled' && visitorResult.value.code === 200
      ? getRecords(visitorResult.value.data)
      : []
    const feeRecords = feeResult.status === 'fulfilled' && feeResult.value.code === 200
      ? getRecords(feeResult.value.data)
      : []

    summary.unreadNoticeCount = unreadResult.status === 'fulfilled' && unreadResult.value.code === 200
      ? Number(unreadResult.value.data) || 0
      : noticeRecords.length
    summary.repairTodoCount = normalizeRepairItems(repairRecords).length
    summary.complaintTodoCount = normalizeComplaintItems(complaintRecords).length
    summary.visitorTodoCount = normalizeVisitorItems(visitorRecords).length
    summary.feeTodoCount = normalizeFeeItems(feeRecords).length

    const nextMessages = []
    normalizeNoticeItems(noticeRecords).forEach(item => pushMessage(nextMessages, item))
    normalizeRepairItems(repairRecords).forEach(item => pushMessage(nextMessages, item))
    normalizeComplaintItems(complaintRecords).forEach(item => pushMessage(nextMessages, item))
    normalizeVisitorItems(visitorRecords).forEach(item => pushMessage(nextMessages, item))
    normalizeFeeItems(feeRecords).forEach(item => pushMessage(nextMessages, item))

    messages.value = sortMessages(nextMessages)
  } catch (error) {
    ElMessage.error(error.message || '加载消息失败')
  } finally {
    loading.value = false
  }
}

function openTarget(item) {
  router.push(item.route)
}

loadMessages()
</script>

<style scoped>
.message-page__heading-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.message-page__workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(280px, 0.8fr);
  gap: 20px;
}

.message-page__filters,
.message-page__insight {
  padding: 24px;
}

.message-page__filter-bar {
  margin-bottom: 18px;
}

.message-page__item {
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 16px;
  align-items: center;
  padding: 18px;
  border: 1px solid rgba(221, 230, 238, 0.9);
  border-radius: 18px;
  background: var(--surface-muted);
  text-align: left;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.message-page__item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-card);
}

.message-page__item--primary {
  border-left: 4px solid var(--primary-500);
}

.message-page__item--success {
  border-left: 4px solid var(--success-500);
}

.message-page__item--warning {
  border-left: 4px solid var(--warning-500);
}

.message-page__item--danger {
  border-left: 4px solid var(--danger-500);
}

.message-page__item-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.message-page__item-type {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--ink-500);
}

.message-page__item-side {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--ink-500);
  font-size: 12px;
}

.message-page__insight-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.message-page__insight-item {
  padding: 18px;
  border-radius: 18px;
  background: var(--surface-muted);
}

.message-page__insight-item span {
  display: block;
  font-size: 12px;
  color: var(--ink-500);
}

.message-page__insight-item strong {
  display: block;
  margin-top: 8px;
  font-size: 28px;
  color: var(--ink-900);
}

.message-page__focus {
  margin-top: 22px;
  padding: 18px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(15, 76, 92, 0.94), rgba(29, 122, 140, 0.86));
  color: #fff;
}

.message-page__focus-title {
  font-size: 16px;
  font-weight: 700;
}

.message-page__focus-list {
  margin: 12px 0 0 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 13px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.86);
}

@media (max-width: 1100px) {
  .message-page__workspace {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .message-page__item {
    grid-template-columns: 1fr;
  }

  .message-page__insight-grid {
    grid-template-columns: 1fr;
  }
}
</style>
