<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import {
  getPractitionerScheduleInfo,
  getPractitionerSchedulePage,
  savePractitionerScheduleApi,
} from '@/api/modules/practitioner-schedule'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const STATUS_MAP = {
  0: { label: '系统默认', type: 'info' },
  1: { label: '自定义', type: 'success' },
}

const SLOT_MINUTE_OPTIONS = [
  { label: '15 分钟', value: 15 },
  { label: '30 分钟', value: 30 },
  { label: '60 分钟', value: 60 },
]

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()

const filters = reactive({ keyword: '' })

const form = reactive({
  practitionerId: null,
  practitionerName: '',
  practitionerPhone: '',
  workStart: '09:00',
  workEnd: '21:00',
  slotMinutes: 30,
  status: 1,
  restDays: [],
})

const restForm = reactive({
  date: '',
  timesText: '',
})

const formRules = {
  workStart: [{ required: true, message: '请选择工作开始时间', trigger: 'change' }],
  workEnd: [{ required: true, message: '请选择工作结束时间', trigger: 'change' }],
  slotMinutes: [{ required: true, message: '请选择时段粒度', trigger: 'change' }],
}

const dialogTitle = computed(() => {
  if (!form.practitionerName) return '排班配置'
  return `排班配置 - ${form.practitionerName}`
})

function statusLabel(status) {
  return STATUS_MAP[status]?.label || '未知'
}

function statusType(status) {
  return STATUS_MAP[status]?.type || 'info'
}

function resetForm() {
  Object.assign(form, {
    practitionerId: null,
    practitionerName: '',
    practitionerPhone: '',
    workStart: '09:00',
    workEnd: '21:00',
    slotMinutes: 30,
    status: 1,
    restDays: [],
  })
  restForm.date = ''
  restForm.timesText = ''
}

async function loadData() {
  loading.value = true
  try {
    const data = await getPractitionerSchedulePage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载排班列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.keyword = ''
  pageNum.value = 1
  loadData()
}

async function openEdit(row) {
  dialogVisible.value = true
  dialogLoading.value = true
  resetForm()
  try {
    const detail = await getPractitionerScheduleInfo(row.practitionerId)
    Object.assign(form, {
      practitionerId: detail.practitionerId,
      practitionerName: detail.practitionerName || row.practitionerName,
      practitionerPhone: detail.practitionerPhone || row.practitionerPhone,
      workStart: detail.workStart || '09:00',
      workEnd: detail.workEnd || '21:00',
      slotMinutes: detail.slotMinutes ?? 30,
      status: detail.status ?? 1,
      restDays: Array.isArray(detail.restDays) ? detail.restDays.map((item) => ({
        date: item.date,
        times: [...(item.times || [])],
      })) : [],
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载排班详情失败')
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
}

function addRestDay() {
  if (!restForm.date) {
    showError('请选择休息日期')
    return
  }
  const times = restForm.timesText
    .split(/[,，\s]+/)
    .map((item) => item.trim())
    .filter(Boolean)
  if (!times.length) {
    showError('请填写关闭时段，如 10:30,11:00')
    return
  }
  const existing = form.restDays.find((item) => item.date === restForm.date)
  if (existing) {
    const merged = Array.from(new Set([...(existing.times || []), ...times]))
    existing.times = merged.sort()
  } else {
    form.restDays.push({ date: restForm.date, times: times.sort() })
  }
  form.restDays.sort((a, b) => a.date.localeCompare(b.date))
  restForm.timesText = ''
}

function removeRestDay(index) {
  form.restDays.splice(index, 1)
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    await savePractitionerScheduleApi({
      practitionerId: form.practitionerId,
      workStart: form.workStart,
      workEnd: form.workEnd,
      slotMinutes: form.slotMinutes,
      status: form.status,
      restDays: form.restDays,
    })
    showSuccess('排班配置已保存')
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>律师排班配置</strong>
        <span class="card-subtitle">配置工作时段与休息时段，影响用户端可预约时段</span>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="关键词">
        <el-input
          v-model="filters.keyword"
          placeholder="律师姓名/手机号"
          clearable
          style="width: 220px"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border stripe empty-text="暂无律师排班数据">
      <el-table-column prop="practitionerName" label="律师" min-width="120" />
      <el-table-column prop="practitionerPhone" label="手机号" min-width="130" />
      <el-table-column label="工作时段" min-width="140">
        <template #default="{ row }">{{ row.workStart }} - {{ row.workEnd }}</template>
      </el-table-column>
      <el-table-column prop="slotMinutes" label="时段粒度(分)" width="110" align="center" />
      <el-table-column prop="restDayCount" label="休息日期数" width="110" align="center" />
      <el-table-column label="配置状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.configured ? 'success' : 'info'" size="small">
            {{ row.configured ? '已配置' : '默认' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="生效方式" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">配置</el-button>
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

  <AppDialog v-model="dialogVisible" :title="dialogTitle" width="720px">
    <div v-loading="dialogLoading">
      <el-descriptions :column="2" border class="detail-block">
        <el-descriptions-item label="律师">{{ form.practitionerName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ form.practitionerPhone }}</el-descriptions-item>
      </el-descriptions>

      <el-form ref="formRef" :model="form" :rules="formRules" label-width="120px" class="config-form">
        <el-form-item label="工作开始" prop="workStart">
          <el-time-select
            v-model="form.workStart"
            start="06:00"
            step="00:30"
            end="23:30"
            placeholder="开始时间"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="工作结束" prop="workEnd">
          <el-time-select
            v-model="form.workEnd"
            start="06:00"
            step="00:30"
            end="23:30"
            placeholder="结束时间"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="时段粒度" prop="slotMinutes">
          <el-select v-model="form.slotMinutes" style="width: 180px">
            <el-option
              v-for="item in SLOT_MINUTE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="生效方式">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">自定义排班</el-radio>
            <el-radio :value="0">使用系统默认</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="休息时段">
          <div class="rest-editor">
            <div class="rest-input-row">
              <el-date-picker
                v-model="restForm.date"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择日期"
                style="width: 160px"
              />
              <el-input
                v-model="restForm.timesText"
                placeholder="关闭时段，如 10:30,11:00"
                style="width: 260px"
              />
              <el-button type="primary" plain @click="addRestDay">添加</el-button>
            </div>
            <el-table v-if="form.restDays.length" :data="form.restDays" border size="small" class="rest-table">
              <el-table-column prop="date" label="日期" width="140" />
              <el-table-column label="关闭时段">
                <template #default="{ row }">{{ (row.times || []).join('、') }}</template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="{ $index }">
                  <el-button link type="danger" @click="removeRestDay($index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无休息时段" :image-size="60" />
          </div>
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="dialogLoading" @click="handleSubmit">保存</el-button>
    </template>
  </AppDialog>
</template>

<style scoped>
.card-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.card-subtitle {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  font-weight: normal;
}

.detail-block {
  margin-bottom: 16px;
}

.config-form {
  margin-top: 8px;
}

.rest-editor {
  width: 100%;
}

.rest-input-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.rest-table {
  width: 100%;
}
</style>
