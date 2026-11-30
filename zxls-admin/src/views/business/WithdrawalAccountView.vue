<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { withdrawalAccountApi } from '@/api/modules/withdrawal-account'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'userId', label: '用户ID', width: 100 },
  { prop: 'accountName', label: '账户名称', minWidth: 140 },
  { prop: 'accountNumber', label: '账号', minWidth: 160 },
  { prop: 'type', label: '类型', width: 100 },
]
</script>

<template>
  <CrudPage
    title="提现账户"
    :api="withdrawalAccountApi"
    :columns="columns"
    :show-create="false"
    :show-edit="false"
    :show-delete="false"
  />
</template>
