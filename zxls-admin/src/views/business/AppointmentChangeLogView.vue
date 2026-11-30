<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getAppointmentChangeLogPage } from '@/api/modules/appointment-overview'
import { showError } from '@/utils/modal'

const OPERATOR_TYPE_MAP = {
  practitioner: '律师',
  admin: '管理员',
}

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  orderNo: '',
  phone: '',
  operatorType: '',
})

function operatorTypeLabel(type) {
  return OPERATOR_TYPE_MAP[type] || type || '-'
}

function buildQueryParams() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    orderNo: filters.orderNo || undefined,
    phone: filters.phone || undefined,
    operatorType: filters.operatorType || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getAppointmentChangeLogPage(buildQueryParams())
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载改约记录失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { orderNo: '', phone: '', operatorType: '' })
  pageNum.value = 1
  loadData()
}

function goOrder(row) {
  if (!row?.orderId && !row?.orderNo) return
  router.push({
    path: '/orders',
    query: row.orderNo ? { keyword: row.orderNo } : { orderId: row.orderId },
  })
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <el-form :inline="true" class="search-grid">
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="订单号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable placeholder="用户手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="操作人类型">
        <el-select v-model="filters.operatorType" clearable placeholder="全部" style="width: 130px">
          <el-option label="律师" value="practitioner" />
          <el-option label="管理员" value="admin" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无改约记录">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="160">
        <template #default="{ row }">
          <el-button v-if="row.orderNo || row.orderId" link type="primary" @click="goOrder(row)">
            {{ row.orderNo || row.orderId }}
          </el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="userPhone" label="用户手机" min-width="120" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="oldAppointTime" label="原预约时间" min-width="170" />
      <el-table-column prop="newAppointTime" label="新预约时间" min-width="170" />
      <el-table-column label="操作人类型" width="110">
        <template #default="{ row }">{{ operatorTypeLabel(row.operatorType) }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      <el-table-column prop="createTime" label="改约时间" min-width="170" />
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
