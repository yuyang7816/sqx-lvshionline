<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableImageCell from '@/components/common/TableImageCell.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import {
  auditPractitionerApi,
  getPractitionerAuditInfo,
  getPractitionerAuditPage,
} from '@/api/modules/practitioner-audit'
import { isAuth } from '@/utils/tool'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

/** 入驻审核状态：0未申请 1审核中 2已通过 3已拒绝 */
const AUDIT_STATUS_MAP = {
  0: { label: '未申请', type: 'info' },
  1: { label: '审核中', type: 'warning' },
  2: { label: '已通过', type: 'success' },
  3: { label: '已拒绝', type: 'danger' },
}

const SEX_MAP = { 1: '男', 2: '女' }

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const rejectVisible = ref(false)
const rejectLoading = ref(false)
const rejectFormRef = ref()
const rejectTargetId = ref(null)
const rejectForm = reactive({ rejectReason: '' })

const rejectRules = {
  rejectReason: [{ required: true, message: '请填写拒绝原因', trigger: 'blur' }],
}

const filters = reactive({
  keyword: '',
  auditStatus: '',
})

function auditStatusLabel(status) {
  return AUDIT_STATUS_MAP[status]?.label || '未知'
}

function auditStatusType(status) {
  return AUDIT_STATUS_MAP[status]?.type || 'info'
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

function formatTroubleNames(row) {
  if (Array.isArray(row.troubleNames) && row.troubleNames.length) {
    return row.troubleNames.join('、')
  }
  return '-'
}

function formatPrice(price) {
  if (price == null || price === '') return '-'
  return `¥${Number(price).toFixed(2)}`
}

async function loadData() {
  loading.value = true
  try {
    const data = await getPractitionerAuditPage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
      auditStatus: filters.auditStatus === '' ? undefined : Number(filters.auditStatus),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载入驻审核列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { keyword: '', auditStatus: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getPractitionerAuditInfo(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function handleApprove(row) {
  await confirmAction(`确认通过律师「${row.name}」的入驻申请吗？`, '审核通过')
  loading.value = true
  try {
    await auditPractitionerApi({ id: row.id, pass: true })
    showSuccess('已通过入驻审核')
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '审核通过失败')
  } finally {
    loading.value = false
  }
}

function openReject(row) {
  rejectTargetId.value = row.id
  rejectForm.rejectReason = ''
  rejectVisible.value = true
}

async function submitReject() {
  const valid = await validateForm(rejectFormRef)
  if (!valid) return
  rejectLoading.value = true
  try {
    await auditPractitionerApi({
      id: rejectTargetId.value,
      pass: false,
      rejectReason: rejectForm.rejectReason.trim(),
    })
    showSuccess('已拒绝入驻申请')
    rejectVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '拒绝失败')
  } finally {
    rejectLoading.value = false
  }
}

function canAudit(row) {
  return row.auditStatus === 1
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>律师入驻审核</strong>
      </div>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input
          v-model="filters.keyword"
          clearable
          placeholder="姓名 / 手机号"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="filters.auditStatus" clearable placeholder="全部">
          <el-option label="审核中" :value="1" />
          <el-option label="已通过" :value="2" />
          <el-option label="已拒绝" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无入驻申请">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column label="头像" width="80" align="center">
        <template #default="{ row }">
          <TableImageCell :src="row.avatar" :width="40" :height="40" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" min-width="100" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column label="律师VIP" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.practitionerIsVip" type="warning" effect="plain">VIP</el-tag>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="titles" label="职称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="graphicPrice" label="图文价" width="100">
        <template #default="{ row }">{{ formatPrice(row.graphicPrice) }}</template>
      </el-table-column>
      <el-table-column prop="phonePrice" label="电话价" width="100">
        <template #default="{ row }">{{ formatPrice(row.phonePrice) }}</template>
      </el-table-column>
      <el-table-column prop="troubleNames" label="擅长领域" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ formatTroubleNames(row) }}</template>
      </el-table-column>
      <el-table-column prop="auditStatus" label="审核状态" width="100">
        <template #default="{ row }">
          <el-tag :type="auditStatusType(row.auditStatus)">
            {{ auditStatusLabel(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="rejectReason" label="拒绝原因" min-width="160" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" min-width="170" />
      <el-table-column label="操作" min-width="200" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <template v-if="canAudit(row)">
              <el-button
                v-if="isAuth('practitioner:audit:approve')"
                link
                type="success"
                @click="handleApprove(row)"
              >
                通过
              </el-button>
              <el-button
                v-if="isAuth('practitioner:audit:reject')"
                link
                type="danger"
                @click="openReject(row)"
              >
                拒绝
              </el-button>
              <template v-if="!isAuth('practitioner:audit:approve') && !isAuth('practitioner:audit:reject')">
                <el-button link type="success" @click="handleApprove(row)">通过</el-button>
                <el-button link type="danger" @click="openReject(row)">拒绝</el-button>
              </template>
            </template>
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

    <el-dialog v-model="detailVisible" title="入驻申请详情" width="720px" destroy-on-close>
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="姓名">{{ detail.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detail.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="律师VIP">
            <el-tag v-if="detail.practitionerIsVip" type="warning" effect="plain">VIP</el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="性别">{{ SEX_MAP[detail.sex] || '-' }}</el-descriptions-item>
          <el-descriptions-item label="从业年限">
            {{ detail.workYears == null ? '-' : `${detail.workYears}年` }}
          </el-descriptions-item>
          <el-descriptions-item label="审核状态">
            <el-tag :type="auditStatusType(detail.auditStatus)">
              {{ auditStatusLabel(detail.auditStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="职称" :span="2">{{ detail.titles || '-' }}</el-descriptions-item>
          <el-descriptions-item label="图文价格">{{ formatPrice(detail.graphicPrice) }}</el-descriptions-item>
          <el-descriptions-item label="电话价格">{{ formatPrice(detail.phonePrice) }}</el-descriptions-item>
          <el-descriptions-item label="擅长领域" :span="2">{{ formatTroubleNames(detail) }}</el-descriptions-item>
          <el-descriptions-item label="个人简介" :span="2">{{ detail.introduction || '-' }}</el-descriptions-item>
          <el-descriptions-item label="拒绝原因" :span="2">{{ detail.rejectReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请时间" :span="2">{{ detail.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="头像" :span="2">
            <el-image
              v-if="detail.avatar"
              :src="detail.avatar"
              fit="cover"
              style="width: 80px; height: 80px; border-radius: 4px"
              :preview-src-list="[detail.avatar]"
            />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="身份证正面" :span="1">
            <el-image
              v-if="detail.idCardFrontUrl"
              :src="detail.idCardFrontUrl"
              fit="cover"
              style="width: 120px; height: 80px; border-radius: 4px"
              :preview-src-list="[detail.idCardFrontUrl]"
            />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="身份证反面" :span="1">
            <el-image
              v-if="detail.idCardBackUrl"
              :src="detail.idCardBackUrl"
              fit="cover"
              style="width: 120px; height: 80px; border-radius: 4px"
              :preview-src-list="[detail.idCardBackUrl]"
            />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="证书图片" :span="2">
            <el-space v-if="parseJsonList(detail.certificateUrls).length" wrap>
              <el-image
                v-for="(url, index) in parseJsonList(detail.certificateUrls)"
                :key="`${url}-${index}`"
                :src="url"
                fit="cover"
                style="width: 80px; height: 80px; border-radius: 4px"
                :preview-src-list="parseJsonList(detail.certificateUrls)"
              />
            </el-space>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <AppDialog
      v-model="rejectVisible"
      title="拒绝入驻申请"
      width="520px"
      :loading="rejectLoading"
      @confirm="submitReject"
    >
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules" label-width="96px">
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            placeholder="请填写拒绝原因，将展示给申请人"
          />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>
