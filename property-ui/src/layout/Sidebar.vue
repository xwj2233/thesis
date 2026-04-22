<template>
  <div class="shell-sidebar">
    <div class="shell-sidebar__brand" :class="{ 'is-collapse': isCollapse }">
      <div class="shell-sidebar__mark">P</div>
      <div v-if="!isCollapse" class="shell-sidebar__brand-text">
        <div class="shell-sidebar__title">物业管理系统</div>
        <div class="shell-sidebar__subtitle">{{ roleLabel }}工作区</div>
      </div>
    </div>

    <el-menu
      :default-active="activeMenu"
      :collapse="isCollapse"
      :collapse-transition="false"
      router
      class="shell-sidebar__menu"
      background-color="transparent"
      text-color="#d8e8f2"
      active-text-color="#ffffff"
    >
      <template v-for="section in visibleSections" :key="section.label">
        <div v-if="!isCollapse" class="shell-sidebar__group">{{ section.label }}</div>

        <el-menu-item v-for="item in section.items" :key="item.index" :index="item.index" class="shell-sidebar__item">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </template>
    </el-menu>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  Bell,
  ChatDotSquare,
  DataAnalysis,
  DataBoard,
  Document,
  House,
  MessageBox,
  Money,
  SetUp,
  Tickets,
  User,
  Van
} from '@element-plus/icons-vue'

defineProps({
  isCollapse: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const isAdmin = computed(() => userStore.userInfo?.roleId === 1)
const isStaff = computed(() => userStore.userInfo?.roleId === 2)
const isOwner = computed(() => userStore.userInfo?.roleId === 3)

const roleLabel = computed(() => {
  if (isAdmin.value) return '管理员'
  if (isStaff.value) return '物业人员'
  if (isOwner.value) return '业主'
  return '系统'
})

const visibleSections = computed(() => {
  const sections = [
    {
      label: '工作台',
      items: [
        { index: '/dashboard', title: '工作台', icon: DataBoard }
      ]
    },
    {
      label: '基础资料',
      items: [
        { index: '/user', title: '用户管理', icon: User, visible: isAdmin.value },
        { index: '/building', title: '楼栋管理', icon: House, visible: isAdmin.value || isStaff.value },
        { index: '/house', title: '房屋管理', icon: House, visible: isAdmin.value || isStaff.value }
      ]
    },
    {
      label: '业务协同',
      items: [
        { index: '/notice', title: '公告管理', icon: Bell },
        { index: '/message', title: '消息中心', icon: MessageBox },
        { index: '/repair', title: '报修管理', icon: SetUp },
        { index: '/complaint', title: '投诉建议', icon: ChatDotSquare },
        { index: '/visitor', title: '访客登记', icon: Tickets },
        { index: '/fee', title: '费用管理', icon: Money },
        { index: '/parking', title: '车位管理', icon: Van, visible: !isOwner.value }
      ]
    },
    {
      label: '运营分析',
      items: [
        { index: '/statistics', title: '数据统计', icon: DataAnalysis, visible: isAdmin.value || isStaff.value },
        { index: '/operations', title: '运营日志', icon: Document, visible: isAdmin.value || isStaff.value }
      ]
    }
  ]

  return sections
    .map(section => ({
      ...section,
      items: section.items.filter(item => item.visible !== false)
    }))
    .filter(section => section.items.length > 0)
})
</script>

<style scoped>
.shell-sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 18px 14px;
  color: #fff;
}

.shell-sidebar__brand {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 18px;
  padding: 14px 12px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.shell-sidebar__brand.is-collapse {
  justify-content: center;
}

.shell-sidebar__mark {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  background: linear-gradient(135deg, #f4a261, #f6bd60);
  color: #12344d;
  font-size: 22px;
  font-weight: 800;
  box-shadow: 0 10px 24px rgba(244, 162, 97, 0.28);
}

.shell-sidebar__title {
  font-size: 16px;
  font-weight: 700;
  color: #ffffff;
}

.shell-sidebar__subtitle {
  margin-top: 4px;
  font-size: 12px;
  color: rgba(216, 232, 242, 0.74);
}

.shell-sidebar__menu {
  flex: 1;
  border-right: none;
}

.shell-sidebar__group {
  margin: 16px 12px 8px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: rgba(216, 232, 242, 0.52);
}

.shell-sidebar__item {
  height: 48px;
  margin: 6px 0;
  border-radius: 14px;
}

.shell-sidebar__menu :deep(.el-menu-item) {
  color: #d8e8f2 !important;
}

.shell-sidebar__menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.08) !important;
  color: #fff !important;
}

.shell-sidebar__menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(244, 162, 97, 0.96), rgba(233, 160, 59, 0.92)) !important;
  color: #12344d !important;
  font-weight: 700;
  box-shadow: 0 12px 24px rgba(244, 162, 97, 0.24);
}

.shell-sidebar__menu :deep(.el-menu-item.is-active .el-icon) {
  color: #12344d !important;
}
</style>
