<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { broadcastNotice, getNoticePage } from '@/api/modules/notice'
import { validateForm } from '@/utils/form'
import { showError, showSuccess } from '@/utils/modal'

const route = useRoute()
const routeUserId = route.query.userId ? String(route.query.userId) : ''

/**
 * 事件码保持细粒度；分类用于筛选。
 * 与后端 SystemNoticeCategory / SystemNoticeEvent 对齐。
 */
const CATEGORY_OPTIONS = [
  { label: '全部', value: '' },
  { label: '订单', value: 'ORDER' },
  { label: '咨询', value: 'CONSULT' },
  { label: '会员', value: 'VIP' },
  { label: '优惠券', value: 'COUPON' },
  { label: '钱包', value: 'WALLET' },
  { label: '粉丝', value: 'FANS' },
  { label: '账户', value: 'ACCOUNT' },
  { label: '入驻审核', value: 'AUDIT' },
  { label: '投诉反馈', value: 'FEEDBACK' },
  { label: '系统', value: 'SYSTEM' },
  { label: '其他', value: 'OTHER' },
]

const EVENT_OPTIONS = [
  { label: '全部', value: '', category: '' },
  { label: '注册成功', value: 'ACCOUNT_REGISTERED', category: 'ACCOUNT' },
  { label: '下单成功', value: 'ORDER_PAID_USER', category: 'ORDER' },
  { label: '新订单提醒', value: 'ORDER_PAID_PRACTITIONER', category: 'ORDER' },
  { label: '咨询已开始(用户)', value: 'ORDER_START_USER', category: 'CONSULT' },
  { label: '咨询已开始(律师)', value: 'ORDER_START_PRACTITIONER', category: 'CONSULT' },
  { label: '订单已完成(用户)', value: 'ORDER_DONE_USER', category: 'ORDER' },
  { label: '订单已完成(律师)', value: 'ORDER_DONE_PRACTITIONER', category: 'ORDER' },
  { label: '订单已取消(用户)', value: 'ORDER_CANCEL_USER', category: 'ORDER' },
  { label: '订单已取消(律师)', value: 'ORDER_CANCEL_PRACTITIONER', category: 'ORDER' },
  { label: '咨询即将开始(用户)', value: 'ORDER_REMIND_BEFORE_USER', category: 'CONSULT' },
  { label: '咨询即将开始(律师)', value: 'ORDER_REMIND_BEFORE_PRACTITIONER', category: 'CONSULT' },
  { label: '待处理订单提醒', value: 'ORDER_TIMEOUT_PRACTITIONER', category: 'CONSULT' },
  { label: '退款申请已提交', value: 'REFUND_APPLIED_USER', category: 'ORDER' },
  { label: '退款成功', value: 'REFUND_SUCCESS_USER', category: 'ORDER' },
  { label: '退款未通过', value: 'REFUND_FAILED_USER', category: 'ORDER' },
  { label: '订单退款通知', value: 'REFUND_NOTICE_PRACTITIONER', category: 'ORDER' },
  { label: '收益到账', value: 'SETTLEMENT_ARRIVED_PRACTITIONER', category: 'WALLET' },
  { label: '提现申请已提交', value: 'WITHDRAW_SUBMITTED', category: 'WALLET' },
  { label: '提现成功', value: 'WITHDRAW_SUCCESS', category: 'WALLET' },
  { label: '提现失败', value: 'WITHDRAW_REJECTED', category: 'WALLET' },
  { label: '充值成功', value: 'RECHARGE_SUCCESS_USER', category: 'WALLET' },
  { label: '会员开通成功', value: 'VIP_ACTIVATED_USER', category: 'VIP' },
  { label: '用户会员临期', value: 'VIP_EXPIRE_SOON_USER', category: 'VIP' },
  { label: '用户会员到期', value: 'VIP_EXPIRED_USER', category: 'VIP' },
  { label: '律师会员临期', value: 'VIP_EXPIRE_SOON_PRACTITIONER', category: 'VIP' },
  { label: '律师会员到期', value: 'VIP_EXPIRED_PRACTITIONER', category: 'VIP' },
  { label: '优惠券到账', value: 'COUPON_RECEIVED_USER', category: 'COUPON' },
  { label: '优惠券即将过期', value: 'COUPON_EXPIRE_SOON_USER', category: 'COUPON' },
  { label: '入驻审核通过', value: 'AUDIT_APPROVED_PRACTITIONER', category: 'AUDIT' },
  { label: '入驻审核未通过', value: 'AUDIT_REJECTED_PRACTITIONER', category: 'AUDIT' },
  { label: '收到新评价', value: 'EVALUATE_RECEIVED_PRACTITIONER', category: 'OTHER' },
  { label: '密码已修改', value: 'ACCOUNT_PASSWORD_CHANGED', category: 'ACCOUNT' },
  { label: '异常登录提醒', value: 'ACCOUNT_LOGIN_ABNORMAL', category: 'ACCOUNT' },
  { label: '账号状态变更', value: 'ACCOUNT_FROZEN_PRACTITIONER', category: 'ACCOUNT' },
  { label: '反馈已回复', value: 'FEEDBACK_REPLIED_USER', category: 'FEEDBACK' },
  { label: '投诉处理结果', value: 'COMPLAINT_RESULT_BOTH', category: 'FEEDBACK' },
  { label: '收到投诉', value: 'COMPLAINT_RECEIVED_PRACTITIONER', category: 'FEEDBACK' },
  { label: '申诉处理结果', value: 'APPEAL_RESULT_PRACTITIONER', category: 'FEEDBACK' },
  { label: '系统公告', value: 'SYSTEM_ANNOUNCEMENT', category: 'SYSTEM' },
  { label: '邀请奖励到账', value: 'REFERRAL_REWARD_USER', category: 'OTHER' },
  { label: '新增粉丝', value: 'FANS_NEW_PRACTITIONER', category: 'FANS' },
  { label: '取消关注', value: 'FANS_UNFOLLOW_PRACTITIONER', category: 'FANS' },
]

const EVENT_LABEL_MAP = Object.fromEntries(
  EVENT_OPTIONS.filter((item) => item.value).map((item) => [item.value, item.label]),
)
const CATEGORY_LABEL_MAP = Object.fromEntries(
  CATEGORY_OPTIONS.filter((item) => item.value).map((item) => [item.value, item.label]),
)

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  title: '',
  isRead: '',
  eventCategory: '',
  eventCode: route.query.eventCode ? String(route.query.eventCode) : '',
})

const filteredEventOptions = computed(() => {
  const list = EVENT_OPTIONS.filter((item) => {
    if (!item.value) return true
    if (!filters.eventCategory) return true
    return item.category === filters.eventCategory
  })
  return list
})

const broadcastVisible = ref(false)
const broadcastLoading = ref(false)
const formRef = ref()
const form = reactive({ title: '', content: '', url: '' })
const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
}

function eventLabel(row) {
  return row.eventTitle
    || EVENT_LABEL_MAP[row.eventCode]
    || row.eventCode
    || '-'
}

function categoryLabel(row) {
  return row.eventCategoryText
    || CATEGORY_LABEL_MAP[row.eventCategory]
    || '-'
}

watch(
  () => filters.eventCategory,
  () => {
    if (!filters.eventCode) return
    const matched = EVENT_OPTIONS.find((item) => item.value === filters.eventCode)
    if (matched && filters.eventCategory && matched.category !== filters.eventCategory) {
      filters.eventCode = ''
    }
  },
)

async function loadData() {
  loading.value = true
  try {
    const data = await getNoticePage({
      page: pageNum.value,
      limit: pageSize.value,
      userId: routeUserId || undefined,
      title: filters.title || undefined,
      isRead: filters.isRead === '' ? undefined : filters.isRead,
      eventCode: filters.eventCode || undefined,
      eventCategory: filters.eventCode ? undefined : (filters.eventCategory || undefined),
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载失败')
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
  filters.isRead = ''
  filters.eventCategory = ''
  filters.eventCode = ''
  handleSearch()
}

function filterVipEvents() {
  filters.eventCategory = 'VIP'
  filters.eventCode = 'VIP_EXPIRE_SOON_USER'
  handleSearch()
}

function openBroadcast() {
  Object.assign(form, { title: '', content: '', url: '' })
  broadcastVisible.value = true
}

async function handleBroadcast() {
  const valid = await validateForm(formRef)
  if (!valid) return
  broadcastLoading.value = true
  try {
    await broadcastNotice({ ...form })
    showSuccess('已群发到系统通知')
    broadcastVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '群发失败')
  } finally {
    broadcastLoading.value = false
  }
}

onMounted(() => {
  if (filters.eventCode) {
    const matched = EVENT_OPTIONS.find((item) => item.value === filters.eventCode)
    if (matched) filters.eventCategory = matched.category
  }
  loadData()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>系统通知（C端 notice / 投递日志）</strong>
        <div class="header-actions">
          <el-button @click="filterVipEvents">VIP 临期通知</el-button>
          <el-button type="primary" @click="openBroadcast">群发公告</el-button>
        </div>
      </div>
    </template>

    <el-form :inline="true" class="search-grid" @submit.prevent="handleSearch">
      <el-form-item label="分类">
        <el-select v-model="filters.eventCategory" clearable filterable placeholder="全部" style="width: 140px">
          <el-option
            v-for="item in CATEGORY_OPTIONS"
            :key="item.value || 'ALL_CAT'"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="事件">
        <el-select v-model="filters.eventCode" clearable filterable placeholder="全部" style="width: 240px">
          <el-option
            v-for="item in filteredEventOptions"
            :key="item.value || 'ALL_EVT'"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="标题">
        <el-input v-model="filters.title" clearable />
      </el-form-item>
      <el-form-item label="已读">
        <el-select v-model="filters.isRead" clearable placeholder="全部">
          <el-option label="全部" value="" />
          <el-option label="未读" :value="0" />
          <el-option label="已读" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border empty-text="暂无通知">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="title" label="标题" min-width="140" />
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
      <el-table-column label="分类" width="100">
        <template #default="{ row }">{{ categoryLabel(row) }}</template>
      </el-table-column>
      <el-table-column label="事件" min-width="160">
        <template #default="{ row }">{{ eventLabel(row) }}</template>
      </el-table-column>
      <el-table-column label="已读" width="80">
        <template #default="{ row }">{{ row.isRead === 1 ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" min-width="160" />
    </el-table>

    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />

    <AppDialog v-model="broadcastVisible" title="群发系统通知" :loading="broadcastLoading" @confirm="handleBroadcast">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="80" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="跳转">
          <el-input v-model="form.url" placeholder="可选，C端打开路径" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.header-actions {
  display: flex;
  gap: 8px;
}
</style>
