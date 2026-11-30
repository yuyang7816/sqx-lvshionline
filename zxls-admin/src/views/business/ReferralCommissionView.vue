<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import CrudPage from '@/components/common/CrudPage.vue'
import { referralCommissionApi } from '@/api/modules/referral-commission'
import { exportCsv } from '@/utils/exportCsv'
import { showError } from '@/utils/modal'

const route = useRoute()
const pageRef = ref()
const userId = route.query.userId ? Number(route.query.userId) : undefined
const defaultQuery = userId ? { userId } : {}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'userId', label: '用户ID', width: 100 },
  { prop: 'orderId', label: '订单ID', width: 100 },
  {
    prop: 'sourceType',
    label: '来源',
    width: 100,
    formatter: (row) => (row.sourceType === 2 ? '会员订单' : '咨询订单'),
  },
  {
    prop: 'level',
    label: '层级',
    width: 80,
    formatter: (row) => (row.level === 2 ? '二级' : row.level === 1 ? '一级' : '-'),
  },
  { prop: 'amount', label: '佣金', width: 100 },
  { prop: 'rate', label: '比例', width: 80 },
  {
    prop: 'type',
    label: '类型',
    width: 100,
    formatter: (row) => (row.type === 0 ? '提现' : '订单佣金'),
  },
  { prop: 'title', label: '标题', minWidth: 140 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]

async function handleExport() {
  try {
    const data = await referralCommissionApi.page({ page: 1, limit: 1000, ...defaultQuery })
    exportCsv(
      '分销佣金.csv',
      ['来源', '层级', '佣金', '比例', '类型', '标题', '创建时间'],
      (data.list || []).map((row) => [
        row.sourceType === 2 ? '会员订单' : '咨询订单',
        row.level === 2 ? '二级' : row.level === 1 ? '一级' : '',
        row.amount,
        row.rate,
        row.type === 0 ? '提现' : '订单佣金',
        row.title || '',
        row.createTime || '',
      ]),
    )
  } catch (error) {
    showError(error?.msg || error?.message || '导出失败')
  }
}

onMounted(() => {
  pageRef.value?.loadData?.()
})
</script>

<template>
  <CrudPage
    ref="pageRef"
    title="分销佣金"
    :api="referralCommissionApi"
    :columns="columns"
    :default-query="defaultQuery"
    :show-create="false"
    :show-edit="false"
    :show-delete="false"
  >
    <template #toolbar>
      <div style="margin-bottom: 12px">
        <el-button @click="handleExport">导出 CSV</el-button>
        <span v-if="userId" style="margin-left: 12px; color: var(--el-text-color-secondary)">
          已按当前用户筛选
        </span>
      </div>
    </template>
  </CrudPage>
</template>
