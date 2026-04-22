<template>
  <div class="house-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">房屋台账管理</div>
        <p class="page-heading__subtitle">
          维护房屋归属、入住状态和业主绑定信息，作为收费、访客和统计模块的核心基础数据。
        </p>
      </div>
      <div class="house-page__heading-actions">
        <span class="status-pill status-pill--primary">当前房屋 {{ total }}</span>
        <el-button plain @click="fetchHouseList">
          <el-icon><RefreshRight /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增房屋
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

    <article class="soft-card house-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">房屋筛选</div>
          <div class="soft-card__caption">按楼栋、状态和业主姓名筛选房屋台账记录</div>
        </div>
      </div>

      <el-form :model="queryParams" inline class="house-page__search-form">
        <el-form-item label="所属楼栋">
          <el-select v-model="queryParams.buildingId" placeholder="请选择楼栋" clearable style="width: 180px">
            <el-option
              v-for="item in buildingOptions"
              :key="item.id"
              :label="item.buildingName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房屋状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 160px">
            <el-option label="空置" :value="0" />
            <el-option label="已入住" :value="1" />
            <el-option label="已出租" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="业主姓名">
          <el-input v-model="queryParams.ownerName" placeholder="请输入业主姓名" clearable @keyup.enter="handleQuery" />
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

    <article class="soft-card house-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">房屋列表</div>
          <div class="soft-card__caption">统一查看房屋所在楼栋、业主信息和入住状态</div>
        </div>
      </div>

      <el-table v-loading="loading" :data="houseList" stripe style="width: 100%">
        <el-table-column prop="buildingName" label="所属楼栋" min-width="140" />
        <el-table-column prop="roomNumber" label="房间号" min-width="110" align="center" />
        <el-table-column prop="area" label="面积(㎡)" width="110" align="center" />
        <el-table-column prop="ownerName" label="业主姓名" min-width="120" align="center">
          <template #default="{ row }">
            {{ row.ownerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="ownerPhone" label="业主电话" min-width="130" align="center">
          <template #default="{ row }">
            {{ row.ownerPhone || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleBindOwner(row)">绑定业主</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="house-page__pagination">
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
      width="540px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="所属楼栋" prop="buildingId">
          <el-select v-model="formData.buildingId" placeholder="请选择楼栋" style="width: 100%">
            <el-option
              v-for="item in buildingOptions"
              :key="item.id"
              :label="item.buildingName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="单元号" prop="unitNumber">
          <el-input v-model="formData.unitNumber" placeholder="请输入单元号" />
        </el-form-item>
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="formData.roomNumber" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="formData.floor" :min="1" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="面积(㎡)" prop="area">
          <el-input-number v-model="formData.area" :min="1" :max="10000" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="户型" prop="houseType">
          <el-input v-model="formData.houseType" placeholder="请输入户型，如：两室一厅" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="空置" :value="0" />
            <el-option label="已入住" :value="1" />
            <el-option label="已出租" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="bindDialogVisible"
      title="绑定业主"
      width="460px"
      :close-on-click-modal="false"
      @closed="handleBindDialogClosed"
    >
      <el-form ref="bindFormRef" :model="bindFormData" :rules="bindFormRules" label-width="100px">
        <el-form-item label="房屋信息">
          <span>{{ currentHouse.buildingName }} - {{ currentHouse.roomNumber }}</span>
        </el-form-item>
        <el-form-item label="业主 ID" prop="ownerId">
          <el-input v-model.number="bindFormData.ownerId" placeholder="请输入业主 ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="bindLoading" @click="handleBindSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import { bindOwner, createHouse, deleteHouse, getAllBuildings, getHouseList, updateHouse } from '@/api/house'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  buildingId: '',
  status: '',
  ownerName: ''
})

const houseList = ref([])
const total = ref(0)
const loading = ref(false)
const buildingOptions = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const formData = reactive({
  buildingId: '',
  unitNumber: '',
  roomNumber: '',
  floor: 1,
  area: 100,
  houseType: '',
  status: 0
})

const formRules = {
  buildingId: [{ required: true, message: '请选择所属楼栋', trigger: 'change' }],
  unitNumber: [{ required: true, message: '请输入单元号', trigger: 'blur' }],
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'change' }],
  area: [{ required: true, message: '请输入面积', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const bindDialogVisible = ref(false)
const bindFormRef = ref(null)
const bindLoading = ref(false)
const currentHouse = reactive({
  id: null,
  buildingName: '',
  roomNumber: ''
})

const bindFormData = reactive({
  ownerId: ''
})

const bindFormRules = {
  ownerId: [{ required: true, message: '请输入业主 ID', trigger: 'blur' }]
}

const summaryCards = computed(() => {
  const occupied = houseList.value.filter((item) => item.status === 1).length
  const rented = houseList.value.filter((item) => item.status === 2).length
  const empty = houseList.value.filter((item) => item.status === 0).length
  return [
    { label: '房屋总数', value: total.value, hint: '当前系统中可管理的房屋记录数' },
    { label: '已入住', value: occupied, hint: '当前页中处于入住状态的房屋' },
    { label: '已出租', value: rented, hint: '当前页中处于出租状态的房屋' },
    { label: '空置房屋', value: empty, hint: '当前页中尚未入住的房屋' }
  ]
})

const getStatusType = (status) => {
  const statusMap = { 0: 'info', 1: 'success', 2: 'warning' }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = { 0: '空置', 1: '已入住', 2: '已出租' }
  return statusMap[status] || '未知'
}

const fetchBuildingOptions = async () => {
  try {
    const res = await getAllBuildings()
    buildingOptions.value = res.data || []
  } catch (error) {
    ElMessage.error('获取楼栋列表失败')
  }
}

const fetchHouseList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.buildingId === '') delete params.buildingId
    if (params.status === '') delete params.status
    if (params.ownerName === '') delete params.ownerName

    const res = await getHouseList(params)
    const records = res.data?.records || res.data?.list || []
    const buildingMap = {}
    buildingOptions.value.forEach((item) => {
      buildingMap[item.id] = item.buildingName
    })
    records.forEach((item) => {
      item.buildingName = buildingMap[item.buildingId] || ''
    })
    houseList.value = records
    total.value = Number(res.data?.total || 0)
  } catch (error) {
    ElMessage.error('获取房屋列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  fetchHouseList()
}

const handleReset = () => {
  queryParams.buildingId = ''
  queryParams.status = ''
  queryParams.ownerName = ''
  queryParams.pageNum = 1
  fetchHouseList()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  fetchHouseList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  fetchHouseList()
}

const resetForm = () => {
  formData.buildingId = ''
  formData.unitNumber = ''
  formData.roomNumber = ''
  formData.floor = 1
  formData.area = 100
  formData.houseType = ''
  formData.status = 0
}

const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增房屋'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  dialogTitle.value = '编辑房屋'
  formData.buildingId = row.buildingId
  formData.unitNumber = row.unitNumber
  formData.roomNumber = row.roomNumber
  formData.floor = row.floor
  formData.area = row.area
  formData.houseType = row.houseType
  formData.status = row.status
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除房屋“${row.roomNumber}”吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteHouse(row.id)
        ElMessage.success('删除成功')
        fetchHouseList()
      } catch (error) {
        ElMessage.error('删除房屋失败')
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
      const payload = {
        buildingId: formData.buildingId,
        unitNumber: formData.unitNumber,
        roomNumber: formData.roomNumber,
        floor: formData.floor,
        area: formData.area,
        houseType: formData.houseType,
        status: formData.status
      }
      if (isEdit.value) {
        await updateHouse(editId.value, payload)
        ElMessage.success('编辑成功')
      } else {
        await createHouse(payload)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      fetchHouseList()
    } catch (error) {
      ElMessage.error('保存房屋失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDialogClosed = () => {
  formRef.value?.resetFields()
  resetForm()
}

const handleBindOwner = (row) => {
  currentHouse.id = row.id
  currentHouse.buildingName = row.buildingName
  currentHouse.roomNumber = row.roomNumber
  bindFormData.ownerId = ''
  bindDialogVisible.value = true
}

const handleBindSubmit = async () => {
  if (!bindFormRef.value) return
  await bindFormRef.value.validate(async (valid) => {
    if (!valid) return
    bindLoading.value = true
    try {
      await bindOwner(currentHouse.id, { ownerId: bindFormData.ownerId })
      ElMessage.success('绑定成功')
      bindDialogVisible.value = false
      fetchHouseList()
    } catch (error) {
      ElMessage.error('绑定业主失败')
    } finally {
      bindLoading.value = false
    }
  })
}

const handleBindDialogClosed = () => {
  bindFormRef.value?.resetFields()
  bindFormData.ownerId = ''
}

onMounted(async () => {
  await fetchBuildingOptions()
  await fetchHouseList()
})
</script>

<style scoped>
.house-page {
  gap: 22px;
}

.house-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.house-page__card {
  padding: 22px;
}

.house-page__search-form {
  margin-top: 4px;
}

.house-page__card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.house-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

@media (max-width: 768px) {
  .house-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .house-page__pagination {
    justify-content: center;
  }
}
</style>
