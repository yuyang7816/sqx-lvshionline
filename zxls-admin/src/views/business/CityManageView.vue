<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { regionCityApi } from '@/api/modules/region-city'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const editingId = ref(null)
const filters = reactive({ cityName: '', status: '' })
const form = reactive({
  cityCode: '',
  cityName: '',
  hot: 0,
  sortOrder: 0,
  status: 1,
})
const formRules = {
  cityCode: [{ required: true, message: '请输入城市编码', trigger: 'blur' }],
  cityName: [{ required: true, message: '请输入城市名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, { cityCode: '', cityName: '', hot: 0, sortOrder: 0, status: 1 })
}

async function loadData() {
  loading.value = true
  try {
    const data = await regionCityApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      cityName: filters.cityName || undefined,
      status: filters.status === '' ? undefined : filters.status,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载城市失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.cityName = ''
  filters.status = ''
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
  dialogLoading.value = true
  dialogVisible.value = true
  try {
    const detail = await regionCityApi.info(row.id)
    Object.assign(form, {
      cityCode: detail.cityCode || '',
      cityName: detail.cityName || '',
      hot: detail.hot ?? 0,
      sortOrder: detail.sortOrder ?? 0,
      status: detail.status ?? 1,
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
      await regionCityApi.update({ id: editingId.value, ...payload })
      showSuccess('城市已更新')
    } else {
      await regionCityApi.save(payload)
      showSuccess('城市已新增')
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
  await confirmAction(`确认删除城市「${row.cityName}」吗？`)
  loading.value = true
  try {
    await regionCityApi.delete({ id: row.id })
    showSuccess('已删除')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '删除失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>城市管理</strong>
        <el-button type="primary" @click="openCreate">新增开城</el-button>
      </div>
    </template>

    <el-form inline class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="城市名称">
        <el-input v-model="filters.cityName" clearable placeholder="模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无城市">
      <el-table-column prop="cityCode" label="城市编码" min-width="120" />
      <el-table-column prop="cityName" label="城市名称" min-width="120" />
      <el-table-column label="热门" width="80">
        <template #default="{ row }">{{ row.hot === 1 ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
      :title="editingId ? '编辑城市' : '新增城市'"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="城市编码" prop="cityCode">
          <el-input v-model="form.cityCode" maxlength="20" placeholder="如 610100" />
        </el-form-item>
        <el-form-item label="城市名称" prop="cityName">
          <el-input v-model="form.cityName" maxlength="50" />
        </el-form-item>
        <el-form-item label="热门">
          <el-switch v-model="form.hot" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
