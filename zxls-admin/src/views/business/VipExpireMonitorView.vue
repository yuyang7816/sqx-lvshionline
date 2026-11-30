<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getVipExpirePage } from '@/api/modules/vip-expire'
import { showError } from '@/utils/modal'

const router = useRouter()

const STATUS_MAP = {
  soon: { label: '3天内到期', type: 'warning' },
  expired: { label: '已过期', type: 'danger' },
  active: { label: '在期正常', type: 'success' },
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  phone: '',
  targetRole: 1,
  expireStatus: 'active',
})

async function loadData() {
  loading.value = true
  try {
    const data = await getVipExpirePage({
      page: pageNum.value,
      limit: pageSize.value,
      phone: filters.phone || undefined,
      targetRole: filters.targetRole,
      expireStatus: filters.expireStatus || 'active',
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

function goUser(row) {
  if (!row?.userId) return
  router.push(`/users/${row.userId}`)
}

function goNotices(row) {
  const eventCode = filters.targetRole === 2 ? 'VIP_EXPIRE_SOON_PRACTITIONER' : 'VIP_EXPIRE_SOON_USER'
  router.push({ path: '/notices', query: { userId: row.userId, eventCode } })
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>VIP 到期监控</strong>
        <span class="header-tip">临期提醒每 5 分钟扫描；到期清理每小时第 5 分钟执行</span>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="所属端">
        <el-select v-model="filters.targetRole" @change="handleSearch">
          <el-option label="用户端" :value="1" />
          <el-option label="律师端" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="监控状态">
        <el-select v-model="filters.expireStatus" @change="handleSearch">
          <el-option label="3天内到期" value="soon" />
          <el-option label="已过期（待清理）" value="expired" />
          <el-option label="在期正常" value="active" />
        </el-select>
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable placeholder="用户手机号" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无记录">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="phone" label="手机号" min-width="120" />
      <el-table-column prop="userName" label="昵称" min-width="100" />
      <el-table-column label="端" width="90">
        <template #default="{ row }">{{ row.targetRole === 2 ? '律师' : '用户' }}</template>
      </el-table-column>
      <el-table-column prop="expireTime" label="到期时间" min-width="160" />
      <el-table-column label="剩余天数" width="100">
        <template #default="{ row }">
          <span :class="{ 'text-danger': row.daysLeft < 0, 'text-warning': row.daysLeft >= 0 && row.daysLeft <= 3 }">
            {{ row.daysLeft }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="监控状态" width="110">
        <template #default="{ row }">
          <el-tag :type="STATUS_MAP[row.monitorStatus]?.type || 'info'">
            {{ STATUS_MAP[row.monitorStatus]?.label || row.monitorStatus }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="goUser(row)">用户详情</el-button>
          <el-button type="primary" link @click="goNotices(row)">通知记录</el-button>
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
  </el-card>
</template>

<style scoped>
.header-tip {
  margin-left: 12px;
  font-size: 12px;
  font-weight: normal;
  color: #909399;
}
.text-danger {
  color: #f56c6c;
}
.text-warning {
  color: #e6a23c;
}
</style>
