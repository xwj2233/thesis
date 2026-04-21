<template>
  <div class="sidebar">
    <div class="logo">
      <img src="@/assets/vue.svg" alt="logo" class="logo-img" v-show="!isCollapse" />
      <span v-show="!isCollapse" class="logo-title">物业管理系统</span>
      <img src="@/assets/vue.svg" alt="logo" class="logo-img-small" v-show="isCollapse" />
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="isCollapse"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      router
      :collapse-transition="false"
    >
      <el-menu-item index="/dashboard">
        <el-icon><DataBoard /></el-icon>
        <template #title>首页</template>
      </el-menu-item>

      <el-sub-menu index="user-mgmt" v-if="isAdmin">
        <template #title>
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </template>
        <el-menu-item index="/user">用户列表</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="house-mgmt" v-if="isAdmin || isStaff">
        <template #title>
          <el-icon><House /></el-icon>
          <span>房屋管理</span>
        </template>
        <el-menu-item index="/building">楼栋管理</el-menu-item>
        <el-menu-item index="/house">房屋管理</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/notice">
        <el-icon><Bell /></el-icon>
        <template #title>公告管理</template>
      </el-menu-item>

      <el-menu-item index="/repair">
        <el-icon><SetUp /></el-icon>
        <template #title>报修管理</template>
      </el-menu-item>

      <el-menu-item index="/parking" v-if="!isOwner">
        <el-icon><Van /></el-icon>
        <template #title>车位管理</template>
      </el-menu-item>

      <el-menu-item index="/visitor">
        <el-icon><Tickets /></el-icon>
        <template #title>访客登记</template>
      </el-menu-item>

      <el-menu-item index="/fee">
        <el-icon><Money /></el-icon>
        <template #title>费用管理</template>
      </el-menu-item>

      <el-menu-item index="/complaint">
        <el-icon><ChatDotSquare /></el-icon>
        <template #title>投诉建议</template>
      </el-menu-item>

      <el-menu-item index="/statistics" v-if="isAdmin || isStaff">
        <el-icon><DataAnalysis /></el-icon>
        <template #title>数据统计</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'

defineProps({
  isCollapse: Boolean
})

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const isAdmin = computed(() => userStore.userInfo?.roleId === 1)
const isStaff = computed(() => userStore.userInfo?.roleId === 2)
const isOwner = computed(() => userStore.userInfo?.roleId === 3)
</script>

<style scoped>
.sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #263445;
  padding: 0 15px;
}
.logo-img {
  width: 28px;
  height: 28px;
  margin-right: 8px;
}
.logo-img-small {
  width: 28px;
  height: 28px;
}
.logo-title {
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  white-space: nowrap;
}
.el-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
}
</style>
