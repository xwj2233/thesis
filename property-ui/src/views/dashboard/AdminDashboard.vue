<template>
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-card-inner occupancy">
            <div class="stat-icon">
              <el-icon :size="40"><HomeFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ dashboardData.occupancyRate }}%</div>
              <div class="stat-label">入住率</div>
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
              <div class="stat-value">{{ dashboardData.pendingRepairs }}</div>
              <div class="stat-label">待处理报修</div>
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
              <div class="stat-value">{{ dashboardData.pendingComplaints }}</div>
              <div class="stat-label">待处理投诉</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-card-inner unpaid">
            <div class="stat-icon">
              <el-icon :size="40"><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥{{ formatMoney(dashboardData.unpaidAmount) }}</div>
              <div class="stat-label">欠费总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 中间图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>报修类型分布</span>
            </div>
          </template>
          <PieChart 
            title="" 
            :data="repairTypeData" 
          />
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>月度费用收缴趋势</span>
            </div>
          </template>
          <LineChart 
            title="" 
            :xData="feeCollectionMonths" 
            :seriesData="feeCollectionData" 
            color="#409EFF"
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- 底部图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>各楼栋入住情况</span>
            </div>
          </template>
          <BarChart 
            title="" 
            :xData="buildingNames" 
            :seriesData="buildingOccupancy" 
            color="#67C23A"
          />
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>投诉满意度趋势</span>
            </div>
          </template>
          <LineChart 
            title="" 
            :xData="satisfactionMonths" 
            :seriesData="satisfactionData" 
            color="#E6A23C"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { HomeFilled, Tools, ChatLineSquare, Money } from '@element-plus/icons-vue'
import { getDashboard } from '@/api/statistics'
import BarChart from '@/components/Charts/BarChart.vue'
import PieChart from '@/components/Charts/PieChart.vue'
import LineChart from '@/components/Charts/LineChart.vue'

// 仪表盘数据
const dashboardData = reactive({
  occupancyRate: 0,
  pendingRepairs: 0,
  pendingComplaints: 0,
  unpaidAmount: 0
})

// 报修类型分布数据
const repairTypeData = ref([
  { name: '水电', value: 35 },
  { name: '门窗', value: 25 },
  { name: '墙面', value: 15 },
  { name: '电梯', value: 10 },
  { name: '公共设施', value: 10 },
  { name: '其他', value: 5 }
])

// 费用收缴趋势数据
const feeCollectionMonths = ref(['1月', '2月', '3月', '4月', '5月', '6月'])
const feeCollectionData = ref([85000, 92000, 88000, 95000, 91000, 98000])

// 各楼栋入住情况
const buildingNames = ref(['1号楼', '2号楼', '3号楼', '4号楼', '5号楼'])
const buildingOccupancy = ref([85, 92, 78, 88, 95])

// 投诉满意度趋势
const satisfactionMonths = ref(['1月', '2月', '3月', '4月', '5月', '6月'])
const satisfactionData = ref([78, 82, 85, 80, 88, 92])

// 格式化金额
const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

// 获取仪表盘数据
const fetchDashboardData = async () => {
  try {
    const res = await getDashboard()
    if (res.data) {
      dashboardData.occupancyRate = res.data.occupancyRate || 0
      dashboardData.pendingRepairs = res.data.pendingRepairs || 0
      dashboardData.pendingComplaints = res.data.pendingComplaints || 0
      dashboardData.unpaidAmount = res.data.unpaidAmount || 0
      
      // 如果有图表数据则更新
      if (res.data.repairTypeData) {
        repairTypeData.value = res.data.repairTypeData
      }
      if (res.data.feeCollectionData) {
        feeCollectionMonths.value = res.data.feeCollectionData.months || feeCollectionMonths.value
        feeCollectionData.value = res.data.feeCollectionData.values || feeCollectionData.value
      }
      if (res.data.buildingOccupancyData) {
        buildingNames.value = res.data.buildingOccupancyData.names || buildingNames.value
        buildingOccupancy.value = res.data.buildingOccupancyData.values || buildingOccupancy.value
      }
      if (res.data.satisfactionData) {
        satisfactionMonths.value = res.data.satisfactionData.months || satisfactionMonths.value
        satisfactionData.value = res.data.satisfactionData.values || satisfactionData.value
      }
    }
  } catch (error) {
    console.error('获取仪表盘数据失败，使用模拟数据:', error)
    // 使用模拟数据
    dashboardData.occupancyRate = 87.5
    dashboardData.pendingRepairs = 12
    dashboardData.pendingComplaints = 5
    dashboardData.unpaidAmount = 45680.50
  }
}

onMounted(() => {
  fetchDashboardData()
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

.stat-card-inner.occupancy {
  background: linear-gradient(135deg, #409EFF 0%, #79bbff 100%);
}

.stat-card-inner.repair {
  background: linear-gradient(135deg, #E6A23C 0%, #f3d19e 100%);
}

.stat-card-inner.complaint {
  background: linear-gradient(135deg, #F56C6C 0%, #fab6b6 100%);
}

.stat-card-inner.unpaid {
  background: linear-gradient(135deg, #67C23A 0%, #b3e19d 100%);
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

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-card :deep(.el-card__header) {
  padding: 15px 20px;
  border-bottom: 1px solid #ebeef5;
}

.chart-card :deep(.el-card__body) {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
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
