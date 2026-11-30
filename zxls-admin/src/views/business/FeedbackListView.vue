<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { getFeedbackInfo, getFeedbackPage, handleFeedback } from '@/api/modules/feedback'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const STATUS_MAP = {
  0: { label: '待处理', type: 'warning' },
  1: { label: '已回复', type: 'success' },
  2: { label: '已关闭', type: 'info' },
}

const hasFeedbackBtnPerm = computed(() => isAuth('feedback:info') || isAuth('feedback:handle'))

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const handleVisible = ref(false)
const handleLoading = ref(false)
const handleFormRef = ref()
const handleTargetId = ref(null)
const handleForm = reactive({ status: 1, reply: '' })

const filters = reactive({ status: '' })

const handleRules = {
  reply: [{ required: true, message: '请填写回复内容', trigger: 'blur' }],
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
}

function statusLabel(status) {
  return STATUS_MAP[status]?.label || '未知'
}

function statusType(status) {
  return STATUS_MAP[status]?.type || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const data = await getFeedbackPage({
      page: pageNum.value,
      limit: pageSize.value,
      status: filters.status === '' ? undefined : Number(filters.status),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载反馈列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  filters.status = ''
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getFeedbackInfo(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function openHandle(row) {
  handleTargetId.value = row.id
  handleForm.status = 1
  handleForm.reply = ''
  handleVisible.value = true
}

async function submitHandle() {
  const valid = await validateForm(handleFormRef)
  if (!valid) return
  handleLoading.value = true
  try {
    await handleFeedback({
      id: handleTargetId.value,
      status: handleForm.status,
      reply: handleForm.reply.trim(),
    })
    showSuccess('反馈已处理')
    handleVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '处理失败')
  } finally {
    handleLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>意见反馈</strong>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="处理状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="(item, key) in STATUS_MAP" :key="key" :label="item.label" :value="Number(key)" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无反馈">
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="userPhone" label="手机号" min-width="130" />
      <el-table-column prop="title" label="标题" min-width="120" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" min-width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('feedback:info') || !hasFeedbackBtnPerm" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="(isAuth('feedback:handle') || !hasFeedbackBtnPerm) && row.status === 0" link type="success" @click="openHandle(row)">处理</el-button>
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

    <el-dialog v-model="detailVisible" title="反馈详情" width="720px" destroy-on-close>
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="用户">{{ detail.userName || '-' }}（{{ detail.userPhone || '-' }}）</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detail.status)">{{ statusLabel(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="标题" :span="2">{{ detail.title || '-' }}</el-descriptions-item>
          <el-descriptions-item label="内容" :span="2">{{ detail.content || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系方式" :span="2">{{ detail.contact || '-' }}</el-descriptions-item>
          <el-descriptions-item label="运营回复" :span="2">{{ detail.reply || '-' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理时间">{{ detail.handleTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="图片" :span="2">
            <div v-if="detail.imageUrls?.length" class="image-list">
              <el-image
                v-for="(url, index) in detail.imageUrls"
                :key="index"
                :src="url"
                :preview-src-list="detail.imageUrls"
                fit="cover"
                style="width: 64px; height: 64px"
              />
            </div>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <AppDialog v-model="handleVisible" title="处理反馈" width="520px" :loading="handleLoading" @confirm="submitHandle">
      <el-form ref="handleFormRef" :model="handleForm" :rules="handleRules" label-width="96px">
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="handleForm.status" style="width: 100%">
            <el-option label="已回复" :value="1" />
            <el-option label="已关闭" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="回复内容" prop="reply">
          <el-input v-model="handleForm.reply" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="请填写回复内容" />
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
