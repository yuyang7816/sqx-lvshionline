<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BannerView from '@/views/business/BannerView.vue'
import WorkbenchBannerView from '@/views/business/WorkbenchBannerView.vue'

const route = useRoute()
const router = useRouter()
const allowed = ['home', 'workbench']
const activeTab = ref(allowed.includes(route.query.tab) ? route.query.tab : 'home')

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'home') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: '/banners', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="轮播图" name="home" lazy>
        <BannerView />
      </el-tab-pane>
      <el-tab-pane label="律师工作台轮播图" name="workbench" lazy>
        <WorkbenchBannerView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
