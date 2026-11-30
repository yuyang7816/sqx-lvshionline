<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CouponTemplateView from '@/views/business/CouponTemplateView.vue'
import CouponUserView from '@/views/business/CouponUserView.vue'

const route = useRoute()
const router = useRouter()
const allowed = ['template', 'user']
const activeTab = ref(allowed.includes(route.query.tab) ? route.query.tab : 'template')

watch(activeTab, (tab) => {
  const query = { ...route.query }
  if (tab === 'template') {
    delete query.tab
  } else {
    query.tab = tab
  }
  router.replace({ path: '/coupons', query })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="优惠券模板" name="template" lazy>
        <CouponTemplateView />
      </el-tab-pane>
      <el-tab-pane label="用户券台账" name="user" lazy>
        <CouponUserView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
