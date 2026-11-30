<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { deleteAppUserApi, getAppUserPage } from '@/api/modules/app-user'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({
  username: '',
  phone: '',
  status: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await getAppUserPage({
      page: pageNum.value,
      limit: pageSize.value,
      username: filters.username || undefined,
      phone: filters.phone || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
    })
    tableData.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { username: '', phone: '', status: '' })
  pageNum.value = 1
  loadData()
}

function openDetail(row) {
  router.push({ name: 'user-detail', params: { userId: row.userId } })
}

async function handleDelete(row) {
  await confirmAction(`确认删除用户「${row.userName || row.phone}」吗？`, '删除用户')
  try {
    await deleteAppUserApi({ userId: row.userId })
    showSuccess('用户已删除')
    loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '删除失败')
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>用户列表</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="用户名">
        <el-input v-model="filters.username" clearable placeholder="用户名" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable placeholder="手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border>
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userName" label="昵称" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="140" />
      <el-table-column prop="avatar" label="头像" width="80">
        <template #default="{ row }">
          <el-avatar v-if="row.avatar" :src="row.avatar" :size="36" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="120" fixed="right" align="center">
        <template #default="{ row }">
          <div class="user-list-actions">
            <button type="button" class="user-list-actions__btn user-list-actions__btn--detail" @click="openDetail(row)">
              用户详情
            </button>
            <button type="button" class="user-list-actions__btn user-list-actions__btn--delete" @click="handleDelete(row)">
              删除用户
            </button>
          </div>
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
