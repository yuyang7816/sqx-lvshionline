<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { auditLogoff, getLogoffPage } from '@/api/modules/logoff'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const STATUS_MAP = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已通过', type: 'success' },
  2: { label: '已驳回', type: 'danger' },
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({ status: 0, phone: '' })

const rejectVisible = ref(false)
const rejectLoading = ref(false)
const rejectId = ref(null)
const rejectRemark = ref('')

async function loadData() {
  loading.value = true
  try {
    const data = await getLogoffPage({
      page: pageNum.value,
      limit: pageSize.value,
      status: filters.status === '' ? undefined : filters.status,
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

async function handleApprove(row) {
  await confirmAction(`确认通过用户 ${row.phone || row.userId} 的注销申请？通过后账号将被禁用。`)
  loading.value = true
  try {
    await auditLogoff({ id: row.id, status: 1, auditRemark: '审核通过' })
    showSuccess('已通过并执行注销')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '操作失败')
  } finally {
    loading.value = false
  }
}

function openReject(row) {
  rejectId.value = row.id
  rejectRemark.value = ''
  rejectVisible.value = true
}

async function handleReject() {
  if (!rejectRemark.value.trim()) {
    showError('请填写驳回原因')
    return
  }
  rejectLoading.value = true
  try {
    await auditLogoff({ id: rejectId.value, status: 2, auditRemark: rejectRemark.value.trim() })
    showSuccess('已驳回')
    rejectVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '操作失败')
  } finally {
    rejectLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header"><strong>注销审核</strong></div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无注销申请">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column prop="userName" label="昵称" min-width="100" />
      <el-table-column prop="reason" label="原因" min-width="160" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="STATUS_MAP[row.status]?.type || 'info'">{{ STATUS_MAP[row.status]?.label || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="160" />
      <el-table-column prop="auditRemark" label="审核备注" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button link type="primary" @click="handleApprove(row)">通过</el-button>
            <el-button link type="danger" @click="openReject(row)">驳回</el-button>
          </template>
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

    <AppDialog v-model="rejectVisible" title="驳回注销申请" :loading="rejectLoading" @confirm="handleReject">
      <el-input v-model="rejectRemark" type="textarea" :rows="4" maxlength="200" show-word-limit placeholder="请填写驳回原因" />
    </AppDialog>
  </el-card>
</template>
