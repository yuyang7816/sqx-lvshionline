<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HelpCategoryView from '@/views/business/HelpCategoryView.vue'
import HelpArticleView from '@/views/business/HelpArticleView.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.query.tab === 'article' ? 'article' : 'category')

watch(activeTab, (tab) => {
  router.replace({ path: '/help', query: tab === 'category' ? {} : { tab } })
})
</script>

<template>
  <div class="manage-tabs">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="帮助分类" name="category" lazy>
        <HelpCategoryView />
      </el-tab-pane>
      <el-tab-pane label="帮助文章" name="article" lazy>
        <HelpArticleView />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}
</style>
