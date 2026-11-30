<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import {
  auditIndentRefundApi,
  getIndentRefundInfo,
  getIndentRefundPage,
} from '@/api/modules/indent-refund'
import { exportCsv } from '@/utils/exportCsv'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

/** 订单状态：6退款中 7已退款 */
const ORDER_STATUS_MAP = {
  6: { label: '退款中', type: 'warning' },
  7: { label: '已退款', type: 'success' },
}

/** 咨询类型：1图文 2电话 */
const CONSULT_TYPE_MAP = {
  1: '图文咨询',
  2: '电话咨询',
}

const loading = ref(false)
const tableData = ref([])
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
const rejectForm = reactive({ rejectReason: '' })

const rejectRules = {
  rejectReason: [{ required: true, message: '请填写拒绝原因', trigger: 'blur' }],
}

const filters = reactive({
  keyword: '',
  orderNo: '',
  orderStatus: '',
})

function orderStatusLabel(status) {
  return ORDER_STATUS_MAP[status]?.label || '未知'
}

function orderStatusType(status) {
  return ORDER_STATUS_MAP[status]?.type || 'info'
}

function consultTypeLabel(type) {
  return CONSULT_TYPE_MAP[type] || '未知'
}

function formatAmount(amount) {
  if (amount == null || amount === '') return '-'
  return `¥${Number(amount).toFixed(2)}`
}

async function loadData() {
  loading.value = true
  try {
    const data = await getIndentRefundPage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
      orderNo: filters.orderNo || undefined,
      orderStatus: filters.orderStatus === '' ? undefined : Number(filters.orderStatus),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载退款审核列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { keyword: '', orderNo: '', orderStatus: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getIndentRefundInfo(row.orderId)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function handleApprove(row) {
  await confirmAction(`确认同意订单「${row.orderNo}」的退款申请吗？`, '同意退款')
  loading.value = true
  try {
    await auditIndentRefundApi({ id: row.orderId, pass: true })
    showSuccess('已同意退款，资金将按原支付渠道退回')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '同意退款失败')
  } finally {
    loading.value = false
  }
}

function openReject(row) {
  rejectTargetId.value = row.orderId
  rejectForm.rejectReason = ''
  rejectVisible.value = true
}

async function submitReject() {
  const valid = await validateForm(rejectFormRef)
  if (!valid) return
  rejectLoading.value = true
  try {
    await auditIndentRefundApi({
      id: rejectTargetId.value,
      pass: false,
      rejectReason: rejectForm.rejectReason.trim(),
    })
    showSuccess('已拒绝退款申请')
    rejectVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '拒绝失败')
  } finally {
    rejectLoading.value = false
  }
}

function canAudit(row) {
  return row.orderStatus === 6
}

async function handleExport() {
  try {
    const data = await getIndentRefundPage({
      page: 1,
      limit: 1000,
      keyword: filters.keyword || undefined,
      orderNo: filters.orderNo || undefined,
      orderStatus: filters.orderStatus === '' ? undefined : Number(filters.orderStatus),
    })
    exportCsv(
      '退款审核.csv',
      ['订单号', '用户手机号', '用户昵称', '律师', '咨询类型', '实付金额', '原支付渠道', '退款原因', '订单状态', '拒绝原因', '下单时间', '更新时间'],
      (data.list || []).map((row) => [
        row.orderNo,
        row.userPhone || '',
        row.userName || '',
        row.practitionerName || '',
        consultTypeLabel(row.consultType),
        row.payAmount ?? '',
        row.payChannelText || '',
        row.refundReason || '',
        orderStatusLabel(row.orderStatus),
        row.refundRejectReason || '',
        row.createTime || '',
        row.updateTime || '',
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
        <strong>订单退款审核</strong>
        <el-button @click="handleExport">导出 CSV</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input
          v-model="filters.keyword"
          clearable
          placeholder="订单号 / 用户手机号"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="订单号">
        <el-input
          v-model="filters.orderNo"
          clearable
          placeholder="订单号"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="filters.orderStatus" clearable placeholder="全部">
          <el-option label="退款中" :value="6" />
          <el-option label="已退款" :value="7" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无退款申请">
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="userPhone" label="用户手机号" min-width="130" />
      <el-table-column prop="userName" label="用户昵称" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="consultType" label="咨询类型" width="100">
        <template #default="{ row }">{{ consultTypeLabel(row.consultType) }}</template>
      </el-table-column>
      <el-table-column prop="payAmount" label="实付金额" width="110">
        <template #default="{ row }">{{ formatAmount(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column prop="payChannelText" label="原支付渠道" width="110">
        <template #default="{ row }">{{ row.payChannelText || '-' }}</template>
      </el-table-column>
      <el-table-column prop="refundReason" label="退款原因" min-width="160" show-overflow-tooltip />
      <el-table-column prop="orderStatus" label="订单状态" width="100">
        <template #default="{ row }">
          <el-tag :type="orderStatusType(row.orderStatus)">
            {{ orderStatusLabel(row.orderStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="refundRejectReason" label="拒绝原因" min-width="140" show-overflow-tooltip />
      <el-table-column prop="createTime" label="下单时间" min-width="170" />
      <el-table-column prop="updateTime" label="更新时间" min-width="170" />
      <el-table-column label="操作" min-width="200" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <template v-if="canAudit(row)">
              <el-button link type="success" @click="handleApprove(row)">同意退款</el-button>
              <el-button link type="danger" @click="openReject(row)">拒绝</el-button>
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

    <el-dialog v-model="detailVisible" title="退款申请详情" width="720px" destroy-on-close>
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="orderStatusType(detail.orderStatus)">
              {{ orderStatusLabel(detail.orderStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户手机号">{{ detail.userPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="用户昵称">{{ detail.userName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="律师">{{ detail.practitionerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="咨询类型">{{ consultTypeLabel(detail.consultType) }}</el-descriptions-item>
          <el-descriptions-item label="委托人">{{ detail.patientName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">{{ formatAmount(detail.payAmount) }}</el-descriptions-item>
          <el-descriptions-item label="原支付渠道">{{ detail.payChannelText || '-' }}</el-descriptions-item>
          <el-descriptions-item label="渠道交易号">{{ detail.payTradeNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款单号">{{ detail.refundNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="渠道退款号">{{ detail.refundTradeNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款时间">{{ detail.refundTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预约时间" :span="2">{{ detail.appointTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="问题描述" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款原因" :span="2">{{ detail.refundReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="拒绝原因" :span="2">{{ detail.refundRejectReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ detail.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ detail.updateTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <AppDialog
      v-model="rejectVisible"
      title="拒绝退款申请"
      width="520px"
      :loading="rejectLoading"
      @confirm="submitReject"
    >
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules" label-width="96px">
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            placeholder="请填写拒绝原因"
          />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
