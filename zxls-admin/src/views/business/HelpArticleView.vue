<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { getHelpCategoryListApi, helpArticleApi } from '@/api/modules/help'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

/** 状态：0停用 1启用 */
const STATUS_MAP = {
  0: { label: '停用', type: 'info' },
  1: { label: '启用', type: 'success' },
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const categoryOptions = ref([])

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const editingId = ref(null)

const filters = reactive({ title: '', categoryName: '', status: '' })

const form = reactive({
  categoryId: null,
  title: '',
  content: '',
  sort: 0,
  status: 1,
})

const formRules = {
  categoryId: [{ required: true, message: '请选择所属分类', trigger: 'change' }],
  title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }],
}

function statusLabel(status) {
  return STATUS_MAP[status]?.label || '未知'
}

function statusType(status) {
  return STATUS_MAP[status]?.type || 'info'
}

function resetForm() {
  Object.assign(form, { categoryId: null, title: '', content: '', sort: 0, status: 1 })
}

async function loadCategoryOptions() {
  try {
    categoryOptions.value = await getHelpCategoryListApi()
  } catch {
    categoryOptions.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await helpArticleApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      title: filters.title || undefined,
      categoryName: filters.categoryName || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载帮助文章失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.title = ''
  filters.categoryName = ''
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
    const detail = await helpArticleApi.info(row.id)
    Object.assign(form, {
      categoryId: detail.categoryId,
      title: detail.title || '',
      content: detail.content || '',
      sort: detail.sort ?? 0,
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
      await helpArticleApi.update({ id: editingId.value, ...payload })
      showSuccess('帮助文章已更新')
    } else {
      await helpArticleApi.save(payload)
      showSuccess('帮助文章已新增')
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
  await confirmAction(`确认删除帮助文章「${row.title}」吗？`)
  loading.value = true
  try {
    await helpArticleApi.delete({ id: row.id })
    showSuccess('已删除')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '删除失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadCategoryOptions()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>帮助文章</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>

    <el-form inline class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="文章标题">
        <el-input v-model="filters.title" clearable placeholder="模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="分类名称">
        <el-input v-model="filters.categoryName" clearable placeholder="模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option label="启用" value="1" />
          <el-option label="停用" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无帮助文章">
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="所属分类" min-width="120" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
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
      :title="editingId ? '编辑帮助文章' : '新增帮助文章'"
      :loading="dialogLoading"
      width="720px"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="支持 HTML 富文本" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
