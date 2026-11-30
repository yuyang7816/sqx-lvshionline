<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getAppointmentPage } from '@/api/modules/appointment-overview'
import { showError } from '@/utils/modal'

const router = useRouter()
const loading = ref(false)
const calendarDate = ref(new Date())
const dayCountMap = ref({})

const monthLabel = computed(() => {
  const d = calendarDate.value
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
})

function monthRange(date) {
  const y = date.getFullYear()
  const m = date.getMonth()
  const start = new Date(y, m, 1, 0, 0, 0)
  const end = new Date(y, m + 1, 0, 23, 59, 59)
  const fmt = (d) => {
    const pad = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  }
  return { start: fmt(start), end: fmt(end) }
}

async function loadMonthCounts() {
  loading.value = true
  try {
    const { start, end } = monthRange(calendarDate.value)
    const data = await getAppointmentPage({
      page: 1,
      limit: 1000,
      appointTimeStart: start,
      appointTimeEnd: end,
    })
    const map = {}
    ;(data.list || []).forEach((row) => {
      if (!row.appointTime) return
      const day = String(row.appointTime).slice(0, 10)
      map[day] = (map[day] || 0) + 1
    })
    dayCountMap.value = map
  } catch (error) {
    dayCountMap.value = {}
    showError(error?.msg || error?.message || '加载预约日历失败')
  } finally {
    loading.value = false
  }
}

function dayKey(data) {
  return data.day
}

function countForDay(data) {
  return dayCountMap.value[dayKey(data)] || 0
}

function goListByDay(data, event) {
  event?.stopPropagation?.()
  event?.preventDefault?.()
  const day = dayKey(data)
  router.push({ path: '/appointments', query: { tab: 'list', day } })
}

watch(calendarDate, loadMonthCounts, { immediate: true })
</script>

<template>
  <el-card v-loading="loading" shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>预约日历</strong>
        <span class="muted">{{ monthLabel }} · 点击日期查看当日预约列表</span>
      </div>
    </template>

    <el-calendar v-model="calendarDate">
      <template #date-cell="{ data }">
        <div
          class="calendar-cell"
          :class="{ 'calendar-cell-has': countForDay(data) > 0 }"
          @click.stop="goListByDay(data, $event)"
        >
          <span class="calendar-day">{{ data.day.split('-')[2] }}</span>
          <span v-if="countForDay(data) > 0" class="calendar-badge">{{ countForDay(data) }} 单</span>
        </div>
      </template>
    </el-calendar>
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.muted {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.calendar-cell {
  min-height: 64px;
  padding: 4px;
  border-radius: 6px;
  cursor: pointer;
}

.calendar-cell-has {
  background: rgba(64, 158, 255, 0.08);
}

.calendar-cell:hover {
  background: rgba(64, 158, 255, 0.14);
}

.calendar-day {
  font-weight: 600;
}

.calendar-badge {
  display: block;
  margin-top: 6px;
  font-size: 12px;
  color: #409eff;
}
</style>
