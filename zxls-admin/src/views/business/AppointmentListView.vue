<script setup>
import { reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { adminChangeAppointmentTime, getAppointmentPage } from '@/api/modules/appointment-overview'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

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

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const changeVisible = ref(false)
const changeLoading = ref(false)
const changeFormRef = ref()
const changeTarget = ref(null)
const changeForm = reactive({
  orderId: null,
  appointTime: '',
  remark: '',
})

const changeRules = {
  appointTime: [{ required: true, message: '请选择新预约时间', trigger: 'change' }],
}

const filters = reactive({
  dateRange: [],
  practitionerId: '',
  keyword: '',
  // 全部：查全部订单；无预约时间的图文单按创建时间归入日历/列表
  orderStatus: '',
})

const route = useRoute()

function applyDayFilter(day) {
  if (!day || !/^\d{4}-\d{2}-\d{2}$/.test(day)) return
  filters.dateRange = [`${day} 00:00:00`, `${day} 23:59:59`]
  pageNum.value = 1
  loadData()
}

watch(
  () => route.query.day,
  (day) => {
    if (day) applyDayFilter(String(day))
    else if (!filters.dateRange?.length) loadData()
  },
  { immediate: true },
)

function orderStatusLabel(status) {
  return ORDER_STATUS_MAP[status]?.label || '未知'
}

function orderStatusType(status) {
  return ORDER_STATUS_MAP[status]?.type || 'info'
}

function resolveOrderStatusParam() {
  if (filters.orderStatus === '' || filters.orderStatus == null) return undefined
  const status = Number(filters.orderStatus)
  return Number.isFinite(status) ? status : undefined
}

function buildQueryParams() {
  const params = {
    page: pageNum.value,
    limit: pageSize.value,
    orderStatus: resolveOrderStatusParam(),
    keyword: filters.keyword?.trim() || undefined,
  }
  if (filters.practitionerId) {
    params.practitionerId = Number(filters.practitionerId)
  }
  if (filters.dateRange?.length === 2) {
    params.appointTimeStart = filters.dateRange[0]
    params.appointTimeEnd = filters.dateRange[1]
  }
  return params
}

async function loadData() {
  loading.value = true
  try {
    const data = await getAppointmentPage(buildQueryParams())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载预约列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { dateRange: [], practitionerId: '', keyword: '', orderStatus: '' })
  pageNum.value = 1
  loadData()
}

function canChangeTime(row) {
  return row.orderStatus === 1
}

function openChangeTime(row) {
  changeTarget.value = row
  Object.assign(changeForm, {
    orderId: row.orderId,
    appointTime: row.appointTime || '',
    remark: '',
  })
  changeVisible.value = true
}

async function submitChangeTime() {
  const valid = await validateForm(changeFormRef)
  if (!valid) return
  changeLoading.value = true
  try {
    await adminChangeAppointmentTime({
      orderId: changeForm.orderId,
      appointTime: changeForm.appointTime,
      remark: changeForm.remark.trim() || undefined,
    })
    showSuccess('改约成功')
    changeVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '改约失败')
  } finally {
    changeLoading.value = false
  }
}
</script>

<template>
  <el-card shadow="never" class="page-card">
    <el-form :inline="true" class="search-grid">
      <el-form-item label="预约日期">
        <el-date-picker
          v-model="filters.dateRange"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="律师姓名 / 手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="filters.orderStatus" clearable placeholder="全部" style="width: 130px">
          <el-option label="全部" value="" />
          <el-option v-for="(item, key) in ORDER_STATUS_MAP" :key="key" :label="item.label" :value="Number(key)" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无预约">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="appointTime" label="预约/下单时间" min-width="170" />
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="orderStatus" label="订单状态" width="110">
        <template #default="{ row }">
          <el-tag :type="orderStatusType(row.orderStatus)">{{ row.orderStatusText || orderStatusLabel(row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canChangeTime(row)" link type="primary" @click="openChangeTime(row)">改约</el-button>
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

    <AppDialog v-model="changeVisible" title="管理端改约" width="520px" :loading="changeLoading" @confirm="submitChangeTime">
      <el-form ref="changeFormRef" :model="changeForm" :rules="changeRules" label-width="110px">
        <el-form-item label="订单号">
          <el-input :model-value="changeTarget?.orderNo" disabled />
        </el-form-item>
        <el-form-item label="当前预约">
          <el-input :model-value="changeTarget?.appointTime" disabled />
        </el-form-item>
        <el-form-item label="新预约时间" prop="appointTime">
          <el-date-picker
            v-model="changeForm.appointTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择新预约时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="改期备注">
          <el-input v-model="changeForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
