<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PractitionerAuditView from '@/views/business/PractitionerAuditView.vue'
import PractitionerOpsView from '@/views/business/PractitionerOpsView.vue'

const route = useRoute()
const router = useRouter()
const tabMap = { audit: 'audit', ops: 'ops' }
// 默认进运营列表（可改资料）；兼容旧链接 ?tab=schedule → ops
const rawTab = route.query.tab === 'schedule' ? 'ops' : route.query.tab
const activeTab = ref(tabMap[rawTab] || 'ops')

watch(activeTab, (tab) => {
  router.replace({ path: '/practitioners', query: tab === 'audit' ? {} : { tab } })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="入驻审核" name="audit" lazy>
        <PractitionerAuditView />
      </el-tab-pane>
      <el-tab-pane label="运营列表" name="ops" lazy>
        <PractitionerOpsView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
