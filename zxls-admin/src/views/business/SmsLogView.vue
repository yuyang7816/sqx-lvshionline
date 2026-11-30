<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { getVerifyCodePage } from '@/api/modules/verify-code'
import { showError } from '@/utils/modal'

const STATUS_MAP = {
  1: { label: '未使用', type: 'info' },
  2: { label: '已使用', type: 'success' },
}

const SEND_STATUS_MAP = {
  1: { label: '成功', type: 'success' },
  2: { label: '失败', type: 'danger' },
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  phone: '',
  status: '',
})

function statusLabel(status) {
  return STATUS_MAP[status]?.label || '-'
}

function statusType(status) {
  return STATUS_MAP[status]?.type || 'info'
}

function sendStatusLabel(status) {
  return SEND_STATUS_MAP[status]?.label || '-'
}

function sendStatusType(status) {
  return SEND_STATUS_MAP[status]?.type || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const data = await getVerifyCodePage({
      page: pageNum.value,
      limit: pageSize.value,
      phone: filters.phone || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载验证码记录失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { phone: '', status: '' })
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <el-form :inline="true" class="search-grid">
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable placeholder="手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="使用状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option label="未使用" :value="1" />
          <el-option label="已使用" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无发送记录">
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column prop="code" label="验证码" width="100" />
      <el-table-column prop="bizCode" label="业务标识" width="110" />
      <el-table-column label="使用状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发送状态" width="100">
        <template #default="{ row }">
          <el-tag :type="sendStatusType(row.sendStatus)" size="small">{{ sendStatusLabel(row.sendStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="failReason" label="失败原因" min-width="140" show-overflow-tooltip />
      <el-table-column prop="expireTime" label="过期时间" min-width="170" />
      <el-table-column prop="createTime" label="发送时间" min-width="170" />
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
