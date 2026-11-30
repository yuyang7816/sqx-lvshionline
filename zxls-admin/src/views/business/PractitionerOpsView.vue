<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableImageCell from '@/components/common/TableImageCell.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import FileUploadField from '@/components/common/FileUploadField.vue'
import {
  getPractitionerOpsInfo,
  getPractitionerOpsPage,
  getPractitionerTitleDict,
  updatePractitionerOps,
  updatePractitionerShelf,
} from '@/api/modules/practitioner-ops'
import { troubleApi } from '@/api/modules/trouble'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const hasOpsBtnPerm = computed(() => isAuth('practitioner:ops:update') || isAuth('practitioner:ops:shelf'))

const AUDIT_STATUS_MAP = {
  0: { label: '未申请', type: 'info' },
  1: { label: '审核中', type: 'warning' },
  2: { label: '已通过', type: 'success' },
  3: { label: '已拒绝', type: 'danger' },
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const editVisible = ref(false)
const editLoading = ref(false)
const editFormRef = ref()
const editingId = ref(null)

const troubleOptions = ref([])
const titleOptions = ref([])
const titleGroups = computed(() => {
  const map = new Map()
  titleOptions.value.forEach((item) => {
    const key = item.group || '职称'
    if (!map.has(key)) map.set(key, [])
    map.get(key).push(item)
  })
  return [...map.entries()].map(([label, items]) => ({ label, items }))
})

const filters = reactive({
  keyword: '',
  auditStatus: '',
  shelfStatus: '',
})

/** 与用户端 /app/practitioner/apply 字段一致 */
const editForm = reactive({
  avatar: '',
  name: '',
  phone: '',
  idCardNumber: '',
  sex: 1,
  introduction: '',
  troubleIds: [],
  idCardFrontUrl: '',
  idCardBackUrl: '',
  titleCodes: [],
  certificateUrls: [],
  workYears: 1,
  graphicPrice: null,
  phonePrice: null,
  cityCode: '',
  cityName: '',
  shelfStatus: 1,
  sortWeight: 0,
})

const editRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  avatar: [{ required: true, message: '请上传头像', trigger: 'change' }],
  idCardNumber: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
  sex: [{ required: true, message: '请选择性别', trigger: 'change' }],
  introduction: [{ required: true, message: '请填写个人简介', trigger: 'blur' }],
  troubleIds: [{ type: 'array', required: true, min: 1, message: '请选择擅长领域', trigger: 'change' }],
  idCardFrontUrl: [{ required: true, message: '请上传身份证正面', trigger: 'change' }],
  idCardBackUrl: [{ required: true, message: '请上传身份证反面', trigger: 'change' }],
  titleCodes: [{ type: 'array', required: true, min: 1, message: '请选择职称', trigger: 'change' }],
  certificateUrls: [{ type: 'array', required: true, min: 1, message: '请上传证书图片', trigger: 'change' }],
  workYears: [{ required: true, message: '请填写从业年限', trigger: 'change' }],
  graphicPrice: [{ required: true, message: '请填写图文咨询价格', trigger: 'change' }],
  phonePrice: [{ required: true, message: '请填写电话咨询价格', trigger: 'change' }],
  cityCode: [{ required: true, message: '请填写城市编码', trigger: 'blur' }],
  cityName: [{ required: true, message: '请填写城市名称', trigger: 'blur' }],
}

function auditStatusLabel(status) {
  return AUDIT_STATUS_MAP[status]?.label || '未知'
}

function auditStatusType(status) {
  return AUDIT_STATUS_MAP[status]?.type || 'info'
}

function formatPrice(price) {
  if (price == null || price === '') return '-'
  return `¥${Number(price).toFixed(2)}`
}

function parseJsonList(value) {
  if (!value) return []
  if (Array.isArray(value)) return value
  try {
    const parsed = JSON.parse(value)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

async function loadMetaOptions() {
  try {
    const [troubleData, titleGroups] = await Promise.all([
      troubleApi.page({ page: 1, limit: 500 }),
      getPractitionerTitleDict(),
    ])
    troubleOptions.value = (troubleData.list || []).map((item) => ({
      value: item.id,
      label: item.name,
    }))
    const flat = []
    ;(titleGroups || []).forEach((group) => {
      ;(group.items || []).forEach((item) => {
        flat.push({
          value: String(item.code),
          label: item.name,
          group: group.title,
        })
      })
    })
    titleOptions.value = flat
  } catch (error) {
    showError(error?.msg || error?.message || '加载职称/领域选项失败')
  }
}

function resolveTitleNames(codes = []) {
  const map = new Map(titleOptions.value.map((item) => [String(item.value), item.label]))
  return codes.map((code) => map.get(String(code)) || String(code)).filter(Boolean)
}

async function loadData() {
  loading.value = true
  try {
    const data = await getPractitionerOpsPage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
      auditStatus: filters.auditStatus === '' ? undefined : Number(filters.auditStatus),
      shelfStatus: filters.shelfStatus === '' ? undefined : Number(filters.shelfStatus),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载律师列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { keyword: '', auditStatus: '', shelfStatus: '' })
  pageNum.value = 1
  loadData()
}

async function openEdit(row) {
  editingId.value = row.id
  editVisible.value = true
  editLoading.value = true
  try {
    if (!titleOptions.value.length || !troubleOptions.value.length) {
      await loadMetaOptions()
    }
    const detail = await getPractitionerOpsInfo(row.id)
    const titleCodes = (detail.titleCodeList || parseJsonList(detail.titleCodes)).map(String)
    Object.assign(editForm, {
      avatar: detail.avatar || '',
      name: detail.name || '',
      phone: detail.phone || '',
      idCardNumber: detail.idCardNumber || detail.idCard || '',
      sex: detail.sex ?? 1,
      introduction: detail.introduction || '',
      troubleIds: detail.troubleIds || [],
      idCardFrontUrl: detail.idCardFrontUrl || '',
      idCardBackUrl: detail.idCardBackUrl || '',
      titleCodes,
      certificateUrls: detail.certificateUrlList || parseJsonList(detail.certificateUrls),
      workYears: detail.workYears ?? 1,
      graphicPrice: detail.graphicPrice ?? null,
      phonePrice: detail.phonePrice ?? null,
      cityCode: detail.cityCode || '',
      cityName: detail.cityName || '',
      shelfStatus: detail.shelfStatus ?? 0,
      sortWeight: detail.sortWeight ?? 0,
    })
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    editVisible.value = false
  } finally {
    editLoading.value = false
  }
}

async function submitEdit() {
  const valid = await validateForm(editFormRef)
  if (!valid) return
  if (editForm.certificateUrls.length > 5) {
    showError('证书图片最多5张')
    return
  }
  editLoading.value = true
  try {
    await updatePractitionerOps({
      id: editingId.value,
      avatar: editForm.avatar,
      name: editForm.name,
      phone: editForm.phone || undefined,
      idCardNumber: editForm.idCardNumber,
      sex: editForm.sex,
      introduction: editForm.introduction,
      troubleIds: editForm.troubleIds,
      idCardFrontUrl: editForm.idCardFrontUrl,
      idCardBackUrl: editForm.idCardBackUrl,
      titleCodes: editForm.titleCodes.map(String),
      titleNames: resolveTitleNames(editForm.titleCodes),
      certificateUrls: editForm.certificateUrls,
      workYears: editForm.workYears,
      graphicPrice: editForm.graphicPrice,
      phonePrice: editForm.phonePrice,
      cityCode: editForm.cityCode,
      cityName: editForm.cityName,
      shelfStatus: editForm.shelfStatus,
      sortWeight: editForm.sortWeight,
    })
    showSuccess('律师资料已更新')
    editVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '更新失败')
  } finally {
    editLoading.value = false
  }
}

async function toggleShelf(row) {
  const nextStatus = row.shelfStatus === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '上架' : '下架'
  await confirmAction(`确认${actionText}律师「${row.name}」吗？`, `${actionText}律师`)
  loading.value = true
  try {
    await updatePractitionerShelf({ id: row.id, shelfStatus: nextStatus })
    showSuccess(`已${actionText}`)
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || `${actionText}失败`)
  } finally {
    loading.value = false
  }
}

function addCertificateUrl(url) {
  if (!url) return
  if (editForm.certificateUrls.length >= 5) {
    showError('证书图片最多5张')
    return
  }
  editForm.certificateUrls.push(url)
}

function removeCertificate(index) {
  editForm.certificateUrls.splice(index, 1)
}

onMounted(async () => {
  await loadMetaOptions()
  await loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>律师运营</strong>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="姓名 / 手机号" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="filters.auditStatus" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="(item, key) in AUDIT_STATUS_MAP" :key="key" :label="item.label" :value="Number(key)" />
        </el-select>
      </el-form-item>
      <el-form-item label="上架状态">
        <el-select v-model="filters.shelfStatus" clearable placeholder="全部" style="width: 120px">
          <el-option label="下架" :value="0" />
          <el-option label="上架" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无律师">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column label="头像" width="80" align="center">
        <template #default="{ row }">
          <TableImageCell :src="row.avatar" :width="40" :height="40" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" min-width="100" />
      <el-table-column prop="phone" label="手机" min-width="130" />
      <el-table-column prop="cityName" label="城市" min-width="90" />
      <el-table-column prop="auditStatus" label="审核状态" width="100">
        <template #default="{ row }">
          <el-tag :type="auditStatusType(row.auditStatus)">{{ auditStatusLabel(row.auditStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="shelfStatus" label="上架" width="80">
        <template #default="{ row }">
          <el-tag :type="row.shelfStatus === 1 ? 'success' : 'info'">{{ row.shelfStatus === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sortWeight" label="排序" width="80" />
      <el-table-column prop="graphicPrice" label="图文价" width="100">
        <template #default="{ row }">{{ formatPrice(row.graphicPrice) }}</template>
      </el-table-column>
      <el-table-column prop="phonePrice" label="电话价" width="100">
        <template #default="{ row }">{{ formatPrice(row.phonePrice) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="200" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('practitioner:ops:update') || !hasOpsBtnPerm" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button
              v-if="isAuth('practitioner:ops:shelf') || !hasOpsBtnPerm"
              link
              :type="row.shelfStatus === 1 ? 'warning' : 'success'"
              @click="toggleShelf(row)"
            >
              {{ row.shelfStatus === 1 ? '下架' : '上架' }}
            </el-button>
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

    <AppDialog v-model="editVisible" title="编辑律师资料（同用户端入驻字段）" width="720px" :loading="editLoading" @confirm="submitEdit">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="110px">
        <el-form-item label="头像" prop="avatar">
          <FileUploadField v-model="editForm.avatar" label="头像" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" maxlength="20" placeholder="联系手机（管理端可改）" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCardNumber">
          <el-input v-model="editForm.idCardNumber" maxlength="18" />
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <el-select v-model="editForm.sex" style="width: 120px">
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="个人简介" prop="introduction">
          <el-input v-model="editForm.introduction" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="擅长领域" prop="troubleIds">
          <el-select v-model="editForm.troubleIds" multiple filterable collapse-tags collapse-tags-tooltip style="width: 100%">
            <el-option v-for="item in troubleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="身份证正面" prop="idCardFrontUrl">
          <FileUploadField v-model="editForm.idCardFrontUrl" label="正面" />
        </el-form-item>
        <el-form-item label="身份证反面" prop="idCardBackUrl">
          <FileUploadField v-model="editForm.idCardBackUrl" label="反面" />
        </el-form-item>
        <el-form-item label="职称" prop="titleCodes">
          <el-select v-model="editForm.titleCodes" multiple filterable collapse-tags collapse-tags-tooltip style="width: 100%">
            <el-option-group v-for="group in titleGroups" :key="group.label" :label="group.label">
              <el-option
                v-for="item in group.items"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="证书图片" prop="certificateUrls">
          <div class="cert-list">
            <div v-for="(url, index) in editForm.certificateUrls" :key="`${url}-${index}`" class="cert-item">
              <el-image :src="url" fit="cover" class="cert-image" />
              <el-button link type="danger" @click="removeCertificate(index)">移除</el-button>
            </div>
            <FileUploadField
              v-if="editForm.certificateUrls.length < 5"
              :model-value="''"
              label="证书"
              @update:model-value="addCertificateUrl"
            />
          </div>
        </el-form-item>
        <el-form-item label="从业年限" prop="workYears">
          <el-input-number v-model="editForm.workYears" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="图文价格" prop="graphicPrice">
          <el-input-number v-model="editForm.graphicPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="电话价格" prop="phonePrice">
          <el-input-number v-model="editForm.phonePrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="城市编码" prop="cityCode">
          <el-input v-model="editForm.cityCode" maxlength="20" placeholder="如 610100" />
        </el-form-item>
        <el-form-item label="城市名称" prop="cityName">
          <el-input v-model="editForm.cityName" maxlength="50" placeholder="如 西安" />
        </el-form-item>
        <el-divider content-position="left">运营字段</el-divider>
        <el-form-item label="上架状态">
          <el-select v-model="editForm.shelfStatus" style="width: 120px">
            <el-option label="下架" :value="0" />
            <el-option label="上架" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序权重">
          <el-input-number v-model="editForm.sortWeight" :min="0" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.cert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}
.cert-item {
  display: flex;
  align-items: center;
  gap: 12px;
}
.cert-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  border: 1px solid var(--el-border-color);
}
</style>
