<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getPayRecordPage } from '@/api/modules/pay-record'
import { showError } from '@/utils/modal'
import { exportCsv } from '@/utils/exportCsv'

const BIZ_TYPE_MAP = {
  indent: '咨询订单',
  vip: '会员订单',
  recharge: '零钱充值',
}

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  orderNo: '',
  bizType: '',
  channel: '',
  recordType: '',
  status: '',
})

function formatAmount(amount) {
  if (amount == null || amount === '') return '-'
  return `¥${Number(amount).toFixed(2)}`
}

function bizTypeLabel(type) {
  return BIZ_TYPE_MAP[type] || type || '-'
}

function buildQuery(extra = {}) {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    orderNo: filters.orderNo || undefined,
    bizType: filters.bizType || undefined,
    channel: filters.channel || undefined,
    recordType: filters.recordType === '' ? undefined : Number(filters.recordType),
    status: filters.status === '' ? undefined : Number(filters.status),
    userId: routeUserId ? Number(routeUserId) : undefined,
    ...extra,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getPayRecordPage(buildQuery())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载支付明细失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { orderNo: '', bizType: '', channel: '', recordType: '', status: '' })
  pageNum.value = 1
  loadData()
}

async function handleExport() {
  try {
    const data = await getPayRecordPage(buildQuery({ page: 1, limit: 1000 }))
    exportCsv(
      '支付明细.csv',
      ['订单号', '业务', '渠道', '类型', '金额', '状态', '渠道流水号', '退款单号', '时间'],
      (data.list || []).map((row) => [
        row.orderNo,
        bizTypeLabel(row.bizType),
        row.channelText || row.channel,
        row.recordTypeText || row.recordType,
        row.amount,
        row.statusText || row.status,
        row.tradeNo || '',
        row.refundNo || '',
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
        <strong>支付/退款明细</strong>
        <el-button @click="handleExport">导出 CSV</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="商户订单号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="业务">
        <el-select v-model="filters.bizType" clearable placeholder="全部" style="width: 130px">
          <el-option label="咨询订单" value="indent" />
          <el-option label="会员订单" value="vip" />
          <el-option label="零钱充值" value="recharge" />
        </el-select>
      </el-form-item>
      <el-form-item label="渠道">
        <el-select v-model="filters.channel" clearable placeholder="全部" style="width: 120px">
          <el-option label="零钱" value="wallet" />
          <el-option label="微信支付" value="wx" />
          <el-option label="支付宝" value="ali" />
        </el-select>
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="filters.recordType" clearable placeholder="全部" style="width: 100px">
          <el-option label="支付" :value="1" />
          <el-option label="退款" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 110px">
          <el-option label="处理中" :value="1" />
          <el-option label="成功" :value="2" />
          <el-option label="失败" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无支付明细">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="170" />
      <el-table-column prop="bizType" label="业务" width="110">
        <template #default="{ row }">{{ bizTypeLabel(row.bizType) }}</template>
      </el-table-column>
      <el-table-column prop="channelText" label="渠道" width="110" />
      <el-table-column prop="recordTypeText" label="类型" width="80" />
      <el-table-column prop="amount" label="金额" width="110">
        <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
      </el-table-column>
      <el-table-column prop="statusText" label="状态" width="90" />
      <el-table-column prop="tradeNo" label="渠道流水号" min-width="160" show-overflow-tooltip />
      <el-table-column prop="refundNo" label="退款单号" min-width="150" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" min-width="170" />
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
