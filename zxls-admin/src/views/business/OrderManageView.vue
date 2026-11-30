<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import IndentListView from '@/views/business/IndentListView.vue'
import IndentRefundAuditView from '@/views/business/IndentRefundAuditView.vue'
import SettlementLedgerView from '@/views/business/SettlementLedgerView.vue'

const route = useRoute()
const router = useRouter()
const allowed = ['all', 'refund', 'settle']
const activeTab = ref(allowed.includes(route.query.tab) ? route.query.tab : 'all')

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'all') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: '/orders', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="全量订单" name="all" lazy>
        <IndentListView />
      </el-tab-pane>
      <el-tab-pane label="退款审核" name="refund" lazy>
        <IndentRefundAuditView />
      </el-tab-pane>
      <el-tab-pane label="结算台账" name="settle" lazy>
        <SettlementLedgerView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
