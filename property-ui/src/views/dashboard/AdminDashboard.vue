<template>
  <div class="page-container admin-dashboard">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">管理员运营工作台</div>
        <div class="page-heading__subtitle">
          统一查看社区核心运行指标、待办事项和风险提醒。界面重点突出报修、投诉、收费与车位等核心业务，让管理动作可以从图表和数据直接跳转到对应模块。
        </div>
      </div>
      <div class="admin-dashboard__heading-actions">
        <el-button @click="router.push('/statistics')">查看统计页</el-button>
        <el-button type="primary" @click="router.push('/repair')">处理待办工单</el-button>
      </div>
    </section>

    <section class="metric-grid">
      <article v-for="item in metricCards" :key="item.label" class="metric-card">
        <div class="metric-card__eyebrow">{{ item.eyebrow }}</div>
        <div class="metric-card__value">{{ item.value }}</div>
        <div class="metric-card__hint">{{ item.hint }}</div>
      </article>
    </section>

    <section class="admin-dashboard__workbench">
      <div class="soft-card admin-dashboard__panel">
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">今日待办</div>
            <div class="soft-card__caption">基于实时指标提炼出的重点工作项</div>
          </div>
          <span class="status-pill status-pill--primary">优先处理</span>
        </div>

        <div class="compact-list" v-if="todoItems.length">
          <div v-for="item in todoItems" :key="item.title" class="compact-list__item">
            <div>
              <div class="compact-list__title">{{ item.title }}</div>
              <div class="compact-list__meta">{{ item.description }}</div>
            </div>
            <el-button text @click="router.push(item.path)">前往</el-button>
          </div>
        </div>
        <div v-else class="empty-panel">当前没有需要优先处理的待办事项。</div>
      </div>

      <div class="soft-card admin-dashboard__panel">
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">运营提醒</div>
            <div class="soft-card__caption">对管理者最有价值的异常和趋势提示</div>
          </div>
          <span class="status-pill status-pill--warning">需要关注</span>
        </div>

        <div class="compact-list" v-if="alertItems.length">
          <div v-for="item in alertItems" :key="item.title" class="compact-list__item">
            <div>
              <div class="compact-list__title">{{ item.title }}</div>
              <div class="compact-list__meta">{{ item.description }}</div>
            </div>
            <span class="status-pill" :class="item.tone">{{ item.tag }}</span>
          </div>
        </div>
        <div v-else class="empty-panel">当前没有明显异常，运营状态平稳。</div>
      </div>

      <div class="soft-card admin-dashboard__panel">
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">快捷操作</div>
            <div class="soft-card__caption">从工作台直接进入高频管理页面</div>
          </div>
        </div>

        <div class="admin-dashboard__quick-grid">
          <button v-for="item in quickActions" :key="item.title" type="button" class="admin-dashboard__quick-card" @click="router.push(item.path)">
            <div class="admin-dashboard__quick-icon" :class="item.tone">
              <el-icon :size="20"><component :is="item.icon" /></el-icon>
            </div>
            <div class="compact-list__title">{{ item.title }}</div>
            <div class="compact-list__meta">{{ item.description }}</div>
          </button>
        </div>
      </div>
    </section>

    <section class="admin-dashboard__charts">
      <el-card class="admin-dashboard__chart-card" shadow="hover">
        <template #header>
          <div class="admin-dashboard__chart-head">
            <div>
              <div class="soft-card__title">报修类型分布</div>
              <div class="soft-card__caption">识别当前最集中出现的问题类型</div>
            </div>
          </div>
        </template>
        <PieChart title="" :data="repairTypeData" />
      </el-card>

      <el-card class="admin-dashboard__chart-card" shadow="hover">
        <template #header>
          <div class="admin-dashboard__chart-head">
            <div>
              <div class="soft-card__title">报修状态概览</div>
              <div class="soft-card__caption">区分待处理、处理中和已完成工单</div>
            </div>
          </div>
        </template>
        <BarChart title="" :xData="repairStatusLabels" :seriesData="repairStatusSeries" color="#1d7a8c" />
      </el-card>

      <el-card class="admin-dashboard__chart-card" shadow="hover">
        <template #header>
          <div class="admin-dashboard__chart-head">
            <div>
              <div class="soft-card__title">费用结构对比</div>
              <div class="soft-card__caption">直观看到应收、已收与未收金额关系</div>
            </div>
          </div>
        </template>
        <BarChart title="" :xData="feeLabels" :seriesData="feeSeries" color="#2a9d8f" />
      </el-card>

      <el-card class="admin-dashboard__chart-card" shadow="hover">
        <template #header>
          <div class="admin-dashboard__chart-head">
            <div>
              <div class="soft-card__title">车位状态分布</div>
              <div class="soft-card__caption">用于判断当前车位使用率和闲置情况</div>
            </div>
          </div>
        </template>
        <PieChart title="" :data="parkingStatusData" />
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { computed, ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  ChatLineSquare,
  CreditCard,
  DataAnalysis,
  HomeFilled,
  Money,
  SetUp,
  Van
} from '@element-plus/icons-vue'
import { getDashboard, getFeeStats, getParkingStats, getRepairStats } from '@/api/statistics'
import BarChart from '@/components/Charts/BarChart.vue'
import PieChart from '@/components/Charts/PieChart.vue'

const router = useRouter()

const dashboard = reactive({
  houseCount: 0,
  occupiedHouseCount: 0,
  parkingCount: 0,
  pendingRepairCount: 0,
  pendingComplaintCount: 0,
  todayVisitorCount: 0,
  monthlyFeeAmount: 0
})

const feeSummary = reactive({
  totalAmount: 0,
  paidAmount: 0,
  unpaidAmount: 0,
  paidCount: 0,
  unpaidCount: 0
})

const repairTypeData = ref([])
const repairStatusLabels = ref([])
const repairStatusSeries = ref([])
const parkingStatusData = ref([])

const feeLabels = ref(['应收金额', '已收金额', '未收金额'])
const feeSeries = ref([0, 0, 0])

const repairTypeNameMap = {
  1: '水电',
  2: '门窗',
  3: '墙面',
  4: '电梯',
  5: '公共设施',
  6: '其他'
}

const repairStatusNameMap = {
  0: '待处理',
  1: '处理中',
  2: '已完成',
  3: '已取消'
}

const metricCards = computed(() => {
  const occupancyRate = dashboard.houseCount
    ? `${((dashboard.occupiedHouseCount / dashboard.houseCount) * 100).toFixed(1)}%`
    : '0%'

  return [
    {
      eyebrow: 'Occupancy',
      label: '房屋入住率',
      value: occupancyRate,
      hint: `已入住 ${dashboard.occupiedHouseCount} 套 / 总房屋 ${dashboard.houseCount} 套`
    },
    {
      eyebrow: 'Repairs',
      label: '待处理报修',
      value: dashboard.pendingRepairCount,
      hint: '优先关注待派单和未完成工单'
    },
    {
      eyebrow: 'Complaints',
      label: '待处理投诉',
      value: dashboard.pendingComplaintCount,
      hint: '快速定位服务风险点与满意度压力'
    },
    {
      eyebrow: 'Visitors',
      label: '今日访客',
      value: dashboard.todayVisitorCount,
      hint: '辅助门岗和访客审批工作安排'
    },
    {
      eyebrow: 'Fee Collection',
      label: '本月收费',
      value: `¥ ${formatMoney(dashboard.monthlyFeeAmount)}`,
      hint: `累计未收金额 ¥ ${formatMoney(feeSummary.unpaidAmount)}`
    },
    {
      eyebrow: 'Parking',
      label: '车位总数',
      value: dashboard.parkingCount,
      hint: '结合状态分布判断利用率和闲置情况'
    }
  ]
})

const todoItems = computed(() => {
  const items = []

  if (dashboard.pendingRepairCount > 0) {
    items.push({
      title: `处理 ${dashboard.pendingRepairCount} 条待处理报修`,
      description: '建议优先查看待处理工单并安排派单，避免工单积压。',
      path: '/repair'
    })
  }

  if (dashboard.pendingComplaintCount > 0) {
    items.push({
      title: `跟进 ${dashboard.pendingComplaintCount} 条待处理投诉`,
      description: '投诉类工单更影响满意度，建议优先查看受理状态。',
      path: '/complaint'
    })
  }

  if (feeSummary.unpaidCount > 0) {
    items.push({
      title: `关注 ${feeSummary.unpaidCount} 条未缴账单`,
      description: '可结合费用列表和导出功能开展催缴或复核。',
      path: '/fee'
    })
  }

  if (dashboard.todayVisitorCount > 0) {
    items.push({
      title: `查看今日 ${dashboard.todayVisitorCount} 条访客记录`,
      description: '及时核对预约、审批和签到签退记录。',
      path: '/visitor'
    })
  }

  return items
})

const alertItems = computed(() => {
  const items = []

  if (dashboard.pendingRepairCount >= 10) {
    items.push({
      title: '报修积压偏高',
      description: '待处理报修数量已达到双位数，应优先协调人员跟进。',
      tag: '工单预警',
      tone: 'status-pill--danger'
    })
  }

  if (dashboard.pendingComplaintCount >= 3) {
    items.push({
      title: '投诉持续待处理',
      description: '投诉工单的处理速度直接影响住户满意度，建议优先响应。',
      tag: '服务风险',
      tone: 'status-pill--warning'
    })
  }

  if (feeSummary.unpaidAmount > 0) {
    items.push({
      title: '存在未收费用',
      description: `当前累计未收金额约为 ¥ ${formatMoney(feeSummary.unpaidAmount)}，需持续关注缴费转化。`,
      tag: '收费关注',
      tone: 'status-pill--primary'
    })
  }

  if (!items.length) {
    items.push({
      title: '核心运营指标平稳',
      description: '当前未发现明显异常，可按计划推进常规管理事务。',
      tag: '状态稳定',
      tone: 'status-pill--success'
    })
  }

  return items
})

const quickActions = [
  {
    title: '报修管理',
    description: '查看待处理工单、派单与完结进度。',
    path: '/repair',
    icon: SetUp,
    tone: 'tone-warning'
  },
  {
    title: '投诉管理',
    description: '跟踪投诉处理质量和满意度反馈。',
    path: '/complaint',
    icon: ChatLineSquare,
    tone: 'tone-danger'
  },
  {
    title: '收费管理',
    description: '核对账单状态、欠费金额和导出报表。',
    path: '/fee',
    icon: Money,
    tone: 'tone-success'
  },
  {
    title: '楼栋与房屋',
    description: '查看房屋入住情况和楼栋基础信息。',
    path: '/house',
    icon: HomeFilled,
    tone: 'tone-primary'
  },
  {
    title: '车位管理',
    description: '跟踪车位利用率和租售状态。',
    path: '/parking',
    icon: Van,
    tone: 'tone-accent'
  },
  {
    title: '统计分析',
    description: '进入更完整的统计驾驶舱分析页面。',
    path: '/statistics',
    icon: DataAnalysis,
    tone: 'tone-primary'
  }
]

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const convertMapToPie = (source, nameMap = {}) => {
  if (!source) return []
  return Object.keys(source).map(key => ({
    name: nameMap[key] || nameMap[Number(key)] || String(key),
    value: source[key]
  }))
}

const convertMapToBar = (source, nameMap = {}) => {
  if (!source) return { labels: [], values: [] }
  const keys = Object.keys(source)
  return {
    labels: keys.map(key => nameMap[key] || nameMap[Number(key)] || String(key)),
    values: keys.map(key => source[key])
  }
}

const loadDashboard = async () => {
  const res = await getDashboard()
  Object.assign(dashboard, res.data || {})
}

const loadRepairStats = async () => {
  const res = await getRepairStats()
  repairTypeData.value = convertMapToPie(res.data?.countByType, repairTypeNameMap)
  const statusData = convertMapToBar(res.data?.countByStatus, repairStatusNameMap)
  repairStatusLabels.value = statusData.labels
  repairStatusSeries.value = statusData.values
}

const loadFeeStats = async () => {
  const res = await getFeeStats()
  Object.assign(feeSummary, res.data || {})
  feeSeries.value = [
    Number(res.data?.totalAmount || 0),
    Number(res.data?.paidAmount || 0),
    Number(res.data?.unpaidAmount || 0)
  ]
}

const loadParkingStats = async () => {
  const res = await getParkingStats()
  parkingStatusData.value = res.data?.statusData || []
}

const initData = async () => {
  const tasks = [loadDashboard(), loadRepairStats(), loadFeeStats(), loadParkingStats()]
  await Promise.allSettled(tasks)
}

onMounted(() => {
  initData()
})
</script>

<style scoped>
.admin-dashboard {
  gap: 22px;
}

.admin-dashboard__heading-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.admin-dashboard__workbench {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.admin-dashboard__panel {
  padding: 22px;
}

.admin-dashboard__quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.admin-dashboard__quick-card {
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

.admin-dashboard__quick-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 28px rgba(20, 33, 61, 0.08);
}

.admin-dashboard__quick-icon {
  width: 42px;
  height: 42px;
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

.admin-dashboard__charts {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.admin-dashboard__chart-card {
  overflow: hidden;
}

.admin-dashboard__chart-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

@media (max-width: 1180px) {
  .admin-dashboard__workbench,
  .admin-dashboard__charts {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .admin-dashboard__quick-grid {
    grid-template-columns: 1fr;
  }
}
</style>
