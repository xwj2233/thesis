<template>
  <div class="page-container owner-dashboard">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">业主事务中心</div>
        <div class="page-heading__subtitle">
          将账单、报修、投诉、公告和访客审批集中在一个首页中，突出“我需要处理什么”和“我的事项进展到了哪里”，让业主登录后能快速进入真实使用场景。
        </div>
      </div>
      <div class="owner-dashboard__heading-actions">
        <el-button @click="router.push('/notice')">查看公告</el-button>
        <el-button type="primary" @click="router.push('/repair')">提交报修</el-button>
      </div>
    </section>

    <section class="metric-grid">
      <article v-for="item in metricCards" :key="item.label" class="metric-card">
        <div class="metric-card__eyebrow">{{ item.eyebrow }}</div>
        <div class="metric-card__value">{{ item.value }}</div>
        <div class="metric-card__hint">{{ item.hint }}</div>
      </article>
    </section>

    <section class="owner-dashboard__content">
      <div class="owner-dashboard__main">
        <div class="soft-card owner-dashboard__panel">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">我的待办</div>
              <div class="soft-card__caption">登录后最需要优先处理的事项</div>
            </div>
            <span class="status-pill status-pill--primary">事务聚合</span>
          </div>

          <div v-if="todoItems.length" class="compact-list">
            <div v-for="item in todoItems" :key="item.title" class="compact-list__item">
              <div>
                <div class="compact-list__title">{{ item.title }}</div>
                <div class="compact-list__meta">{{ item.description }}</div>
              </div>
              <el-button text @click="router.push(item.path)">处理</el-button>
            </div>
          </div>
          <div v-else class="empty-panel">当前没有待处理事项，社区服务状态良好。</div>
        </div>

        <div class="soft-card owner-dashboard__panel">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">我的报修进展</div>
              <div class="soft-card__caption">显示最近提交的报修记录及当前状态</div>
            </div>
            <el-button text @click="router.push('/repair')">更多</el-button>
          </div>

          <div v-if="loading.repairs" class="empty-panel">报修记录加载中...</div>
          <div v-else-if="repairList.length" class="compact-list">
            <div v-for="item in repairList" :key="item.id || item.repairNo" class="compact-list__item">
              <div>
                <div class="compact-list__title">{{ item.title || item.repairNo }}</div>
                <div class="compact-list__meta">{{ getRepairTypeName(item.type) }} · {{ formatTime(item.createTime) }}</div>
              </div>
              <el-tag :type="getRepairStatusTag(item.status)" size="small">{{ getRepairStatusName(item.status) }}</el-tag>
            </div>
          </div>
          <div v-else class="empty-panel">暂无报修记录</div>
        </div>

        <div class="soft-card owner-dashboard__panel">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">我的投诉进展</div>
              <div class="soft-card__caption">快速查看最近投诉处理状态与结果</div>
            </div>
            <el-button text @click="router.push('/complaint')">更多</el-button>
          </div>

          <div v-if="loading.complaints" class="empty-panel">投诉记录加载中...</div>
          <div v-else-if="complaintList.length" class="compact-list">
            <div v-for="item in complaintList" :key="item.id || item.complaintNo" class="compact-list__item">
              <div>
                <div class="compact-list__title">{{ item.title }}</div>
                <div class="compact-list__meta">{{ formatTime(item.createTime) }}</div>
              </div>
              <el-tag :type="getComplaintStatusTag(item.status)" size="small">{{ getComplaintStatusName(item.status) }}</el-tag>
            </div>
          </div>
          <div v-else class="empty-panel">暂无投诉记录</div>
        </div>
      </div>

      <div class="owner-dashboard__aside">
        <div class="soft-card owner-dashboard__panel">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">快捷服务</div>
              <div class="soft-card__caption">从首页直达最常用的业主操作</div>
            </div>
          </div>

          <div class="owner-dashboard__quick-grid">
            <button v-for="item in quickActions" :key="item.title" type="button" class="owner-dashboard__quick-card" @click="router.push(item.path)">
              <div class="owner-dashboard__quick-icon" :class="item.tone">
                <el-icon :size="18"><component :is="item.icon" /></el-icon>
              </div>
              <div class="compact-list__title">{{ item.title }}</div>
              <div class="compact-list__meta">{{ item.description }}</div>
            </button>
          </div>
        </div>

        <div class="soft-card owner-dashboard__panel">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">账单摘要</div>
              <div class="soft-card__caption">突出未缴账单和账期信息</div>
            </div>
            <el-button text @click="router.push('/fee')">更多</el-button>
          </div>

          <div v-if="loading.bills" class="empty-panel">账单加载中...</div>
          <div v-else-if="billList.length" class="compact-list">
            <div v-for="item in billList" :key="item.id || item.billNo" class="compact-list__item">
              <div>
                <div class="compact-list__title">{{ item.billMonth }} {{ getFeeTypeName(item.feeTypeId) }}</div>
                <div class="compact-list__meta">{{ item.houseName || '账单记录' }} · ¥ {{ formatMoney(item.amount) }}</div>
              </div>
              <el-tag :type="getBillStatusTag(item.status)" size="small">{{ getBillStatusName(item.status) }}</el-tag>
            </div>
          </div>
          <div v-else class="empty-panel">暂无账单信息</div>
        </div>

        <div class="soft-card owner-dashboard__panel">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">最新公告</div>
              <div class="soft-card__caption">优先展示置顶和未读公告</div>
            </div>
            <el-button text @click="router.push('/notice')">更多</el-button>
          </div>

          <div v-if="loading.notices" class="empty-panel">公告加载中...</div>
          <div v-else-if="noticeList.length" class="compact-list">
            <div v-for="item in noticeList" :key="item.id" class="compact-list__item">
              <div>
                <div class="compact-list__title">{{ item.title }}</div>
                <div class="compact-list__meta">{{ formatTime(item.publishTime || item.createTime) }}</div>
              </div>
              <el-tag v-if="item.isTop === 1" type="danger" size="small">置顶</el-tag>
            </div>
          </div>
          <div v-else class="empty-panel">暂无公告</div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Bell,
  ChatLineSquare,
  CreditCard,
  SetUp,
  Tickets
} from '@element-plus/icons-vue'
import { getMyRepairs } from '@/api/repair'
import { getMyBills } from '@/api/fee'
import { getMyComplaints } from '@/api/complaint'
import { getNoticeList, getUnreadCount } from '@/api/notice'

const router = useRouter()

const stats = reactive({
  unpaidBills: 0,
  myRepairs: 0,
  myComplaints: 0,
  unreadNotices: 0
})

const repairList = ref([])
const billList = ref([])
const complaintList = ref([])
const noticeList = ref([])

const loading = reactive({
  repairs: false,
  bills: false,
  complaints: false,
  notices: false
})

const repairTypeNameMap = {
  1: '水电',
  2: '门窗',
  3: '墙面',
  4: '电梯',
  5: '公共设施',
  6: '其他'
}

const repairStatusMap = {
  0: '待处理',
  1: '处理中',
  2: '已完成',
  3: '已取消'
}

const complaintStatusMap = {
  0: '待处理',
  1: '处理中',
  2: '已处理',
  3: '已关闭'
}

const billStatusMap = {
  0: '待缴费',
  1: '已缴费',
  2: '部分缴费'
}

const feeTypeMap = {
  1: '物业费',
  2: '水费',
  3: '电费',
  4: '燃气费',
  5: '停车费'
}

const metricCards = computed(() => [
  {
    eyebrow: 'Bills',
    label: '待缴账单',
    value: stats.unpaidBills,
    hint: '优先关注逾期账单与本月新增账期'
  },
  {
    eyebrow: 'Repairs',
    label: '我的报修',
    value: stats.myRepairs,
    hint: '快速查看报修进度和当前处理状态'
  },
  {
    eyebrow: 'Complaints',
    label: '我的投诉',
    value: stats.myComplaints,
    hint: '跟踪投诉建议的处理与关闭进度'
  },
  {
    eyebrow: 'Notices',
    label: '未读公告',
    value: stats.unreadNotices,
    hint: '及时关注社区通知、活动和重要提醒'
  }
])

const todoItems = computed(() => {
  const items = []

  if (stats.unpaidBills > 0) {
    items.push({
      title: `还有 ${stats.unpaidBills} 条账单待处理`,
      description: '建议先查看费用页，避免出现逾期或漏缴情况。',
      path: '/fee'
    })
  }

  const pendingRepairs = repairList.value.filter(item => [0, 1].includes(item.status)).length
  if (pendingRepairs > 0) {
    items.push({
      title: `${pendingRepairs} 条报修仍在处理中`,
      description: '可以进入报修页查看处理反馈或补充评价。',
      path: '/repair'
    })
  }

  const pendingComplaints = complaintList.value.filter(item => [0, 1].includes(item.status)).length
  if (pendingComplaints > 0) {
    items.push({
      title: `${pendingComplaints} 条投诉仍在处理中`,
      description: '建议关注处理结果并在完成后给出反馈。',
      path: '/complaint'
    })
  }

  if (stats.unreadNotices > 0) {
    items.push({
      title: `有 ${stats.unreadNotices} 条公告尚未阅读`,
      description: '置顶或新发布公告通常包含社区管理的重要信息。',
      path: '/notice'
    })
  }

  return items
})

const quickActions = [
  {
    title: '提交报修',
    description: '描述故障并跟踪处理进展。',
    path: '/repair',
    icon: SetUp,
    tone: 'tone-warning'
  },
  {
    title: '投诉建议',
    description: '反馈问题并查看处理结果。',
    path: '/complaint',
    icon: ChatLineSquare,
    tone: 'tone-danger'
  },
  {
    title: '费用查询',
    description: '查看账单状态和金额摘要。',
    path: '/fee',
    icon: CreditCard,
    tone: 'tone-success'
  },
  {
    title: '访客预约',
    description: '管理访客审批和到访记录。',
    path: '/visitor',
    icon: Tickets,
    tone: 'tone-primary'
  },
  {
    title: '社区公告',
    description: '快速进入公告查看页面。',
    path: '/notice',
    icon: Bell,
    tone: 'tone-accent'
  }
]

const getRepairTypeName = (type) => repairTypeNameMap[type] || '其他'
const getRepairStatusName = (status) => repairStatusMap[status] || '未知'
const getComplaintStatusName = (status) => complaintStatusMap[status] || '未知'
const getBillStatusName = (status) => billStatusMap[status] || '未知'
const getFeeTypeName = (id) => feeTypeMap[id] || '其他'

const getRepairStatusTag = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const getComplaintStatusTag = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const getBillStatusTag = (status) => {
  const map = { 0: 'danger', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

const formatTime = (value) => {
  if (!value) return '暂无时间'
  return String(value).replace('T', ' ').slice(0, 16)
}

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const initData = async () => {
  loading.repairs = true
  loading.bills = true
  loading.complaints = true
  loading.notices = true

  try {
    const [repairRes, billRes, complaintRes, noticeRes, unreadRes] = await Promise.all([
      getMyRepairs({ pageNum: 1, pageSize: 4 }).catch(() => null),
      getMyBills({ pageNum: 1, pageSize: 6 }).catch(() => null),
      getMyComplaints({ pageNum: 1, pageSize: 4 }).catch(() => null),
      getNoticeList({ pageNum: 1, pageSize: 4, status: 1 }).catch(() => null),
      getUnreadCount().catch(() => null)
    ])

    if (repairRes?.data) {
      repairList.value = repairRes.data.records || []
      stats.myRepairs = repairRes.data.total || 0
    }

    if (billRes?.data) {
      billList.value = billRes.data.records || []
      stats.unpaidBills = (billRes.data.records || []).filter(item => item.status !== 1).length
    }

    if (complaintRes?.data) {
      complaintList.value = complaintRes.data.records || []
      stats.myComplaints = complaintRes.data.total || 0
    }

    if (noticeRes?.data) {
      noticeList.value = noticeRes.data.records || []
    }

    if (unreadRes?.data !== undefined) {
      stats.unreadNotices = unreadRes.data || 0
    }
  } finally {
    loading.repairs = false
    loading.bills = false
    loading.complaints = false
    loading.notices = false
  }
}

onMounted(() => {
  initData()
})
</script>

<style scoped>
.owner-dashboard {
  gap: 22px;
}

.owner-dashboard__heading-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.owner-dashboard__content {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(320px, 0.8fr);
  gap: 18px;
}

.owner-dashboard__main,
.owner-dashboard__aside {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.owner-dashboard__panel {
  padding: 22px;
}

.owner-dashboard__quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.owner-dashboard__quick-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  padding: 16px;
  border: 1px solid rgba(221, 230, 238, 0.92);
  border-radius: 16px;
  background: #f6f9fb;
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.owner-dashboard__quick-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 28px rgba(20, 33, 61, 0.08);
}

.owner-dashboard__quick-icon {
  width: 40px;
  height: 40px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
}

.tone-primary {
  background: rgba(29, 122, 140, 0.12);
  color: #16697a;
}

.tone-warning {
  background: rgba(233, 160, 59, 0.14);
  color: #d07f11;
}

.tone-danger {
  background: rgba(214, 103, 97, 0.14);
  color: #d66761;
}

.tone-success {
  background: rgba(42, 157, 143, 0.14);
  color: #2a9d8f;
}

.tone-accent {
  background: rgba(244, 162, 97, 0.14);
  color: #db7e2a;
}

@media (max-width: 1180px) {
  .owner-dashboard__content {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .owner-dashboard__quick-grid {
    grid-template-columns: 1fr;
  }
}
</style>
