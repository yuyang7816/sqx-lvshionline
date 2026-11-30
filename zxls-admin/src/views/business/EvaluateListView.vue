<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { getEvaluateInfo, getEvaluatePage, updateEvaluateVisible } from '@/api/modules/evaluate'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const hasEvaluateBtnPerm = computed(() => isAuth('evaluate:info') || isAuth('evaluate:visible'))

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const filters = reactive({
  keyword: '',
  star: '',
  visible: '',
})

async function loadData() {
  loading.value = true
  try {
    const data = await getEvaluatePage({
      page: pageNum.value,
      limit: pageSize.value,
      keyword: filters.keyword || undefined,
      visible: filters.visible === '' ? undefined : Number(filters.visible),
    })
    let list = data.list
    if (filters.star !== '') {
      list = list.filter((item) => item.star === Number(filters.star))
    }
    tableData.value = list
    total.value = filters.star !== '' ? list.length : data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载评价列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, { keyword: '', star: '', visible: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getEvaluateInfo(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function toggleVisible(row) {
  const nextVisible = row.visible === 1 ? 0 : 1
  const actionText = nextVisible === 1 ? '显示' : '隐藏'
  await confirmAction(`确认${actionText}该评价吗？`, `${actionText}评价`)
  loading.value = true
  try {
    await updateEvaluateVisible({ id: row.id, visible: nextVisible })
    showSuccess(`评价已${actionText}`)
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '操作失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>评价管理</strong>
    </template>

    <el-form :inline="true" class="search-grid">
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" clearable placeholder="评价内容" @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="星级">
        <el-select v-model="filters.star" clearable placeholder="全部" style="width: 100px">
          <el-option v-for="n in 5" :key="n" :label="`${n}星`" :value="n" />
        </el-select>
      </el-form-item>
      <el-form-item label="可见性">
        <el-select v-model="filters.visible" clearable placeholder="全部" style="width: 100px">
          <el-option label="隐藏" :value="0" />
          <el-option label="展示" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无评价">
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="star" label="星级" width="80">
        <template #default="{ row }">{{ row.star }}星</template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="visible" label="可见" width="80">
        <template #default="{ row }">
          <el-tag :type="row.visible === 1 ? 'success' : 'info'">{{ row.visible === 1 ? '展示' : '隐藏' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" min-width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-space>
            <el-button v-if="isAuth('evaluate:info') || !hasEvaluateBtnPerm" link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="isAuth('evaluate:visible') || !hasEvaluateBtnPerm"
              link
              :type="row.visible === 1 ? 'warning' : 'success'"
              @click="toggleVisible(row)"
            >
              {{ row.visible === 1 ? '隐藏' : '显示' }}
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

    <el-dialog v-model="detailVisible" title="评价详情" width="640px" destroy-on-close>
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="用户">{{ detail.userName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="律师">{{ detail.practitionerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="星级">{{ detail.star }}星</el-descriptions-item>
          <el-descriptions-item label="可见">
            <el-tag :type="detail.visible === 1 ? 'success' : 'info'">{{ detail.visible === 1 ? '展示' : '隐藏' }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="标签" :span="2">{{ detail.tags || '-' }}</el-descriptions-item>
          <el-descriptions-item label="内容" :span="2">{{ detail.content || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单号">{{ detail.orderNo || detail.orderId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </el-card>
</template>
