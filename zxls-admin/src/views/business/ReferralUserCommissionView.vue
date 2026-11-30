<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getReferralUserCommissionPage } from '@/api/modules/referral-user-commission'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({ keyword: '' })

function formatAmount(amount) {
  if (amount == null || amount === '') return '-'
  return `¥${Number(amount).toFixed(2)}`
}

async function loadData() {
  loading.value = true
  try {
    const data = await getReferralUserCommissionPage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载佣金账户失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.keyword = ''
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>用户佣金账户</strong>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="手机号 / 用户名" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无佣金账户">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userName" label="用户名" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column prop="commission" label="可提现佣金" min-width="120">
        <template #default="{ row }">{{ formatAmount(row.commission) }}</template>
      </el-table-column>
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
