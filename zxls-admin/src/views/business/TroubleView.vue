<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import FileUploadField from '@/components/common/FileUploadField.vue'
import TableImageCell from '@/components/common/TableImageCell.vue'
import { troubleApi } from '@/api/modules/trouble'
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

const filters = reactive({ name: '' })

const form = reactive({
  name: '',
  parentId: 0,
  icon: '',
  bannerImage: '',
  sort: 0,
  description: '',
})

const formRules = {
  name: [{ required: true, message: '请输入领域名称', trigger: 'blur' }],
}

const parentOptions = computed(() => {
  return allParents.value
    .filter((row) => row.id !== editingId.value)
    .map((row) => ({ label: row.name, value: row.id }))
})

const allParents = ref([])
const parentNameMap = computed(() => {
  const map = {}
  ;[...tableData.value, ...allParents.value].forEach((row) => {
    map[row.id] = row.name
  })
  return map
})

function parentLabel(row) {
  if (!row.parentId || row.parentId === 0) return '一级分类'
  return parentNameMap.value[row.parentId] || `上级#${row.parentId}`
}

function resetForm() {
  Object.assign(form, {
    name: '',
    parentId: 0,
    icon: '',
    bannerImage: '',
    sort: 0,
    description: '',
  })
}

async function loadParentOptions() {
  try {
    const data = await troubleApi.page({ page: 1, limit: 500 })
    allParents.value = (data.list || []).filter((row) => !row.parentId || row.parentId === 0)
  } catch {
    allParents.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await troubleApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      name: filters.name || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载法律分类失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.name = ''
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
    const detail = await troubleApi.info(row.id)
    Object.assign(form, {
      name: detail.name || '',
      parentId: detail.parentId ?? 0,
      icon: detail.icon || '',
      bannerImage: detail.bannerImage || '',
      sort: detail.sort ?? 0,
      description: detail.description || '',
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
    const payload = {
      ...form,
      parentId: form.parentId || 0,
    }
    if (editingId.value) {
      await troubleApi.update({ id: editingId.value, ...payload })
      showSuccess('法律分类已更新')
    } else {
      await troubleApi.save(payload)
      showSuccess('法律分类已新增')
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
  await confirmAction(`确认删除法律分类「${row.name}」吗？`)
  loading.value = true
  try {
    await troubleApi.delete({ id: row.id })
    showSuccess('已删除')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '删除失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadParentOptions()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>法律分类</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>

    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="一级是分组（如婚姻家事），二级是具体领域（如离婚纠纷）。用户在 App 里按分组浏览；头图会显示在该分类的详情页顶部。"
      style="margin-bottom: 12px"
    />

    <el-form inline class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="领域名称">
        <el-input v-model="filters.name" clearable placeholder="模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无法律分类">
      <el-table-column prop="name" label="名称" min-width="140" />
      <el-table-column label="层级" min-width="120">
        <template #default="{ row }">{{ parentLabel(row) }}</template>
      </el-table-column>
      <el-table-column label="图标" width="88" align="center">
        <template #default="{ row }">
          <TableImageCell :src="row.icon" :width="40" :height="40" />
        </template>
      </el-table-column>
      <el-table-column label="头图" width="120" align="center">
        <template #default="{ row }">
          <TableImageCell :src="row.bannerImage" :width="120" :height="68" fit="contain" />
        </template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
      <el-table-column prop="updateTime" label="更新时间" min-width="160" />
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
      :title="editingId ? '编辑法律分类' : '新增法律分类'"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="上级分组">
          <el-select v-model="form.parentId" clearable placeholder="一级分类（无上级）" style="width: 100%">
            <el-option label="一级分类（无上级）" :value="0" />
            <el-option v-for="item in parentOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标">
          <FileUploadField v-model="form.icon" label="图标" />
        </el-form-item>
        <el-form-item label="分类头图">
          <FileUploadField v-model="form.bannerImage" label="头图" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
