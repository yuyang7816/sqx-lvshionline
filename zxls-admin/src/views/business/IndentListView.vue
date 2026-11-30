<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import {
  forceIndentAction,
  getIndentInfo,
  getIndentPage,
  updateIndentRemark,
} from '@/api/modules/indent'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'
import { exportCsv } from '@/utils/exportCsv'

/** 订单状态：0-7 */
const ORDER_STATUS_MAP = {
  0: { label: '待付款', type: 'info' },
  1: { label: '待咨询', type: 'primary' },
  2: { label: '咨询中', type: 'warning' },
  3: { label: '待评价', type: 'warning' },
  4: { label: '已完成', type: 'success' },
  5: { label: '已取消', type: 'info' },
  6: { label: '退款中', type: 'danger' },
  7: { label: '已退款', type: 'success' },
}

const CONSULT_TYPE_MAP = { 1: '图文咨询', 2: '电话咨询' }
const SETTLEMENT_MAP = {
  0: { label: '未结算', type: 'warning' },
  1: { label: '已结算', type: 'success' },
}

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''

const hasIndentBtnPerm = computed(() => (
  isAuth('indent:info') || isAuth('indent:remark') || isAuth('indent:force:cancel') || isAuth('indent:force:finish')
))

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const remarkVisible = ref(false)
const remarkLoading = ref(false)
const remarkFormRef = ref()
const remarkTargetId = ref(null)
const remarkForm = reactive({ adminRemark: '' })

const forceVisible = ref(false)
const forceLoading = ref(false)
const forceFormRef = ref()
const forceTargetId = ref(null)
const forceForm = reactive({ action: 'cancel', remark: '' })

const filters = reactive({
  keyword: '',
  orderNo: '',
  orderStatus: '',
  consultType: '',
  settlementStatus: '',
})

const remarkRules = {
  adminRemark: [{ required: true, message: '请填写运营备注', trigger: 'blur' }],
}

const forceRules = {
  remark: [{ required: true, message: '请填写操作备注', trigger: 'blur' }],
}

function orderStatusLabel(status) {
  return ORDER_STATUS_MAP[status]?.label || detail.value?.orderStatusText || '未知'
}

function orderStatusType(status) {
  return ORDER_STATUS_MAP[status]?.type || 'info'
}

function consultTypeLabel(type) {
  return CONSULT_TYPE_MAP[type] || detail.value?.consultTypeText || '未知'
}

function settlementLabel(status) {
  return SETTLEMENT_MAP[status]?.label || (status == null ? '未结算' : String(status))
}

function settlementType(status) {
  return SETTLEMENT_MAP[status]?.type || 'info'
}

function formatAmount(amount) {
  if (amount == null || amount === '') return '-'
  return `¥${Number(amount).toFixed(2)}`
}

function parseImages(value) {
  if (!value) return []
  if (Array.isArray(value)) return value
  try {
    const parsed = JSON.parse(value)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function buildQuery(extra = {}) {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    keyword: filters.keyword || undefined,
    orderNo: filters.orderNo || undefined,
    orderStatus: filters.orderStatus === '' ? undefined : Number(filters.orderStatus),
    consultType: filters.consultType === '' ? undefined : Number(filters.consultType),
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
    showError(error?.msg || error?.message || '加载订单列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, {
    keyword: '',
    orderNo: '',
    orderStatus: '',
    consultType: '',
    settlementStatus: '',
  })
  pageNum.value = 1
  loadData()
}

async function handleExport() {
  try {
    const data = await getIndentPage(buildQuery({ page: 1, limit: 1000 }))
    exportCsv(
      '咨询订单.csv',
      ['订单号', '用户', '律师', '咨询类型', '金额', '状态', '结算', '创建时间'],
      (data.list || []).map((row) => [
        row.orderNo,
        row.userName || row.userPhone || row.userId,
        row.practitionerName || row.practitionerId,
        CONSULT_TYPE_MAP[row.consultType] || row.consultType,
        row.payAmount ?? row.amount,
        ORDER_STATUS_MAP[row.orderStatus]?.label || row.orderStatus,
        settlementLabel(row.settlementStatus),
        row.createTime || '',
      ]),
    )
  } catch (error) {
    showError(error?.msg || error?.message || '导出失败')
  }
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getIndentInfo(row.orderId)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function openRemark(row) {
  remarkTargetId.value = row.orderId
  remarkForm.adminRemark = row.adminRemark || ''
  remarkVisible.value = true
}

async function submitRemark() {
  const valid = await validateForm(remarkFormRef)
  if (!valid) return
  remarkLoading.value = true
  try {
    await updateIndentRemark({
      id: remarkTargetId.value,
      adminRemark: remarkForm.adminRemark.trim(),
    })
    showSuccess('运营备注已更新')
    remarkVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '更新备注失败')
  } finally {
    remarkLoading.value = false
  }
}

function openForce(row, action) {
  forceTargetId.value = row.orderId
  forceForm.action = action
  forceForm.remark = ''
  forceVisible.value = true
}

async function submitForce() {
  const valid = await validateForm(forceFormRef)
  if (!valid) return
  const actionText = forceForm.action === 'cancel' ? '强制取消' : '强制结束'
  await confirmAction(`确认${actionText}该订单吗？`, actionText)
  forceLoading.value = true
  try {
    await forceIndentAction({
      id: forceTargetId.value,
      action: forceForm.action,
      remark: forceForm.remark.trim(),
    })
    showSuccess(`${actionText}成功`)
    forceVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || `${actionText}失败`)
  } finally {
    forceLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>全量订单</strong>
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
      <el-form-item label="订单状态">
        <el-select v-model="filters.orderStatus" clearable placeholder="全部" style="width: 130px">
          <el-option v-for="(item, key) in ORDER_STATUS_MAP" :key="key" :label="item.label" :value="Number(key)" />
        </el-select>
      </el-form-item>
      <el-form-item label="咨询类型">
        <el-select v-model="filters.consultType" clearable placeholder="全部" style="width: 120px">
          <el-option label="图文咨询" :value="1" />
          <el-option label="电话咨询" :value="2" />
        </el-select>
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

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无订单">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="consultType" label="类型" width="100">
        <template #default="{ row }">{{ consultTypeLabel(row.consultType) }}</template>
      </el-table-column>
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
      <el-table-column prop="payChannelText" label="支付渠道" width="110">
        <template #default="{ row }">{{ row.payChannelText || '-' }}</template>
      </el-table-column>
      <el-table-column prop="orderStatus" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="orderStatusType(row.orderStatus)">{{ orderStatusLabel(row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="settlementStatus" label="结算" width="90">
        <template #default="{ row }">
          <el-tag :type="settlementType(row.settlementStatus)">{{ settlementLabel(row.settlementStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="appointTime" label="预约时间" min-width="170" />
      <el-table-column prop="createTime" label="下单时间" min-width="170" />
      <el-table-column label="操作" min-width="260" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('indent:info') || !hasIndentBtnPerm" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="isAuth('indent:remark') || !hasIndentBtnPerm" link type="primary" @click="openRemark(row)">写备注</el-button>
            <el-button v-if="isAuth('indent:force:cancel') || !hasIndentBtnPerm" link type="warning" @click="openForce(row, 'cancel')">强制取消</el-button>
            <el-button v-if="isAuth('indent:force:finish') || !hasIndentBtnPerm" link type="danger" @click="openForce(row, 'finish')">强制结束</el-button>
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

    <el-dialog v-model="detailVisible" title="订单详情" width="760px" destroy-on-close>
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="orderStatusType(detail.orderStatus)">{{ orderStatusLabel(detail.orderStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户">{{ detail.userName || '-' }}（{{ detail.userPhone || '-' }}）</el-descriptions-item>
          <el-descriptions-item label="律师">{{ detail.practitionerName || '-' }}（{{ detail.practitionerPhone || '-' }}）</el-descriptions-item>
          <el-descriptions-item label="咨询类型">{{ consultTypeLabel(detail.consultType) }}</el-descriptions-item>
          <el-descriptions-item label="委托人">{{ detail.patientName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="原价">{{ formatAmount(detail.originalAmount) }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">{{ formatAmount(detail.payAmount) }}</el-descriptions-item>
          <el-descriptions-item label="平台抽成">{{ formatAmount(detail.platformCommission) }}</el-descriptions-item>
          <el-descriptions-item label="律师收入">{{ formatAmount(detail.practitionerIncome) }}</el-descriptions-item>
          <el-descriptions-item label="一级分佣">{{ formatAmount(detail.firstCommission) }}</el-descriptions-item>
          <el-descriptions-item label="二级分佣">{{ formatAmount(detail.secondCommission) }}</el-descriptions-item>
          <el-descriptions-item label="结算状态">
            <el-tag :type="settlementType(detail.settlementStatus)">{{ settlementLabel(detail.settlementStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付渠道">{{ detail.payChannelText || '-' }}</el-descriptions-item>
          <el-descriptions-item label="渠道交易号" :span="2">{{ detail.payTradeNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ detail.payTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="优惠券抵扣">{{ formatAmount(detail.couponAmount) }}</el-descriptions-item>
          <el-descriptions-item label="会员折扣">{{ formatAmount(detail.vipDiscountAmount) }}</el-descriptions-item>
          <el-descriptions-item label="预约时间" :span="2">{{ detail.appointTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="问题描述" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="问题图片" :span="2">
            <div v-if="parseImages(detail.imagesJson).length" class="image-list">
              <el-image
                v-for="(url, index) in parseImages(detail.imagesJson)"
                :key="index"
                :src="url"
                :preview-src-list="parseImages(detail.imagesJson)"
                fit="cover"
                style="width: 64px; height: 64px"
              />
            </div>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="退款原因" :span="2">{{ detail.refundReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款单号">{{ detail.refundNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="渠道退款号">{{ detail.refundTradeNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款时间">{{ detail.refundTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="拒绝退款原因" :span="2">{{ detail.refundRejectReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="运营备注" :span="2">{{ detail.adminRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ detail.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ detail.updateTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <AppDialog v-model="remarkVisible" title="写运营备注" width="520px" :loading="remarkLoading" @confirm="submitRemark">
      <el-form ref="remarkFormRef" :model="remarkForm" :rules="remarkRules" label-width="96px">
        <el-form-item label="运营备注" prop="adminRemark">
          <el-input v-model="remarkForm.adminRemark" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="请填写运营备注" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="forceVisible"
      :title="forceForm.action === 'cancel' ? '强制取消订单' : '强制结束订单'"
      width="520px"
      :loading="forceLoading"
      @confirm="submitForce"
    >
      <el-form ref="forceFormRef" :model="forceForm" :rules="forceRules" label-width="96px">
        <el-form-item label="操作原因" prop="remark">
          <el-input v-model="forceForm.remark" type="textarea" :rows="4" maxlength="200" show-word-limit placeholder="请填写强制操作原因（必填，用于审计）" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
