<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { auditAppealApi, auditReportApi, reportApi } from '@/api/modules/report'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

/** 处理状态：0待处理 1已处理 2驳回 */
const STATUS_MAP = {
  0: { label: '待处理', type: 'warning' },
  1: { label: '已处理', type: 'success' },
  2: { label: '已驳回', type: 'danger' },
}

/** 申诉状态：0未申诉 1申诉中 2申诉通过 3申诉驳回 */
const APPEAL_STATUS_MAP = {
  0: { label: '未申诉', type: 'info' },
  1: { label: '申诉中', type: 'warning' },
  2: { label: '申诉通过', type: 'success' },
  3: { label: '申诉驳回', type: 'danger' },
}

/** 举报目标类型 */
const TARGET_TYPE_MAP = {
  practitioner: '律师',
  user: '用户',
  indent: '订单',
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const auditVisible = ref(false)
const auditLoading = ref(false)
const auditFormRef = ref()
const auditTarget = ref(null)
const auditForm = reactive({
  status: 1,
  handleRemark: '',
  banUser: false,
  unshelfPractitioner: false,
})

const appealVisible = ref(false)
const appealLoading = ref(false)
const appealFormRef = ref()
const appealTarget = ref(null)
const appealForm = reactive({
  appealStatus: 2,
  handleRemark: '',
})

const auditRules = {
  handleRemark: [{ required: true, message: '请填写处理备注', trigger: 'blur' }],
}

const appealRules = {
  handleRemark: [{ required: true, message: '请填写申诉处理备注', trigger: 'blur' }],
}

const hasReportBtnPerm = computed(() => (
  isAuth('report:audit:approve') || isAuth('report:audit:reject') || isAuth('report:info')
))

const filters = reactive({
  reportNo: '',
  targetType: '',
  status: '',
  appealStatus: '',
  hidden: '',
})

const route = useRoute()

function applyRouteFilters() {
  if (route.query.status !== undefined && route.query.status !== '') {
    filters.status = Number(route.query.status)
  }
  if (route.query.appealStatus !== undefined && route.query.appealStatus !== '') {
    filters.appealStatus = Number(route.query.appealStatus)
  }
}

function statusLabel(status) {
  return STATUS_MAP[status]?.label || '未知'
}

function statusType(status) {
  return STATUS_MAP[status]?.type || 'info'
}

function appealStatusLabel(status) {
  return APPEAL_STATUS_MAP[status]?.label || '未知'
}

function appealStatusType(status) {
  return APPEAL_STATUS_MAP[status]?.type || 'info'
}

function targetTypeLabel(type) {
  return TARGET_TYPE_MAP[type] || type || '-'
}

async function loadData() {
  loading.value = true
  try {
    const data = await reportApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      reportNo: filters.reportNo || undefined,
      targetType: filters.targetType || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
      appealStatus: filters.appealStatus === '' ? undefined : Number(filters.appealStatus),
      hidden: filters.hidden === '' ? undefined : Number(filters.hidden),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载举报列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.reportNo = ''
  filters.targetType = ''
  filters.status = ''
  filters.appealStatus = ''
  filters.hidden = ''
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await reportApi.info(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function openAudit(row, status) {
  auditTarget.value = row
  auditForm.status = status
  auditForm.handleRemark = ''
  auditForm.banUser = row.targetType === 'user'
  auditForm.unshelfPractitioner = row.targetType === 'practitioner'
  auditVisible.value = true
}

async function submitAudit() {
  const valid = await validateForm(auditFormRef)
  if (!valid || !auditTarget.value) return
  auditLoading.value = true
  try {
    await auditReportApi({
      id: auditTarget.value.id,
      status: auditForm.status,
      handleRemark: auditForm.handleRemark.trim(),
      banUser: auditForm.banUser || undefined,
      unshelfPractitioner: auditForm.unshelfPractitioner || undefined,
    })
    showSuccess(auditForm.status === 1 ? '举报已处理' : '举报已驳回')
    auditVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '审核失败')
  } finally {
    auditLoading.value = false
  }
}

function openAppealAudit(row, appealStatus) {
  appealTarget.value = row
  appealForm.appealStatus = appealStatus
  appealForm.handleRemark = ''
  appealVisible.value = true
}

async function submitAppealAudit() {
  const valid = await validateForm(appealFormRef)
  if (!valid || !appealTarget.value) return
  appealLoading.value = true
  try {
    await auditAppealApi({
      id: appealTarget.value.id,
      appealStatus: appealForm.appealStatus,
      handleRemark: appealForm.handleRemark.trim(),
    })
    showSuccess(appealForm.appealStatus === 2 ? '申诉已通过，已取消用户端公示' : '申诉已驳回')
    appealVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '申诉审核失败')
  } finally {
    appealLoading.value = false
  }
}

onMounted(() => {
  applyRouteFilters()
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>举报处理</strong>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="举报单号">
        <el-input v-model="filters.reportNo" clearable placeholder="模糊搜索" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="目标类型">
        <el-select v-model="filters.targetType" clearable placeholder="全部">
          <el-option label="律师" value="practitioner" />
          <el-option label="用户" value="user" />
          <el-option label="订单" value="indent" />
        </el-select>
      </el-form-item>
      <el-form-item label="处理状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="待处理" value="0" />
          <el-option label="已处理" value="1" />
          <el-option label="已驳回" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="申诉状态">
        <el-select v-model="filters.appealStatus" clearable placeholder="全部">
          <el-option label="未申诉" value="0" />
          <el-option label="申诉中" value="1" />
          <el-option label="申诉通过" value="2" />
          <el-option label="申诉驳回" value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="是否隐藏">
        <el-select v-model="filters.hidden" clearable placeholder="全部">
          <el-option label="可见" value="0" />
          <el-option label="已隐藏" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无举报记录">
      <el-table-column prop="reportNo" label="举报单号" min-width="150" />
      <el-table-column prop="userPhone" label="举报人手机" min-width="120" />
      <el-table-column prop="userName" label="举报人昵称" min-width="120" />
      <el-table-column label="目标类型" width="100">
        <template #default="{ row }">{{ targetTypeLabel(row.targetType) }}</template>
      </el-table-column>
      <el-table-column prop="reasonText" label="举报原因" min-width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申诉" width="100">
        <template #default="{ row }">
          <el-tag :type="appealStatusType(row.appealStatus)">{{ appealStatusLabel(row.appealStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="可见" width="80">
        <template #default="{ row }">
          <el-tag :type="row.hidden === 1 ? 'info' : 'success'">{{ row.hidden === 1 ? '已隐藏' : '可见' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" min-width="160" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button v-if="isAuth('report:info') || !hasReportBtnPerm" link type="primary" @click="openDetail(row)">详情</el-button>
          <template v-if="row.status === 0 && row.hidden !== 1">
            <el-button v-if="isAuth('report:audit:approve') || !hasReportBtnPerm" link type="success" @click="openAudit(row, 1)">已处理</el-button>
            <el-button v-if="isAuth('report:audit:reject') || !hasReportBtnPerm" link type="danger" @click="openAudit(row, 2)">驳回</el-button>
          </template>
          <template v-if="row.appealStatus === 1">
            <el-button v-if="isAuth('report:audit:approve') || !hasReportBtnPerm" link type="success" @click="openAppealAudit(row, 2)">通过申诉</el-button>
            <el-button v-if="isAuth('report:audit:reject') || !hasReportBtnPerm" link type="danger" @click="openAppealAudit(row, 3)">驳回申诉</el-button>
          </template>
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

    <AppDialog v-model="detailVisible" title="举报详情" :show-footer="false" width="640px">
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="1" border>
          <el-descriptions-item label="举报单号">{{ detail.reportNo }}</el-descriptions-item>
          <el-descriptions-item label="举报人">{{ detail.userName || '-' }}（{{ detail.userPhone || '-' }}）</el-descriptions-item>
          <el-descriptions-item label="目标类型">{{ targetTypeLabel(detail.targetType) }}</el-descriptions-item>
          <el-descriptions-item label="原因编码">{{ detail.reasonCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="原因说明">{{ detail.reasonText }}</el-descriptions-item>
          <el-descriptions-item label="详细内容">{{ detail.content || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理状态">
            <el-tag :type="statusType(detail.status)">{{ statusLabel(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申诉状态">
            <el-tag :type="appealStatusType(detail.appealStatus)">{{ appealStatusLabel(detail.appealStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="是否隐藏">{{ detail.hidden === 1 ? '已隐藏' : '可见' }}</el-descriptions-item>
          <el-descriptions-item label="申诉说明">{{ detail.appealContent || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理备注">{{ detail.handleRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="举证图片">
            <div v-if="detail.imageUrls?.length" class="image-list">
              <el-image
                v-for="(url, index) in detail.imageUrls"
                :key="'img-' + index"
                :src="url"
                :preview-src-list="detail.imageUrls"
                fit="cover"
                style="width: 64px; height: 64px; margin-right: 8px"
              />
            </div>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="举证视频">
            <div v-if="detail.videoUrls?.length" class="image-list">
              <a v-for="(url, index) in detail.videoUrls" :key="'v-' + index" :href="url" target="_blank" rel="noopener">视频{{ index + 1 }}</a>
            </div>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="申诉举证">
            <div v-if="detail.appealImageUrls?.length" class="image-list">
              <el-image
                v-for="(url, index) in detail.appealImageUrls"
                :key="'a-' + index"
                :src="url"
                :preview-src-list="detail.appealImageUrls"
                fit="cover"
                style="width: 64px; height: 64px; margin-right: 8px"
              />
            </div>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </AppDialog>

    <AppDialog
      v-model="auditVisible"
      :title="auditForm.status === 1 ? '处理举报' : '驳回举报'"
      :loading="auditLoading"
      width="520px"
      @confirm="submitAudit"
    >
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditRules" label-width="110px">
        <el-form-item label="处理备注" prop="handleRemark">
          <el-input v-model="auditForm.handleRemark" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item v-if="auditTarget?.targetType === 'user'" label="联动处置">
          <el-checkbox v-model="auditForm.banUser">禁用被举报用户</el-checkbox>
        </el-form-item>
        <el-form-item v-if="auditTarget?.targetType === 'practitioner'" label="联动处置">
          <el-checkbox v-model="auditForm.unshelfPractitioner">下架被举报律师</el-checkbox>
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="appealVisible"
      :title="appealForm.appealStatus === 2 ? '通过申诉' : '驳回申诉'"
      :loading="appealLoading"
      width="520px"
      @confirm="submitAppealAudit"
    >
      <el-form ref="appealFormRef" :model="appealForm" :rules="appealRules" label-width="110px">
        <el-form-item label="处理备注" prop="handleRemark">
          <el-input v-model="appealForm.handleRemark" type="textarea" :rows="4" maxlength="500" show-word-limit
            :placeholder="appealForm.appealStatus === 2 ? '通过后将取消用户端投诉公示' : '请填写驳回原因'" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
