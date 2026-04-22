<template>
  <div class="portal-page">
    <header class="portal-header">
      <div class="portal-header__inner">
        <div class="portal-header__brand">
          <div class="portal-header__logo">P</div>
          <div>
            <div class="portal-header__title">社区物业服务门户</div>
            <div class="portal-header__subtitle">公告、报修、访客与费用服务的统一入口</div>
          </div>
        </div>
        <div class="portal-header__actions">
          <el-button text @click="scrollToSection('notices')">查看公告</el-button>
          <el-button text @click="scrollToSection('services')">便民服务</el-button>
          <el-button v-if="hasToken" type="primary" @click="goToDashboard">进入系统</el-button>
          <el-button v-else type="primary" @click="loginDialogVisible = true">用户登录</el-button>
        </div>
      </div>
    </header>

    <main class="portal-main">
      <section class="portal-hero">
        <div class="portal-hero__copy">
          <div class="portal-hero__eyebrow">Smart Community Service</div>
          <h1 class="portal-hero__title">一个面向业主、物业与访客的社区协同门户</h1>
          <p class="portal-hero__text">
            通过统一门户集中展示社区公告、报修动态、收费摘要和投诉进展，让社区运行情况更清晰、物业服务流程更透明。
          </p>
          <div class="portal-hero__buttons">
            <el-button type="primary" size="large" @click="handleServiceEntry('/repair')">我要报修</el-button>
            <el-button size="large" @click="handleServiceEntry('/visitor')">访客预约</el-button>
          </div>
        </div>

        <div class="portal-hero__panel">
          <div class="portal-hero__panel-label">社区运行概览</div>
          <div class="portal-hero__stats">
            <div v-for="item in heroStats" :key="item.label" class="portal-hero__stat">
              <div class="portal-hero__stat-value">{{ item.value }}</div>
              <div class="portal-hero__stat-label">{{ item.label }}</div>
              <div class="portal-hero__stat-hint">{{ item.hint }}</div>
            </div>
          </div>
        </div>
      </section>

      <section id="services" class="portal-services">
        <div class="portal-section-head">
          <div>
            <div class="portal-section-head__eyebrow">Service Hub</div>
            <h2 class="portal-section-head__title">高频服务入口</h2>
          </div>
          <p class="portal-section-head__text">按照使用场景组织入口，让用户可以快速完成高频操作。</p>
        </div>

        <div class="portal-service-grid">
          <button
            v-for="service in serviceCards"
            :key="service.title"
            class="portal-service-card"
            type="button"
            @click="handleServiceEntry(service.path)"
          >
            <div class="portal-service-card__icon" :class="service.tone">
              <el-icon :size="24"><component :is="service.icon" /></el-icon>
            </div>
            <div class="portal-service-card__title">{{ service.title }}</div>
            <div class="portal-service-card__desc">{{ service.description }}</div>
          </button>
        </div>
      </section>

      <section class="portal-overview">
        <div class="portal-overview__main" id="notices">
          <div class="portal-card portal-card--feature">
            <div class="portal-card__header">
              <div>
                <div class="portal-card__eyebrow">Featured Notice</div>
                <div class="portal-card__title">置顶公告</div>
              </div>
              <el-button text @click="handleServiceEntry('/notice')">全部公告</el-button>
            </div>

            <div v-if="loadingNotices" class="empty-panel">公告加载中...</div>
            <template v-else-if="featuredNotice">
              <div class="portal-feature">
                <div class="portal-feature__meta">
                  <el-tag type="danger" size="small" v-if="featuredNotice.isTop === 1">置顶</el-tag>
                  <el-tag :type="getNoticeTypeTag(featuredNotice.type)" size="small">{{ getNoticeTypeName(featuredNotice.type) }}</el-tag>
                  <span>{{ formatTime(featuredNotice.publishTime || featuredNotice.createTime) }}</span>
                </div>
                <h3 class="portal-feature__title">{{ featuredNotice.title }}</h3>
                <p class="portal-feature__text">{{ extractSummary(featuredNotice.content, '暂无公告摘要。') }}</p>
              </div>
            </template>
            <div v-else class="empty-panel">暂无可展示公告</div>
          </div>

          <div class="portal-card">
            <div class="portal-card__header">
              <div>
                <div class="portal-card__eyebrow">Latest Repairs</div>
                <div class="portal-card__title">报修动态</div>
              </div>
            </div>
            <div v-if="loadingRepairs" class="empty-panel">报修动态加载中...</div>
            <div v-else-if="repairFeed.length" class="compact-list">
              <div v-for="item in repairFeed" :key="item.repairNo" class="compact-list__item">
                <div>
                  <div class="compact-list__title">{{ item.title }}</div>
                  <div class="compact-list__meta">{{ getRepairTypeName(item.type) }} · {{ formatTime(item.createTime) }}</div>
                </div>
                <el-tag :type="getRepairStatusTag(item.status)" size="small">{{ getRepairStatusName(item.status) }}</el-tag>
              </div>
            </div>
            <div v-else class="empty-panel">暂无公开报修动态</div>
          </div>

          <div class="portal-card">
            <div class="portal-card__header">
              <div>
                <div class="portal-card__eyebrow">Complaint Progress</div>
                <div class="portal-card__title">投诉进展</div>
              </div>
            </div>
            <div v-if="loadingComplaints" class="empty-panel">投诉进展加载中...</div>
            <div v-else-if="complaintFeed.length" class="compact-list">
              <div v-for="item in complaintFeed" :key="item.complaintNo" class="compact-list__item">
                <div>
                  <div class="compact-list__title">{{ item.title }}</div>
                  <div class="compact-list__meta">{{ getComplaintTypeName(item.type) }} · {{ formatTime(item.createTime) }}</div>
                </div>
                <el-tag :type="getComplaintStatusTag(item.status)" size="small">{{ getComplaintStatusName(item.status) }}</el-tag>
              </div>
            </div>
            <div v-else class="empty-panel">暂无投诉数据</div>
          </div>
        </div>

        <div class="portal-overview__aside">
          <div class="portal-card">
            <div class="portal-card__header">
              <div>
                <div class="portal-card__eyebrow">Fee Summary</div>
                <div class="portal-card__title">收费概览</div>
              </div>
            </div>

            <div v-if="loadingFee" class="empty-panel">收费概览加载中...</div>
            <div v-else class="portal-mini-metrics">
              <div class="portal-mini-metrics__item">
                <span>账单总数</span>
                <strong>{{ feeSummary.totalBillCount || 0 }}</strong>
              </div>
              <div class="portal-mini-metrics__item">
                <span>已缴账单</span>
                <strong>{{ feeSummary.paidCount || 0 }}</strong>
              </div>
              <div class="portal-mini-metrics__item">
                <span>待缴账单</span>
                <strong>{{ feeSummary.unpaidCount || 0 }}</strong>
              </div>
              <div class="portal-mini-metrics__item">
                <span>累计金额</span>
                <strong>¥ {{ formatAmount(feeSummary.totalAmount) }}</strong>
              </div>
            </div>
          </div>

          <div class="portal-card">
            <div class="portal-card__header">
              <div>
                <div class="portal-card__eyebrow">Notice Feed</div>
                <div class="portal-card__title">最新公告</div>
              </div>
            </div>

            <div v-if="loadingNotices" class="empty-panel">最新公告加载中...</div>
            <div v-else-if="noticeFeed.length" class="compact-list">
              <div v-for="item in noticeFeed" :key="item.id" class="compact-list__item">
                <div>
                  <div class="compact-list__title">{{ item.title }}</div>
                  <div class="compact-list__meta">{{ getNoticeTypeName(item.type) }} · {{ formatTime(item.publishTime || item.createTime) }}</div>
                </div>
                <el-tag v-if="item.isTop === 1" type="danger" size="small">置顶</el-tag>
              </div>
            </div>
            <div v-else class="empty-panel">暂无公告</div>
          </div>

          <div class="portal-card">
            <div class="portal-card__header">
              <div>
                <div class="portal-card__eyebrow">Service Guide</div>
                <div class="portal-card__title">办事指引</div>
              </div>
            </div>

            <div class="portal-guide">
              <div class="portal-guide__item">
                <div class="portal-guide__step">1</div>
                <div>
                  <div class="compact-list__title">报修提交</div>
                  <div class="compact-list__meta">业主填写故障描述后提交工单，物业按状态处理并回写反馈。</div>
                </div>
              </div>
              <div class="portal-guide__item">
                <div class="portal-guide__step">2</div>
                <div>
                  <div class="compact-list__title">访客审批</div>
                  <div class="compact-list__meta">访客预约后由业主审批，通过后再进行签到与签退。</div>
                </div>
              </div>
              <div class="portal-guide__item">
                <div class="portal-guide__step">3</div>
                <div>
                  <div class="compact-list__title">费用查询</div>
                  <div class="compact-list__meta">住户可以在线查看账单、掌握缴费进度与费用结构。</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <footer class="portal-footer">
      <div>社区物业服务门户</div>
      <div>让物业协同更透明，让住户服务更高效</div>
    </footer>

    <LoginDialog v-model="loginDialogVisible" />
  </div>
</template>

<script setup>
import { computed, ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Bell,
  ChatDotSquare,
  CreditCard,
  DataLine,
  Service,
  SetUp,
  Tickets
} from '@element-plus/icons-vue'
import {
  getPublicNotices,
  getPublicRepairs,
  getPublicFeeSummary,
  getPublicComplaints
} from '@/api/public'
import { useUserStore } from '@/store/user'
import LoginDialog from '@/components/LoginDialog.vue'

const router = useRouter()
const userStore = useUserStore()

const hasToken = computed(() => !!userStore.token)
const loginDialogVisible = ref(false)

const notices = ref([])
const repairs = ref([])
const complaints = ref([])
const feeSummary = reactive({
  totalBillCount: 0,
  paidCount: 0,
  unpaidCount: 0,
  totalAmount: 0,
  paidAmount: 0
})

const loadingNotices = ref(false)
const loadingRepairs = ref(false)
const loadingFee = ref(false)
const loadingComplaints = ref(false)

const serviceCards = [
  {
    title: '公告查看',
    description: '了解社区最新通知、活动安排和重要提示。',
    path: '/notice',
    icon: Bell,
    tone: 'tone-primary'
  },
  {
    title: '在线报修',
    description: '提交故障工单并实时追踪处理进度。',
    path: '/repair',
    icon: SetUp,
    tone: 'tone-warning'
  },
  {
    title: '费用查询',
    description: '查看账单状态、收费明细和缴费记录。',
    path: '/fee',
    icon: CreditCard,
    tone: 'tone-success'
  },
  {
    title: '访客预约',
    description: '完成预约、审批和到访核验的完整流程。',
    path: '/visitor',
    icon: Tickets,
    tone: 'tone-accent'
  }
]

const featuredNotice = computed(() => notices.value[0] || null)
const noticeFeed = computed(() => notices.value.slice(1, 5))
const repairFeed = computed(() => repairs.value.slice(0, 4))
const complaintFeed = computed(() => complaints.value.slice(0, 4))

const heroStats = computed(() => [
  {
    label: '公开公告',
    value: notices.value.length || 0,
    hint: '当前门户中可展示的最新公告数量'
  },
  {
    label: '报修动态',
    value: repairs.value.length || 0,
    hint: '公开展示的近期报修工单摘要'
  },
  {
    label: '待缴账单',
    value: feeSummary.unpaidCount || 0,
    hint: '收费概览中的待缴账单数量'
  },
  {
    label: '投诉进展',
    value: complaints.value.length || 0,
    hint: '可公开查看的投诉处理进展记录'
  }
])

const goToDashboard = () => router.push('/dashboard')

const handleServiceEntry = (path) => {
  if (hasToken.value) {
    router.push(path)
    return
  }
  loginDialogVisible.value = true
}

const scrollToSection = (id) => {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

const formatTime = (value) => {
  if (!value) return '暂无时间'
  return String(value).replace('T', ' ').slice(0, 16)
}

const formatAmount = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const extractSummary = (value, fallback) => {
  if (!value) return fallback
  return String(value).replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').slice(0, 92) + (String(value).length > 92 ? '...' : '')
}

const getNoticeTypeName = (type) => {
  const map = { 1: '通知', 2: '紧急', 3: '活动' }
  return map[type] || '通知'
}

const getNoticeTypeTag = (type) => {
  const map = { 1: '', 2: 'danger', 3: 'success' }
  return map[type] || ''
}

const getRepairTypeName = (type) => {
  const map = { 1: '水电', 2: '门窗', 3: '墙面', 4: '电梯', 5: '公共设施', 6: '其他' }
  return map[type] || '其他'
}

const getRepairStatusName = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

const getRepairStatusTag = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const getComplaintTypeName = (type) => {
  const map = { 1: '服务态度', 2: '环境卫生', 3: '设施问题', 4: '噪音扰民', 5: '安全隐患', 6: '建议反馈' }
  return map[type] || '意见反馈'
}

const getComplaintStatusName = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已处理', 3: '已关闭' }
  return map[status] || '未知'
}

const getComplaintStatusTag = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const loadData = async () => {
  loadingNotices.value = true
  loadingRepairs.value = true
  loadingFee.value = true
  loadingComplaints.value = true

  try {
    const [noticeRes, repairRes, feeRes, complaintRes] = await Promise.allSettled([
      getPublicNotices({ pageNum: 1, pageSize: 6 }),
      getPublicRepairs({ limit: 6 }),
      getPublicFeeSummary(),
      getPublicComplaints({ limit: 6 })
    ])

    if (noticeRes.status === 'fulfilled') {
      notices.value = noticeRes.value.data?.records || []
    }

    if (repairRes.status === 'fulfilled') {
      repairs.value = repairRes.value.data || []
    }

    if (feeRes.status === 'fulfilled') {
      Object.assign(feeSummary, feeRes.value.data || {})
    }

    if (complaintRes.status === 'fulfilled') {
      complaints.value = complaintRes.value.data || []
    }
  } finally {
    loadingNotices.value = false
    loadingRepairs.value = false
    loadingFee.value = false
    loadingComplaints.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.portal-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  color: #14213d;
}

.portal-header {
  position: sticky;
  top: 0;
  z-index: 20;
  backdrop-filter: blur(14px);
  background: rgba(255, 255, 255, 0.86);
  border-bottom: 1px solid rgba(221, 230, 238, 0.92);
}

.portal-header__inner,
.portal-main,
.portal-footer {
  width: min(1240px, calc(100% - 32px));
  margin: 0 auto;
}

.portal-header__inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  min-height: 78px;
}

.portal-header__brand,
.portal-header__actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.portal-header__logo {
  width: 46px;
  height: 46px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  background: linear-gradient(135deg, #0f4c5c, #1d7a8c);
  color: #fff;
  font-size: 22px;
  font-weight: 800;
}

.portal-header__title {
  font-size: 18px;
  font-weight: 700;
}

.portal-header__subtitle {
  margin-top: 4px;
  font-size: 13px;
  color: #5d728c;
}

.portal-main {
  display: flex;
  flex-direction: column;
  gap: 28px;
  padding: 28px 0 40px;
}

.portal-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(320px, 0.8fr);
  gap: 24px;
  padding: 34px;
  border-radius: 30px;
  background:
    radial-gradient(circle at top right, rgba(244, 162, 97, 0.22), transparent 28%),
    linear-gradient(135deg, rgba(15, 76, 92, 0.98), rgba(29, 122, 140, 0.94));
  box-shadow: 0 24px 48px rgba(20, 33, 61, 0.18);
  color: #fff;
}

.portal-hero__eyebrow,
.portal-section-head__eyebrow,
.portal-card__eyebrow {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.portal-hero__title {
  margin-top: 12px;
  font-size: clamp(32px, 5vw, 48px);
  line-height: 1.12;
}

.portal-hero__text {
  margin-top: 16px;
  max-width: 620px;
  font-size: 15px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.82);
}

.portal-hero__buttons {
  display: flex;
  gap: 14px;
  margin-top: 26px;
  flex-wrap: wrap;
}

.portal-hero__panel {
  padding: 22px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.portal-hero__panel-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.78);
}

.portal-hero__stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin-top: 18px;
}

.portal-hero__stat {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.1);
}

.portal-hero__stat-value {
  font-size: 28px;
  font-weight: 700;
}

.portal-hero__stat-label {
  margin-top: 6px;
  font-size: 13px;
  font-weight: 600;
}

.portal-hero__stat-hint {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.72);
}

.portal-services {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.portal-section-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 18px;
}

.portal-section-head__title {
  margin-top: 6px;
  font-size: 28px;
}

.portal-section-head__text {
  max-width: 420px;
  font-size: 14px;
  line-height: 1.7;
  color: #5d728c;
}

.portal-service-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.portal-service-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 14px;
  padding: 22px;
  border: 1px solid rgba(221, 230, 238, 0.92);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 16px 28px rgba(20, 33, 61, 0.08);
  cursor: pointer;
  text-align: left;
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.portal-service-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 24px 34px rgba(20, 33, 61, 0.12);
}

.portal-service-card__icon {
  width: 52px;
  height: 52px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
}

.portal-service-card__icon.tone-primary {
  background: rgba(29, 122, 140, 0.1);
  color: #16697a;
}

.portal-service-card__icon.tone-warning {
  background: rgba(233, 160, 59, 0.14);
  color: #d07f11;
}

.portal-service-card__icon.tone-success {
  background: rgba(42, 157, 143, 0.14);
  color: #2a9d8f;
}

.portal-service-card__icon.tone-accent {
  background: rgba(244, 162, 97, 0.14);
  color: #db7e2a;
}

.portal-service-card__title {
  font-size: 18px;
  font-weight: 700;
}

.portal-service-card__desc {
  font-size: 14px;
  line-height: 1.7;
  color: #5d728c;
}

.portal-overview {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(300px, 0.75fr);
  gap: 24px;
}

.portal-overview__main,
.portal-overview__aside {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.portal-card {
  padding: 24px;
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(221, 230, 238, 0.92);
  box-shadow: 0 18px 32px rgba(20, 33, 61, 0.08);
}

.portal-card--feature {
  min-height: 300px;
}

.portal-card__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 18px;
}

.portal-card__title {
  margin-top: 4px;
  font-size: 22px;
  font-weight: 700;
}

.portal-feature {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.portal-feature__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  font-size: 13px;
  color: #5d728c;
}

.portal-feature__title {
  font-size: 26px;
  line-height: 1.3;
}

.portal-feature__text {
  font-size: 14px;
  line-height: 1.9;
  color: #4f627b;
}

.portal-mini-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.portal-mini-metrics__item {
  padding: 16px;
  border-radius: 18px;
  background: #f6f9fb;
}

.portal-mini-metrics__item span {
  display: block;
  font-size: 13px;
  color: #5d728c;
}

.portal-mini-metrics__item strong {
  display: block;
  margin-top: 8px;
  font-size: 22px;
  color: #14213d;
}

.portal-guide {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.portal-guide__item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 14px 0;
  border-top: 1px dashed rgba(156, 176, 195, 0.45);
}

.portal-guide__item:first-child {
  border-top: none;
  padding-top: 0;
}

.portal-guide__step {
  width: 30px;
  height: 30px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(29, 122, 140, 0.12);
  color: #16697a;
  font-size: 13px;
  font-weight: 800;
}

.portal-footer {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  padding: 0 0 26px;
  font-size: 13px;
  color: #5d728c;
}

@media (max-width: 1100px) {
  .portal-service-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .portal-overview,
  .portal-hero {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .portal-header__inner,
  .portal-footer {
    width: calc(100% - 24px);
  }

  .portal-main {
    width: calc(100% - 24px);
  }

  .portal-header__inner,
  .portal-section-head,
  .portal-footer {
    flex-direction: column;
    align-items: flex-start;
  }

  .portal-header__actions {
    width: 100%;
    flex-wrap: wrap;
  }

  .portal-hero,
  .portal-card {
    padding: 22px;
  }

  .portal-service-grid,
  .portal-mini-metrics,
  .portal-hero__stats {
    grid-template-columns: 1fr;
  }

  .portal-hero__title {
    font-size: 30px;
  }
}
</style>
