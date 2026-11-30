<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppointmentListView from '@/views/business/AppointmentListView.vue'
import AppointmentChangeLogView from '@/views/business/AppointmentChangeLogView.vue'
import AppointmentCalendarView from '@/views/business/AppointmentCalendarView.vue'

const route = useRoute()
const router = useRouter()
const allowed = ['list', 'change-log', 'calendar']

function resolveTab(tab) {
  return allowed.includes(String(tab || '')) ? String(tab) : 'list'
}

const activeTab = ref(resolveTab(route.query.tab))
let syncingFromRoute = false

// 日历点击会改 URL（tab/day），这里必须跟着切 Tab，否则只改地址栏不换页
watch(
  () => route.query.tab,
  (tab) => {
    const next = resolveTab(tab)
    if (activeTab.value === next) return
    syncingFromRoute = true
    activeTab.value = next
    queueMicrotask(() => {
      syncingFromRoute = false
    })
  },
  { immediate: true },
)

watch(activeTab, (tab) => {
  if (syncingFromRoute) return
  const query = { ...route.query }
  if (tab === 'list') {
    delete query.tab
  } else {
    query.tab = tab
  }
  const current = resolveTab(route.query.tab)
  if (current === tab) {
    if (tab === 'list' && !route.query.tab) return
    if (tab !== 'list' && route.query.tab === tab) return
  }
  router.replace({ path: '/appointments', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="预约列表" name="list" lazy>
        <AppointmentListView />
      </el-tab-pane>
      <el-tab-pane label="预约日历" name="calendar" lazy>
        <AppointmentCalendarView />
      </el-tab-pane>
      <el-tab-pane label="改约记录" name="change-log" lazy>
        <AppointmentChangeLogView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
