<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'userId', label: '用户ID', width: 100 },
  { prop: 'title', label: '标题', minWidth: 140 },
  { prop: 'amount', label: '金额', width: 100 },
  { prop: 'transactionType', label: '交易类型', width: 100 },
  { prop: 'direction', label: '方向', width: 80 },
  { prop: 'status', label: '状态', width: 80 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage
    title="钱包流水"
    :api="userWalletTransactionApi"
    :columns="columns"
    :show-create="false"
    :show-edit="false"
    :show-delete="false"
  />
</template>
