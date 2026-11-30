<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import RichTextEditor from '@/components/common/RichTextEditor.vue'
import {
  deleteSystemConfigApi,
  getSystemConfigListApi,
  refreshSystemConfigApi,
  saveSystemConfigApi,
  updateSystemConfigApi,
} from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { confirmAction, showSuccess } from '@/utils/modal'
import { isRichTextConfig, stripHtml } from '@/utils/rich-text'
import { isAuth } from '@/utils/tool'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const groups = ref([])
const activeTab = ref('')
const tableData = ref([])
const editingId = ref(null)

const form = reactive({
  id: null,
  paramKey: '',
  paramValue: '',
  status: '1',
  remark: '',
  paramType: '',
  paramTypeDesc: '',
})

const rules = {
  paramKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  paramValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
}

const useRichEditor = computed(() => isRichTextConfig(form))
const dialogWidth = computed(() => (useRichEditor.value ? '860px' : '640px'))

function syncTableData() {
  tableData.value = groups.value.find((item) => item.paramType === activeTab.value)?.list || []
}

function formatParamValue(row) {
  if (!isRichTextConfig(row)) return row.paramValue || ''
  const text = stripHtml(row.paramValue)
  return text || '（空）'
}

async function loadData() {
  loading.value = true
  try {
    const data = await getSystemConfigListApi()
    groups.value = (data || []).map((item) => ({
      paramType: item.paramType,
      paramTypeDesc: item.paramTypeDesc || item.paramType,
      list: item.sysConfigEntityList || [],
    }))
    if (!activeTab.value && groups.value.length) {
      activeTab.value = groups.value[0].paramType
    }
    syncTableData()
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  syncTableData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    id: null,
    paramKey: '',
    paramValue: '',
    status: '1',
    remark: '',
    paramType: activeTab.value,
    paramTypeDesc: groups.value.find((item) => item.paramType === activeTab.value)?.paramTypeDesc || '',
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    id: row.id,
    paramKey: row.paramKey,
    paramValue: row.paramValue,
    status: row.status || '1',
    remark: row.remark || '',
    paramType: row.paramType || activeTab.value,
    paramTypeDesc: row.paramTypeDesc,
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (editingId.value) await updateSystemConfigApi({ ...form })
    else await saveSystemConfigApi({ ...form })
    showSuccess(editingId.value ? '配置已更新' : '配置已新增')
    dialogVisible.value = false
    await loadData()
  } finally {
    dialogLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除配置“${row.paramKey}”吗？`)
  await deleteSystemConfigApi([row.id])
  showSuccess('配置已删除')
  await loadData()
}

async function handleRefresh() {
  await refreshSystemConfigApi()
  showSuccess('配置缓存已刷新')
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>系统配置</strong>
        <el-space>
          <el-button v-if="isAuth('sys:config:save')" type="primary" @click="openCreate">新增配置</el-button>
          <el-button v-if="isAuth('sys:config:update')" @click="handleRefresh">刷新缓存</el-button>
        </el-space>
      </div>
    </template>
    <el-tabs v-if="groups.length" v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane v-for="item in groups" :key="item.paramType" :label="item.paramTypeDesc" :name="item.paramType">
        <el-table v-loading="loading" :data="tableData" border>
          <el-table-column prop="paramKey" label="配置键" min-width="200" />
          <el-table-column label="配置值" min-width="320" show-overflow-tooltip>
            <template #default="{ row }">
              {{ formatParamValue(row) }}
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === '1' ? 'success' : 'info'">{{ row.status === '1' ? '启用' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button v-if="isAuth('sys:config:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button v-if="isAuth('sys:config:delete')" link type="danger" @click="handleDelete(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
    <el-empty v-else description="暂无配置数据" />
    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑配置' : '新增配置'"
      :loading="dialogLoading"
      :width="dialogWidth"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="配置键" prop="paramKey">
          <el-input v-model="form.paramKey" :readonly="Boolean(editingId)" />
        </el-form-item>
        <el-form-item label="配置值" prop="paramValue">
          <RichTextEditor
            v-if="useRichEditor"
            v-model="form.paramValue"
            placeholder="请编辑协议正文（支持标题、加粗、列表等）"
            min-height="280px"
          />
          <el-input v-else v-model="form.paramValue" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
