<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getCouponUserPage, voidUserCouponApi } from '@/api/modules/coupon'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { exportCsv } from '@/utils/exportCsv'
import { validateForm } from '@/utils/form'

const STATUS_MAP = {
  0: { label: '未使用', type: 'success' },
  1: { label: '已使用', type: 'info' },
  2: { label: '已过期', type: 'warning' },
  3: { label: '已作废', type: 'danger' },
}

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  phone: '',
  status: '',
})

const voidVisible = ref(false)
const voidLoading = ref(false)
const voidFormRef = ref()
const voidTarget = ref(null)
const voidForm = reactive({ remark: '' })
const voidRules = {
  remark: [{ required: true, message: '请填写作废原因', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const data = await getCouponUserPage({
      page: pageNum.value,
      limit: pageSize.value,
      phone: filters.phone || undefined,
      userId: routeUserId || undefined,
      status: filters.status === '' ? undefined : filters.status,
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

function handleReset() {
  Object.assign(filters, { phone: '', status: '' })
  pageNum.value = 1
  loadData()
}

function canVoid(row) {
  return row.status === 0 || row.status === 2
}

function openVoid(row) {
  voidTarget.value = row
  voidForm.remark = ''
  voidVisible.value = true
}

async function submitVoid() {
  const valid = await validateForm(voidFormRef)
  if (!valid) return
  await confirmAction(`确认作废券「${voidTarget.value.name}」吗？`, '作废优惠券')
  voidLoading.value = true
  try {
    await voidUserCouponApi({
      id: voidTarget.value.id,
      remark: voidForm.remark.trim(),
    })
    showSuccess('已作废')
    voidVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '作废失败')
  } finally {
    voidLoading.value = false
  }
}

async function handleExport() {
  try {
    const data = await getCouponUserPage({
      page: 1,
      limit: 1000,
      phone: filters.phone || undefined,
      userId: routeUserId || undefined,
      status: filters.status === '' ? undefined : filters.status,
    })
    exportCsv(
      '用户优惠券台账.csv',
      ['手机号', '昵称', '券名称', '面额', '状态', '锁定订单', '过期时间', '领取时间'],
      (data.list || []).map((row) => [
        row.phone,
        row.userName,
        row.name,
        row.amount,
        STATUS_MAP[row.status]?.label || row.status,
        row.lockedOrderId || '',
        row.expireTime || '',
        row.createTime || '',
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
        <strong>用户优惠券台账</strong>
        <el-button @click="handleExport">导出 CSV</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="未使用" :value="0" />
          <el-option label="已使用" :value="1" />
          <el-option label="已过期" :value="2" />
          <el-option label="已作废" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无用户券">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column prop="userName" label="昵称" min-width="100" />
      <el-table-column prop="name" label="券名称" min-width="140" />
      <el-table-column label="会员专属" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.vipOnly === 1" type="warning" size="small">是</el-tag>
          <span v-else>否</span>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="面额" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="STATUS_MAP[row.status]?.type || 'info'">
            {{ STATUS_MAP[row.status]?.label || '未知' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lockedOrderId" label="锁定/核销订单" min-width="120" />
      <el-table-column prop="expireTime" label="过期时间" min-width="160" />
      <el-table-column prop="createTime" label="领取时间" min-width="160" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canVoid(row)" link type="danger" @click="openVoid(row)">作废</el-button>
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

    <AppDialog v-model="voidVisible" title="作废优惠券" width="520px" :loading="voidLoading" @confirm="submitVoid">
      <el-form ref="voidFormRef" :model="voidForm" :rules="voidRules" label-width="96px">
        <el-form-item label="作废原因" prop="remark">
          <el-input v-model="voidForm.remark" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
