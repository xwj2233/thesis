<template>
  <div class="home-page">
    <!-- 顶部导航栏 -->
    <header class="home-header">
      <div class="header-inner">
        <h1 class="site-title">XX小区物业管理系统</h1>
        <div class="header-actions">
          <el-button v-if="hasToken" type="primary" @click="goToDashboard">进入系统</el-button>
          <el-button v-else type="primary" @click="loginDialogVisible = true">登录</el-button>
        </div>
      </div>
    </header>

    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-content">
        <h2>欢迎来到XX小区</h2>
        <p>智慧物业，温馨家园</p>
      </div>
    </section>

    <!-- 主体内容 -->
    <main class="home-main">
      <!-- 社区公告 -->
      <section class="data-section">
        <div class="section-header">
          <h3><el-icon><Bell /></el-icon> 社区公告</h3>
        </div>
        <div v-loading="loadingNotices">
          <div v-if="notices.length === 0" class="empty-tip">暂无公告</div>
          <el-card v-for="item in notices" :key="item.id" class="data-card" shadow="hover">
            <div class="card-row">
              <div class="card-left">
                <el-tag v-if="item.isTop === 1" type="danger" size="small" class="top-tag">置顶</el-tag>
                <el-tag :type="getNoticeTypeTag(item.type)" size="small">{{ getNoticeTypeName(item.type) }}</el-tag>
                <span class="card-title">{{ item.title }}</span>
              </div>
              <span class="card-time">{{ formatTime(item.publishTime || item.createTime) }}</span>
            </div>
          </el-card>
        </div>
      </section>

      <!-- 报修动态 -->
      <section class="data-section">
        <div class="section-header">
          <h3><el-icon><SetUp /></el-icon> 报修动态</h3>
        </div>
        <div v-loading="loadingRepairs">
          <div v-if="repairs.length === 0" class="empty-tip">暂无报修记录</div>
          <el-card v-for="item in repairs" :key="item.repairNo" class="data-card" shadow="hover">
            <div class="card-row">
              <div class="card-left">
                <el-tag size="small">{{ getRepairTypeName(item.type) }}</el-tag>
                <span class="card-title">{{ item.title }}</span>
                <el-tag :type="getRepairStatusTag(item.status)" size="small">{{ getRepairStatusName(item.status) }}</el-tag>
              </div>
              <span class="card-time">{{ formatTime(item.createTime) }}</span>
            </div>
          </el-card>
        </div>
      </section>

      <!-- 费用概览 -->
      <section class="data-section">
        <div class="section-header">
          <h3><el-icon><Money /></el-icon> 费用概览</h3>
        </div>
        <div v-loading="loadingFee">
          <el-row :gutter="20">
            <el-col :xs="12" :sm="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-value">{{ feeSummary.totalBillCount || 0 }}</div>
                <div class="stat-label">账单总数</div>
              </el-card>
            </el-col>
            <el-col :xs="12" :sm="6">
              <el-card class="stat-card stat-success" shadow="hover">
                <div class="stat-value">{{ feeSummary.paidCount || 0 }}</div>
                <div class="stat-label">已缴费</div>
              </el-card>
            </el-col>
            <el-col :xs="12" :sm="6">
              <el-card class="stat-card stat-danger" shadow="hover">
                <div class="stat-value">{{ feeSummary.unpaidCount || 0 }}</div>
                <div class="stat-label">待缴费</div>
              </el-card>
            </el-col>
            <el-col :xs="12" :sm="6">
              <el-card class="stat-card stat-primary" shadow="hover">
                <div class="stat-value">¥{{ formatAmount(feeSummary.totalAmount) }}</div>
                <div class="stat-label">总金额</div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </section>

      <!-- 投诉进展 -->
      <section class="data-section">
        <div class="section-header">
          <h3><el-icon><ChatDotSquare /></el-icon> 投诉进展</h3>
        </div>
        <div v-loading="loadingComplaints">
          <div v-if="complaints.length === 0" class="empty-tip">暂无投诉记录</div>
          <el-card v-for="item in complaints" :key="item.complaintNo" class="data-card" shadow="hover">
            <div class="card-row">
              <div class="card-left">
                <el-tag :type="getComplaintTypeTag(item.type)" size="small">{{ getComplaintTypeName(item.type) }}</el-tag>
                <span class="card-title">{{ item.title }}</span>
                <el-tag :type="getComplaintStatusTag(item.status)" size="small">{{ getComplaintStatusName(item.status) }}</el-tag>
              </div>
              <span class="card-time">{{ formatTime(item.createTime) }}</span>
            </div>
            <div v-if="item.handleResult" class="card-result">
              处理结果：{{ item.handleResult }}
            </div>
          </el-card>
        </div>
      </section>
    </main>

    <!-- 底部 -->
    <footer class="home-footer">
      <p>XX小区物业管理系统 &copy; 2026</p>
    </footer>

    <!-- 登录弹窗 -->
    <LoginDialog v-model="loginDialogVisible" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, SetUp, Money, ChatDotSquare } from '@element-plus/icons-vue'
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

// 数据
const notices = ref([])
const repairs = ref([])
const feeSummary = reactive({
  totalBillCount: 0,
  paidCount: 0,
  unpaidCount: 0,
  totalAmount: 0,
  paidAmount: 0
})
const complaints = ref([])

// loading 状态
const loadingNotices = ref(false)
const loadingRepairs = ref(false)
const loadingFee = ref(false)
const loadingComplaints = ref(false)

// 导航
const goToDashboard = () => router.push('/dashboard')

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

// 格式化金额
const formatAmount = (amount) => {
  if (!amount) return '0.00'
  return Number(amount).toFixed(2)
}

// 公告类型
const getNoticeTypeName = (type) => {
  const map = { 1: '通知', 2: '紧急', 3: '活动' }
  return map[type] || '通知'
}
const getNoticeTypeTag = (type) => {
  const map = { 1: '', 2: 'danger', 3: 'success' }
  return map[type] || ''
}

// 报修类型 & 状态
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

// 投诉类型 & 状态
const getComplaintTypeName = (type) => {
  const map = { 1: '态度', 2: '卫生', 3: '设施', 4: '噪音', 5: '安全', 6: '建议' }
  return map[type] || '未知'
}
const getComplaintTypeTag = (type) => {
  const map = { 1: 'warning', 2: 'primary', 3: 'danger', 4: 'info', 5: 'danger', 6: 'success' }
  return map[type] || 'info'
}
const getComplaintStatusName = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已处理', 3: '已关闭' }
  return map[status] || '未知'
}
const getComplaintStatusTag = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

// 加载数据
const loadData = async () => {
  loadingNotices.value = true
  loadingRepairs.value = true
  loadingFee.value = true
  loadingComplaints.value = true

  try {
    const [noticeRes, repairRes, feeRes, complaintRes] = await Promise.allSettled([
      getPublicNotices({ pageNum: 1, pageSize: 10 }),
      getPublicRepairs({ limit: 10 }),
      getPublicFeeSummary(),
      getPublicComplaints({ limit: 10 })
    ])

    if (noticeRes.status === 'fulfilled') {
      notices.value = noticeRes.value.data?.records || []
    }
    if (repairRes.status === 'fulfilled') {
      repairs.value = repairRes.value.data || []
    }
    if (feeRes.status === 'fulfilled') {
      const d = feeRes.value.data || {}
      feeSummary.totalBillCount = d.totalBillCount || 0
      feeSummary.paidCount = d.paidCount || 0
      feeSummary.unpaidCount = d.unpaidCount || 0
      feeSummary.totalAmount = d.totalAmount || 0
      feeSummary.paidAmount = d.paidAmount || 0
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
.home-page {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

/* 顶部导航 */
.home-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #304156;
  color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.site-title {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
}

/* Hero */
.hero-section {
  background: linear-gradient(135deg, #409EFF 0%, #304156 100%);
  color: #fff;
  text-align: center;
  padding: 48px 24px;
}
.hero-content h2 {
  font-size: 32px;
  margin: 0 0 8px 0;
}
.hero-content p {
  font-size: 16px;
  opacity: 0.85;
  margin: 0;
}

/* 主体 */
.home-main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  width: 100%;
  box-sizing: border-box;
  flex: 1;
}

/* 区块 */
.data-section {
  margin-bottom: 32px;
}
.section-header {
  margin-bottom: 16px;
}
.section-header h3 {
  font-size: 20px;
  color: #303133;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  border-left: 4px solid #409EFF;
  padding-left: 12px;
}

/* 数据卡片 */
.data-card {
  margin-bottom: 10px;
}
.data-card :deep(.el-card__body) {
  padding: 14px 18px;
}
.card-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.card-left {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.card-title {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}
.card-time {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
}
.card-result {
  margin-top: 8px;
  font-size: 13px;
  color: #606266;
  background: #f5f7fa;
  padding: 8px 12px;
  border-radius: 4px;
}
.top-tag {
  font-weight: bold;
}

/* 统计卡片 */
.stat-card {
  text-align: center;
  margin-bottom: 12px;
}
.stat-card :deep(.el-card__body) {
  padding: 20px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}
.stat-success .stat-value { color: #67c23a; }
.stat-danger .stat-value { color: #f56c6c; }
.stat-primary .stat-value { color: #409EFF; }

/* 空提示 */
.empty-tip {
  text-align: center;
  color: #909399;
  padding: 32px 0;
  font-size: 14px;
}

/* 底部 */
.home-footer {
  background: #304156;
  color: rgba(255, 255, 255, 0.7);
  text-align: center;
  padding: 16px;
  font-size: 13px;
}
.home-footer p {
  margin: 0;
}
</style>
