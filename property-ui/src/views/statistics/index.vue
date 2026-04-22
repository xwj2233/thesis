<template>
  <div class="statistics-page page-shell" v-loading="loading">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">统计分析驾驶舱</div>
        <p class="page-heading__subtitle">
          围绕入住、工单、收费和车位数据建立统一分析视图，去掉静态演示数据后，页面直接呈现系统当前累计运行情况。
        </p>
      </div>
      <div class="statistics-page__heading-actions">
        <span class="status-pill status-pill--success">数据源：实时累计</span>
        <el-button type="primary" plain @click="loadAllData">
          <el-icon><RefreshRight /></el-icon>
          刷新数据
        </el-button>
      </div>
    </section>

    <section class="metric-grid">
      <article
        v-for="metric in heroMetrics"
        :key="metric.label"
        class="metric-card"
      >
        <div class="statistics-page__metric-top">
          <span class="metric-card__eyebrow">{{ metric.label }}</span>
          <span class="statistics-page__metric-icon" :class="metric.tone">
            <el-icon><component :is="metric.icon" /></el-icon>
          </span>
        </div>
        <div class="metric-card__value">{{ metric.value }}</div>
        <p class="metric-card__hint">{{ metric.hint }}</p>
      </article>
    </section>

    <section class="statistics-page__focus-grid">
      <article
        v-for="card in focusCards"
        :key="card.title"
        class="soft-card statistics-page__focus-card"
      >
        <div class="soft-card__header">
          <div>
            <div class="soft-card__title">{{ card.title }}</div>
            <div class="soft-card__caption">{{ card.caption }}</div>
          </div>
          <span class="status-pill" :class="card.tone">{{ card.tag }}</span>
        </div>
        <p class="statistics-page__focus-text">{{ card.description }}</p>
      </article>
    </section>

    <el-tabs v-model="activeTab" class="statistics-page__tabs" @tab-change="handleTabChange">
      <el-tab-pane label="总体概览" name="overview">
        <div class="statistics-page__panel-grid">
          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">入住与楼宇概况</div>
                <div class="soft-card__caption">基于当前房屋台账的入住状态统计</div>
              </div>
              <span class="status-pill status-pill--primary">{{ formatPercent(occupancyRate) }}</span>
            </div>
            <div class="statistics-page__summary-grid">
              <div class="statistics-page__summary-item">
                <span>楼栋总数</span>
                <strong>{{ dashboard.buildingCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>房屋总量</span>
                <strong>{{ dashboard.houseCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>已入住</span>
                <strong>{{ dashboard.occupiedHouseCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>待入住</span>
                <strong>{{ vacancyCount }}</strong>
              </div>
            </div>
            <div class="statistics-page__progress-block">
              <div class="statistics-page__progress-head">
                <span>入住率</span>
                <strong>{{ formatPercent(occupancyRate) }}</strong>
              </div>
              <el-progress
                :percentage="toProgress(occupancyRate)"
                :stroke-width="12"
                color="#1d7a8c"
              />
            </div>
            <div class="statistics-page__chart-grid">
              <PieChart title="" :data="occupancyPieData" />
              <BarChart title="" :xData="occupancyBarLabels" :seriesData="occupancyBarSeries" color="#1d7a8c" />
            </div>
          </article>

          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">服务工单总览</div>
                <div class="soft-card__caption">报修与投诉的存量压力和办结进度</div>
              </div>
              <span class="status-pill status-pill--warning">工单协同</span>
            </div>
            <div class="statistics-page__dual-metrics">
              <div class="statistics-page__dual-metric">
                <span>待处理报修</span>
                <strong>{{ repairStats.pendingCount || 0 }}</strong>
                <small>完成率 {{ formatPercent(repairCompletionRate) }}</small>
              </div>
              <div class="statistics-page__dual-metric">
                <span>待处理投诉</span>
                <strong>{{ complaintStats.pendingCount || 0 }}</strong>
                <small>办结率 {{ formatPercent(complaintCompletionRate) }}</small>
              </div>
            </div>
            <div class="statistics-page__chart-grid">
              <BarChart
                title=""
                :xData="serviceBoardLabels"
                :seriesData="serviceBoardSeries"
                color="#e0a458"
              />
              <PieChart title="" :data="serviceBoardPieData" />
            </div>
          </article>

          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">收费执行概况</div>
                <div class="soft-card__caption">按账单累计金额拆分收缴情况</div>
              </div>
              <span class="status-pill status-pill--success">{{ formatPercent(feeCollectionRate) }}</span>
            </div>
            <div class="statistics-page__summary-grid">
              <div class="statistics-page__summary-item">
                <span>账单总数</span>
                <strong>{{ feeStats.totalCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>已缴账单</span>
                <strong>{{ feeStats.paidCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>应收总额</span>
                <strong>{{ formatMoney(feeStats.totalAmount) }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>未缴金额</span>
                <strong>{{ formatMoney(feeStats.unpaidAmount) }}</strong>
              </div>
            </div>
            <div class="statistics-page__progress-block">
              <div class="statistics-page__progress-head">
                <span>收缴率</span>
                <strong>{{ formatPercent(feeCollectionRate) }}</strong>
              </div>
              <el-progress
                :percentage="toProgress(feeCollectionRate)"
                :stroke-width="12"
                color="#5e936c"
              />
            </div>
            <BarChart title="" :xData="feeBarLabels" :seriesData="feeBarSeries" color="#5e936c" />
          </article>

          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">车位利用情况</div>
                <div class="soft-card__caption">车位状态与各区域使用量对比</div>
              </div>
              <span class="status-pill status-pill--primary">{{ formatPercent(parkingUsageRate) }}</span>
            </div>
            <div class="statistics-page__summary-grid">
              <div class="statistics-page__summary-item">
                <span>车位总量</span>
                <strong>{{ parkingStats.totalCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>空闲车位</span>
                <strong>{{ parkingStats.freeCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>出租</span>
                <strong>{{ parkingStats.rentedCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>售出</span>
                <strong>{{ parkingStats.soldCount || 0 }}</strong>
              </div>
            </div>
            <div class="statistics-page__chart-grid">
              <PieChart title="" :data="parkingStats.statusData || []" />
              <BarChart
                title=""
                :xData="parkingStats.areaNames || []"
                :seriesData="parkingStats.areaUsed || []"
                color="#466365"
              />
            </div>
          </article>
        </div>
      </el-tab-pane>

      <el-tab-pane label="服务工单" name="service">
        <div class="statistics-page__panel-grid statistics-page__panel-grid--service">
          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">报修分析</div>
                <div class="soft-card__caption">按类型和状态观察报修处理结构</div>
              </div>
              <span class="status-pill status-pill--warning">待处理 {{ repairStats.pendingCount || 0 }}</span>
            </div>
            <div class="statistics-page__summary-grid">
              <div class="statistics-page__summary-item">
                <span>报修总量</span>
                <strong>{{ repairStats.totalCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>处理中</span>
                <strong>{{ repairStats.processingCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>已完成</span>
                <strong>{{ repairStats.completedCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>已取消</span>
                <strong>{{ repairCancelledCount }}</strong>
              </div>
            </div>
            <div class="statistics-page__chart-grid">
              <PieChart title="" :data="repairTypeData" />
              <BarChart
                title=""
                :xData="repairStatusLabels"
                :seriesData="repairStatusSeries"
                color="#d8843d"
              />
            </div>
          </article>

          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">投诉分析</div>
                <div class="soft-card__caption">跟踪投诉分类和处理阶段结构</div>
              </div>
              <span class="status-pill status-pill--danger">待处理 {{ complaintStats.pendingCount || 0 }}</span>
            </div>
            <div class="statistics-page__summary-grid">
              <div class="statistics-page__summary-item">
                <span>投诉总量</span>
                <strong>{{ complaintStats.totalCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>处理中</span>
                <strong>{{ complaintStats.processingCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>已办结</span>
                <strong>{{ complaintStats.completedCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>办结率</span>
                <strong>{{ formatPercent(complaintCompletionRate) }}</strong>
              </div>
            </div>
            <div class="statistics-page__chart-grid">
              <PieChart title="" :data="complaintTypeData" />
              <BarChart
                title=""
                :xData="complaintStatusLabels"
                :seriesData="complaintStatusSeries"
                color="#b85c61"
              />
            </div>
          </article>
        </div>
      </el-tab-pane>

      <el-tab-pane label="资产与收费" name="assets">
        <div class="statistics-page__panel-grid">
          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">收费金额拆分</div>
                <div class="soft-card__caption">观察应收、已缴、未缴金额结构</div>
              </div>
              <span class="status-pill status-pill--success">本月实收 {{ formatMoney(dashboard.monthlyFeeAmount) }}</span>
            </div>
            <BarChart title="" :xData="feeBarLabels" :seriesData="feeBarSeries" color="#5e936c" />
          </article>

          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">车位状态分布</div>
                <div class="soft-card__caption">空闲、出租、售出状态对比</div>
              </div>
              <span class="status-pill status-pill--primary">利用率 {{ formatPercent(parkingUsageRate) }}</span>
            </div>
            <div class="statistics-page__chart-grid">
              <PieChart title="" :data="parkingStats.statusData || []" />
              <PieChart title="" :data="parkingStats.typeData || []" />
            </div>
          </article>

          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">区域车位使用量</div>
                <div class="soft-card__caption">用于对比各区域车位占用情况</div>
              </div>
              <span class="status-pill status-pill--warning">区域分布</span>
            </div>
            <BarChart
              title=""
              :xData="parkingStats.areaNames || []"
              :seriesData="parkingStats.areaUsed || []"
              color="#466365"
            />
          </article>

          <article class="soft-card statistics-page__panel">
            <div class="soft-card__header">
              <div>
                <div class="soft-card__title">入住结构快照</div>
                <div class="soft-card__caption">聚焦楼栋总量、房屋总量与当前入住压力</div>
              </div>
              <span class="status-pill status-pill--primary">空置 {{ vacancyCount }} 套</span>
            </div>
            <div class="statistics-page__summary-grid">
              <div class="statistics-page__summary-item">
                <span>楼栋总数</span>
                <strong>{{ dashboard.buildingCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>房屋总量</span>
                <strong>{{ dashboard.houseCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>已入住</span>
                <strong>{{ dashboard.occupiedHouseCount || 0 }}</strong>
              </div>
              <div class="statistics-page__summary-item">
                <span>今日访客</span>
                <strong>{{ dashboard.todayVisitorCount || 0 }}</strong>
              </div>
            </div>
            <PieChart title="" :data="occupancyPieData" />
          </article>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import {
  ChatLineSquare,
  Coin,
  DataAnalysis,
  House,
  RefreshRight,
  SetUp,
  Van
} from '@element-plus/icons-vue'
import {
  getComplaintStats,
  getDashboard,
  getFeeStats,
  getParkingStats,
  getRepairStats
} from '@/api/statistics'
import BarChart from '@/components/Charts/BarChart.vue'
import PieChart from '@/components/Charts/PieChart.vue'

const activeTab = ref('overview')
const loading = ref(false)

const dashboard = reactive({
  buildingCount: 0,
  houseCount: 0,
  occupiedHouseCount: 0,
  parkingCount: 0,
  pendingRepairCount: 0,
  pendingComplaintCount: 0,
  todayVisitorCount: 0,
  monthlyFeeAmount: 0
})

const repairStats = reactive({
  countByType: {},
  countByStatus: {},
  totalCount: 0,
  pendingCount: 0,
  processingCount: 0,
  completedCount: 0
})

const feeStats = reactive({
  totalAmount: 0,
  paidAmount: 0,
  unpaidAmount: 0,
  totalCount: 0,
  paidCount: 0,
  unpaidCount: 0
})

const complaintStats = reactive({
  countByType: {},
  countByStatus: {},
  totalCount: 0,
  pendingCount: 0,
  processingCount: 0,
  completedCount: 0
})

const parkingStats = reactive({
  totalCount: 0,
  statusData: [],
  typeData: [],
  areaNames: [],
  areaTotal: [],
  areaUsed: [],
  freeCount: 0,
  rentedCount: 0,
  soldCount: 0,
  usageRate: 0
})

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

const complaintTypeNameMap = {
  1: '噪音扰民',
  2: '环境卫生',
  3: '设施损坏',
  4: '服务态度',
  5: '其他'
}

const complaintStatusNameMap = {
  0: '待处理',
  1: '处理中',
  2: '已办结'
}

const vacancyCount = computed(() => Math.max((dashboard.houseCount || 0) - (dashboard.occupiedHouseCount || 0), 0))
const occupancyRate = computed(() => {
  if (!dashboard.houseCount) return 0
  return (dashboard.occupiedHouseCount / dashboard.houseCount) * 100
})
const feeCollectionRate = computed(() => {
  if (!Number(feeStats.totalAmount || 0)) return 0
  return (Number(feeStats.paidAmount || 0) / Number(feeStats.totalAmount || 0)) * 100
})
const repairCompletionRate = computed(() => {
  if (!repairStats.totalCount) return 0
  return (repairStats.completedCount / repairStats.totalCount) * 100
})
const complaintCompletionRate = computed(() => {
  if (!complaintStats.totalCount) return 0
  return (complaintStats.completedCount / complaintStats.totalCount) * 100
})
const parkingUsageRate = computed(() => Number(parkingStats.usageRate || 0))
const repairCancelledCount = computed(() => Number(repairStats.countByStatus?.[3] || 0))

const occupancyPieData = computed(() => [
  { name: '已入住', value: Number(dashboard.occupiedHouseCount || 0) },
  { name: '待入住', value: vacancyCount.value }
])

const occupancyBarLabels = ['已入住', '待入住']
const occupancyBarSeries = computed(() => [
  Number(dashboard.occupiedHouseCount || 0),
  Number(vacancyCount.value || 0)
])

const repairTypeData = computed(() => convertMapToPie(repairStats.countByType, repairTypeNameMap))
const complaintTypeData = computed(() => convertMapToPie(complaintStats.countByType, complaintTypeNameMap))

const repairStatusBoard = computed(() => convertMapToBar(repairStats.countByStatus, repairStatusNameMap))
const complaintStatusBoard = computed(() => convertMapToBar(complaintStats.countByStatus, complaintStatusNameMap))

const repairStatusLabels = computed(() => repairStatusBoard.value.labels)
const repairStatusSeries = computed(() => repairStatusBoard.value.values)
const complaintStatusLabels = computed(() => complaintStatusBoard.value.labels)
const complaintStatusSeries = computed(() => complaintStatusBoard.value.values)

const feeBarLabels = ['应收总额', '已缴金额', '未缴金额']
const feeBarSeries = computed(() => [
  Number(feeStats.totalAmount || 0),
  Number(feeStats.paidAmount || 0),
  Number(feeStats.unpaidAmount || 0)
])

const serviceBoardLabels = ['待处理报修', '处理中报修', '待处理投诉', '处理中投诉']
const serviceBoardSeries = computed(() => [
  Number(repairStats.pendingCount || 0),
  Number(repairStats.processingCount || 0),
  Number(complaintStats.pendingCount || 0),
  Number(complaintStats.processingCount || 0)
])

const serviceBoardPieData = computed(() => [
  { name: '已完成报修', value: Number(repairStats.completedCount || 0) },
  { name: '待处理报修', value: Number(repairStats.pendingCount || 0) },
  { name: '已办结投诉', value: Number(complaintStats.completedCount || 0) },
  { name: '待处理投诉', value: Number(complaintStats.pendingCount || 0) }
])

const heroMetrics = computed(() => [
  {
    label: '入住率',
    value: formatPercent(occupancyRate.value),
    hint: `已入住 ${dashboard.occupiedHouseCount || 0} 套，空置 ${vacancyCount.value} 套`,
    icon: House,
    tone: 'tone-primary'
  },
  {
    label: '待处理报修',
    value: `${repairStats.pendingCount || 0}`,
    hint: `报修总量 ${repairStats.totalCount || 0}，完成率 ${formatPercent(repairCompletionRate.value)}`,
    icon: SetUp,
    tone: 'tone-warning'
  },
  {
    label: '待处理投诉',
    value: `${complaintStats.pendingCount || 0}`,
    hint: `投诉总量 ${complaintStats.totalCount || 0}，办结率 ${formatPercent(complaintCompletionRate.value)}`,
    icon: ChatLineSquare,
    tone: 'tone-danger'
  },
  {
    label: '收费收缴率',
    value: formatPercent(feeCollectionRate.value),
    hint: `累计已缴 ${formatMoney(feeStats.paidAmount)}，未缴 ${formatMoney(feeStats.unpaidAmount)}`,
    icon: Coin,
    tone: 'tone-success'
  },
  {
    label: '车位利用率',
    value: formatPercent(parkingUsageRate.value),
    hint: `总量 ${parkingStats.totalCount || 0}，空闲 ${parkingStats.freeCount || 0}`,
    icon: Van,
    tone: 'tone-accent'
  },
  {
    label: '今日访客',
    value: `${dashboard.todayVisitorCount || 0}`,
    hint: `本月实收 ${formatMoney(dashboard.monthlyFeeAmount)}，支撑日常运营决策`,
    icon: DataAnalysis,
    tone: 'tone-primary'
  }
])

const focusCards = computed(() => [
  {
    title: '资产运行',
    caption: '关注入住率和空置房屋压力',
    description: `当前共管理 ${dashboard.buildingCount || 0} 栋楼宇、${dashboard.houseCount || 0} 套房屋，入住率达到 ${formatPercent(occupancyRate.value)}。`,
    tag: '楼宇概况',
    tone: 'status-pill--primary'
  },
  {
    title: '服务工单',
    caption: '观察报修与投诉的协同处理节奏',
    description: `当前待处理报修 ${repairStats.pendingCount || 0} 单、待处理投诉 ${complaintStats.pendingCount || 0} 单，适合在班次排班和资源分派中优先关注。`,
    tag: '处理压力',
    tone: 'status-pill--warning'
  },
  {
    title: '收费回款',
    caption: '聚焦账单累计执行情况',
    description: `收费收缴率为 ${formatPercent(feeCollectionRate.value)}，未缴金额 ${formatMoney(feeStats.unpaidAmount)}，可作为催缴与回款推进依据。`,
    tag: '资金关注',
    tone: 'status-pill--success'
  }
])

const formatMoney = (value) => {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const formatPercent = (value) => `${Number(value || 0).toFixed(1)}%`

const toProgress = (value) => {
  const number = Number(value || 0)
  return Math.min(100, Math.max(0, Number(number.toFixed(1))))
}

const convertMapToPie = (source, nameMap = {}) => {
  if (!source) return []
  return Object.keys(source).map((key) => ({
    name: nameMap[key] || nameMap[Number(key)] || String(key),
    value: Number(source[key] || 0)
  }))
}

const convertMapToBar = (source, nameMap = {}) => {
  if (!source) return { labels: [], values: [] }
  const keys = Object.keys(source)
  return {
    labels: keys.map((key) => nameMap[key] || nameMap[Number(key)] || String(key)),
    values: keys.map((key) => Number(source[key] || 0))
  }
}

const loadDashboard = async () => {
  const res = await getDashboard()
  Object.assign(dashboard, res.data || {})
}

const loadRepairStats = async () => {
  const res = await getRepairStats()
  Object.assign(repairStats, res.data || {})
}

const loadFeeStats = async () => {
  const res = await getFeeStats()
  Object.assign(feeStats, res.data || {})
}

const loadComplaintStats = async () => {
  const res = await getComplaintStats()
  Object.assign(complaintStats, res.data || {})
}

const loadParkingStats = async () => {
  const res = await getParkingStats()
  Object.assign(parkingStats, res.data || {})
}

const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.allSettled([
      loadDashboard(),
      loadRepairStats(),
      loadFeeStats(),
      loadComplaintStats(),
      loadParkingStats()
    ])
    await nextTick()
    window.dispatchEvent(new Event('resize'))
  } finally {
    loading.value = false
  }
}

const handleTabChange = async () => {
  await nextTick()
  window.dispatchEvent(new Event('resize'))
}

onMounted(() => {
  loadAllData()
})
</script>

<style scoped>
.statistics-page {
  gap: 22px;
}

.statistics-page__heading-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.statistics-page__metric-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.statistics-page__metric-icon {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  font-size: 18px;
  color: #fff;
}

.statistics-page__focus-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.statistics-page__focus-card {
  padding: 20px;
}

.statistics-page__focus-text {
  margin: 0;
  color: var(--ink-700);
  line-height: 1.7;
  font-size: 14px;
}

.statistics-page__tabs {
  padding: 8px 0 0;
}

.statistics-page__tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.statistics-page__tabs :deep(.el-tabs__item) {
  font-size: 15px;
  padding: 0 24px;
}

.statistics-page__tabs :deep(.el-tabs__item.is-active) {
  font-weight: 700;
}

.statistics-page__panel-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.statistics-page__panel-grid--service {
  align-items: stretch;
}

.statistics-page__panel {
  padding: 22px;
}

.statistics-page__summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.statistics-page__summary-item {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.statistics-page__summary-item span {
  font-size: 12px;
  color: var(--ink-500);
}

.statistics-page__summary-item strong {
  font-size: 20px;
  color: var(--ink-900);
}

.statistics-page__progress-block {
  margin-bottom: 18px;
  padding: 16px 18px;
  border-radius: 16px;
  background: linear-gradient(180deg, rgba(246, 249, 251, 0.9), rgba(240, 244, 248, 0.92));
}

.statistics-page__progress-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
  font-size: 14px;
  color: var(--ink-700);
}

.statistics-page__progress-head strong {
  font-size: 18px;
  color: var(--ink-900);
}

.statistics-page__chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.statistics-page__dual-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.statistics-page__dual-metric {
  padding: 16px 18px;
  border-radius: 16px;
  background: var(--surface-muted);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.statistics-page__dual-metric span {
  font-size: 13px;
  color: var(--ink-500);
}

.statistics-page__dual-metric strong {
  font-size: 24px;
  color: var(--ink-900);
}

.statistics-page__dual-metric small {
  font-size: 12px;
  color: var(--ink-500);
}

.tone-primary {
  background: linear-gradient(135deg, #1d7a8c, #2f95a4);
}

.tone-warning {
  background: linear-gradient(135deg, #d88c2d, #e0a458);
}

.tone-danger {
  background: linear-gradient(135deg, #b85c61, #cb7b7f);
}

.tone-success {
  background: linear-gradient(135deg, #5e936c, #7aac7e);
}

.tone-accent {
  background: linear-gradient(135deg, #466365, #618486);
}

:deep(.chart-container) {
  height: 320px;
}

@media (max-width: 1200px) {
  .statistics-page__focus-grid,
  .statistics-page__panel-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .statistics-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .statistics-page__summary-grid,
  .statistics-page__chart-grid,
  .statistics-page__dual-metrics {
    grid-template-columns: 1fr;
  }
}
</style>
