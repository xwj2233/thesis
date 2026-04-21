<template>
  <div class="fee-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" ref="queryFormRef" :inline="true">
        <el-form-item label="房屋ID" prop="houseId">
          <el-input
            v-model.number="queryParams.houseId"
            placeholder="请输入房屋ID"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="费用类型" prop="feeTypeId">
          <el-select
            v-model="queryParams.feeTypeId"
            placeholder="请选择费用类型"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="item in feeTypeList"
              :key="item.id"
              :label="item.typeName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="账单月份" prop="billMonth">
          <el-date-picker
            v-model="queryParams.billMonth"
            type="month"
            placeholder="请选择账单月份"
            format="YYYY-MM"
            value-format="YYYY-MM"
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="缴费状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="未缴" :value="0" />
            <el-option label="已缴" :value="1" />
            <el-option label="部分缴费" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>费用账单列表</span>
          <div>
            <el-button v-if="!isOwner" type="warning" :icon="Setting" @click="handleFeeTypeManage">费用类型管理</el-button>
            <el-button v-if="!isOwner" type="primary" :icon="Plus" @click="handleGenerate">生成账单</el-button>
            <el-button v-if="!isOwner" type="success" :icon="Download" @click="handleExport">导出账单</el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="billList"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="账单编号" prop="billNo" width="160" align="center" />
        <el-table-column label="房屋名称" prop="houseName" min-width="150" show-overflow-tooltip />
        <el-table-column label="费用类型" prop="feeTypeName" width="120" align="center" />
        <el-table-column label="账单月份" prop="billMonth" width="110" align="center" />
        <el-table-column label="应缴金额" prop="amount" width="110" align="center">
          <template #default="{ row }">
            <span>{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="实缴金额" prop="paidAmount" width="110" align="center">
          <template #default="{ row }">
            <span>{{ row.paidAmount !== null ? formatAmount(row.paidAmount) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="缴费状态" prop="status" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'danger' : row.status === 2 ? 'warning' : 'success'">
              {{ row.status === 0 ? '未缴' : row.status === 2 ? '部分缴费' : '已缴' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="缴费时间" prop="payTime" width="170" align="center">
          <template #default="{ row }">
            {{ row.payTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="缴费方式" prop="payMethod" width="100" align="center">
          <template #default="{ row }">
            {{ getPayMethodName(row.payMethod) }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="primary"
              link
              :icon="Money"
              @click="handlePay(row)"
            >
              缴费
            </el-button>
            <span v-else class="paid-text">已缴费</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 生成账单对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="生成账单"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetGenerateForm"
    >
      <el-form
        ref="generateFormRef"
        :model="generateForm"
        :rules="generateFormRules"
        label-width="100px"
      >
        <el-form-item label="房屋ID" prop="houseId">
          <el-input v-model.number="generateForm.houseId" placeholder="请输入房屋ID" />
        </el-form-item>
        <el-form-item label="费用类型" prop="feeTypeId">
          <el-select v-model="generateForm.feeTypeId" placeholder="请选择费用类型" style="width: 100%">
            <el-option
              v-for="item in feeTypeList"
              :key="item.id"
              :label="item.typeName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="账单月份" prop="billMonth">
          <el-date-picker
            v-model="generateForm.billMonth"
            type="month"
            placeholder="请选择账单月份"
            format="YYYY-MM"
            value-format="YYYY-MM"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="用量" prop="usageAmount">
          <el-input-number
            v-model="generateForm.usageAmount"
            :min="0"
            :precision="2"
            placeholder="请输入用量"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number
            v-model="generateForm.amount"
            :min="0"
            :precision="2"
            placeholder="请输入金额"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitGenerateForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 缴费对话框 -->
    <el-dialog
      v-model="payDialogVisible"
      title="缴费"
      width="450px"
      :close-on-click-modal="false"
      @closed="resetPayForm"
    >
      <el-form
        ref="payFormRef"
        :model="payForm"
        :rules="payFormRules"
        label-width="100px"
      >
        <el-form-item label="应缴金额">
          <span class="amount-display">{{ formatAmount(currentBillAmount) }}</span>
        </el-form-item>
        <el-form-item label="实缴金额" prop="paidAmount">
          <el-input-number
            v-model="payForm.paidAmount"
            :min="0"
            :precision="2"
            placeholder="请输入实缴金额"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="缴费方式" prop="payMethod">
          <el-select v-model="payForm.payMethod" placeholder="请选择缴费方式" style="width: 100%">
            <el-option label="现金" value="现金" />
            <el-option label="微信" value="微信" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="银行转账" value="银行转账" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitPayForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 费用类型管理对话框 -->
    <el-dialog
      v-model="feeTypeDialogVisible"
      title="费用类型管理"
      width="700px"
      :close-on-click-modal="false"
    >
      <div style="margin-bottom: 16px; text-align: right;">
        <el-button type="primary" :icon="Plus" @click="showAddFeeType = true">新增费用类型</el-button>
      </div>
      <el-table :data="feeTypeList" stripe border style="width: 100%">
        <el-table-column label="ID" prop="id" width="60" align="center" />
        <el-table-column label="类型名称" prop="typeName" width="120" align="center" />
        <el-table-column label="类型编码" prop="typeCode" width="100" align="center" />
        <el-table-column label="单价" prop="unitPrice" width="100" align="center">
          <template #default="{ row }">
            {{ row.unitPrice != null ? `¥${Number(row.unitPrice).toFixed(2)}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="单位" prop="unit" width="80" align="center" />
        <el-table-column label="描述" prop="description" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="80" align="center">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleDeleteFeeType(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 新增费用类型内嵌表单 -->
      <div v-if="showAddFeeType" style="margin-top: 16px; border-top: 1px solid #eee; padding-top: 16px;">
        <el-form ref="feeTypeFormRef" :model="feeTypeForm" :rules="feeTypeFormRules" label-width="100px" :inline="false">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="类型名称" prop="typeName">
                <el-input v-model="feeTypeForm.typeName" placeholder="如：物业费" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="类型编码" prop="typeCode">
                <el-input v-model="feeTypeForm.typeCode" placeholder="如：PROPERTY" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="单价" prop="unitPrice">
                <el-input-number v-model="feeTypeForm.unitPrice" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="单位" prop="unit">
                <el-input v-model="feeTypeForm.unit" placeholder="如：元/月" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="描述">
            <el-input v-model="feeTypeForm.description" placeholder="费用类型描述" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitFeeType">保存</el-button>
            <el-button @click="showAddFeeType = false">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, Money, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getFeeTypeList,
  getFeeBillList,
  getMyBills,
  generateFeeBill,
  payFeeBill,
  exportBills,
  createFeeType,
  deleteFeeType
} from '@/api/fee'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

// 列表数据
const billList = ref([])
const total = ref(0)
const loading = ref(false)
const feeTypeList = ref([])

// 查询参数
const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  houseId: null,
  feeTypeId: null,
  billMonth: null,
  status: null
})

// 生成账单对话框
const generateDialogVisible = ref(false)
const generateFormRef = ref(null)
const generateForm = reactive({
  houseId: null,
  feeTypeId: null,
  billMonth: null,
  usageAmount: null,
  amount: null
})
const generateFormRules = {
  houseId: [
    { required: true, message: '请输入房屋ID', trigger: 'blur' },
    { type: 'number', message: '房屋ID必须是数字', trigger: 'blur' }
  ],
  feeTypeId: [
    { required: true, message: '请选择费用类型', trigger: 'change' }
  ],
  billMonth: [
    { required: true, message: '请选择账单月份', trigger: 'change' }
  ],
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' }
  ]
}

// 缴费对话框
const payDialogVisible = ref(false)
const payFormRef = ref(null)
const currentPayId = ref(null)
const currentBillAmount = ref(0)
const payForm = reactive({
  paidAmount: null,
  payMethod: null
})
const payFormRules = {
  paidAmount: [
    { required: true, message: '请输入实缴金额', trigger: 'blur' }
  ],
  payMethod: [
    { required: true, message: '请选择缴费方式', trigger: 'change' }
  ]
}

// 提交loading
const submitLoading = ref(false)

// 格式化金额
const formatAmount = (amount) => {
  if (amount === null || amount === undefined) return '-'
  return `¥${Number(amount).toFixed(2)}`
}

// 获取缴费方式名称
const getPayMethodName = (method) => {
  if (typeof method === 'string') {
    return method
  }
  const methodMap = {
    1: '现金',
    2: '微信',
    3: '支付宝',
    4: '银行转账'
  }
  return methodMap[method] || '-'
}

// 获取费用类型列表
const fetchFeeTypeList = async () => {
  try {
    const res = await getFeeTypeList()
    feeTypeList.value = res.data || []
  } catch (error) {
    console.error('获取费用类型列表失败:', error)
    ElMessage.error('获取费用类型列表失败')
  }
}

// 获取账单列表
const fetchBillList = async () => {
  loading.value = true
  try {
    // 业主使用专用接口只查看自己的账单
    if (isOwner.value) {
      const params = {
        pageNum: queryParams.pageNum,
        pageSize: queryParams.pageSize
      }
      const res = await getMyBills(params)
      billList.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    } else {
      const params = {
        pageNum: queryParams.pageNum,
        pageSize: queryParams.pageSize
      }
      if (queryParams.houseId !== null && queryParams.houseId !== '') {
        params.houseId = queryParams.houseId
      }
      if (queryParams.feeTypeId !== null && queryParams.feeTypeId !== '') {
        params.feeTypeId = queryParams.feeTypeId
      }
      if (queryParams.billMonth !== null && queryParams.billMonth !== '') {
        params.billMonth = queryParams.billMonth
      }
      if (queryParams.status !== null && queryParams.status !== '') {
        params.status = queryParams.status
      }
      const res = await getFeeBillList(params)
      billList.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取账单列表失败:', error)
    ElMessage.error('获取账单列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchBillList()
}

// 重置查询
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.houseId = null
  queryParams.feeTypeId = null
  queryParams.billMonth = null
  queryParams.status = null
  fetchBillList()
}

// 分页
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  fetchBillList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  fetchBillList()
}

// 生成账单
const handleGenerate = () => {
  generateDialogVisible.value = true
}

const resetGenerateForm = () => {
  generateForm.houseId = null
  generateForm.feeTypeId = null
  generateForm.billMonth = null
  generateForm.usageAmount = null
  generateForm.amount = null
  generateFormRef.value?.resetFields()
}

const submitGenerateForm = async () => {
  const valid = await generateFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = {
      houseId: generateForm.houseId,
      feeTypeId: generateForm.feeTypeId,
      billMonth: generateForm.billMonth,
      usageAmount: generateForm.usageAmount,
      amount: generateForm.amount
    }
    await generateFeeBill(data)
    ElMessage.success('生成账单成功')
    generateDialogVisible.value = false
    fetchBillList()
  } catch (error) {
    console.error('生成账单失败:', error)
    ElMessage.error('生成账单失败')
  } finally {
    submitLoading.value = false
  }
}

// 缴费
const handlePay = (row) => {
  currentPayId.value = row.id
  currentBillAmount.value = row.amount
  payForm.paidAmount = row.amount
  payDialogVisible.value = true
}

const resetPayForm = () => {
  payForm.paidAmount = null
  payForm.payMethod = null
  currentPayId.value = null
  currentBillAmount.value = 0
  payFormRef.value?.resetFields()
}

const submitPayForm = async () => {
  const valid = await payFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await payFeeBill(currentPayId.value, {
      paidAmount: payForm.paidAmount,
      payMethod: payForm.payMethod
    })
    ElMessage.success('缴费成功')
    payDialogVisible.value = false
    fetchBillList()
  } catch (error) {
    console.error('缴费失败:', error)
    ElMessage.error('缴费失败')
  } finally {
    submitLoading.value = false
  }
}

// 导出账单
const handleExport = async () => {
  try {
    const params = {}
    if (queryParams.houseId !== null && queryParams.houseId !== '') {
      params.houseId = queryParams.houseId
    }
    if (queryParams.feeTypeId !== null && queryParams.feeTypeId !== '') {
      params.feeTypeId = queryParams.feeTypeId
    }
    if (queryParams.billMonth !== null && queryParams.billMonth !== '') {
      params.billMonth = queryParams.billMonth
    }
    if (queryParams.status !== null && queryParams.status !== '') {
      params.status = queryParams.status
    }
    
    const res = await exportBills(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `费用账单_${new Date().getTime()}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出账单失败:', error)
    ElMessage.error('导出账单失败')
  }
}

// ========== 费用类型管理 ==========
const feeTypeDialogVisible = ref(false)
const showAddFeeType = ref(false)
const feeTypeFormRef = ref(null)
const feeTypeForm = reactive({
  typeName: '',
  typeCode: '',
  unitPrice: null,
  unit: '',
  description: ''
})
const feeTypeFormRules = {
  typeName: [{ required: true, message: '请输入类型名称', trigger: 'blur' }],
  typeCode: [{ required: true, message: '请输入类型编码', trigger: 'blur' }]
}

const handleFeeTypeManage = () => {
  feeTypeDialogVisible.value = true
  showAddFeeType.value = false
  fetchFeeTypeList()
}

const submitFeeType = async () => {
  const valid = await feeTypeFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await createFeeType({
      typeName: feeTypeForm.typeName,
      typeCode: feeTypeForm.typeCode,
      unitPrice: feeTypeForm.unitPrice,
      unit: feeTypeForm.unit,
      description: feeTypeForm.description
    })
    ElMessage.success('新增费用类型成功')
    showAddFeeType.value = false
    feeTypeForm.typeName = ''
    feeTypeForm.typeCode = ''
    feeTypeForm.unitPrice = null
    feeTypeForm.unit = ''
    feeTypeForm.description = ''
    fetchFeeTypeList()
  } catch (error) {
    console.error('新增费用类型失败:', error)
    ElMessage.error('新增费用类型失败')
  }
}

const handleDeleteFeeType = (row) => {
  ElMessageBox.confirm(`确认删除费用类型「${row.typeName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteFeeType(row.id)
      ElMessage.success('删除成功')
      fetchFeeTypeList()
    } catch (error) {
      console.error('删除费用类型失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 页面加载时获取数据
onMounted(() => {
  fetchFeeTypeList()
  fetchBillList()
})
</script>

<style scoped>
.fee-container {
  padding: 0;
}

.search-card {
  margin-bottom: 16px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}

.table-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.amount-display {
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
}

.paid-text {
  color: #909399;
  font-size: 14px;
}
</style>
