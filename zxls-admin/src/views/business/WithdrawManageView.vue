<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import WithdrawRecordView from '@/views/business/WithdrawRecordView.vue'
import WithdrawalAccountView from '@/views/business/WithdrawalAccountView.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.query.tab === 'account' ? 'account' : 'audit')

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'audit') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: '/withdraws', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="提现审核" name="audit" lazy>
        <WithdrawRecordView />
      </el-tab-pane>
      <el-tab-pane label="提现账户" name="account" lazy>
        <WithdrawalAccountView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
