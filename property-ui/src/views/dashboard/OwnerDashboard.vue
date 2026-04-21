<template>
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-card-inner bills">
            <div class="stat-icon">
              <el-icon :size="40"><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.unpaidBills }}</div>
              <div class="stat-label">未缴账单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-card-inner repair">
            <div class="stat-icon">
              <el-icon :size="40"><Tools /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.myRepairs }}</div>
              <div class="stat-label">我的报修</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-card-inner complaint">
            <div class="stat-icon">
              <el-icon :size="40"><ChatLineSquare /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.myComplaints }}</div>
              <div class="stat-label">我的投诉</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-card-inner notice">
            <div class="stat-icon">
              <el-icon :size="40"><Bell /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.unreadNotices }}</div>
              <div class="stat-label">未读公告</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 社区公告 (全宽，紧跟统计卡片) -->
    <el-card shadow="hover" class="notice-card">
      <template #header>
        <div class="card-header">
          <span>最新社区公告</span>
          <el-button type="primary" link @click="$router.push('/notice')">查看更多</el-button>
        </div>
      </template>
      <div class="notice-list" v-loading="loading.notices">
        <div v-if="noticeList.length === 0" style="text-align: center; padding: 20px;">
          <el-empty description="暂无公告" :image-size="60" />
        </div>
        <div v-for="item in noticeList" :key="item.id" class="notice-item">
          <div class="notice-title">
            <el-tag v-if="item.isTop === 1" type="danger" size="small" style="margin-right: 6px;">置顶</el-tag>
            <span>{{ item.title }}</span>
          </div>
          <div class="notice-time">{{ item.publishTime }}</div>
        </div>
      </div>
    </el-card>

    <!-- 最近报修记录 -->
    <el-card shadow="hover" class="notice-card">
      <template #header>
        <div class="card-header">
          <span>最近报修记录</span>
          <el-button type="primary" link @click="$router.push('/repair')">查看更多</el-button>
        </div>
      </template>
      <div class="notice-list" v-loading="loading.repairs">
        <div v-if="repairList.length === 0" style="text-align: center; padding: 20px;">
          <el-empty description="暂无报修记录" :image-size="60" />
        </div>
        <div v-for="item in repairList" :key="item.id" class="notice-item">
          <div class="notice-title">
            <el-tag size="small" :type="getRepairTypeTag(item.type)" style="margin-right: 6px;">{{ getRepairTypeName(item.type) }}</el-tag>
            <el-tag size="small" :type="getRepairStatusTag(item.status)" style="margin-right: 6px;">{{ getRepairStatusName(item.status) }}</el-tag>
            <span>{{ item.title || item.repairNo }}</span>
          </div>
          <div class="notice-time">{{ item.createTime }}</div>
        </div>
      </div>
    </el-card>

    <!-- 最近费用账单 -->
    <el-card shadow="hover" class="notice-card">
      <template #header>
        <div class="card-header">
          <span>最近费用账单</span>
          <el-button type="primary" link @click="$router.push('/fee')">查看更多</el-button>
        </div>
      </template>
      <div class="notice-list" v-loading="loading.bills">
        <div v-if="billList.length === 0" style="text-align: center; padding: 20px;">
          <el-empty description="暂无费用账单" :image-size="60" />
        </div>
        <div v-for="item in billList" :key="item.id" class="notice-item">
          <div class="notice-title">
            <el-tag size="small" :type="item.status === 1 ? 'success' : 'danger'" style="margin-right: 6px;">
              {{ item.status === 1 ? '已缴费' : '未缴费' }}
            </el-tag>
            <span>{{ item.billMonth }} {{ getFeeTypeName(item.feeTypeId) }}</span>
            <span :class="{ 'text-danger': item.status === 0 }" style="margin-left: 8px;">¥{{ item.amount }}</span>
          </div>
          <div class="notice-time">{{ item.houseName || '' }}</div>
        </div>
      </div>
    </el-card>

    <!-- 我的投诉进展 -->
    <el-card shadow="hover" class="notice-card">
      <template #header>
        <div class="card-header">
          <span>我的投诉进展</span>
          <el-button type="primary" link @click="$router.push('/complaint')">查看更多</el-button>
        </div>
      </template>
      <div class="notice-list" v-loading="loading.complaints">
        <div v-if="complaintList.length === 0" style="text-align: center; padding: 20px;">
          <el-empty description="暂无投诉记录" :image-size="60" />
        </div>
        <div v-for="item in complaintList" :key="item.id" class="notice-item">
          <div class="notice-title">
            <el-tag size="small" :type="getComplaintStatusTag(item.status)" style="margin-right: 6px;">{{ getComplaintStatusName(item.status) }}</el-tag>
            <span>{{ item.title }}</span>
          </div>
          <div class="notice-time">{{ item.createTime }}</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Money, Tools, ChatLineSquare, Bell } from '@element-plus/icons-vue'
import { getMyRepairs } from '@/api/repair'
import { getMyBills } from '@/api/fee'
import { getMyComplaints } from '@/api/complaint'
import { getNoticeList, getUnreadCount } from '@/api/notice'

// 统计数据
const stats = reactive({
  unpaidBills: 0,
  myRepairs: 0,
  myComplaints: 0,
  unreadNotices: 0
})

// 列表数据
const repairList = ref([])
const billList = ref([])
const noticeList = ref([])
const complaintList = ref([])

// 加载状态
const loading = reactive({
  repairs: false,
  bills: false,
  notices: false,
  complaints: false
})

// 报修类型映射
const repairTypeMap = { 0: '水电', 1: '门窗', 2: '墙面', 3: '电梯', 4: '公共设施', 5: '其他' }
const repairTypeTagMap = { 0: '', 1: 'success', 2: 'warning', 3: 'danger', 4: 'info', 5: 'info' }
const getRepairTypeName = (type) => repairTypeMap[type] || '其他'
const getRepairTypeTag = (type) => repairTypeTagMap[type] || 'info'

// 报修状态映射
const repairStatusMap = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已取消' }
const repairStatusTagMap = { 0: 'danger', 1: 'warning', 2: 'success', 3: 'info' }
const getRepairStatusName = (status) => repairStatusMap[status] || '未知'
const getRepairStatusTag = (status) => repairStatusTagMap[status] || 'info'

// 投诉状态映射
const complaintStatusMap = { 0: '待处理', 1: '处理中', 2: '已处理', 3: '已关闭' }
const complaintStatusTagMap = { 0: 'danger', 1: 'warning', 2: 'success', 3: 'info' }
const getComplaintStatusName = (status) => complaintStatusMap[status] || '未知'
const getComplaintStatusTag = (status) => complaintStatusTagMap[status] || 'info'

// 费用类型映射
const feeTypeMap = { 1: '物业费', 2: '水费', 3: '电费', 4: '燃气费', 5: '停车费' }
const getFeeTypeName = (id) => feeTypeMap[id] || '其他'

// 获取数据
const fetchData = async () => {
  loading.repairs = true
  loading.bills = true
  loading.notices = true
  loading.complaints = true

  try {
    const [repairRes, billRes, noticeRes, complaintRes, unreadRes] = await Promise.all([
      getMyRepairs({ pageNum: 1, pageSize: 5 }).catch(() => null),
      getMyBills({ pageNum: 1, pageSize: 5 }).catch(() => null),
      getNoticeList({ pageNum: 1, pageSize: 5, status: 1 }).catch(() => null),
      getMyComplaints({ pageNum: 1, pageSize: 5 }).catch(() => null),
      getUnreadCount().catch(() => null)
    ])

    if (repairRes?.data) {
      repairList.value = repairRes.data.records || []
      stats.myRepairs = repairRes.data.total || 0
    }

    if (billRes?.data) {
      billList.value = billRes.data.records || []
      // 未缴账单数从总数据中筛选
      stats.unpaidBills = billRes.data.records?.filter(b => b.status === 0).length || 0
    }

    if (noticeRes?.data) {
      noticeList.value = noticeRes.data.records || []
    }

    if (complaintRes?.data) {
      complaintList.value = complaintRes.data.records || []
      stats.myComplaints = complaintRes.data.total || 0
    }

    if (unreadRes?.data !== undefined) {
      stats.unreadNotices = unreadRes.data || 0
    }
  } catch (error) {
    console.error('获取业主数据失败:', error)
  } finally {
    loading.repairs = false
    loading.bills = false
    loading.notices = false
    loading.complaints = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.stat-row {
  margin-bottom: 20px;
}

.notice-card {
  margin-bottom: 20px;
}

.notice-card :deep(.el-card__header) {
  padding: 12px 20px;
  border-bottom: 1px solid #ebeef5;
}

.notice-card :deep(.el-card__body) {
  padding: 0;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-card :deep(.el-card__body) {
  padding: 0;
}

.stat-card-inner {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 4px;
}

.stat-card-inner.bills {
  background: linear-gradient(135deg, #67C23A 0%, #b3e19d 100%);
}

.stat-card-inner.repair {
  background: linear-gradient(135deg, #E6A23C 0%, #f3d19e 100%);
}

.stat-card-inner.complaint {
  background: linear-gradient(135deg, #F56C6C 0%, #fab6b6 100%);
}

.stat-card-inner.notice {
  background: linear-gradient(135deg, #409EFF 0%, #79bbff 100%);
}

.stat-icon {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  margin-right: 20px;
  color: #fff;
}

.stat-content {
  flex: 1;
  color: #fff;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.list-row {
  margin-bottom: 20px;
}

.list-card {
  margin-bottom: 20px;
}

.list-card :deep(.el-card__header) {
  padding: 12px 20px;
  border-bottom: 1px solid #ebeef5;
}

.list-card :deep(.el-card__body) {
  padding: 0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.notice-list {
  padding: 0;
}

.notice-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-item:hover {
  background-color: #f5f7fa;
}

.notice-title {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 16px;
}

.notice-time {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.text-danger {
  color: #F56C6C;
  font-weight: 500;
}

@media (max-width: 768px) {
  .stat-value {
    font-size: 22px;
  }
  
  .stat-icon {
    width: 60px;
    height: 60px;
  }
  
  .stat-icon .el-icon {
    font-size: 30px !important;
  }
}
</style>
