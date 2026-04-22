<template>
  <div class="user-page page-shell">
    <section class="page-heading">
      <div>
        <div class="page-heading__title">用户资料管理</div>
        <p class="page-heading__subtitle">
          统一维护管理员、物业人员和业主的账号资料，并结合楼栋归属展示用户结构。
        </p>
      </div>
      <div class="user-page__heading-actions">
        <span class="status-pill status-pill--primary">当前用户 {{ pagination.total }}</span>
        <el-button plain @click="fetchData">
          <el-icon><RefreshRight /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增用户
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

    <article class="soft-card user-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">用户筛选</div>
          <div class="soft-card__caption">按用户名、手机号、状态和楼栋过滤用户记录</div>
        </div>
      </div>

      <el-form :model="searchForm" inline class="user-page__search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="楼栋">
          <el-select v-model="searchForm.buildingId" placeholder="请选择楼栋" clearable style="width: 180px">
            <el-option
              v-for="item in buildingList"
              :key="item.id"
              :label="item.buildingName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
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

    <article class="soft-card user-page__card">
      <div class="soft-card__header">
        <div>
          <div class="soft-card__title">用户列表</div>
          <div class="soft-card__caption">展示角色、状态和楼栋归属，便于用户资料集中维护</div>
        </div>
      </div>

      <el-table v-loading="loading" :data="tableData" stripe style="width: 100%">
        <el-table-column prop="username" label="用户名" min-width="130" />
        <el-table-column label="所属楼栋" min-width="120">
          <template #default="{ row }">
            <span>{{ getBuildingName(row.id) || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="真实姓名" min-width="120" />
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="roleId" label="角色" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.roleId)">{{ getRoleName(row.roleId) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="user-page__pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </article>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增用户' : '编辑用户'"
      width="560px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form ref="userFormRef" :model="userForm" :rules="userFormRules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item v-if="dialogType === 'add'" label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="userForm.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="userForm.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" :value="1" />
            <el-option label="物业人员" :value="2" />
            <el-option label="业主" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
import { getAllBuildings, getHouseList } from '@/api/house'
import { createUser, deleteUser, getUserList, updateUser } from '@/api/user'

const searchForm = reactive({
  username: '',
  phone: '',
  status: null,
  buildingId: null
})

const buildingList = ref([])
const userBuildingMap = ref({})
const tableData = ref([])
const loading = ref(false)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const dialogVisible = ref(false)
const dialogType = ref('add')
const userFormRef = ref(null)
const submitLoading = ref(false)

const userForm = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  gender: 1,
  roleId: 3,
  status: 1
})

const userFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度应为 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应为 6 到 20 个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const summaryCards = computed(() => {
  const adminCount = tableData.value.filter((item) => item.roleId === 1).length
  const staffCount = tableData.value.filter((item) => item.roleId === 2).length
  const ownerCount = tableData.value.filter((item) => item.roleId === 3).length
  const activeCount = tableData.value.filter((item) => item.status === 1).length
  return [
    { label: '用户总数', value: pagination.total, hint: '系统当前可维护的用户总量' },
    { label: '管理员', value: adminCount, hint: '当前页中的管理员数量' },
    { label: '物业人员', value: staffCount, hint: '当前页中的物业人员数量' },
    { label: '业主', value: ownerCount, hint: '当前页中的业主数量' },
    { label: '正常账号', value: activeCount, hint: '当前页中状态正常的账号数量' }
  ]
})

const getRoleName = (roleId) => {
  const roleMap = { 1: '管理员', 2: '物业人员', 3: '业主' }
  return roleMap[roleId] || '-'
}

const getRoleTagType = (roleId) => {
  const typeMap = { 1: 'danger', 2: 'warning', 3: 'info' }
  return typeMap[roleId] || 'info'
}

const fetchBuildings = async () => {
  try {
    const res = await getAllBuildings()
    if (res.code === 200) {
      buildingList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('获取楼栋列表失败')
  }
}

const getBuildingName = (userId) => userBuildingMap.value[userId] || ''

const buildUserBuildingMapping = async (userIds) => {
  if (!userIds.length) {
    userBuildingMap.value = {}
    return
  }
  try {
    const res = await getHouseList({ pageNum: 1, pageSize: 1000 })
    if (res.code !== 200) return
    const houses = res.data?.records || res.data?.list || []
    const map = {}
    houses.forEach((house) => {
      if (house.ownerId && userIds.includes(house.ownerId)) {
        const building = buildingList.value.find((item) => item.id === house.buildingId)
        if (building) {
          map[house.ownerId] = building.buildingName
        }
      }
    })
    userBuildingMap.value = map
  } catch (error) {
    userBuildingMap.value = {}
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.page,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    Object.keys(params).forEach((key) => {
      if (params[key] === '' || params[key] === null || params[key] === undefined) {
        delete params[key]
      }
    })

    const res = await getUserList(params)
    if (res.code !== 200) {
      ElMessage.error(res.message || '获取数据失败')
      return
    }
    tableData.value = res.data?.records || res.data?.list || []
    pagination.total = Number(res.data?.total || 0)
    await buildUserBuildingMapping(tableData.value.map((item) => item.id))
  } catch (error) {
    ElMessage.error(error.message || '获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

const handleReset = () => {
  searchForm.username = ''
  searchForm.phone = ''
  searchForm.status = null
  searchForm.buildingId = null
  pagination.page = 1
  fetchData()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchData()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  fetchData()
}

const resetForm = () => {
  userForm.id = null
  userForm.username = ''
  userForm.password = ''
  userForm.realName = ''
  userForm.phone = ''
  userForm.email = ''
  userForm.gender = 1
  userForm.roleId = 3
  userForm.status = 1
}

const handleAdd = () => {
  resetForm()
  dialogType.value = 'add'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  dialogType.value = 'edit'
  Object.assign(userForm, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    gender: row.gender,
    roleId: row.roleId,
    status: row.status
  })
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除用户“${row.username}”吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        const res = await deleteUser(row.id)
        if (res.code === 200) {
          ElMessage.success('删除成功')
          fetchData()
        } else {
          ElMessage.error(res.message || '删除失败')
        }
      } catch (error) {
        ElMessage.error(error.message || '删除失败')
      }
    })
    .catch(() => {})
}

const handleSubmit = async () => {
  if (!userFormRef.value) return
  await userFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const data = { ...userForm }
      let res
      if (dialogType.value === 'add') {
        res = await createUser(data)
      } else {
        delete data.password
        res = await updateUser(userForm.id, data)
      }
      if (res.code === 200) {
        ElMessage.success(dialogType.value === 'add' ? '新增成功' : '编辑成功')
        dialogVisible.value = false
        fetchData()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDialogClosed = () => {
  userFormRef.value?.resetFields()
  resetForm()
}

onMounted(async () => {
  await fetchBuildings()
  await fetchData()
})
</script>

<style scoped>
.user-page {
  gap: 22px;
}

.user-page__heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.user-page__card {
  padding: 22px;
}

.user-page__search-form {
  margin-top: 4px;
}

.user-page__card :deep(.el-table th.el-table__cell) {
  background: #f6f9fb;
}

.user-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

@media (max-width: 768px) {
  .user-page__heading-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .user-page__pagination {
    justify-content: center;
  }
}
</style>
