<template>
  <div class="shell-header">
    <div class="shell-header__left">
      <button class="shell-header__toggle" type="button" @click="$emit('toggleCollapse')">
        <el-icon :size="20">
          <Fold v-if="!collapsed" />
          <Expand v-else />
        </el-icon>
      </button>
      <div class="shell-header__title-wrap">
        <div class="shell-header__eyebrow">Community Operations Console</div>
        <div class="shell-header__title">{{ currentTitle }}</div>
        <el-breadcrumb separator="/" class="shell-header__breadcrumb">
          <el-breadcrumb-item v-for="item in breadcrumbItems" :key="item.path || item.label" :to="item.path ? { path: item.path } : undefined">
            {{ item.label }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>

    <div class="shell-header__right">
      <button class="shell-header__portal" type="button" @click="router.push('/home')">
        <el-icon><House /></el-icon>
        <span>门户首页</span>
      </button>

      <button class="shell-header__message" type="button" @click="router.push('/message')">
        <el-badge :value="unreadCount" :hidden="!unreadCount" :max="99">
          <span class="shell-header__message-inner">
            <el-icon><Bell /></el-icon>
            <span>消息</span>
          </span>
        </el-badge>
      </button>

      <div class="shell-header__role-chip">
        <span class="shell-header__role-dot"></span>
        <span>{{ roleLabel }}</span>
      </div>

      <el-dropdown @command="handleCommand">
        <div class="shell-header__user">
          <el-avatar :size="38" :src="userStore.userInfo?.avatar">
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
          <div class="shell-header__user-meta">
            <div class="shell-header__user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username || '系统用户' }}</div>
            <div class="shell-header__user-caption">欢迎回来，继续处理今日事务</div>
          </div>
          <el-icon class="shell-header__down"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="home">前往门户</el-dropdown-item>
            <el-dropdown-item command="message">查看消息</el-dropdown-item>
            <el-dropdown-item command="password">修改密码</el-dropdown-item>
            <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUnreadCount } from '@/api/notice'
import { ArrowDown, Bell, Expand, Fold, House, UserFilled } from '@element-plus/icons-vue'

defineEmits(['toggleCollapse'])

defineProps({
  collapsed: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const unreadCount = ref(0)

const roleLabelMap = {
  1: '管理员',
  2: '物业人员',
  3: '业主'
}

const currentTitle = computed(() => route.meta?.title || '工作台')

const roleLabel = computed(() => roleLabelMap[userStore.userInfo?.roleId] || '在线用户')

const breadcrumbItems = computed(() => {
  const matched = route.matched
    .filter(item => item.meta?.title)
    .map(item => ({
      label: item.meta.title,
      path: item.path === '' ? '/dashboard' : item.path
    }))

  if (!matched.length) {
    return [
      { label: '首页', path: '/dashboard' },
      { label: currentTitle.value }
    ]
  }

  return matched
})

async function loadUnreadCount() {
  if (!userStore.token) {
    unreadCount.value = 0
    return
  }

  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = Number(res.data) || 0
    }
  } catch (error) {
    unreadCount.value = 0
  }
}

watch(
  () => [route.fullPath, userStore.token],
  () => {
    loadUnreadCount()
  },
  { immediate: true }
)

function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定退出当前账号吗？', '提示', {
      confirmButtonText: '退出登录',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.clearToken()
      router.push('/home')
    }).catch(() => {})
    return
  }

  if (command === 'home') {
    router.push('/home')
    return
  }

  if (command === 'message') {
    router.push('/message')
    return
  }

  if (command === 'password') {
    ElMessage.info('密码修改入口可在后续版本中补充为弹窗表单。')
  }
}
</script>

<style scoped>
.shell-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  width: 100%;
  min-height: 72px;
  padding: 14px 18px;
  border: 1px solid rgba(221, 230, 238, 0.92);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  box-shadow: 0 14px 30px rgba(20, 33, 61, 0.08);
}

.shell-header__left,
.shell-header__right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.shell-header__left {
  min-width: 0;
}

.shell-header__toggle,
.shell-header__portal,
.shell-header__message {
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
}

.shell-header__toggle {
  width: 44px;
  height: 44px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  background: #f4f8fb;
  color: #12344d;
}

.shell-header__toggle:hover,
.shell-header__portal:hover,
.shell-header__message:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 18px rgba(18, 52, 77, 0.12);
}

.shell-header__title-wrap {
  min-width: 0;
}

.shell-header__eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #5d728c;
}

.shell-header__title {
  margin-top: 4px;
  font-size: 24px;
  font-weight: 700;
  color: #14213d;
}

.shell-header__breadcrumb {
  margin-top: 6px;
}

.shell-header__portal,
.shell-header__message {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-radius: 14px;
  background: #f4f8fb;
  color: #12344d;
  font-size: 13px;
  font-weight: 600;
}

.shell-header__message-inner {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.shell-header__role-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(29, 122, 140, 0.1);
  color: #16697a;
  font-size: 13px;
  font-weight: 700;
}

.shell-header__role-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #1d7a8c;
}

.shell-header__user {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 10px;
  border-radius: 18px;
  cursor: pointer;
  transition: background 0.2s ease;
}

.shell-header__user:hover {
  background: #f6f9fb;
}

.shell-header__user-meta {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.shell-header__user-name {
  font-size: 14px;
  font-weight: 700;
  color: #14213d;
}

.shell-header__user-caption {
  font-size: 12px;
  color: #5d728c;
}

.shell-header__down {
  color: #5d728c;
}

@media (max-width: 960px) {
  .shell-header {
    flex-direction: column;
    align-items: stretch;
  }

  .shell-header__right {
    justify-content: space-between;
    flex-wrap: wrap;
  }

  .shell-header__user-caption,
  .shell-header__eyebrow {
    display: none;
  }
}

@media (max-width: 640px) {
  .shell-header__role-chip {
    display: none;
  }

  .shell-header__portal span,
  .shell-header__message span {
    display: none;
  }
}
</style>
