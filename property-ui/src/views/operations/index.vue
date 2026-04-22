<template>
  <div class="operations-page page-container" v-loading="loading">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">运营日志中心</div>
        <p class="page-heading__subtitle">
          将公告发布、工单推进、访客登记和收费更新整合成统一时间线，方便管理员和物业人员复盘系统运行节奏。
        </p>
      </div>
      <div class="operations-page__heading-actions">
        <span class="status-pill status-pill--success">实时汇总</span>
        <el-button type="primary" plain @click="loadTimeline">
          <el-icon><RefreshRight /></el-icon>
          刷新日志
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

    <section class="operations-page__workspace">
      <article class="soft-card operations-page__timeline-card">
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">运营时间线</div>
            <div class="soft-card__caption">按模块筛选最近发生的系统业务记录。</div>
          </div>
          <el-select v-model="activeType" style="width: 160px">
            <el-option v-for="option in filterOptions" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
        </div>

        <el-timeline class="operations-page__timeline">
          <el-timeline-item
            v-for="item in filteredTimeline"
            :key="`${item.type}-${item.id}`"
            :timestamp="item.timeText"
            :type="item.typeTone"
            hollow
          >
            <div class="operations-page__entry">
              <div class="operations-page__entry-top">
                <span class="operations-page__entry-tag">{{ item.typeLabel }}</span>
                <span class="status-pill" :class="item.pillClass">{{ item.statusText }}</span>
              </div>
              <div class="operations-page__entry-title">{{ item.title }}</div>
              <div class="operations-page__entry-desc">{{ item.summary }}</div>
              <el-button link type="primary" @click="router.push(item.route)">前往模块</el-button>
            </div>
          </el-timeline-item>
        </el-timeline>

        <div v-if="!filteredTimeline.length" class="empty-panel">当前没有可展示的运营记录。</div>
      </article>

      <aside class="soft-card operations-page__side-card">
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">模块热度</div>
            <div class="soft-card__caption">观察当前主要业务集中在哪些模块。</div>
          </div>
        </div>

        <div class="operations-page__hot-list">
          <div v-for="item in hotModules" :key="item.label" class="operations-page__hot-item">
            <div>
              <div class="operations-page__hot-label">{{ item.label }}</div>
              <div class="operations-page__hot-hint">{{ item.hint }}</div>
            </div>
            <strong>{{ item.value }}</strong>
          </div>
        </div>

        <div class="operations-page__note">
          <div class="operations-page__note-title">使用建议</div>
          <p>若报修、投诉和逾期账单同时上升，优先回到工单与收费页面确认是否存在处理堆积。</p>
        </div>
      </aside>
    </section>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { RefreshRight } from '@element-plus/icons-vue'
import { getNoticeList } from '@/api/notice'
import { getRepairList } from '@/api/repair'
import { getComplaintList } from '@/api/complaint'
import { getFeeBillList } from '@/api/fee'
import { getVisitorList } from '@/api/visitor'

const router = useRouter()

const loading = ref(false)
const activeType = ref('all')
const timeline = ref([])

const filterOptions = [
  { label: '全部', value: 'all' },
  { label: '公告', value: 'notice' },
  { label: '报修', value: 'repair' },
  { label: '投诉', value: 'complaint' },
  { label: '访客', value: 'visitor' },
  { label: '费用', value: 'fee' }
]

const filteredTimeline = computed(() => (
  activeType.value === 'all'
    ? timeline.value
    : timeline.value.filter(item => item.type === activeType.value)
))

const typeCount = computed(() => {
  const counter = {
    notice: 0,
    repair: 0,
    complaint: 0,
    visitor: 0,
    fee: 0
  }

  timeline.value.forEach(item => {
    if (counter[item.type] !== undefined) {
      counter[item.type] += 1
    }
  })

  return counter
})

const summaryCards = computed(() => [
  {
    label: '最近记录',
    value: timeline.value.length,
    hint: '本页展示按时间倒序排列的业务变更。'
  },
  {
    label: '工单流转',
    value: typeCount.value.repair + typeCount.value.complaint,
    hint: '报修与投诉记录占比。'
  },
  {
    label: '收费动作',
    value: typeCount.value.fee,
    hint: '账单生成、待缴和逾期记录。'
  },
  {
    label: '访客协同',
    value: typeCount.value.visitor,
    hint: '预约、审批和来访登记记录。'
  }
])

const hotModules = computed(() => [
  { label: '公告中心', value: typeCount.value.notice, hint: '面向全体用户的通知广播。' },
  { label: '报修工单', value: typeCount.value.repair, hint: '设备与设施问题处理流。' },
  { label: '投诉处理', value: typeCount.value.complaint, hint: '服务质检与反馈闭环。' },
  { label: '收费管理', value: typeCount.value.fee, hint: '账单、缴费与逾期追踪。' },
  { label: '访客登记', value: typeCount.value.visitor, hint: '预约审批与出入管理。' }
])

function getRecords(payload) {
  if (Array.isArray(payload)) return payload
  return payload?.records || payload?.list || []
}

function getStatusMeta(type, status) {
  if (type === 'notice') {
    return {
      statusText: Number(status) === 1 ? '已发布' : '草稿',
      typeTone: 'primary',
      pillClass: 'status-pill--primary'
    }
  }

  if (type === 'fee') {
    if (Number(status) === 2) {
      return { statusText: '已逾期', typeTone: 'danger', pillClass: 'status-pill--danger' }
    }
    if (Number(status) === 1) {
      return { statusText: '已缴费', typeTone: 'success', pillClass: 'status-pill--success' }
    }
    return { statusText: '待缴费', typeTone: 'warning', pillClass: 'status-pill--warning' }
  }

  if (Number(status) === 0) {
    return { statusText: '待处理', typeTone: 'warning', pillClass: 'status-pill--warning' }
  }

  if (Number(status) === 1) {
    return { statusText: '处理中', typeTone: 'primary', pillClass: 'status-pill--primary' }
  }

  return { statusText: '已完成', typeTone: 'success', pillClass: 'status-pill--success' }
}

function normalizeEntries(type, typeLabel, records, mapper) {
  return records.map(item => {
    const meta = getStatusMeta(type, item.status)
    return {
      type,
      typeLabel,
      id: item.id,
      route: `/${type === 'notice' ? 'notice' : type}`,
      timeText: item.updateTime || item.handleTime || item.publishTime || item.createTime || item.billMonth || '刚刚更新',
      ...meta,
      ...mapper(item)
    }
  })
}

function sortTimeline(items) {
  return items.sort((a, b) => String(b.timeText).localeCompare(String(a.timeText)))
}

async function loadTimeline() {
  loading.value = true

  try {
    const [noticeRes, repairRes, complaintRes, visitorRes, feeRes] = await Promise.allSettled([
      getNoticeList({ pageNum: 1, pageSize: 12 }),
      getRepairList({ pageNum: 1, pageSize: 12 }),
      getComplaintList({ pageNum: 1, pageSize: 12 }),
      getVisitorList({ pageNum: 1, pageSize: 12 }),
      getFeeBillList({ pageNum: 1, pageSize: 12 })
    ])

    const noticeRecords = noticeRes.status === 'fulfilled' && noticeRes.value.code === 200 ? getRecords(noticeRes.value.data) : []
    const repairRecords = repairRes.status === 'fulfilled' && repairRes.value.code === 200 ? getRecords(repairRes.value.data) : []
    const complaintRecords = complaintRes.status === 'fulfilled' && complaintRes.value.code === 200 ? getRecords(complaintRes.value.data) : []
    const visitorRecords = visitorRes.status === 'fulfilled' && visitorRes.value.code === 200 ? getRecords(visitorRes.value.data) : []
    const feeRecords = feeRes.status === 'fulfilled' && feeRes.value.code === 200 ? getRecords(feeRes.value.data) : []

    const entries = [
      ...normalizeEntries('notice', '公告', noticeRecords, item => ({
        title: item.title,
        summary: item.content?.slice(0, 80) || '查看公告详情。'
      })),
      ...normalizeEntries('repair', '报修', repairRecords, item => ({
        title: item.title || item.repairNo,
        summary: `${item.repairNo || '工单'} · ${item.handlerName || '待指派'}`
      })),
      ...normalizeEntries('complaint', '投诉', complaintRecords, item => ({
        title: item.title || item.complaintNo,
        summary: `${item.complaintNo || '投诉单'} · ${item.handlerName || '待处理'}`
      })),
      ...normalizeEntries('visitor', '访客', visitorRecords, item => ({
        title: `${item.visitorName || '访客'} 来访`,
        summary: `${item.visitReason || '访客登记'} · ${item.houseInfo || item.houseId || '房屋信息待确认'}`
      })),
      ...normalizeEntries('fee', '费用', feeRecords, item => ({
        title: item.feeTypeName || '费用账单',
        summary: `${item.billNo || '账单'} · 应收 ${item.amount ?? 0} 元`
      }))
    ]

    timeline.value = sortTimeline(entries)
  } catch (error) {
    ElMessage.error(error.message || '加载运营日志失败')
  } finally {
    loading.value = false
  }
}

loadTimeline()
</script>

<style scoped>
.operations-page__heading-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.operations-page__workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(280px, 0.8fr);
  gap: 20px;
}

.operations-page__timeline-card,
.operations-page__side-card {
  padding: 24px;
}

.operations-page__timeline {
  margin-top: 8px;
}

.operations-page__entry {
  padding: 14px 16px;
  border-radius: 18px;
  background: var(--surface-muted);
}

.operations-page__entry-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.operations-page__entry-tag {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--ink-500);
}

.operations-page__entry-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--ink-900);
}

.operations-page__entry-desc {
  margin-top: 6px;
  font-size: 13px;
  color: var(--ink-500);
  line-height: 1.7;
}

.operations-page__hot-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.operations-page__hot-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 18px;
  border-radius: 18px;
  background: var(--surface-muted);
}

.operations-page__hot-label {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink-900);
}

.operations-page__hot-hint {
  margin-top: 4px;
  font-size: 12px;
  color: var(--ink-500);
}

.operations-page__hot-item strong {
  font-size: 28px;
  color: var(--ink-900);
}

.operations-page__note {
  margin-top: 20px;
  padding: 18px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(244, 162, 97, 0.18), rgba(29, 122, 140, 0.12));
}

.operations-page__note-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--ink-900);
}

.operations-page__note p {
  margin-top: 10px;
  font-size: 13px;
  line-height: 1.75;
  color: var(--ink-700);
}

@media (max-width: 1100px) {
  .operations-page__workspace {
    grid-template-columns: 1fr;
  }
}
</style>
