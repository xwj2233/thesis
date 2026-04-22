<template>
  <div class="fee-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">{{ isOwner ? '我的账单中心' : '收费管理工作台' }}</div>
        <p class="page-heading__subtitle">
          {{ isOwner
            ? '集中查看应缴账单、支付状态和欠费风险，减少“只看列表”带来的信息割裂。'
            : '围绕账单生成、收费跟进、欠费统计和费用类型管理组织收费工作，提升财务数据的可读性和操作效率。' }}
        </p>
      </div>
      <div class="fee-page__heading-actions">
        <span class="status-pill status-pill--warning">未缴 {{ summary.unpaidCount }}</span>
        <el-button plain @click="refreshPageData">
          <el-icon><RefreshRight /></el-icon>
          刷新数据
        </el-button>
        <el-button v-if="!isOwner" type="warning" plain @click="handleFeeTypeManage">
          <el-icon><Setting /></el-icon>
          费用类型
        </el-button>
        <el-button v-if="!isOwner" type="primary" @click="handleGenerate">
          <el-icon><Plus /></el-icon>
          生成账单
        </el-button>
        <el-button v-if="!isOwner" type="success" plain @click="handleExport">
          <el-icon><Download /></el-icon>
          导出账单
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

    <section class="fee-page__workspace">
      <div class="fee-page__content">
        <article class="soft-card fee-page__search-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">账单筛选</div>
              <div class="soft-card__caption">按费用类型、月份和状态快速定位需要处理的账单</div>
            </div>
            <div class="fee-page__search-pills">
              <span class="status-pill status-pill--primary">当前记录 {{ total }}</span>
              <span v-if="selectedBill" class="status-pill status-pill--success">已选 {{ selectedBill.billNo }}</span>
            </div>
          </div>

          <el-form ref="queryFormRef" :model="queryParams" inline class="fee-page__search-form">
            <el-form-item v-if="!isOwner" label="房屋 ID" prop="houseId">
              <el-input v-model.number="queryParams.houseId" placeholder="房屋 ID" clearable style="width: 140px" />
            </el-form-item>
            <el-form-item label="费用类型" prop="feeTypeId">
              <el-select v-model="queryParams.feeTypeId" placeholder="全部类型" clearable style="width: 180px">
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
                placeholder="选择月份"
                format="YYYY-MM"
                value-format="YYYY-MM"
                style="width: 160px"
              />
            </el-form-item>
            <el-form-item label="缴费状态" prop="status">
              <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 160px">
                <el-option label="未缴" :value="0" />
                <el-option label="已缴" :value="1" />
                <el-option label="部分缴费" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleQuery">
                <el-icon><Search /></el-icon>
                查询
              </el-button>
              <el-button @click="resetQuery">
                <el-icon><RefreshRight /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </article>

        <article class="soft-card fee-page__table-card">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ isOwner ? '我的账单列表' : '费用账单池' }}</div>
              <div class="soft-card__caption">点击左侧账单可查看右侧支付详情、应收信息和费用说明</div>
            </div>
            <span class="status-pill" :class="listTone">{{ listStatusText }}</span>
          </div>

          <el-table
            v-loading="loading"
            :data="billList"
            stripe
            highlight-current-row
            style="width: 100%"
            @row-click="handleSelectRow"
            :row-class-name="getRowClassName"
          >
            <el-table-column label="账单编号" prop="billNo" min-width="150" />
            <el-table-column label="房屋" prop="houseName" min-width="150" show-overflow-tooltip />
            <el-table-column label="费用类型" prop="feeTypeName" width="130" align="center" />
            <el-table-column label="账单月份" prop="billMonth" width="110" align="center" />
            <el-table-column label="应缴金额" prop="amount" width="120" align="center">
              <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
            </el-table-column>
            <el-table-column label="实缴金额" prop="paidAmount" width="120" align="center">
              <template #default="{ row }">{{ formatAmount(row.paidAmount) }}</template>
            </el-table-column>
            <el-table-column label="状态" prop="status" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="支付方式" prop="payMethod" width="110" align="center">
              <template #default="{ row }">
                {{ getPayMethodName(row.payMethod) }}
              </template>
            </el-table-column>
            <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status !== 1"
                  type="primary"
                  link
                  @click.stop="handlePay(row)"
                >
                  缴费
                </el-button>
                <span v-else class="fee-page__paid-text">已缴清</span>
              </template>
            </el-table-column>
          </el-table>

          <div class="fee-page__pagination">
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
        </article>
      </div>

      <aside class="soft-card fee-page__detail-card" v-loading="detailLoading">
        <template v-if="selectedBill">
          <div class="soft-card__header">
            <div>
              <div class="soft-card__title">{{ selectedBill.feeTypeName || '费用账单' }}</div>
              <div class="soft-card__caption">{{ selectedBill.billNo }}</div>
            </div>
            <el-tag :type="getStatusTagType(selectedBill.status)">
              {{ getStatusText(selectedBill.status) }}
            </el-tag>
          </div>

          <div class="fee-page__detail-meta">
            <div>
              <span>房屋信息</span>
              <strong>{{ selectedBill.houseName || '-' }}</strong>
            </div>
            <div>
              <span>账单月份</span>
              <strong>{{ selectedBill.billMonth || '-' }}</strong>
            </div>
            <div>
              <span>应缴金额</span>
              <strong>{{ formatAmount(selectedBill.amount) }}</strong>
            </div>
            <div>
              <span>欠费金额</span>
              <strong>{{ formatAmount(currentOutstanding) }}</strong>
            </div>
          </div>

          <div class="fee-page__detail-section">
            <div class="fee-page__section-title">收缴进度</div>
            <div class="fee-page__progress-box">
              <div class="fee-page__progress-head">
                <span>缴费完成度</span>
                <strong>{{ currentCollectionRate }}</strong>
              </div>
              <el-progress :percentage="currentCollectionProgress" :stroke-width="12" color="#5e936c" />
            </div>
          </div>

          <div class="fee-page__detail-section">
            <div class="fee-page__section-title">账单说明</div>
            <div class="fee-page__detail-list">
              <div>
                <span>费用类型</span>
                <strong>{{ selectedBill.feeTypeName || '-' }}</strong>
              </div>
              <div>
                <span>使用量</span>
                <strong>{{ selectedBill.usageAmount ?? '-' }}</strong>
              </div>
              <div>
                <span>支付方式</span>
                <strong>{{ getPayMethodName(selectedBill.payMethod) }}</strong>
              </div>
              <div>
                <span>支付时间</span>
                <strong>{{ selectedBill.payTime || '未支付' }}</strong>
              </div>
            </div>
          </div>

          <div class="fee-page__detail-section">
            <div class="fee-page__section-title">风险提示</div>
            <p class="fee-page__detail-text">{{ billRiskText }}</p>
          </div>
        </template>

        <div v-else class="empty-panel">暂无可展示的账单详情，请先在左侧选择一条记录。</div>
      </aside>
    </section>

    <el-dialog
      v-model="generateDialogVisible"
      title="生成账单"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetGenerateForm"
    >
      <el-form ref="generateFormRef" :model="generateForm" :rules="generateFormRules" label-width="100px">
        <el-form-item label="房屋 ID" prop="houseId">
          <el-input v-model.number="generateForm.houseId" placeholder="请输入房屋 ID" />
        </el-form-item>
        <el-form-item label="用户 ID" prop="userId">
          <el-input v-model.number="generateForm.userId" placeholder="可选，不填默认取房屋业主" />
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
            placeholder="选择月份"
            format="YYYY-MM"
            value-format="YYYY-MM"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="使用量" prop="usageAmount">
          <el-input-number v-model="generateForm.usageAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="generateForm.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitGenerateForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="payDialogVisible"
      title="账单缴费"
      width="460px"
      :close-on-click-modal="false"
      @closed="resetPayForm"
    >
      <el-form ref="payFormRef" :model="payForm" :rules="payFormRules" label-width="100px">
        <el-form-item label="应缴金额">
          <span class="fee-page__amount-display">{{ formatAmount(currentBillAmount) }}</span>
        </el-form-item>
        <el-form-item label="实缴金额" prop="paidAmount">
          <el-input-number v-model="payForm.paidAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="支付方式" prop="payMethod">
          <el-select v-model="payForm.payMethod" placeholder="请选择支付方式" style="width: 100%">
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

    <el-dialog
      v-model="feeTypeDialogVisible"
      title="费用类型管理"
      width="760px"
      :close-on-click-modal="false"
    >
      <div class="fee-page__fee-type-toolbar">
        <span class="soft-card__caption">维护物业费、水电费、车位费等费用类型基础信息。</span>
        <el-button type="primary" @click="showAddFeeType = true">
          <el-icon><Plus /></el-icon>
          新增费用类型
        </el-button>
      </div>

      <el-table :data="feeTypeList" stripe border style="width: 100%">
        <el-table-column label="ID" prop="id" width="70" align="center" />
        <el-table-column label="类型名称" prop="typeName" width="140" align="center" />
        <el-table-column label="类型编码" prop="typeCode" width="120" align="center" />
        <el-table-column label="单价" prop="unitPrice" width="120" align="center">
          <template #default="{ row }">{{ formatAmount(row.unitPrice) }}</template>
        </el-table-column>
        <el-table-column label="单位" prop="unit" width="100" align="center" />
        <el-table-column label="描述" prop="description" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleDeleteFeeType(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="showAddFeeType" class="fee-page__fee-type-form-wrap">
        <el-form ref="feeTypeFormRef" :model="feeTypeForm" :rules="feeTypeFormRules" label-width="100px">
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Plus, RefreshRight, Search, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getFeeStats } from '@/api/statistics'
import {
  createFeeType,
  deleteFeeType,
  exportBills,
  generateFeeBill,
  getArrears,
  getFeeBillById,
  getFeeBillList,
  getFeeTypeList,
  payFeeBill
} from '@/api/fee'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

const billList = ref([])
const total = ref(0)
const loading = ref(false)
const detailLoading = ref(false)
const selectedBill = ref(null)
const feeTypeList = ref([])

const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  houseId: null,
  feeTypeId: null,
  billMonth: null,
  status: null
})

const summary = reactive({
  totalAmount: 0,
  paidAmount: 0,
  unpaidAmount: 0,
  totalCount: 0,
  paidCount: 0,
  unpaidCount: 0,
  arrearsCount: 0
})

const generateDialogVisible = ref(false)
const generateFormRef = ref(null)
const generateForm = reactive({
  houseId: null,
  userId: null,
  feeTypeId: null,
  billMonth: null,
  usageAmount: null,
  amount: null
})
const generateFormRules = {
  houseId: [{ required: true, message: '请输入房屋 ID', trigger: 'blur' }],
  feeTypeId: [{ required: true, message: '请选择费用类型', trigger: 'change' }],
  billMonth: [{ required: true, message: '请选择账单月份', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

const payDialogVisible = ref(false)
const payFormRef = ref(null)
const currentPayId = ref(null)
const currentBillAmount = ref(0)
const payForm = reactive({
  paidAmount: null,
  payMethod: null
})
const payFormRules = {
  paidAmount: [{ required: true, message: '请输入实缴金额', trigger: 'blur' }],
  payMethod: [{ required: true, message: '请选择支付方式', trigger: 'change' }]
}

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

const submitLoading = ref(false)

const summaryCards = computed(() => [
  {
    label: '账单总数',
    value: summary.totalCount,
    hint: isOwner.value ? '展示当前账号相关的全部账单记录' : '展示系统累计账单总量'
  },
  {
    label: '应收总额',
    value: formatAmount(summary.totalAmount),
    hint: '当前累计应收账单金额'
  },
  {
    label: '已缴金额',
    value: formatAmount(summary.paidAmount),
    hint: '已确认完成收缴的账单金额'
  },
  {
    label: '未缴金额',
    value: formatAmount(summary.unpaidAmount),
    hint: '仍需继续跟进的账单金额'
  },
  {
    label: '欠费账单',
    value: summary.unpaidCount,
    hint: `欠费统计口径共 ${summary.arrearsCount} 条记录`
  }
])

const listStatusText = computed(() => {
  if (queryParams.status === null || queryParams.status === '') {
    return isOwner.value ? '我的全部账单' : '全量账单'
  }
  return `当前筛选：${getStatusText(queryParams.status)}`
})

const listTone = computed(() => {
  const toneMap = {
    0: 'status-pill--danger',
    1: 'status-pill--success',
    2: 'status-pill--warning'
  }
  return toneMap[queryParams.status] || 'status-pill--primary'
})

const currentOutstanding = computed(() => {
  if (!selectedBill.value) return 0
  return Number(selectedBill.value.amount || 0) - Number(selectedBill.value.paidAmount || 0)
})

const currentCollectionProgress = computed(() => {
  if (!selectedBill.value) return 0
  const totalAmount = Number(selectedBill.value.amount || 0)
  if (!totalAmount) return 0
  return Math.min(100, Math.max(0, Number(((Number(selectedBill.value.paidAmount || 0) / totalAmount) * 100).toFixed(1))))
})

const currentCollectionRate = computed(() => `${currentCollectionProgress.value.toFixed(1)}%`)

const billRiskText = computed(() => {
  if (!selectedBill.value) return ''
  if (selectedBill.value.status === 1) {
    return '该账单已完成缴费，可作为收费完成样本归档。'
  }
  if (selectedBill.value.status === 2) {
    return `当前账单存在部分缴费，尚有 ${formatAmount(currentOutstanding.value)} 未完成收缴，建议继续提醒业主补齐。`
  }
  return `当前账单尚未缴费，剩余应收 ${formatAmount(currentOutstanding.value)}，建议纳入催缴或待办跟进清单。`
})

const ensureUserLoaded = async () => {
  if (!userStore.userInfo && userStore.token) {
    await userStore.fetchUserInfo()
  }
}

const formatAmount = (amount) => {
  return `￥${Number(amount || 0).toFixed(2)}`
}

const getStatusText = (status) => {
  const map = {
    0: '未缴',
    1: '已缴',
    2: '部分缴费'
  }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = {
    0: 'danger',
    1: 'success',
    2: 'warning'
  }
  return map[status] || 'info'
}

const getPayMethodName = (method) => {
  if (!method) return '-'
  return method
}

const getRowClassName = ({ row }) => (row.status !== 1 ? 'fee-row--pending' : '')

const fetchFeeTypeList = async () => {
  try {
    const res = await getFeeTypeList()
    feeTypeList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取费用类型列表失败')
  }
}

const fetchSummary = async () => {
  if (isOwner.value) {
    const userId = userStore.userInfo?.id
    if (!userId) return

    const allRes = await getFeeBillList({ pageNum: 1, pageSize: 200, userId })
    const records = allRes.data?.records || allRes.data?.list || []
    summary.totalCount = Number(allRes.data?.total || records.length || 0)
    summary.totalAmount = records.reduce((sum, item) => sum + Number(item.amount || 0), 0)
    summary.paidAmount = records.reduce((sum, item) => sum + Number(item.paidAmount || 0), 0)
    summary.unpaidAmount = summary.totalAmount - summary.paidAmount
    summary.paidCount = records.filter((item) => item.status === 1).length
    summary.unpaidCount = records.filter((item) => item.status !== 1).length
    summary.arrearsCount = summary.unpaidCount
    return
  }

  const [statsRes, arrearsRes] = await Promise.all([getFeeStats(), getArrears()])
  summary.totalAmount = Number(statsRes.data?.totalAmount || 0)
  summary.paidAmount = Number(statsRes.data?.paidAmount || 0)
  summary.unpaidAmount = Number(statsRes.data?.unpaidAmount || 0)
  summary.totalCount = Number(statsRes.data?.totalCount || 0)
  summary.paidCount = Number(statsRes.data?.paidCount || 0)
  summary.unpaidCount = Number(statsRes.data?.unpaidCount || 0)
  summary.arrearsCount = Number(arrearsRes.data?.totalCount || 0)
}

const fetchBillList = async () => {
  loading.value = true
  try {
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
    if (queryParams.billMonth) {
      params.billMonth = queryParams.billMonth
    }
    if (queryParams.status !== null && queryParams.status !== '') {
      params.status = queryParams.status
    }
    if (isOwner.value && userStore.userInfo?.id) {
      params.userId = userStore.userInfo.id
    }

    const res = await getFeeBillList(params)
    billList.value = res.data?.records || res.data?.list || []
    total.value = Number(res.data?.total || 0)
    await syncSelectedBill()
  } catch (error) {
    ElMessage.error('获取账单列表失败')
  } finally {
    loading.value = false
  }
}

const fetchBillDetail = async (row) => {
  if (!row?.id) {
    selectedBill.value = null
    return
  }
  detailLoading.value = true
  try {
    const res = await getFeeBillById(row.id)
    selectedBill.value = {
      ...row,
      ...(res.data || {}),
      houseName: row.houseName,
      feeTypeName: row.feeTypeName
    }
  } catch (error) {
    selectedBill.value = { ...row }
  } finally {
    detailLoading.value = false
  }
}

const syncSelectedBill = async () => {
  if (!billList.value.length) {
    selectedBill.value = null
    return
  }
  const currentId = selectedBill.value?.id
  const target = billList.value.find((item) => item.id === currentId) || billList.value[0]
  await fetchBillDetail(target)
}

const refreshPageData = async () => {
  await ensureUserLoaded()
  await Promise.all([fetchFeeTypeList(), fetchSummary(), fetchBillList()])
}

const handleQuery = () => {
  queryParams.pageNum = 1
  refreshPageData()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.houseId = null
  queryParams.feeTypeId = null
  queryParams.billMonth = null
  queryParams.status = null
  refreshPageData()
}

const handleSizeChange = (value) => {
  queryParams.pageSize = value
  queryParams.pageNum = 1
  fetchBillList()
}

const handleCurrentChange = (value) => {
  queryParams.pageNum = value
  fetchBillList()
}

const handleSelectRow = (row) => {
  fetchBillDetail(row)
}

const handleGenerate = () => {
  generateDialogVisible.value = true
}

const resetGenerateForm = () => {
  generateForm.houseId = null
  generateForm.userId = null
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
    const payload = {
      houseId: generateForm.houseId,
      userId: generateForm.userId,
      feeTypeId: generateForm.feeTypeId,
      billMonth: generateForm.billMonth,
      usageAmount: generateForm.usageAmount,
      amount: generateForm.amount
    }
    await generateFeeBill(payload)
    ElMessage.success('生成账单成功')
    generateDialogVisible.value = false
    await refreshPageData()
  } catch (error) {
    ElMessage.error('生成账单失败')
  } finally {
    submitLoading.value = false
  }
}

const handlePay = (row) => {
  currentPayId.value = row.id
  currentBillAmount.value = Number(row.amount || 0)
  payForm.paidAmount = Number(row.amount || 0) - Number(row.paidAmount || 0)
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
    await refreshPageData()
  } catch (error) {
    ElMessage.error('缴费失败')
  } finally {
    submitLoading.value = false
  }
}

const handleExport = async () => {
  try {
    const params = {}
    if (queryParams.houseId !== null && queryParams.houseId !== '') params.houseId = queryParams.houseId
    if (queryParams.feeTypeId !== null && queryParams.feeTypeId !== '') params.feeTypeId = queryParams.feeTypeId
    if (queryParams.billMonth) params.billMonth = queryParams.billMonth
    if (queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status

    const res = await exportBills(params)
    const blob = new Blob([res], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `费用账单_${Date.now()}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出账单失败')
  }
}

const handleFeeTypeManage = () => {
  feeTypeDialogVisible.value = true
  showAddFeeType.value = false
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
    await fetchFeeTypeList()
  } catch (error) {
    ElMessage.error('新增费用类型失败')
  }
}

const handleDeleteFeeType = (row) => {
  ElMessageBox.confirm(`确认删除费用类型「${row.typeName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteFeeType(row.id)
        ElMessage.success('删除成功')
        await fetchFeeTypeList()
      } catch (error) {
        ElMessage.error('删除费用类型失败')
      }
    })
    .catch(() => {})
}

onMounted(async () => {
  await refreshPageData()
})
</script>

<style scoped>
.fee-page {
  gap: 22px;
}

.fee-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.fee-page__workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.8fr) minmax(320px, 0.92fr);
  gap: 18px;
  align-items: start;
}

.fee-page__content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.fee-page__search-card,
.fee-page__table-card,
.fee-page__detail-card {
  padding: 22px;
}

.fee-page__search-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.fee-page__search-form {
  margin-top: 4px;
}

.fee-page__table-card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.fee-page__table-card :deep(.fee-row--pending) {
  --el-table-tr-bg-color: rgba(184, 92, 97, 0.06);
}

.fee-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.fee-page__detail-card {
  position: sticky;
  top: 24px;
}

.fee-page__detail-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.fee-page__detail-meta div,
.fee-page__detail-list div {
  padding: 14px 16px;
  border-radius: 14px;
  background: var(--surface-muted);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.fee-page__detail-meta span,
.fee-page__detail-list span {
  font-size: 12px;
  color: var(--ink-500);
}

.fee-page__detail-meta strong,
.fee-page__detail-list strong {
  font-size: 16px;
  color: var(--ink-900);
}

.fee-page__detail-section + .fee-page__detail-section {
  margin-top: 18px;
}

.fee-page__section-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink-900);
}

.fee-page__progress-box {
  padding: 16px 18px;
  border-radius: 16px;
  background: linear-gradient(180deg, rgba(246, 249, 251, 0.9), rgba(240, 244, 248, 0.92));
}

.fee-page__progress-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
  font-size: 14px;
  color: var(--ink-700);
}

.fee-page__progress-head strong {
  font-size: 18px;
  color: var(--ink-900);
}

.fee-page__detail-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.fee-page__detail-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--ink-600);
}

.fee-page__paid-text {
  color: var(--ink-500);
  font-size: 13px;
}

.fee-page__amount-display {
  font-size: 18px;
  font-weight: 700;
  color: var(--danger-500);
}

.fee-page__fee-type-toolbar {
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.fee-page__fee-type-form-wrap {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid rgba(221, 230, 238, 0.92);
}

@media (max-width: 1200px) {
  .fee-page__workspace {
    grid-template-columns: 1fr;
  }

  .fee-page__detail-card {
    position: static;
  }
}

@media (max-width: 768px) {
  .fee-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .fee-page__detail-meta,
  .fee-page__detail-list {
    grid-template-columns: 1fr;
  }

  .fee-page__pagination {
    justify-content: center;
  }

  .fee-page__fee-type-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
