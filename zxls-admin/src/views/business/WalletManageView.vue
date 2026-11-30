<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import UserWalletView from '@/views/business/UserWalletView.vue'
import UserWalletTransactionView from '@/views/business/UserWalletTransactionView.vue'
import PayRecordView from '@/views/business/PayRecordView.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.query.tab === 'flow' ? 'flow' : route.query.tab === 'pay' ? 'pay' : 'wallet')

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'wallet') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: '/wallets', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="用户钱包" name="wallet" lazy>
        <UserWalletView />
      </el-tab-pane>
      <el-tab-pane label="钱包流水" name="flow" lazy>
        <UserWalletTransactionView />
      </el-tab-pane>
      <el-tab-pane label="支付明细" name="pay" lazy>
        <PayRecordView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
