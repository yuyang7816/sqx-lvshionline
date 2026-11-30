<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import {
  confirmWithdrawRecordApi,
  getWithdrawRecordInfo,
  getWithdrawRecordPage,
} from '@/api/modules/withdraw-record'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { exportCsv } from '@/utils/exportCsv'

/** 提现状态：1待审核 2已到账 3已驳回 */
const WITHDRAW_STATUS_MAP = {
  1: { label: '待审核', type: 'warning' },
  2: { label: '已到账', type: 'success' },
  3: { label: '已驳回', type: 'danger' },
}

/** 提现账户类型：1微信 2支付宝 */
const ACCOUNT_TYPE_MAP = {
  1: '微信',
  2: '支付宝',
}

/** 账本：1用户零钱 2律师/分销收益 */
const WALLET_TYPE_MAP = {
  1: '用户零钱',
  2: '律师收益',
}

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''
const loading = ref(false)
const rawList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const rejectVisible = ref(false)
const rejectLoading = ref(false)
const rejectFormRef = ref()
const rejectTargetId = ref(null)
const rejectForm = reactive({ reason: '' })

const rejectRules = {
  reason: [{ required: true, message: '请填写驳回原因', trigger: 'blur' }],
}

const filters = reactive({
  status: '',
  walletType: '',
})

const tableData = computed(() => {
  let list = rawList.value
  if (filters.status !== '') {
    list = list.filter((row) => row.status === Number(filters.status))
  }
  return list
})

function withdrawStatusLabel(status) {
  return WITHDRAW_STATUS_MAP[status]?.label || '未知'
}

function withdrawStatusType(status) {
  return WITHDRAW_STATUS_MAP[status]?.type || 'info'
}

function accountTypeLabel(type) {
  return ACCOUNT_TYPE_MAP[type] || '未知'
}

function walletTypeLabel(type) {
  return WALLET_TYPE_MAP[type] || (type != null ? `账本${type}` : '-')
}

function formatAmount(amount) {
  if (amount == null || amount === '') return '-'
  return `¥${Number(amount).toFixed(2)}`
}

function userPhone(row) {
  return row.userEntity?.phone || row.phone || '-'
}

function userName(row) {
  return row.userEntity?.userName || '-'
}

function accountDisplay(row) {
  return row.accountMask || row.accountNumber || '-'
}

async function loadData() {
  loading.value = true
  try {
    const data = await getWithdrawRecordPage({
      page: pageNum.value,
      limit: pageSize.value,
      walletType: filters.walletType === '' ? undefined : Number(filters.walletType),
      userId: routeUserId ? Number(routeUserId) : undefined,
    })
    rawList.value = data.list
    total.value = data.total
  } catch (error) {
    rawList.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载提现审核列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.status = ''
  filters.walletType = ''
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getWithdrawRecordInfo(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function handleApprove(row) {
  await confirmAction(
    `确认已通过线下打款，标记用户「${userPhone(row)}」提现 ¥${Number(row.amount).toFixed(2)} 为已到账吗？`,
    '审核通过',
  )
  loading.value = true
  try {
    await confirmWithdrawRecordApi({ id: row.id, status: 2 })
    showSuccess('审核通过，提现已标记为已到账')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '审核通过失败')
  } finally {
    loading.value = false
  }
}

function openReject(row) {
  rejectTargetId.value = row.id
  rejectForm.reason = ''
  rejectVisible.value = true
}

async function submitReject() {
  const valid = await validateForm(rejectFormRef)
  if (!valid) return
  rejectLoading.value = true
  try {
    await confirmWithdrawRecordApi({
      id: rejectTargetId.value,
      status: 3,
      reason: rejectForm.reason.trim(),
    })
    showSuccess('已驳回提现申请，余额已退回用户钱包')
    rejectVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '驳回失败')
  } finally {
    rejectLoading.value = false
  }
}

function canAudit(row) {
  return row.status === 1
}

async function handleExport() {
  try {
    const data = await getWithdrawRecordPage({
      page: 1,
      limit: 1000,
      walletType: filters.walletType === '' ? undefined : Number(filters.walletType),
      userId: routeUserId ? Number(routeUserId) : undefined,
    })
    let list = data.list || []
    if (filters.status !== '') {
      list = list.filter((row) => row.status === Number(filters.status))
    }
    exportCsv(
      '提现记录.csv',
      ['用户手机', '昵称', '账本', '金额', '手续费', '到账金额', '状态', '申请时间'],
      list.map((row) => [
        userPhone(row),
        userName(row),
        walletTypeLabel(row.walletType),
        row.amount,
        row.serviceFee,
        row.actualAmount,
        withdrawStatusLabel(row.status),
        row.createTime || row.withdrawTime || '',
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
        <strong>提现审核</strong>
        <el-button @click="handleExport">导出 CSV</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="提现状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="待审核" :value="1" />
          <el-option label="已到账" :value="2" />
          <el-option label="已驳回" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="账本类型">
        <el-select v-model="filters.walletType" clearable placeholder="全部">
          <el-option label="用户零钱" :value="1" />
          <el-option label="律师收益" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无提现记录">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userPhone" label="用户手机号" min-width="130">
        <template #default="{ row }">{{ userPhone(row) }}</template>
      </el-table-column>
      <el-table-column prop="userName" label="用户昵称" min-width="100">
        <template #default="{ row }">{{ userName(row) }}</template>
      </el-table-column>
      <el-table-column label="账本" width="110">
        <template #default="{ row }">{{ walletTypeLabel(row.walletType) }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="提现金额" width="110">
        <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
      </el-table-column>
      <el-table-column prop="serviceFee" label="手续费" width="100">
        <template #default="{ row }">{{ formatAmount(row.serviceFee) }}</template>
      </el-table-column>
      <el-table-column prop="actualAmount" label="到账金额" width="110">
        <template #default="{ row }">{{ formatAmount(row.actualAmount) }}</template>
      </el-table-column>
      <el-table-column prop="accountType" label="账户类型" width="100">
        <template #default="{ row }">{{ accountTypeLabel(row.accountType) }}</template>
      </el-table-column>
      <el-table-column prop="accountMask" label="提现账号" min-width="140">
        <template #default="{ row }">{{ accountDisplay(row) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="提现状态" width="100">
        <template #default="{ row }">
          <el-tag :type="withdrawStatusType(row.status)">
            {{ row.statusText || withdrawStatusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reason" label="驳回原因" min-width="140" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" min-width="170" />
      <el-table-column prop="withdrawTime" label="到账时间" min-width="170" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <template v-if="canAudit(row)">
              <el-button link type="success" @click="handleApprove(row)">审核通过</el-button>
              <el-button link type="danger" @click="openReject(row)">驳回</el-button>
            </template>
          </el-space>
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

    <el-dialog v-model="detailVisible" title="提现申请详情" width="720px" destroy-on-close>
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="用户手机号">{{ userPhone(detail) }}</el-descriptions-item>
          <el-descriptions-item label="用户昵称">{{ userName(detail) }}</el-descriptions-item>
          <el-descriptions-item label="提现状态">
            <el-tag :type="withdrawStatusType(detail.status)">
              {{ detail.statusText || withdrawStatusLabel(detail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="账户类型">{{ accountTypeLabel(detail.accountType) }}</el-descriptions-item>
          <el-descriptions-item label="提现账号">{{ accountDisplay(detail) }}</el-descriptions-item>
          <el-descriptions-item label="提现金额">{{ formatAmount(detail.amount) }}</el-descriptions-item>
          <el-descriptions-item label="手续费">{{ formatAmount(detail.serviceFee) }}</el-descriptions-item>
          <el-descriptions-item label="到账金额">{{ formatAmount(detail.actualAmount) }}</el-descriptions-item>
          <el-descriptions-item label="驳回原因" :span="2">{{ detail.reason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ detail.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="到账时间">{{ detail.withdrawTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ detail.updateTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <AppDialog
      v-model="rejectVisible"
      title="驳回提现申请"
      width="520px"
      :loading="rejectLoading"
      @confirm="submitReject"
    >
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules" label-width="96px">
        <el-form-item label="驳回原因" prop="reason">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            placeholder="请填写驳回原因，用户可在提现记录中查看"
          />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
