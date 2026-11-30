<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import VipPlanView from '@/views/business/VipPlanView.vue'
import VipRightsView from '@/views/business/VipRightsView.vue'
import VipOrderView from '@/views/business/VipOrderView.vue'
import VipExpireMonitorView from '@/views/business/VipExpireMonitorView.vue'

const route = useRoute()
const router = useRouter()

const allowedTabs = ['user-plan', 'practitioner-plan', 'user-rights', 'practitioner-rights', 'orders', 'expire-monitor']
const activeTab = ref(allowedTabs.includes(route.query.tab) ? route.query.tab : 'user-plan')

watch(activeTab, (tab) => {
  router.replace({ path: '/vip', query: tab === 'user-plan' ? {} : { tab } })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="用户套餐" name="user-plan" lazy>
        <VipPlanView :target-role="1" />
      </el-tab-pane>
      <el-tab-pane label="律师套餐" name="practitioner-plan" lazy>
        <VipPlanView :target-role="2" />
      </el-tab-pane>
      <el-tab-pane label="用户权益" name="user-rights" lazy>
        <VipRightsView :target-role="1" />
      </el-tab-pane>
      <el-tab-pane label="律师权益" name="practitioner-rights" lazy>
        <VipRightsView :target-role="2" />
      </el-tab-pane>
      <el-tab-pane label="VIP订单" name="orders" lazy>
        <VipOrderView />
      </el-tab-pane>
      <el-tab-pane label="到期监控" name="expire-monitor" lazy>
        <VipExpireMonitorView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
