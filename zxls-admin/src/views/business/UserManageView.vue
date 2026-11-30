<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import UserListView from '@/views/user/UserListView.vue'
import ConsultingProfileView from '@/views/business/ConsultingProfileView.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.query.tab === 'profile' ? 'profile' : 'users')

watch(activeTab, (tab) => {
  router.replace({ path: '/users', query: tab === 'users' ? {} : { tab } })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="用户列表" name="users" lazy>
        <UserListView />
      </el-tab-pane>
      <el-tab-pane label="委托人档案" name="profile" lazy>
        <ConsultingProfileView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
