<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { getPrescriptionInfo, getPrescriptionPage } from '@/api/modules/prescription'
import { showError } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const hasPrescriptionBtnPerm = computed(() => isAuth('prescription:info'))

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const filters = reactive({ keyword: '' })

async function loadData() {
  loading.value = true
  try {
    const data = await getPrescriptionPage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载处方列表失败')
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

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getPrescriptionInfo(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function formatMedicines(json) {
  if (!json) return '-'
  try {
    const parsed = JSON.parse(json)
    return JSON.stringify(parsed, null, 2)
  } catch {
    return json
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>处方追溯</strong>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="诊断关键词" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无处方">
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="patientName" label="患者" min-width="100" />
      <el-table-column prop="diagnosis" label="诊断" min-width="180" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="isAuth('prescription:info') || !hasPrescriptionBtnPerm" link type="primary" @click="openDetail(row)">详情</el-button>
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

    <el-dialog v-model="detailVisible" title="处方详情" width="720px" destroy-on-close>
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单号">{{ detail.orderNo || detail.orderId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="律师">{{ detail.practitionerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="患者">{{ detail.patientName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="诊断" :span="2">{{ detail.diagnosis || '-' }}</el-descriptions-item>
          <el-descriptions-item label="药品信息" :span="2">
            <pre class="medicines-json">{{ formatMedicines(detail.medicinesJson) }}</pre>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ detail.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.medicines-json {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
  font-size: 13px;
  line-height: 1.5;
}
</style>
