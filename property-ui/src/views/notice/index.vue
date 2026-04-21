<template>
  <div class="notice-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" ref="queryFormRef" :inline="true">
        <el-form-item label="公告标题" prop="title">
          <el-input
            v-model="queryParams.title"
            placeholder="请输入公告标题"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="公告类型" prop="type">
          <el-select
            v-model="queryParams.type"
            placeholder="请选择公告类型"
            clearable
            style="width: 150px"
          >
            <el-option label="通知" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="活动" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="!isOwner">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>公告列表</span>
          <el-button v-if="!isOwner" type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
        </div>
      </template>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="noticeList"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="公告标题" prop="title" min-width="200" show-overflow-tooltip />
        <el-table-column label="类型" prop="type" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1" type="primary">通知</el-tag>
            <el-tag v-else-if="row.type === 2" type="danger">紧急</el-tag>
            <el-tag v-else-if="row.type === 3" type="success">活动</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已发布</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="置顶" prop="isTop" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.isTop" color="#f7ba2a" size="20"><Star /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="发布人" prop="publisherName" width="120" align="center" />
        <el-table-column label="发布时间" prop="publishTime" width="180" align="center">
          <template #default="{ row }">
            {{ row.publishTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="浏览次数" prop="viewCount" width="100" align="center">
          <template #default="{ row }">
            {{ row.viewCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="180" align="center" />
        <el-table-column v-if="!isOwner" label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              :icon="Promotion"
              @click="handlePublish(row)"
            >
              发布
            </el-button>
            <el-button
              :type="row.isTop ? 'warning' : 'primary'"
              link
              :icon="Top"
              @click="handleToggleTop(row)"
            >
              {{ row.isTop ? '取消置顶' : '置顶' }}
            </el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="公告类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择公告类型" style="width: 100%">
            <el-option label="通知" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="活动" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            placeholder="请输入公告内容"
            :rows="6"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Promotion, Top } from '@element-plus/icons-vue'
import { Star } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getNoticeList,
  createNotice,
  updateNotice,
  deleteNotice,
  updateNoticeStatus,
  toggleNoticeTop
} from '@/api/notice'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

// 列表数据
const noticeList = ref([])
const total = ref(0)
const loading = ref(false)

// 查询参数
const queryFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  type: null,
  status: null
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

// 表单数据
const form = reactive({
  title: '',
  type: null,
  content: ''
})

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择公告类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { min: 10, max: 2000, message: '内容长度在 10 到 2000 个字符', trigger: 'blur' }
  ]
}

// 获取公告列表
const fetchNoticeList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    if (queryParams.title) {
      params.title = queryParams.title
    }
    if (queryParams.type !== null && queryParams.type !== '') {
      params.type = queryParams.type
    }
    if (queryParams.status !== null && queryParams.status !== '') {
      params.status = queryParams.status
    }
    // 业主只看已发布的公告
    if (isOwner.value) {
      params.status = 1
    }
    const res = await getNoticeList(params)
    noticeList.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取公告列表失败:', error)
    ElMessage.error('获取公告列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  fetchNoticeList()
}

// 重置查询
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.title = ''
  queryParams.type = null
  queryParams.status = null
  fetchNoticeList()
}

// 分页
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  fetchNoticeList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  fetchNoticeList()
}

// 重置表单
const resetForm = () => {
  form.title = ''
  form.type = null
  form.content = ''
  isEdit.value = false
  currentId.value = null
  formRef.value?.resetFields()
}

// 新增
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增公告'
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  currentId.value = row.id
  dialogTitle.value = '编辑公告'
  form.title = row.title
  form.type = row.type
  form.content = row.content
  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = {
      title: form.title,
      type: form.type,
      content: form.content
    }
    if (isEdit.value) {
      await updateNotice(currentId.value, data)
      ElMessage.success('修改成功')
    } else {
      await createNotice(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchNoticeList()
  } catch (error) {
    console.error('保存公告失败:', error)
    ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
  } finally {
    submitLoading.value = false
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确认删除公告「${row.title}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteNotice(row.id)
      ElMessage.success('删除成功')
      fetchNoticeList()
    } catch (error) {
      console.error('删除公告失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 发布
const handlePublish = (row) => {
  ElMessageBox.confirm(`确认发布公告「${row.title}」吗？`, '发布确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await updateNoticeStatus(row.id, { status: 1 })
      ElMessage.success('发布成功')
      fetchNoticeList()
    } catch (error) {
      console.error('发布公告失败:', error)
      ElMessage.error('发布失败')
    }
  }).catch(() => {})
}

// 置顶/取消置顶
const handleToggleTop = async (row) => {
  const action = row.isTop ? '取消置顶' : '置顶'
  try {
    await toggleNoticeTop(row.id)
    ElMessage.success(`${action}成功`)
    fetchNoticeList()
  } catch (error) {
    console.error(`${action}公告失败:`, error)
    ElMessage.error(`${action}失败`)
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchNoticeList()
})
</script>

<style scoped>
.notice-container {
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
</style>
