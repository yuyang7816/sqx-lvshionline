<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getVipOrderPage } from '@/api/modules/vip-order'
import { showError } from '@/utils/modal'

const ORDER_STATUS = {
  0: { label: '待支付', type: 'warning' },
  1: { label: '已支付', type: 'success' },
  2: { label: '已取消', type: 'info' },
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  orderNo: '',
  phone: '',
  targetRole: '',
  orderStatus: 1,
})

async function loadData() {
  loading.value = true
  try {
    const data = await getVipOrderPage({
      page: pageNum.value,
      limit: pageSize.value,
      orderNo: filters.orderNo || undefined,
      phone: filters.phone || undefined,
      targetRole: filters.targetRole === '' ? undefined : filters.targetRole,
      orderStatus: filters.orderStatus === '' ? undefined : filters.orderStatus,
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

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header"><strong>VIP订单 / 在期会员</strong></div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="订单号">
        <el-input v-model="filters.orderNo" clearable placeholder="订单号" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable placeholder="用户手机号" />
      </el-form-item>
      <el-form-item label="所属端">
        <el-select v-model="filters.targetRole" clearable placeholder="全部">
          <el-option label="用户端" :value="1" />
          <el-option label="律师端" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="filters.orderStatus" clearable placeholder="全部">
          <el-option label="待支付" :value="0" />
          <el-option label="已支付" :value="1" />
          <el-option label="已取消" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无VIP订单">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="160" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column prop="userName" label="昵称" min-width="100" />
      <el-table-column label="端" width="90">
        <template #default="{ row }">{{ row.targetRole === 2 ? '律师' : '用户' }}</template>
      </el-table-column>
      <el-table-column prop="planName" label="套餐" min-width="120" />
      <el-table-column prop="amount" label="金额" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="ORDER_STATUS[row.orderStatus]?.type || 'info'">
            {{ ORDER_STATUS[row.orderStatus]?.label || '未知' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payTime" label="支付时间" min-width="160" />
      <el-table-column label="用户会员到期" min-width="160">
        <template #default="{ row }">{{ row.vipExpireTime || '-' }}</template>
      </el-table-column>
      <el-table-column label="律师会员到期" min-width="160">
        <template #default="{ row }">{{ row.practitionerVipExpireTime || '-' }}</template>
      </el-table-column>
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
