<template>
  <div class="building-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">楼栋资料管理</div>
        <p class="page-heading__subtitle">
          统一维护楼栋名称、编码、层数和单元数，作为房屋、用户和统计模块的基础资料来源。
        </p>
      </div>
      <div class="building-page__heading-actions">
        <span class="status-pill status-pill--primary">当前楼栋 {{ total }}</span>
        <el-button plain @click="fetchBuildingList">
          <el-icon><RefreshRight /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增楼栋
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

    <article class="soft-card building-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">楼栋筛选</div>
          <div class="soft-card__caption">按楼栋名称检索基础资料记录</div>
        </div>
      </div>

      <el-form :model="queryParams" inline class="building-page__search-form">
        <el-form-item label="楼栋名称">
          <el-input v-model="queryParams.buildingName" placeholder="请输入楼栋名称" clearable @keyup.enter="handleQuery" />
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

    <article class="soft-card building-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">楼栋列表</div>
          <div class="soft-card__caption">维护楼栋信息，用于后续房屋和统计模块联动</div>
        </div>
      </div>

      <el-table v-loading="loading" :data="buildingList" stripe style="width: 100%">
        <el-table-column prop="buildingName" label="楼栋名称" min-width="150" />
        <el-table-column prop="buildingCode" label="楼栋编码" min-width="120" align="center" />
        <el-table-column prop="totalFloors" label="总楼层" width="110" align="center" />
        <el-table-column prop="totalUnits" label="总单元数" width="110" align="center" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="building-page__pagination">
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
        <el-form-item label="楼栋名称" prop="buildingName">
          <el-input v-model="formData.buildingName" placeholder="请输入楼栋名称" />
        </el-form-item>
        <el-form-item label="楼栋编码" prop="buildingCode">
          <el-input v-model="formData.buildingCode" placeholder="请输入楼栋编码" />
        </el-form-item>
        <el-form-item label="总楼层" prop="totalFloors">
          <el-input-number v-model="formData.totalFloors" :min="1" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总单元数" prop="totalUnits">
          <el-input-number v-model="formData.totalUnits" :min="1" :max="50" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入楼栋描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, RefreshRight, Search } from '@element-plus/icons-vue'
import { createBuilding, deleteBuilding, getBuildingList, updateBuilding } from '@/api/house'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  buildingName: ''
})

const buildingList = ref([])
const total = ref(0)
const loading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const formData = reactive({
  buildingName: '',
  buildingCode: '',
  totalFloors: 1,
  totalUnits: 1,
  description: ''
})

const formRules = {
  buildingName: [
    { required: true, message: '请输入楼栋名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  buildingCode: [
    { required: true, message: '请输入楼栋编码', trigger: 'blur' },
    { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
  ],
  totalFloors: [{ required: true, message: '请输入总楼层', trigger: 'change' }],
  totalUnits: [{ required: true, message: '请输入总单元数', trigger: 'change' }]
}

const summaryCards = computed(() => {
  const floors = buildingList.value.reduce((sum, item) => sum + Number(item.totalFloors || 0), 0)
  const units = buildingList.value.reduce((sum, item) => sum + Number(item.totalUnits || 0), 0)
  return [
    { label: '楼栋总数', value: total.value, hint: '当前系统已录入的楼栋数量' },
    { label: '累计楼层', value: floors, hint: '当前页楼栋记录的总楼层数' },
    { label: '累计单元', value: units, hint: '当前页楼栋记录的总单元数量' }
  ]
})

const fetchBuildingList = async () => {
  loading.value = true
  try {
    const res = await getBuildingList(queryParams)
    buildingList.value = res.data?.records || res.data?.list || []
    total.value = Number(res.data?.total || 0)
  } catch (error) {
    ElMessage.error('获取楼栋列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  fetchBuildingList()
}

const handleReset = () => {
  queryParams.buildingName = ''
  queryParams.pageNum = 1
  fetchBuildingList()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  fetchBuildingList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  fetchBuildingList()
}

const resetForm = () => {
  formData.buildingName = ''
  formData.buildingCode = ''
  formData.totalFloors = 1
  formData.totalUnits = 1
  formData.description = ''
}

const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增楼栋'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  dialogTitle.value = '编辑楼栋'
  formData.buildingName = row.buildingName
  formData.buildingCode = row.buildingCode
  formData.totalFloors = row.totalFloors
  formData.totalUnits = row.totalUnits
  formData.description = row.description || ''
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除楼栋“${row.buildingName}”吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteBuilding(row.id)
        ElMessage.success('删除成功')
        fetchBuildingList()
      } catch (error) {
        ElMessage.error('删除楼栋失败')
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
        buildingName: formData.buildingName,
        buildingCode: formData.buildingCode,
        totalFloors: formData.totalFloors,
        totalUnits: formData.totalUnits,
        description: formData.description
      }
      if (isEdit.value) {
        await updateBuilding(editId.value, payload)
        ElMessage.success('编辑成功')
      } else {
        await createBuilding(payload)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      fetchBuildingList()
    } catch (error) {
      ElMessage.error('保存楼栋失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDialogClosed = () => {
  formRef.value?.resetFields()
  resetForm()
}

onMounted(() => {
  fetchBuildingList()
})
</script>

<style scoped>
.building-page {
  gap: 22px;
}

.building-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.building-page__card {
  padding: 22px;
}

.building-page__search-form {
  margin-top: 4px;
}

.building-page__card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.building-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

@media (max-width: 768px) {
  .building-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .building-page__pagination {
    justify-content: center;
  }
}
</style>
