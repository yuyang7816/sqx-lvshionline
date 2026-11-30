<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { showError } from '@/utils/modal'

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  phone: '',
  level: 1,
})

async function loadData() {
  if (!routeUserId && !filters.phone) {
    tableData.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
    const raw = await post('admin/referral/userCommission/team', null, {
      params: {
        userId: routeUserId || undefined,
        phone: filters.phone || undefined,
        level: filters.level,
        page: pageNum.value,
        limit: pageSize.value,
      },
    }).then(resolveBusinessResponse)
    const data = resolvePageData(raw)
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载团队失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header"><strong>分销团队查询</strong></div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" placeholder="上级用户手机号" clearable />
      </el-form-item>
      <el-form-item label="层级">
        <el-select v-model="filters.level">
          <el-option label="一级" :value="1" />
          <el-option label="二级" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border :empty-text="routeUserId ? '暂无团队成员' : '请输入手机号查询团队'">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userName" label="昵称" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column prop="avatar" label="头像" width="80">
        <template #default="{ row }">
          <el-avatar v-if="row.avatar" :src="row.avatar" :size="36" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" min-width="160" />
    </el-table>

    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
  </el-card>
</template>
