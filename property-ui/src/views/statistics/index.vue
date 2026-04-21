<template>
  <div class="statistics-container">
    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 入住统计 -->
        <el-tab-pane label="入住统计" name="occupancy">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>各楼栋入住率</span>
                  </template>
                  <BarChart 
                    title="" 
                    :xData="occupancyStats.buildingNames" 
                    :seriesData="occupancyStats.occupancyRates" 
                    color="#409EFF"
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>房屋状态分布</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="occupancyStats.statusData" 
                  />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :span="24">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>月度入住率变化趋势</span>
                  </template>
                  <LineChart 
                    title="" 
                    :xData="occupancyStats.months" 
                    :seriesData="occupancyStats.monthlyRates" 
                    color="#67C23A"
                  />
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <!-- 报修统计 -->
        <el-tab-pane label="报修统计" name="repair">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>报修类型分布</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="repairStats.typeData" 
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>报修状态统计</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="repairStats.statusData" 
                  />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>月度报修数量趋势</span>
                  </template>
                  <LineChart 
                    title="" 
                    :xData="repairStats.months" 
                    :seriesData="repairStats.monthlyCount" 
                    color="#E6A23C"
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>各楼栋报修数量</span>
                  </template>
                  <BarChart 
                    title="" 
                    :xData="repairStats.buildingNames" 
                    :seriesData="repairStats.buildingCount" 
                    color="#F56C6C"
                  />
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <!-- 费用统计 -->
        <el-tab-pane label="费用统计" name="fee">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>费用类型分布</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="feeStats.typeData" 
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>缴费状态统计</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="feeStats.statusData" 
                  />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>月度收费金额趋势</span>
                  </template>
                  <LineChart 
                    title="" 
                    :xData="feeStats.months" 
                    :seriesData="feeStats.monthlyAmount" 
                    color="#409EFF"
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>月度收缴率趋势</span>
                  </template>
                  <LineChart 
                    title="" 
                    :xData="feeStats.months" 
                    :seriesData="feeStats.collectionRates" 
                    color="#67C23A"
                  />
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <!-- 投诉统计 -->
        <el-tab-pane label="投诉统计" name="complaint">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>投诉类型分布</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="complaintStats.typeData" 
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>投诉处理状态</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="complaintStats.statusData" 
                  />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>月度投诉数量趋势</span>
                  </template>
                  <LineChart 
                    title="" 
                    :xData="complaintStats.months" 
                    :seriesData="complaintStats.monthlyCount" 
                    color="#F56C6C"
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>月度满意度趋势</span>
                  </template>
                  <LineChart 
                    title="" 
                    :xData="complaintStats.months" 
                    :seriesData="complaintStats.satisfactionRates" 
                    color="#E6A23C"
                  />
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <!-- 车位统计 -->
        <el-tab-pane label="车位统计" name="parking">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>车位状态分布</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="parkingStats.statusData" 
                  />
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>车位类型分布</span>
                  </template>
                  <PieChart 
                    title="" 
                    :data="parkingStats.typeData" 
                  />
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :span="24">
                <el-card shadow="hover" class="chart-card">
                  <template #header>
                    <span>各区域车位使用情况</span>
                  </template>
                  <BarChart 
                    title="" 
                    :xData="parkingStats.areaNames" 
                    :seriesData="parkingStats.areaUsed" 
                    color="#67C23A"
                  />
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getRepairStats, getFeeStats, getComplaintStats, getParkingStats } from '@/api/statistics'
import BarChart from '@/components/Charts/BarChart.vue'
import PieChart from '@/components/Charts/PieChart.vue'
import LineChart from '@/components/Charts/LineChart.vue'

const activeTab = ref('occupancy')

// 入住统计数据
const occupancyStats = reactive({
  buildingNames: ['1号楼', '2号楼', '3号楼', '4号楼', '5号楼'],
  occupancyRates: [85, 92, 78, 88, 95],
  statusData: [
    { name: '已入住', value: 320 },
    { name: '空置', value: 45 },
    { name: '已出租', value: 35 }
  ],
  months: ['1月', '2月', '3月', '4月', '5月', '6月'],
  monthlyRates: [82, 84, 85, 87, 88, 90]
})

// 报修统计数据
const repairStats = reactive({
  typeData: [
    { name: '水电', value: 35 },
    { name: '门窗', value: 25 },
    { name: '墙面', value: 15 },
    { name: '电梯', value: 10 },
    { name: '公共设施', value: 10 },
    { name: '其他', value: 5 }
  ],
  statusData: [
    { name: '待处理', value: 12 },
    { name: '处理中', value: 8 },
    { name: '已完成', value: 156 }
  ],
  months: ['1月', '2月', '3月', '4月', '5月', '6月'],
  monthlyCount: [28, 32, 25, 30, 35, 26],
  buildingNames: ['1号楼', '2号楼', '3号楼', '4号楼', '5号楼'],
  buildingCount: [42, 38, 52, 35, 45]
})

// 费用统计数据
const feeStats = reactive({
  typeData: [
    { name: '物业费', value: 450000 },
    { name: '水费', value: 85000 },
    { name: '电费', value: 125000 },
    { name: '停车费', value: 65000 },
    { name: '其他', value: 25000 }
  ],
  statusData: [
    { name: '已缴费', value: 680 },
    { name: '未缴费', value: 45 },
    { name: '已逾期', value: 18 }
  ],
  months: ['1月', '2月', '3月', '4月', '5月', '6月'],
  monthlyAmount: [85000, 92000, 88000, 95000, 91000, 98000],
  collectionRates: [92, 94, 91, 95, 93, 96]
})

// 投诉统计数据
const complaintStats = reactive({
  typeData: [
    { name: '噪音扰民', value: 25 },
    { name: '环境卫生', value: 30 },
    { name: '设施损坏', value: 20 },
    { name: '服务态度', value: 15 },
    { name: '其他', value: 10 }
  ],
  statusData: [
    { name: '待处理', value: 5 },
    { name: '处理中', value: 3 },
    { name: '已解决', value: 82 }
  ],
  months: ['1月', '2月', '3月', '4月', '5月', '6月'],
  monthlyCount: [12, 15, 10, 18, 14, 11],
  satisfactionRates: [78, 82, 85, 80, 88, 92]
})

// 车位统计数据
const parkingStats = reactive({
  statusData: [
    { name: '空闲', value: 50 },
    { name: '已出租', value: 30 },
    { name: '已出售', value: 20 }
  ],
  typeData: [
    { name: '地面', value: 40 },
    { name: '地下', value: 60 }
  ],
  areaNames: ['A区', 'B区', 'C区'],
  areaTotal: [40, 35, 25],
  areaUsed: [30, 28, 18]
})

// 获取报修统计数据
const fetchRepairStats = async () => {
  try {
    const res = await getRepairStats()
    if (res.data) {
      if (res.data.typeData) repairStats.typeData = res.data.typeData
      if (res.data.statusData) repairStats.statusData = res.data.statusData
      if (res.data.months) repairStats.months = res.data.months
      if (res.data.monthlyCount) repairStats.monthlyCount = res.data.monthlyCount
      if (res.data.buildingNames) repairStats.buildingNames = res.data.buildingNames
      if (res.data.buildingCount) repairStats.buildingCount = res.data.buildingCount
    }
  } catch (error) {
    console.error('获取报修统计数据失败，使用模拟数据:', error)
  }
}

// 获取费用统计数据
const fetchFeeStats = async () => {
  try {
    const res = await getFeeStats()
    if (res.data) {
      if (res.data.typeData) feeStats.typeData = res.data.typeData
      if (res.data.statusData) feeStats.statusData = res.data.statusData
      if (res.data.months) feeStats.months = res.data.months
      if (res.data.monthlyAmount) feeStats.monthlyAmount = res.data.monthlyAmount
      if (res.data.collectionRates) feeStats.collectionRates = res.data.collectionRates
    }
  } catch (error) {
    console.error('获取费用统计数据失败，使用模拟数据:', error)
  }
}

// 获取投诉统计数据
const fetchComplaintStats = async () => {
  try {
    const res = await getComplaintStats()
    if (res.data) {
      if (res.data.typeData) complaintStats.typeData = res.data.typeData
      if (res.data.statusData) complaintStats.statusData = res.data.statusData
      if (res.data.months) complaintStats.months = res.data.months
      if (res.data.monthlyCount) complaintStats.monthlyCount = res.data.monthlyCount
      if (res.data.satisfactionRates) complaintStats.satisfactionRates = res.data.satisfactionRates
    }
  } catch (error) {
    console.error('获取投诉统计数据失败，使用模拟数据:', error)
  }
}

// 获取车位统计数据
const fetchParkingStats = async () => {
  try {
    const res = await getParkingStats()
    if (res.data) {
      if (res.data.statusData) parkingStats.statusData = res.data.statusData
      if (res.data.typeData) parkingStats.typeData = res.data.typeData
      if (res.data.areaNames) parkingStats.areaNames = res.data.areaNames
      if (res.data.areaTotal) parkingStats.areaTotal = res.data.areaTotal
      if (res.data.areaUsed) parkingStats.areaUsed = res.data.areaUsed
    }
  } catch (error) {
    console.error('获取车位统计数据失败，使用模拟数据:', error)
  }
}

// Tab切换处理
const handleTabChange = (tabName) => {
  switch (tabName) {
    case 'repair':
      fetchRepairStats()
      break
    case 'fee':
      fetchFeeStats()
      break
    case 'complaint':
      fetchComplaintStats()
      break
    case 'parking':
      fetchParkingStats()
      break
  }
  // 切换tab后触发resize，确保ECharts图表正确计算容器尺寸
  nextTick(() => {
    window.dispatchEvent(new Event('resize'))
  })
}

onMounted(() => {
  // 初始加载入住统计不需要API调用，使用模拟数据
  // 其他标签页在切换时加载数据
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
}

.tab-content {
  padding: 20px 0;
}

.chart-card {
  margin-bottom: 20px;
  height: 100%;
}

.chart-card :deep(.el-card__header) {
  padding: 15px 20px;
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  border-bottom: 1px solid #ebeef5;
}

.chart-card :deep(.el-card__body) {
  padding: 20px;
}

/* 确保同一行内的el-col等高 */
.tab-content :deep(.el-row) {
  display: flex;
  flex-wrap: wrap;
}

.tab-content :deep(.el-row > .el-col) {
  display: flex;
  flex-direction: column;
}

.tab-content :deep(.el-row > .el-col > .chart-card) {
  flex: 1;
}

:deep(.el-tabs__header) {
  margin-bottom: 0;
}

:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
}

:deep(.el-tabs__item) {
  font-size: 15px;
  padding: 0 30px;
}

:deep(.el-tabs__item.is-active) {
  font-weight: 600;
}
</style>
