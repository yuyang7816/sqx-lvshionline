<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import EChartBox from '@/components/common/EChartBox.vue'
import {
  getDashboardOrderPie,
  getDashboardOrderTrend,
  getDashboardRankList,
  getDashboardSummary,
  getDashboardTodo,
  getDashboardUserBar,
} from '@/api/modules/dashboard'
import { BRAND_ADMIN_TITLE } from '@/constants/brand'
import { useAuthStore } from '@/stores/auth'
import { showError } from '@/utils/modal'

const router = useRouter()
const authStore = useAuthStore()

const RANGE_OPTIONS = [
  { label: '今天', value: 'today' },
  { label: '昨天', value: 'yesterday' },
  { label: '近7天', value: 'last7Days' },
  { label: '本月', value: 'thisMonth' },
  { label: '本年', value: 'thisYear' },
  { label: '时间范围', value: 'custom' },
]

const rangeType = ref('last7Days')
const customRange = ref([])
const showCustomPicker = computed(() => rangeType.value === 'custom')

const filter = computed(() => {
  const payload = { rangeType: rangeType.value }
  if (rangeType.value === 'custom' && Array.isArray(customRange.value) && customRange.value.length === 2) {
    payload.startTime = customRange.value[0]
    payload.endTime = customRange.value[1]
  }
  return payload
})

const summaryLoading = ref(false)
const todoLoading = ref(false)
const trendLoading = ref(false)
const pieLoading = ref(false)
const barLoading = ref(false)
const rankLoading = ref(false)

const summary = reactive({
  gmv: 0,
  orderCount: 0,
  paidOrderCount: 0,
  newUserCount: 0,
  refundAmount: 0,
  refundCount: 0,
  vipOrderCount: 0,
  commissionAmount: 0,
  appUserTotal: 0,
  practitionerTotal: 0,
})

const todo = reactive({
  pendingPractitionerAudit: 0,
  pendingRefund: 0,
  pendingWithdraw: 0,
  pendingReport: 0,
  pendingAppeal: 0,
  pendingFeedback: 0,
  pendingSettleCount: 0,
  overduePendingConsult: 0,
  pendingLogoff: 0,
})

const trend = reactive({ dates: [], gmvSeries: [], orderSeries: [] })
const pie = reactive({ items: [] })
const bar = reactive({ dates: [], newUserSeries: [] })
const practitionerRanks = ref([])
const orderRanks = ref([])

const metricCards = computed(() => [
  { key: 'gmv', label: '区间成交额', format: 'money', color: '#409eff' },
  { key: 'orderCount', label: '区间订单数', color: '#e6a23c' },
  { key: 'paidOrderCount', label: '已支付订单', color: '#67c23a' },
  { key: 'newUserCount', label: '新增用户', color: '#626aef' },
  { key: 'refundAmount', label: '退款金额', format: 'money', color: '#f56c6c', path: '/orders?tab=refund' },
  { key: 'refundCount', label: '退款单数', color: '#f56c6c', path: '/orders?tab=refund' },
  { key: 'vipOrderCount', label: '会员订单', color: '#722ed1', path: '/vip?tab=orders' },
  { key: 'commissionAmount', label: '佣金金额', format: 'money', color: '#eb2f96' },
  { key: 'appUserTotal', label: '用户总数', color: '#13c2c2', path: '/users' },
  { key: 'practitionerTotal', label: '律师总数', color: '#08979c', path: '/practitioners?tab=ops' },
])

const todoCards = [
  { key: 'pendingPractitionerAudit', label: '待审入驻', path: '/practitioners', color: '#f56c6c' },
  { key: 'pendingRefund', label: '退款中', path: '/orders?tab=refund', color: '#e6a23c' },
  { key: 'pendingWithdraw', label: '待审提现', path: '/withdraws', color: '#409eff' },
  { key: 'pendingReport', label: '待处理举报', path: '/reports?status=0', color: '#909399' },
  { key: 'pendingAppeal', label: '待审申诉', path: '/reports?appealStatus=1', color: '#d4380d' },
  { key: 'pendingFeedback', label: '待处理反馈', path: '/feedbacks', color: '#67c23a' },
  { key: 'pendingSettleCount', label: '待结算订单', path: '/orders?tab=settle', color: '#fa8c16' },
  { key: 'overduePendingConsult', label: '逾期未咨询', path: '/appointments', color: '#cf1322' },
  { key: 'pendingLogoff', label: '待审注销', path: '/logoffs', color: '#531dab' },
]

const lineOption = computed(() => ({
  color: ['#409eff', '#e6a23c'],
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'cross', crossStyle: { color: '#c0c4cc' } },
    valueFormatter: (v) => (v == null ? '-' : String(v)),
  },
  legend: {
    data: ['成交额', '订单数'],
    top: 4,
    right: 8,
    itemWidth: 12,
    itemHeight: 8,
    itemGap: 16,
    icon: 'roundRect',
    textStyle: { color: '#606266', fontSize: 12 },
  },
  grid: {
    left: 16,
    right: 16,
    top: 48,
    bottom: 8,
    containLabel: true,
  },
  xAxis: {
    type: 'category',
    data: trend.dates,
    boundaryGap: false,
    axisTick: { show: false },
    axisLine: { lineStyle: { color: '#e4e7ed' } },
    axisLabel: {
      color: '#909399',
      fontSize: 12,
      hideOverlap: true,
      margin: 12,
      formatter: formatAxisLabel,
    },
  },
  yAxis: [
    {
      type: 'value',
      name: '金额',
      nameGap: 10,
      nameTextStyle: { color: '#909399', fontSize: 12, align: 'left', padding: [0, 0, 0, 0] },
      axisLabel: {
        color: '#909399',
        fontSize: 12,
        formatter: (v) => formatAxisMoney(v),
      },
      splitLine: { lineStyle: { type: 'dashed', color: '#ebeef5' } },
      axisLine: { show: false },
      axisTick: { show: false },
    },
    {
      type: 'value',
      name: '单量',
      nameGap: 10,
      nameTextStyle: { color: '#909399', fontSize: 12, align: 'right' },
      axisLabel: { color: '#909399', fontSize: 12 },
      splitLine: { show: false },
      axisLine: { show: false },
      axisTick: { show: false },
      minInterval: 1,
    },
  ],
  series: [
    {
      name: '成交额',
      type: 'line',
      smooth: true,
      showSymbol: false,
      symbolSize: 6,
      data: trend.gmvSeries,
      lineStyle: { width: 2.5 },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64,158,255,0.22)' },
            { offset: 1, color: 'rgba(64,158,255,0.02)' },
          ],
        },
      },
    },
    {
      name: '订单数',
      type: 'line',
      smooth: true,
      showSymbol: false,
      symbolSize: 6,
      yAxisIndex: 1,
      data: trend.orderSeries,
      lineStyle: { width: 2.5 },
    },
  ],
}))

const pieTotal = computed(() =>
  (pie.items || []).reduce((sum, item) => sum + Number(item.value || 0), 0),
)

const pieOption = computed(() => ({
  color: ['#909399', '#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#626aef', '#13c2c2', '#eb2f96'],
  tooltip: { trigger: 'item', formatter: '{b}<br/>{c} 单（{d}%）' },
  legend: {
    type: 'scroll',
    orient: 'vertical',
    right: 4,
    top: 'middle',
    itemWidth: 10,
    itemHeight: 10,
    itemGap: 10,
    textStyle: { color: '#606266', fontSize: 12 },
    formatter: (name) => {
      const row = (pie.items || []).find((item) => item.name === name)
      const val = Number(row?.value || 0)
      return `${name}  ${val}`
    },
  },
  series: [
    {
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['38%', '50%'],
      avoidLabelOverlap: true,
      data: (pie.items || []).map((item) => ({
        name: item.name,
        value: Number(item.value || 0),
      })),
      label: {
        show: true,
        position: 'outside',
        formatter: '{d}%',
        color: '#606266',
        fontSize: 12,
      },
      labelLine: {
        length: 12,
        length2: 8,
        smooth: true,
      },
      emphasis: {
        scale: true,
        scaleSize: 4,
        label: { show: true, fontWeight: 600 },
      },
    },
  ],
}))

const barOption = computed(() => ({
  color: ['#626aef'],
  tooltip: { trigger: 'axis' },
  grid: {
    left: 16,
    right: 16,
    top: 28,
    bottom: 8,
    containLabel: true,
  },
  xAxis: {
    type: 'category',
    data: bar.dates,
    axisTick: { show: false },
    axisLine: { lineStyle: { color: '#e4e7ed' } },
    axisLabel: {
      color: '#909399',
      fontSize: 12,
      hideOverlap: true,
      margin: 12,
      formatter: formatAxisLabel,
    },
  },
  yAxis: {
    type: 'value',
    minInterval: 1,
    axisLabel: { color: '#909399', fontSize: 12 },
    splitLine: { lineStyle: { type: 'dashed', color: '#ebeef5' } },
    axisLine: { show: false },
    axisTick: { show: false },
  },
  series: [
    {
      name: '新增用户',
      type: 'bar',
      barMaxWidth: 36,
      data: bar.newUserSeries,
      itemStyle: { borderRadius: [4, 4, 0, 0] },
    },
  ],
}))

function formatAxisLabel(value) {
  const text = String(value || '')
  // yyyy-MM-dd → MM-dd，减少底部拥挤；月份轴保持 yyyy-MM
  if (/^\d{4}-\d{2}-\d{2}$/.test(text)) return text.slice(5)
  return text
}

function formatAxisMoney(val) {
  const n = Number(val || 0)
  if (Math.abs(n) >= 10000) return `${(n / 10000).toFixed(n % 10000 === 0 ? 0 : 1)}万`
  if (Math.abs(n) >= 1000) return `${(n / 1000).toFixed(n % 1000 === 0 ? 0 : 1)}k`
  return String(n)
}

function formatMoney(val) {
  return `¥${Number(val || 0).toFixed(2)}`
}

function formatMetric(item) {
  const val = summary[item.key]
  return item.format === 'money' ? formatMoney(val) : (val ?? 0)
}

function goTo(path) {
  if (path) router.push(path)
}

function onRangeTypeChange(val) {
  if (val !== 'custom') {
    customRange.value = []
    loadAllModules()
  }
}

function onCustomRangeChange(val) {
  if (Array.isArray(val) && val.length === 2 && val[0] && val[1]) {
    loadAllModules()
  }
}

async function loadSummary() {
  summaryLoading.value = true
  try {
    const data = await getDashboardSummary(filter.value)
    Object.assign(summary, data || {})
  } catch (error) {
    showError(error?.msg || error?.message || '加载经营指标失败')
  } finally {
    summaryLoading.value = false
  }
}

async function loadTodo() {
  todoLoading.value = true
  try {
    const data = await getDashboardTodo()
    Object.assign(todo, data || {})
  } catch (error) {
    showError(error?.msg || error?.message || '加载待办失败')
  } finally {
    todoLoading.value = false
  }
}

async function loadTrend() {
  trendLoading.value = true
  try {
    const data = await getDashboardOrderTrend(filter.value)
    trend.dates = data?.dates || []
    trend.gmvSeries = data?.gmvSeries || []
    trend.orderSeries = data?.orderSeries || []
  } catch (error) {
    showError(error?.msg || error?.message || '加载成交趋势失败')
  } finally {
    trendLoading.value = false
  }
}

async function loadPie() {
  pieLoading.value = true
  try {
    const data = await getDashboardOrderPie(filter.value)
    pie.items = data?.items || []
  } catch (error) {
    showError(error?.msg || error?.message || '加载订单结构失败')
  } finally {
    pieLoading.value = false
  }
}

async function loadBar() {
  barLoading.value = true
  try {
    const data = await getDashboardUserBar(filter.value)
    bar.dates = data?.dates || []
    bar.newUserSeries = data?.newUserSeries || []
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户增长失败')
  } finally {
    barLoading.value = false
  }
}

async function loadRank() {
  rankLoading.value = true
  try {
    const data = await getDashboardRankList(filter.value)
    practitionerRanks.value = data?.practitionerRanks || []
    orderRanks.value = data?.orderRanks || []
  } catch (error) {
    showError(error?.msg || error?.message || '加载排行失败')
  } finally {
    rankLoading.value = false
  }
}

function loadAllModules() {
  if (rangeType.value === 'custom') {
    if (!Array.isArray(customRange.value) || customRange.value.length !== 2) {
      return
    }
  }
  // 分模块并行请求，互不影响
  loadSummary()
  loadTodo()
  loadTrend()
  loadPie()
  loadBar()
  loadRank()
}

watch(rangeType, (val, oldVal) => {
  if (val === 'custom' && oldVal !== 'custom') {
    // 仅展开时间选择，等选完再请求
    return
  }
})

onMounted(loadAllModules)
</script>

<template>
  <div class="dashboard-page">
    <el-card shadow="never" class="page-card filter-card">
      <div class="filter-row">
        <div class="filter-title">
          <strong>{{ BRAND_ADMIN_TITLE }}</strong>
          <span class="filter-sub">欢迎，{{ authStore.profile?.name || '管理员' }} · 经营数据默认近7天</span>
        </div>
        <div class="filter-actions">
          <el-radio-group v-model="rangeType" size="default" @change="onRangeTypeChange">
            <el-radio-button v-for="item in RANGE_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio-button>
          </el-radio-group>
          <el-date-picker
            v-if="showCustomPicker"
            v-model="customRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            unlink-panels
            class="custom-range"
            @change="onCustomRangeChange"
          />
          <el-button type="primary" :disabled="rangeType === 'custom' && !(customRange && customRange.length === 2)" @click="loadAllModules">
            刷新
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="page-card">
      <template #header><strong>经营指标</strong></template>
      <el-row v-loading="summaryLoading" :gutter="16">
        <el-col v-for="item in metricCards" :key="item.key" :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
          <el-card shadow="hover" class="stat-card" @click="goTo(item.path)">
            <div class="stat-card__value" :style="{ color: item.color }">{{ formatMetric(item) }}</div>
            <div class="stat-card__label">{{ item.label }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="never" class="page-card">
      <template #header><strong>待办事项</strong><span class="header-tip">实时状态，不受时间筛选影响</span></template>
      <el-row v-loading="todoLoading" :gutter="16">
        <el-col v-for="item in todoCards" :key="item.key" :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
          <el-card shadow="hover" class="stat-card todo-card" @click="goTo(item.path)">
            <div class="stat-card__value" :style="{ color: item.color }">{{ todo[item.key] ?? 0 }}</div>
            <div class="stat-card__label">{{ item.label }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <el-card v-loading="trendLoading" shadow="never" class="page-card chart-card">
          <template #header>
            <strong>成交趋势</strong>
            <span class="header-tip">折线 · 成交额 / 订单数</span>
          </template>
          <EChartBox :option="lineOption" height="360px" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card v-loading="pieLoading" shadow="never" class="page-card chart-card">
          <template #header>
            <strong>订单结构</strong>
            <span class="header-tip">饼图 · 区间共 {{ pieTotal }} 单</span>
          </template>
          <EChartBox :option="pieOption" height="360px" />
        </el-card>
      </el-col>
    </el-row>

    <el-card v-loading="barLoading" shadow="never" class="page-card chart-card">
      <template #header>
        <strong>用户增长</strong>
        <span class="header-tip">柱状 · 新增用户</span>
      </template>
      <EChartBox :option="barOption" height="320px" />
    </el-card>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <el-card v-loading="rankLoading" shadow="never" class="page-card">
          <template #header><strong>律师成交 TOP10</strong></template>
          <el-table :data="practitionerRanks" border size="small" empty-text="暂无数据">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="practitionerName" label="律师" min-width="120" show-overflow-tooltip />
            <el-table-column prop="orderCount" label="订单数" width="90" />
            <el-table-column label="成交额" min-width="110">
              <template #default="{ row }">{{ formatMoney(row.gmv) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card v-loading="rankLoading" shadow="never" class="page-card">
          <template #header><strong>高金额订单 TOP10</strong></template>
          <el-table :data="orderRanks" border size="small" empty-text="暂无数据">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="orderNo" label="订单号" min-width="140" show-overflow-tooltip />
            <el-table-column prop="practitionerName" label="律师" min-width="100" show-overflow-tooltip />
            <el-table-column prop="consultTypeName" label="类型" width="90" />
            <el-table-column label="实付" width="100">
              <template #default="{ row }">{{ formatMoney(row.payAmount) }}</template>
            </el-table-column>
            <el-table-column prop="orderStatusName" label="状态" width="90" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="page-card">
      <template #header><strong>快捷入口</strong></template>
      <el-space wrap>
        <el-button type="primary" @click="goTo('/orders')">订单管理</el-button>
        <el-button @click="goTo('/practitioners')">律师管理</el-button>
        <el-button @click="goTo('/users')">用户管理</el-button>
        <el-button @click="goTo('/chat-sessions')">会话监管</el-button>
        <el-button @click="goTo('/notices')">系统通知</el-button>
        <el-button @click="goTo('/logoffs')">注销审核</el-button>
        <el-button @click="goTo('/vip?tab=orders')">VIP订单</el-button>
        <el-button @click="goTo('/system/configs')">系统配置</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-start;
  justify-content: space-between;
}

.filter-title {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.filter-sub {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.filter-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.custom-range {
  width: 280px;
}

.header-tip {
  margin-left: 12px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
  font-weight: 400;
}

.stat-card {
  cursor: pointer;
  margin-bottom: 16px;
}

.todo-card .stat-card__value {
  font-size: 32px;
}

.stat-card__value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-card__label {
  margin-top: 8px;
  color: var(--el-text-color-secondary);
}

.chart-card {
  margin-bottom: 16px;
}
</style>
