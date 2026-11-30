<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getFollowPage } from '@/api/modules/follow'
import { showError } from '@/utils/modal'
import { exportCsv } from '@/utils/exportCsv'

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  phone: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await getFollowPage({
      page: pageNum.value,
      limit: pageSize.value,
      userId: routeUserId || undefined,
      phone: filters.phone || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.phone = ''
  pageNum.value = 1
  loadData()
}

async function handleExport() {
  try {
    const data = await getFollowPage({
      page: 1,
      limit: 1000,
      userId: routeUserId || undefined,
      phone: filters.phone || undefined,
    })
    exportCsv(
      '关注粉丝关系.csv',
      ['用户昵称', '手机号', '律师姓名', '关注时间'],
      (data.list || []).map((row) => [
        row.userName,
        row.phone,
        row.practitionerName,
        row.createTime || '',
      ]),
    )
  } catch (error) {
    showError(error?.msg || error?.message || '导出失败')
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>关注 / 粉丝关系</strong>
        <el-button @click="handleExport">导出 CSV</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="用户手机">
        <el-input v-model="filters.phone" clearable placeholder="查该用户关注了谁" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无关注关系">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userName" label="用户昵称" min-width="110" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column prop="practitionerName" label="律师" min-width="120" />
      <el-table-column prop="createTime" label="关注时间" min-width="160" />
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
