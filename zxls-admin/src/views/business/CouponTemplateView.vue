<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { getAppUserPage } from '@/api/modules/app-user'
import { couponTemplateApi, grantCouponApi, batchGrantCouponApi } from '@/api/modules/coupon'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

/** 适用咨询类型：0全部 1图文 2电话 */
const CONSULT_TYPE_MAP = {
  0: '全部',
  1: '图文咨询',
  2: '电话咨询',
}

/** 模板状态：0停用 1启用 */
const STATUS_MAP = {
  0: { label: '停用', type: 'info' },
  1: { label: '启用', type: 'success' },
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const editingId = ref(null)

const grantVisible = ref(false)
const grantLoading = ref(false)
const grantFormRef = ref()
const grantTarget = ref(null)
const grantTableRef = ref()

const filters = reactive({
  name: '',
  status: '',
  vipOnly: '',
})

const form = reactive({
  name: '',
  amount: 0,
  threshold: 0,
  consultType: 0,
  vipOnly: 0,
  description: '',
  useRule: '',
  startTime: '',
  endTime: '',
  totalStock: 100,
  perUserLimit: 1,
  status: 1,
})

const grantForm = reactive({
  selectedUsers: [],
})

const grantUserLoading = ref(false)
const grantUserList = ref([])
const grantUserTotal = ref(0)
const grantUserPage = ref(1)
const grantUserPageSize = ref(10)
const grantUserFilters = reactive({
  username: '',
  phone: '',
})
const syncingGrantSelection = ref(false)

const formRules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入面额', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择生效开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择生效结束时间', trigger: 'change' }],
  totalStock: [{ required: true, message: '请输入总库存', trigger: 'blur' }],
}

const grantRules = {
  selectedUsers: [{
    validator: (_rule, value, callback) => {
      if (!value || !value.length) {
        callback(new Error('请至少选择一位用户'))
        return
      }
      callback()
    },
    trigger: 'change',
  }],
}

const remainStock = computed(() => {
  if (!grantTarget.value) return 0
  return Math.max(0, (grantTarget.value.totalStock ?? 0) - (grantTarget.value.receivedCount ?? 0))
})

const grantUserListTitle = computed(() => (
  grantTarget.value?.vipOnly === 1 ? 'VIP 用户列表' : '用户列表'
))

const grantUserEmptyText = computed(() => (
  grantTarget.value?.vipOnly === 1 ? '暂无有效 VIP 用户' : '暂无用户'
))

function consultTypeLabel(type) {
  return CONSULT_TYPE_MAP[type] || '未知'
}

function statusLabel(status) {
  return STATUS_MAP[status]?.label || '未知'
}

function statusType(status) {
  return STATUS_MAP[status]?.type || 'info'
}

function userRowKey(row) {
  return row.userId || row.phone
}

function resetForm() {
  Object.assign(form, {
    name: '',
    amount: 0,
    threshold: 0,
    consultType: 0,
    vipOnly: 0,
    description: '',
    useRule: '',
    startTime: '',
    endTime: '',
    totalStock: 100,
    perUserLimit: 1,
    status: 1,
  })
}

async function loadData() {
  loading.value = true
  try {
    const data = await couponTemplateApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      name: filters.name || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
      vipOnly: filters.vipOnly === '' ? undefined : Number(filters.vipOnly),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载优惠券模板失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { name: '', status: '', vipOnly: '' })
  pageNum.value = 1
  loadData()
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await couponTemplateApi.info(row.id)
    Object.assign(form, {
      name: data.name,
      amount: Number(data.amount),
      threshold: Number(data.threshold ?? 0),
      consultType: data.consultType ?? 0,
      vipOnly: data.vipOnly ?? 0,
      description: data.description || '',
      useRule: data.useRule || '',
      startTime: data.startTime,
      endTime: data.endTime,
      totalStock: data.totalStock,
      perUserLimit: data.perUserLimit ?? 1,
      status: data.status ?? 1,
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await couponTemplateApi.update({ ...payload, id: editingId.value })
      showSuccess('更新成功')
    } else {
      await couponTemplateApi.save(payload)
      showSuccess('创建成功')
    }
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await confirmAction('确认删除该优惠券模板吗？已有发放记录的模板不可删除。')
    await couponTemplateApi.delete({ id: row.id })
    showSuccess('删除成功')
    await loadData()
  } catch (error) {
    if (error !== 'cancel') {
      showError(error?.msg || error?.message || '删除失败')
    }
  }
}

function openGrant(row) {
  grantTarget.value = row
  grantForm.selectedUsers = []
  Object.assign(grantUserFilters, { username: '', phone: '' })
  grantUserPage.value = 1
  grantVisible.value = true
  grantTableRef.value?.clearSelection?.()
  loadGrantUsers()
}

function handleGrantSelectionChange(rows) {
  if (syncingGrantSelection.value) return
  const pageKeys = new Set((grantUserList.value || []).map((item) => String(userRowKey(item))))
  const kept = grantForm.selectedUsers.filter((item) => !pageKeys.has(String(userRowKey(item))))
  const next = [...kept]
  for (const row of rows || []) {
    const phone = String(row.phone || '').trim()
    if (!phone) continue
    if (!next.some((item) => String(userRowKey(item)) === String(userRowKey(row)))) {
      next.push({
        userId: row.userId,
        userName: row.userName || '',
        phone,
      })
    }
  }
  grantForm.selectedUsers = next
  grantFormRef.value?.validateField?.('selectedUsers')
}

function removeSelectedUser(user) {
  grantForm.selectedUsers = grantForm.selectedUsers.filter(
    (item) => String(userRowKey(item)) !== String(userRowKey(user)),
  )
  const row = grantUserList.value.find((item) => String(userRowKey(item)) === String(userRowKey(user)))
  if (row) {
    grantTableRef.value?.toggleRowSelection?.(row, false)
  }
  grantFormRef.value?.validateField?.('selectedUsers')
}

async function syncGrantTableSelection() {
  const table = grantTableRef.value
  if (!table) return
  syncingGrantSelection.value = true
  const selectedKeys = new Set(grantForm.selectedUsers.map((item) => String(userRowKey(item))))
  for (const row of grantUserList.value) {
    table.toggleRowSelection(row, selectedKeys.has(String(userRowKey(row))))
  }
  await nextTick()
  syncingGrantSelection.value = false
}

async function loadGrantUsers() {
  grantUserLoading.value = true
  try {
    const data = await getAppUserPage({
      page: grantUserPage.value,
      limit: grantUserPageSize.value,
      username: grantUserFilters.username.trim() || undefined,
      phone: grantUserFilters.phone.trim() || undefined,
      isVip: grantTarget.value?.vipOnly === 1 ? 1 : undefined,
    })
    grantUserList.value = data.list || []
    grantUserTotal.value = data.total || 0
    await nextTick()
    await syncGrantTableSelection()
  } catch (error) {
    grantUserList.value = []
    grantUserTotal.value = 0
    showError(error?.msg || error?.message || '加载用户失败')
  } finally {
    grantUserLoading.value = false
  }
}

function searchGrantUsers() {
  grantUserPage.value = 1
  loadGrantUsers()
}

async function handleGrant() {
  const valid = await validateForm(grantFormRef)
  if (!valid) return
  const phones = grantForm.selectedUsers
    .map((item) => String(item.phone || '').trim())
    .filter(Boolean)
  if (!phones.length) {
    showError('请至少选择一位用户')
    return
  }
  if (phones.length > remainStock.value) {
    showError(`剩余库存仅 ${remainStock.value} 张，无法向 ${phones.length} 人发放`)
    return
  }

  grantLoading.value = true
  try {
    if (phones.length === 1) {
      const result = await grantCouponApi({
        templateId: grantTarget.value.id,
        phone: phones[0],
      })
      showSuccess(`已向 ${result.userName || result.phone} 发放「${result.couponName}」`)
    } else {
      const result = await batchGrantCouponApi({
        templateId: grantTarget.value.id,
        phones,
      })
      const detail = result.failCount > 0
        ? `，失败 ${result.failCount} 个${result.failDetails?.length ? `：${result.failDetails.slice(0, 3).join('；')}` : ''}`
        : ''
      showSuccess(`发放完成：成功 ${result.successCount} 个${detail}`)
    }
    grantVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '发放失败')
  } finally {
    grantLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>优惠券模板</strong>
        <el-button type="primary" @click="openCreate">新增模板</el-button>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="优惠券名称">
        <el-input v-model="filters.name" placeholder="按名称搜索" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" placeholder="全部" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="会员专属">
        <el-select v-model="filters.vipOnly" placeholder="全部" clearable style="width: 120px">
          <el-option label="是" :value="1" />
          <el-option label="否" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无优惠券模板">
      <el-table-column prop="name" label="优惠券名称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="amount" label="面额" width="90" />
      <el-table-column prop="threshold" label="门槛" width="90" />
      <el-table-column label="适用类型" width="100">
        <template #default="{ row }">{{ consultTypeLabel(row.consultType) }}</template>
      </el-table-column>
      <el-table-column label="会员专属" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.vipOnly === 1" type="warning" size="small">会员专属</el-tag>
          <span v-else>否</span>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="生效开始" min-width="160" />
      <el-table-column prop="endTime" label="生效结束" min-width="160" />
      <el-table-column label="库存" width="110">
        <template #default="{ row }">{{ row.receivedCount ?? 0 }} / {{ row.totalStock }}</template>
      </el-table-column>
      <el-table-column prop="perUserLimit" label="每人限领" width="90" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="success" @click="openGrant(row)">发放</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑优惠券模板' : '新增优惠券模板'"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="120px">
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="form.name" placeholder="如：新用户专享券" />
        </el-form-item>
        <el-form-item label="面额" prop="amount">
          <el-input-number v-model="form.amount" :min="0.01" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="使用门槛">
          <el-input-number v-model="form.threshold" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="适用咨询类型">
          <el-select v-model="form.consultType">
            <el-option label="全部" :value="0" />
            <el-option label="图文咨询" :value="1" />
            <el-option label="电话咨询" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员专属">
          <el-switch
            v-model="form.vipOnly"
            :active-value="1"
            :inactive-value="0"
            active-text="仅用户会员可领/可用"
          />
        </el-form-item>
        <el-form-item label="生效开始" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="生效结束" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="总库存" prop="totalStock">
          <el-input-number v-model="form.totalStock" :min="1" />
        </el-form-item>
        <el-form-item label="每人限领">
          <el-input-number v-model="form.perUserLimit" :min="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="优惠券说明">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="展示给用户的说明" />
        </el-form-item>
        <el-form-item label="使用规则">
          <el-input v-model="form.useRule" type="textarea" :rows="2" placeholder="如：下单时自动抵扣" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="grantVisible"
      title="发放优惠券"
      width="760px"
      :loading="grantLoading"
      @confirm="handleGrant"
    >
      <el-form ref="grantFormRef" :model="grantForm" :rules="grantRules" label-width="100px">
        <el-form-item label="优惠券">
          <el-input :model-value="grantTarget?.name" disabled />
        </el-form-item>
        <el-form-item v-if="grantTarget?.vipOnly === 1" label="说明">
          <el-alert type="warning" :closable="false" title="该券为用户会员专属，仅有效用户会员可发放" />
        </el-form-item>
        <el-form-item label="剩余库存">
          <el-input :model-value="`${remainStock} 张`" disabled />
        </el-form-item>
        <el-form-item label="已选用户" prop="selectedUsers">
          <div v-if="grantForm.selectedUsers.length" class="selected-phones">
            <el-tag
              v-for="user in grantForm.selectedUsers"
              :key="userRowKey(user)"
              closable
              class="selected-phone-tag"
              @close="removeSelectedUser(user)"
            >
              {{ user.userName || '用户' }}（{{ user.phone }}）
            </el-tag>
          </div>
          <span v-else class="selected-empty">尚未选择，可在下方列表勾选（支持单选/多选）</span>
        </el-form-item>
      </el-form>

      <div class="user-picker">
        <div class="user-picker-title">{{ grantUserListTitle }}</div>
        <el-form :inline="true" class="user-picker-search" @submit.prevent="searchGrantUsers">
          <el-form-item label="用户名称">
            <el-input
              v-model="grantUserFilters.username"
              clearable
              placeholder="按用户名称搜索"
              @keyup.enter="searchGrantUsers"
            />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input
              v-model="grantUserFilters.phone"
              clearable
              placeholder="按手机号搜索"
              @keyup.enter="searchGrantUsers"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchGrantUsers">搜索</el-button>
          </el-form-item>
        </el-form>
        <el-table
          ref="grantTableRef"
          v-loading="grantUserLoading"
          :data="grantUserList"
          border
          size="small"
          :row-key="userRowKey"
          :empty-text="grantUserEmptyText"
          @selection-change="handleGrantSelectionChange"
        >
          <el-table-column type="selection" width="48" />
          <el-table-column prop="userName" label="用户名称" min-width="120" show-overflow-tooltip />
          <el-table-column prop="phone" label="用户手机号" min-width="130" />
          <el-table-column v-if="grantTarget?.vipOnly === 1" prop="vipExpireTime" label="会员到期" min-width="160" />
        </el-table>
        <BasePagination
          :current-page="grantUserPage"
          :page-size="grantUserPageSize"
          :total="grantUserTotal"
          @update:current-page="grantUserPage = $event; loadGrantUsers()"
          @update:page-size="grantUserPageSize = $event; grantUserPage = 1; loadGrantUsers()"
        />
      </div>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.user-picker {
  margin-top: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.user-picker-title {
  font-weight: 600;
  margin-bottom: 8px;
}

.user-picker-search {
  margin-bottom: 8px;
}

.selected-phones {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.selected-phone-tag {
  margin: 0;
}

.selected-empty {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
</style>
