<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ReferralCommissionView from '@/views/business/ReferralCommissionView.vue'
import ReferralUserCommissionView from '@/views/business/ReferralUserCommissionView.vue'
import ReferralTeamView from '@/views/business/ReferralTeamView.vue'

const route = useRoute()
const router = useRouter()
const allowed = ['commission', 'account', 'team']
const activeTab = ref(allowed.includes(route.query.tab) ? route.query.tab : 'commission')

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'commission') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: '/referral', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="佣金流水" name="commission" lazy>
        <ReferralCommissionView />
      </el-tab-pane>
      <el-tab-pane label="用户佣金账户" name="account" lazy>
        <ReferralUserCommissionView />
      </el-tab-pane>
      <el-tab-pane label="分销团队" name="team" lazy>
        <ReferralTeamView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
