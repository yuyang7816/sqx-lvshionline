<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getIndentPage, retryIndentSettle } from '@/api/modules/indent'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { exportCsv } from '@/utils/exportCsv'

const SETTLEMENT_MAP = {
  0: { label: '未结算', type: 'warning' },
  1: { label: '已结算', type: 'success' },
}

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  keyword: '',
  orderNo: '',
  settlementStatus: 0,
})

function formatAmount(amount) {
  if (amount == null || amount === '') return '-'
  return `¥${Number(amount).toFixed(2)}`
}

function settlementLabel(status) {
  return SETTLEMENT_MAP[status]?.label || (status == null ? '未结算' : String(status))
}

function settlementType(status) {
  return SETTLEMENT_MAP[status]?.type || 'info'
}

function buildQuery(extra = {}) {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    orderStatus: 4,
    keyword: filters.keyword || undefined,
    orderNo: filters.orderNo || undefined,
    settlementStatus: filters.settlementStatus === '' ? undefined : Number(filters.settlementStatus),
    userId: routeUserId ? Number(routeUserId) : undefined,
    ...extra,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getIndentPage(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载结算台账失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { keyword: '', orderNo: '', settlementStatus: 0 })
  pageNum.value = 1
  loadData()
}

async function handleExport() {
  try {
    const data = await getIndentPage(buildQuery({ page: 1, limit: 1000 }))
    exportCsv(
      '结算台账.csv',
      ['订单号', '用户', '律师', '实付', '平台抽成', '律师收入', '一级分佣', '二级分佣', '结算状态', '完成时间'],
      (data.list || []).map((row) => [
        row.orderNo,
        row.userName || row.userPhone || row.userId,
        row.practitionerName || row.practitionerId,
        row.payAmount,
        row.platformCommission,
        row.practitionerIncome,
        row.firstCommission,
        row.secondCommission,
        settlementLabel(row.settlementStatus),
        row.updateTime || row.createTime || '',
      ]),
    )
  } catch (error) {
    showError(error?.msg || error?.message || '导出失败')
  }
}

async function handleRetry(row) {
  await confirmAction(`确认对订单 ${row.orderNo} 执行补结算吗？`, '补结算')
  loading.value = true
  try {
    await retryIndentSettle({ id: row.orderId })
    showSuccess('补结算成功')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '补结算失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>结算台账（已完成订单）</strong>
        <el-button @click="handleExport">导出 CSV</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="订单号 / 用户手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="订单号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="结算状态">
        <el-select v-model="filters.settlementStatus" clearable placeholder="全部" style="width: 120px">
          <el-option label="未结算" :value="0" />
          <el-option label="已结算" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无结算记录">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="payAmount" label="实付" width="100">
        <template #default="{ row }">{{ formatAmount(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column prop="platformCommission" label="平台抽成" width="100">
        <template #default="{ row }">{{ formatAmount(row.platformCommission) }}</template>
      </el-table-column>
      <el-table-column prop="practitionerIncome" label="律师收入" width="110">
        <template #default="{ row }">{{ formatAmount(row.practitionerIncome) }}</template>
      </el-table-column>
      <el-table-column prop="firstCommission" label="一级分佣" width="100">
        <template #default="{ row }">{{ formatAmount(row.firstCommission) }}</template>
      </el-table-column>
      <el-table-column prop="secondCommission" label="二级分佣" width="100">
        <template #default="{ row }">{{ formatAmount(row.secondCommission) }}</template>
      </el-table-column>
      <el-table-column prop="settlementStatus" label="结算状态" width="100">
        <template #default="{ row }">
          <el-tag :type="settlementType(row.settlementStatus)">{{ settlementLabel(row.settlementStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" min-width="170" />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.settlementStatus !== 1"
            link
            type="warning"
            @click="handleRetry(row)"
          >
            补结算
          </el-button>
          <span v-else>-</span>
        </template>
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
