<template>
  <div class="parking-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">车位资产管理</div>
        <p class="page-heading__subtitle">
          统一维护车位区域、类型、出租出售状态和业主占用信息，为车位利用率统计和收费管理提供支撑。
        </p>
      </div>
      <div class="parking-page__heading-actions">
        <span class="status-pill status-pill--primary">当前车位 {{ total }}</span>
        <el-button plain @click="fetchParkingList">
          <el-icon><RefreshRight /></el-icon>
          刷新
        </el-button>
        <el-button v-if="!isOwner" type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增车位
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

    <article class="soft-card parking-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">车位筛选</div>
          <div class="soft-card__caption">按区域、类型和状态筛选车位资产记录</div>
        </div>
      </div>

      <el-form :model="queryParams" inline class="parking-page__search-form">
        <el-form-item label="区域">
          <el-input v-model="queryParams.area" placeholder="请输入区域" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.type" placeholder="请选择类型" clearable style="width: 150px">
            <el-option label="地面" :value="1" />
            <el-option label="地下" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="空闲" :value="0" />
            <el-option label="已出租" :value="1" />
            <el-option label="已出售" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshRight /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </article>

    <article class="soft-card parking-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">车位列表</div>
          <div class="soft-card__caption">维护车位归属、出租出售状态和车牌绑定信息</div>
        </div>
      </div>

      <el-table v-loading="loading" :data="parkingList" stripe style="width: 100%">
        <el-table-column prop="parkingNo" label="车位编号" min-width="120" align="center" />
        <el-table-column prop="area" label="区域" min-width="120" align="center" />
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="业主姓名" min-width="120" align="center">
          <template #default="{ row }">
            {{ row.ownerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="carNumber" label="车牌号" min-width="120" align="center">
          <template #default="{ row }">
            {{ row.carNumber || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="rentPrice" label="月租金" width="110" align="center">
          <template #default="{ row }">
            {{ row.rentPrice ? `￥${row.rentPrice}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" align="center">
          <template #default="{ row }">{{ row.startDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="120" align="center">
          <template #default="{ row }">{{ row.endDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="320" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!isOwner" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0 && !isOwner" type="success" link @click="handleRent(row)">出租</el-button>
            <el-button v-if="row.status === 0 && !isOwner" type="warning" link @click="handleSell(row)">出售</el-button>
            <el-button v-if="(row.status === 1 || row.status === 2) && !isOwner" type="info" link @click="handleReturn(row)">
              退回
            </el-button>
            <el-button v-if="!isOwner" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="parking-page__pagination">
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

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="车位编号" prop="parkingNo">
          <el-input v-model="formData.parkingNo" placeholder="请输入车位编号" />
        </el-form-item>
        <el-form-item label="区域" prop="area">
          <el-input v-model="formData.area" placeholder="请输入区域" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="地面" :value="1" />
            <el-option label="地下" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="售价" prop="price">
          <el-input-number v-model="formData.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="月租金" prop="rentPrice">
          <el-input-number v-model="formData.rentPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="rentDialogVisible"
      title="出租车位"
      width="520px"
      :close-on-click-modal="false"
      @closed="handleRentDialogClosed"
    >
      <el-form ref="rentFormRef" :model="rentFormData" :rules="rentFormRules" label-width="100px">
        <el-form-item label="车位信息">
          <span>{{ currentParking.parkingNo }} - {{ currentParking.area }}</span>
        </el-form-item>
        <el-form-item label="业主 ID" prop="ownerId">
          <el-input v-model.number="rentFormData.ownerId" placeholder="请输入业主 ID" />
        </el-form-item>
        <el-form-item label="车牌号" prop="carNumber">
          <el-input v-model="rentFormData.carNumber" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="rentFormData.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="rentFormData.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="rentLoading" @click="handleRentSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="sellDialogVisible"
      title="出售车位"
      width="480px"
      :close-on-click-modal="false"
      @closed="handleSellDialogClosed"
    >
      <el-form ref="sellFormRef" :model="sellFormData" :rules="sellFormRules" label-width="100px">
        <el-form-item label="车位信息">
          <span>{{ currentParking.parkingNo }} - {{ currentParking.area }}</span>
        </el-form-item>
        <el-form-item label="业主 ID" prop="ownerId">
          <el-input v-model.number="sellFormData.ownerId" placeholder="请输入业主 ID" />
        </el-form-item>
        <el-form-item label="车牌号" prop="carNumber">
          <el-input v-model="sellFormData.carNumber" placeholder="请输入车牌号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sellDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="sellLoading" @click="handleSellSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { createParking, deleteParking, getParkingList, rentParking, returnParking, sellParking, updateParking } from '@/api/parking'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  area: '',
  type: '',
  status: ''
})

const parkingList = ref([])
const total = ref(0)
const loading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const formData = reactive({
  parkingNo: '',
  area: '',
  type: 1,
  price: 0,
  rentPrice: 0
})

const formRules = {
  parkingNo: [
    { required: true, message: '请输入车位编号', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  area: [{ required: true, message: '请输入区域', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  rentPrice: [{ required: true, message: '请输入月租金', trigger: 'change' }]
}

const rentDialogVisible = ref(false)
const rentFormRef = ref(null)
const rentLoading = ref(false)
const currentParking = reactive({
  id: null,
  parkingNo: '',
  area: ''
})

const rentFormData = reactive({
  ownerId: '',
  carNumber: '',
  startDate: '',
  endDate: ''
})

const rentFormRules = {
  ownerId: [{ required: true, message: '请输入业主 ID', trigger: 'blur' }],
  carNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

const sellDialogVisible = ref(false)
const sellFormRef = ref(null)
const sellLoading = ref(false)
const sellFormData = reactive({
  ownerId: '',
  carNumber: ''
})

const sellFormRules = {
  ownerId: [{ required: true, message: '请输入业主 ID', trigger: 'blur' }],
  carNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }]
}

const summaryCards = computed(() => {
  const freeCount = parkingList.value.filter((item) => item.status === 0).length
  const rentCount = parkingList.value.filter((item) => item.status === 1).length
  const soldCount = parkingList.value.filter((item) => item.status === 2).length
  const undergroundCount = parkingList.value.filter((item) => item.type === 2).length
  return [
    { label: '车位总数', value: total.value, hint: '当前系统中维护的车位总量' },
    { label: '空闲车位', value: freeCount, hint: '当前页中仍可分配的空闲车位' },
    { label: '已出租', value: rentCount, hint: '当前页中处于出租状态的车位' },
    { label: '已出售', value: soldCount, hint: '当前页中处于出售状态的车位' },
    { label: '地下车位', value: undergroundCount, hint: '当前页中地下车位数量' }
  ]
})

const getTypeTagType = (type) => {
  const typeMap = { 1: '', 2: 'primary' }
  return typeMap[type] || ''
}

const getTypeText = (type) => {
  const typeMap = { 1: '地面', 2: '地下' }
  return typeMap[type] || '未知'
}

const getStatusTagType = (status) => {
  const statusMap = { 0: 'success', 1: 'warning', 2: 'danger' }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = { 0: '空闲', 1: '已出租', 2: '已出售' }
  return statusMap[status] || '未知'
}

const fetchParkingList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.area === '') delete params.area
    if (params.type === '') delete params.type
    if (params.status === '') delete params.status

    const res = await getParkingList(params)
    parkingList.value = res.data?.records || res.data?.list || []
    total.value = Number(res.data?.total || 0)
  } catch (error) {
    ElMessage.error('获取车位列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  fetchParkingList()
}

const handleReset = () => {
  queryParams.area = ''
  queryParams.type = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchParkingList()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  fetchParkingList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  fetchParkingList()
}

const resetForm = () => {
  formData.parkingNo = ''
  formData.area = ''
  formData.type = 1
  formData.price = 0
  formData.rentPrice = 0
}

const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增车位'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  dialogTitle.value = '编辑车位'
  formData.parkingNo = row.parkingNo
  formData.area = row.area
  formData.type = row.type
  formData.price = row.price
  formData.rentPrice = row.rentPrice
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除车位“${row.parkingNo}”吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteParking(row.id)
        ElMessage.success('删除成功')
        fetchParkingList()
      } catch (error) {
        ElMessage.error('删除车位失败')
      }
    })
    .catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const submitData = {
        parkingNo: formData.parkingNo,
        area: formData.area,
        type: formData.type,
        price: formData.price,
        rentPrice: formData.rentPrice
      }

      if (isEdit.value) {
        await updateParking(editId.value, submitData)
        ElMessage.success('编辑成功')
      } else {
        await createParking(submitData)
        ElMessage.success('新增成功')
      }

      dialogVisible.value = false
      fetchParkingList()
    } catch (error) {
      ElMessage.error('保存车位失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDialogClosed = () => {
  formRef.value?.resetFields()
  resetForm()
}

const handleRent = (row) => {
  currentParking.id = row.id
  currentParking.parkingNo = row.parkingNo
  currentParking.area = row.area
  rentFormData.ownerId = ''
  rentFormData.carNumber = ''
  rentFormData.startDate = ''
  rentFormData.endDate = ''
  rentDialogVisible.value = true
}

const handleRentSubmit = async () => {
  if (!rentFormRef.value) return
  await rentFormRef.value.validate(async (valid) => {
    if (!valid) return
    rentLoading.value = true
    try {
      await rentParking(currentParking.id, {
        ownerId: rentFormData.ownerId,
        carNumber: rentFormData.carNumber,
        startDate: rentFormData.startDate,
        endDate: rentFormData.endDate
      })
      ElMessage.success('出租成功')
      rentDialogVisible.value = false
      fetchParkingList()
    } catch (error) {
      ElMessage.error('出租车位失败')
    } finally {
      rentLoading.value = false
    }
  })
}

const handleRentDialogClosed = () => {
  rentFormRef.value?.resetFields()
  rentFormData.ownerId = ''
  rentFormData.carNumber = ''
  rentFormData.startDate = ''
  rentFormData.endDate = ''
}

const handleSell = (row) => {
  currentParking.id = row.id
  currentParking.parkingNo = row.parkingNo
  currentParking.area = row.area
  sellFormData.ownerId = ''
  sellFormData.carNumber = ''
  sellDialogVisible.value = true
}

const handleSellSubmit = async () => {
  if (!sellFormRef.value) return
  await sellFormRef.value.validate(async (valid) => {
    if (!valid) return
    sellLoading.value = true
    try {
      await sellParking(currentParking.id, {
        ownerId: sellFormData.ownerId,
        carNumber: sellFormData.carNumber
      })
      ElMessage.success('出售成功')
      sellDialogVisible.value = false
      fetchParkingList()
    } catch (error) {
      ElMessage.error('出售车位失败')
    } finally {
      sellLoading.value = false
    }
  })
}

const handleSellDialogClosed = () => {
  sellFormRef.value?.resetFields()
  sellFormData.ownerId = ''
  sellFormData.carNumber = ''
}

const handleReturn = (row) => {
  ElMessageBox.confirm(`确定要退回车位“${row.parkingNo}”吗？`, '退回确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  })
    .then(async () => {
      try {
        await returnParking(row.id)
        ElMessage.success('退回成功')
        fetchParkingList()
      } catch (error) {
        ElMessage.error('退回车位失败')
      }
    })
    .catch(() => {})
}

onMounted(() => {
  fetchParkingList()
})
</script>

<style scoped>
.parking-page {
  gap: 22px;
}

.parking-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.parking-page__card {
  padding: 22px;
}

.parking-page__search-form {
  margin-top: 4px;
}

.parking-page__card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.parking-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

@media (max-width: 768px) {
  .parking-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .parking-page__pagination {
    justify-content: center;
  }
}
</style>
