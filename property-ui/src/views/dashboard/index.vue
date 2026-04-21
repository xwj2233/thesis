<template>
  <AdminDashboard v-if="!isOwner" />
  <OwnerDashboard v-else />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'
import AdminDashboard from './AdminDashboard.vue'
import OwnerDashboard from './OwnerDashboard.vue'

const userStore = useUserStore()
const isOwner = computed(() => userStore.userInfo?.roleId === 3)
</script>
