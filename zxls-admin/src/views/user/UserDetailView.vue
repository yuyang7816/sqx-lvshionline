<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAppUserOverview } from '@/api/modules/app-user'
import { showError } from '@/utils/modal'
import UserDetailProfile from '@/views/user/detail/UserDetailProfile.vue'
import UserDetailTabPanels from '@/views/user/detail/UserDetailTabPanels.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const overview = ref(null)
const activeTab = ref('profile')

const userId = computed(() => Number(route.params.userId))
const isPractitioner = computed(() => overview.value?.practitionerId != null)
const practitionerId = computed(() => overview.value?.practitionerId ?? null)

const tabs = computed(() => {
  const list = [
    { key: 'profile', label: '用户详情' },
    { key: 'orders', label: '我的订单' },
  ]
  if (isPractitioner.value) {
    list.push({ key: 'practitionerOrders', label: '接单订单' })
  }
  list.push(
    { key: 'chat', label: isPractitioner.value ? '咨询会话' : '咨询聊天' },
    { key: 'follows', label: '我的关注' },
  )
  if (isPractitioner.value) {
    list.push({ key: 'fans', label: '我的粉丝' })
  }
  list.push(
    { key: 'withdraw', label: '提现记录' },
    { key: 'wallet', label: '钱包明细' },
    { key: 'settle', label: isPractitioner.value ? '接单结算' : '订单结算' },
  )
  if (isPractitioner.value) {
    list.push({ key: 'income', label: '收益明细' })
  }
  list.push(
    { key: 'pay', label: '支付明细' },
    { key: 'team', label: '邀请团队' },
    { key: 'coupons', label: '我的优惠券' },
    { key: 'commission', label: '分佣明细' },
  )
  return list
})

async function loadOverview() {
  if (!userId.value) {
    showError('用户ID无效')
    router.replace('/users')
    return
  }
  loading.value = true
  try {
    overview.value = await getAppUserOverview(userId.value)
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户详情失败')
    router.replace('/users')
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/users')
}

watch(
  () => [route.query.tab, tabs.value],
  ([tab]) => {
    if (typeof tab === 'string' && tabs.value.some((item) => item.key === tab)) {
      activeTab.value = tab
    }
  },
  { immediate: true, deep: true },
)

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'profile') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: route.path, query })
})

onMounted(loadOverview)
</script>

<template>
  <div v-loading="loading" class="user-detail-page">
    <div class="user-detail-page__head">
      <el-button @click="goBack">← 返回</el-button>
      <h2>用户详情</h2>
      <el-tag v-if="overview" :type="isPractitioner ? 'warning' : 'info'">
        {{ isPractitioner ? '律师用户' : '普通用户' }}
      </el-tag>
      <span v-if="overview" style="color: var(--muted); font-size: 14px;">
        {{ overview.userName || overview.phone }}（ID: {{ overview.userId }}）
      </span>
    </div>

    <el-tabs v-if="overview" v-model="activeTab" class="user-detail-tabs">
      <el-tab-pane v-for="tab in tabs" :key="tab.key" :label="tab.label" :name="tab.key" lazy>
        <UserDetailProfile
          v-if="tab.key === 'profile'"
          :overview="overview"
          @refresh="loadOverview"
        />
        <UserDetailTabPanels
          v-else
          :tab="tab.key"
          :user-id="userId"
          :practitioner-id="practitionerId"
          :is-practitioner="isPractitioner"
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
