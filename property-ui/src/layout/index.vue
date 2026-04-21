<template>
  <el-container style="height: 100vh">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside-container">
      <Sidebar :isCollapse="isCollapse" />
    </el-aside>
    <el-container>
      <el-header class="header-container">
        <Header @toggleCollapse="isCollapse = !isCollapse" />
      </el-header>
      <el-main class="main-container">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'

const isCollapse = ref(false)
</script>

<style scoped>
.aside-container {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}
.header-container {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
  display: flex;
  align-items: center;
  height: 60px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.main-container {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
