<template>
  <div class="app-shell">
    <el-container class="app-shell__container">
      <el-aside :width="isCollapse ? '86px' : '256px'" class="app-shell__aside">
        <Sidebar :isCollapse="isCollapse" />
      </el-aside>
      <el-container class="app-shell__content">
        <el-header class="app-shell__header">
          <Header :collapsed="isCollapse" @toggleCollapse="isCollapse = !isCollapse" />
        </el-header>
        <el-main class="app-shell__main">
          <div class="app-shell__page">
            <router-view />
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'

const isCollapse = ref(false)
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  padding: 16px;
}

.app-shell__container {
  min-height: calc(100vh - 32px);
  border-radius: 28px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(8px);
  box-shadow: 0 22px 45px rgba(20, 33, 61, 0.12);
}

.app-shell__aside {
  background: linear-gradient(180deg, #12344d 0%, #0f4c5c 100%);
  transition: width 0.28s ease;
}

.app-shell__content {
  background: transparent;
}

.app-shell__header {
  height: 88px;
  padding: 16px 20px 0;
  background: transparent;
}

.app-shell__main {
  padding: 20px;
  background: transparent;
}

.app-shell__page {
  min-height: calc(100vh - 156px);
}

@media (max-width: 992px) {
  .app-shell {
    padding: 10px;
  }

  .app-shell__container {
    min-height: calc(100vh - 20px);
    border-radius: 22px;
  }

  .app-shell__header {
    height: auto;
    padding: 12px 12px 0;
  }

  .app-shell__main {
    padding: 12px;
  }
}
</style>
