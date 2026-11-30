<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableIndexColumn from '@/components/common/TableIndexColumn.vue'
import { getIndentPage } from '@/api/modules/indent'
import { getChatSessionPage } from '@/api/modules/chat'
import { getFollowPage } from '@/api/modules/follow'
import { getWithdrawRecordPage } from '@/api/modules/withdraw-record'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'
import { getPayRecordPage } from '@/api/modules/pay-record'
import { getCouponUserPage } from '@/api/modules/coupon'
import { referralCommissionApi } from '@/api/modules/referral-commission'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { showError } from '@/utils/modal'

const props = defineProps({
  tab: { type: String, required: true },
  userId: { type: Number, required: true },
  practitionerId: { type: Number, default: null },
  isPractitioner: { type: Boolean, default: false },
})

const ORDER_STATUS_MAP = {
  0: '待付款', 1: '待咨询', 2: '咨询中', 3: '待评价', 4: '已完成',
  5: '已取消', 6: '退款中', 7: '已退款',
}
const WITHDRAW_STATUS_MAP = { 1: '待审核', 2: '已到账', 3: '已驳回' }
const COUPON_STATUS_MAP = { 0: '未使用', 1: '已使用', 2: '已过期' }
const BIZ_TYPE_MAP = { indent: '咨询订单', vip: '会员订单', recharge: '零钱充值' }

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
/** 邀请团队：1=一级 2=二级 */
const teamLevel = ref(1)
/** 分佣明细：空=全部，1=一级，2=二级 */
const commissionLevel = ref('')

const orderMode = computed(() => {
  if (props.tab === 'practitionerOrders') return 'practitioner'
  return 'buyer'
})

function formatAmount(amount) {
  if (amount == null || amount === '') return '-'
  return `¥${Number(amount).toFixed(2)}`
}

async function loadData() {
  loading.value = true
  try {
    let data
    switch (props.tab) {
      case 'settle': {
        const settleQuery = {
          page: pageNum.value,
          limit: pageSize.value,
          orderStatus: 4,
        }
        if (props.isPractitioner && props.practitionerId) {
          settleQuery.practitionerId = props.practitionerId
        } else {
          settleQuery.userId = props.userId
        }
        data = await getIndentPage(settleQuery)
        break
      }
      case 'orders':
      case 'practitionerOrders': {
        const query = {
          page: pageNum.value,
          limit: pageSize.value,
        }
        if (orderMode.value === 'practitioner') {
          query.practitionerId = props.practitionerId
        } else {
          query.userId = props.userId
        }
        data = await getIndentPage(query)
        break
      }
      case 'chat': {
        const chatQuery = {
          page: pageNum.value,
          limit: pageSize.value,
        }
        if (props.isPractitioner && props.practitionerId) {
          chatQuery.practitionerId = props.practitionerId
        } else {
          chatQuery.userId = props.userId
        }
        data = await getChatSessionPage(chatQuery)
        break
      }
      case 'follows':
        data = await getFollowPage({
          page: pageNum.value,
          limit: pageSize.value,
          userId: props.userId,
        })
        break
      case 'fans':
        data = await getFollowPage({
          page: pageNum.value,
          limit: pageSize.value,
          practitionerId: props.practitionerId,
        })
        break
      case 'withdraw':
        data = await getWithdrawRecordPage({
          page: pageNum.value,
          limit: pageSize.value,
          userId: props.userId,
        })
        break
      case 'wallet':
        data = await userWalletTransactionApi.page({
          page: pageNum.value,
          limit: pageSize.value,
          userId: props.userId,
          walletType: 1,
          detailRole: 1,
        })
        break
      case 'income':
        data = await userWalletTransactionApi.page({
          page: pageNum.value,
          limit: pageSize.value,
          userId: props.userId,
          walletType: 2,
          detailRole: 2,
        })
        break
      case 'pay':
        data = await getPayRecordPage({
          page: pageNum.value,
          limit: pageSize.value,
          userId: props.userId,
        })
        break
      case 'team': {
        const raw = await post('admin/referral/userCommission/team', null, {
          params: {
            userId: props.userId,
            level: teamLevel.value,
            page: pageNum.value,
            limit: pageSize.value,
          },
        }).then(resolveBusinessResponse)
        data = resolvePageData(raw)
        break
      }
      case 'coupons':
        data = await getCouponUserPage({
          page: pageNum.value,
          limit: pageSize.value,
          userId: props.userId,
        })
        break
      case 'commission':
        data = await referralCommissionApi.page({
          page: pageNum.value,
          limit: pageSize.value,
          userId: props.userId,
          ...(commissionLevel.value === 1 || commissionLevel.value === 2
            ? { level: commissionLevel.value }
            : {}),
        })
        break
      default:
        data = { list: [], total: 0 }
    }
    tableData.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    tableData.value = []
    total.value = 0
    showError(error?.msg || error?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

watch(() => props.tab, () => {
  pageNum.value = 1
  teamLevel.value = 1
  commissionLevel.value = ''
  if (props.tab !== 'profile') loadData()
})

function onTeamLevelChange() {
  pageNum.value = 1
  loadData()
}

function onCommissionLevelChange() {
  pageNum.value = 1
  loadData()
}

onMounted(() => {
  if (props.tab !== 'profile') loadData()
})
</script>

<template>
  <div class="user-detail-embed-table">
    <div v-if="tab === 'team'" class="embed-toolbar">
      <el-radio-group v-model="teamLevel" size="small" @change="onTeamLevelChange">
        <el-radio-button :value="1">一级邀请</el-radio-button>
        <el-radio-button :value="2">二级邀请</el-radio-button>
      </el-radio-group>
      <span class="embed-hint">查看该用户邀请的一 / 二级下级</span>
    </div>
    <div v-else-if="tab === 'commission'" class="embed-toolbar">
      <el-radio-group v-model="commissionLevel" size="small" @change="onCommissionLevelChange">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button :value="1">一级分佣</el-radio-button>
        <el-radio-button :value="2">二级分佣</el-radio-button>
      </el-radio-group>
      <span class="embed-hint">该用户作为邀请人获得的分佣流水</span>
    </div>

    <el-table v-if="tab === 'settle'" v-loading="loading" :data="tableData" border empty-text="暂无结算记录">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="payAmount" label="实付" width="100">
        <template #default="{ row }">{{ formatAmount(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column prop="platformCommission" label="平台抽成" width="100">
        <template #default="{ row }">{{ formatAmount(row.platformCommission) }}</template>
      </el-table-column>
      <el-table-column prop="practitionerIncome" label="律师收入" width="110">
        <template #default="{ row }">{{ formatAmount(row.practitionerIncome) }}</template>
      </el-table-column>
      <el-table-column prop="settlementStatus" label="结算状态" width="100">
        <template #default="{ row }">{{ row.settlementStatus === 1 ? '已结算' : '未结算' }}</template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'orders' || tab === 'practitionerOrders'" v-loading="loading" :data="tableData" border empty-text="暂无订单">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="150" />
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="payAmount" label="实付" width="100">
        <template #default="{ row }">{{ formatAmount(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column prop="orderStatus" label="状态" width="100">
        <template #default="{ row }">{{ ORDER_STATUS_MAP[row.orderStatus] || row.orderStatus }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'chat'" v-loading="loading" :data="tableData" border empty-text="暂无会话">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userName" label="用户" min-width="100" />
      <el-table-column prop="practitionerName" label="律师" min-width="100" />
      <el-table-column prop="orderNo" label="最近订单号" min-width="150" />
      <el-table-column prop="lastMsg" label="最后消息" min-width="180" show-overflow-tooltip />
      <el-table-column prop="lastTime" label="最后消息时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'follows'" v-loading="loading" :data="tableData" border empty-text="暂无关注">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="practitionerName" label="律师" min-width="120" />
      <el-table-column prop="createTime" label="关注时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'fans'" v-loading="loading" :data="tableData" border empty-text="暂无粉丝">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="userName" label="昵称" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column prop="createTime" label="关注时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'withdraw'" v-loading="loading" :data="tableData" border empty-text="暂无提现">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="amount" label="金额" width="110">
        <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
      </el-table-column>
      <el-table-column prop="walletType" label="账本" width="110">
        <template #default="{ row }">{{ row.walletType === 2 ? '律师收益' : '用户零钱' }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">{{ WITHDRAW_STATUS_MAP[row.status] || row.status }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'wallet' || tab === 'income'" v-loading="loading" :data="tableData" border empty-text="暂无流水">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="title" label="标题" min-width="140" />
      <el-table-column prop="amount" label="金额" width="110">
        <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
      </el-table-column>
      <el-table-column prop="transactionType" label="类型" width="100">
        <template #default="{ row }">
          {{ row.transactionType === 5 ? '管理员调账' : (row.transactionType === 1 ? '收入' : row.transactionType === 2 ? '支出' : row.transactionType) }}
        </template>
      </el-table-column>
      <el-table-column prop="direction" label="方向" width="80">
        <template #default="{ row }">{{ row.direction === 2 ? '支出' : '收入' }}</template>
      </el-table-column>
      <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'pay'" v-loading="loading" :data="tableData" border empty-text="暂无支付明细">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="orderNo" label="订单号" min-width="170" />
      <el-table-column prop="bizType" label="业务" width="110">
        <template #default="{ row }">{{ BIZ_TYPE_MAP[row.bizType] || row.bizType }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="110">
        <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
      </el-table-column>
      <el-table-column prop="channelText" label="渠道" width="110" />
      <el-table-column prop="statusText" label="状态" width="90" />
      <el-table-column prop="createTime" label="时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'team'" v-loading="loading" :data="tableData" border empty-text="暂无邀请成员">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column label="层级" width="80">
        <template #default>{{ teamLevel === 2 ? '二级' : '一级' }}</template>
      </el-table-column>
      <el-table-column prop="userName" label="昵称" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column prop="createTime" label="注册时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'coupons'" v-loading="loading" :data="tableData" border empty-text="暂无优惠券">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="name" label="券名称" min-width="140" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">{{ COUPON_STATUS_MAP[row.status] ?? row.status }}</template>
      </el-table-column>
      <el-table-column prop="expireTime" label="过期时间" min-width="170" />
      <el-table-column prop="createTime" label="领取时间" min-width="170" />
    </el-table>

    <el-table v-else-if="tab === 'commission'" v-loading="loading" :data="tableData" border empty-text="暂无分佣记录">
      <TableIndexColumn :page-num="pageNum" :page-size="pageSize" />
      <el-table-column prop="level" label="层级" width="80">
        <template #default="{ row }">{{ row.level === 2 ? '二级' : row.level === 1 ? '一级' : '-' }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="佣金" width="110">
        <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
      </el-table-column>
      <el-table-column prop="rate" label="比例" width="90">
        <template #default="{ row }">
          {{ row.rate == null ? '-' : `${(Number(row.rate) * 100).toFixed(2)}%` }}
        </template>
      </el-table-column>
      <el-table-column prop="sourceType" label="来源" width="100">
        <template #default="{ row }">
          {{ row.sourceType === 2 ? '会员订单' : row.sourceType === 1 ? '咨询订单' : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column prop="createTime" label="时间" min-width="170" />
    </el-table>

    <BasePagination
      v-if="tab !== 'profile'"
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
  </div>
</template>

<style scoped>
.embed-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.embed-hint {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
