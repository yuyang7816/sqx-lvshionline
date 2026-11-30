<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import SmsTemplateView from '@/views/business/SmsTemplateView.vue'
import SmsLogView from '@/views/business/SmsLogView.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.query.tab === 'log' ? 'log' : 'template')

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'template') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: '/sms', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="短信模板" name="template" lazy>
        <SmsTemplateView />
      </el-tab-pane>
      <el-tab-pane label="发送记录" name="log" lazy>
        <SmsLogView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
