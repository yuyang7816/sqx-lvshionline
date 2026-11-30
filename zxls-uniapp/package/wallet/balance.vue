<template>
	<view class="page">
		<view class="hero">
			<view class="label">零钱余额</view>
			<view class="amount">¥{{ amount }}</view>
			<view class="btns flex align-center">
				<view class="btn" @click="goNav('/package/wallet/recharge')">充值</view>
				<view class="btn ghost" @click="goNav('/package/wallet/withdraw?walletType=1')">提现</view>
			</view>
			<view class="hint">零钱可用于支付咨询/会员，未消费余额可申请提现</view>
		</view>

		<view class="tabs flex align-center">
			<view class="tabs-i" :class="{ active: tab === 0 }" @click="switchTab(0)">支付明细</view>
			<view class="tabs-i" :class="{ active: tab === 1 }" @click="switchTab(1)">提现记录</view>
		</view>

		<template v-if="tab === 0">
			<view class="row flex align-center justify-between" v-for="item in list" :key="item.id">
				<view class="row-main flex align-center">
					<image class="record-icon" :src="payChannelIcon(item.channel || item.channelText)" mode="aspectFit"></image>
					<view>
					<view class="title">{{ recordTitle(item) }} · {{ item.channelText }}</view>
					<view class="sub">{{ item.orderNo }} {{ formatTime(item.createTime) }}</view>
					</view>
				</view>
				<view class="money" :class="isIncome(item) ? 'in' : 'out'">
					{{ isIncome(item) ? '+' : '-' }}{{ Number(item.amount || 0).toFixed(2) }}
				</view>
			</view>
			<empty v-if="list.length === 0" contont="暂无支付明细" />
		</template>

		<template v-else>
			<view class="row flex align-center justify-between" v-for="item in withdrawList" :key="item.id">
				<view class="row-main flex align-center">
					<image class="record-icon" :src="item.icon" mode="aspectFit"></image>
					<view>
					<view class="title">{{ item.accountMask }}</view>
					<view class="sub">{{ formatTime(item.time) }} · {{ statusText(item.status) }}</view>
					</view>
				</view>
				<view class="money out">-{{ item.amount }}</view>
			</view>
			<empty v-if="withdrawList.length === 0" contont="暂无提现记录" />
		</template>
	</view>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onShow,
		onReachBottom
	} from '@dcloudio/uni-app'
	import empty from '@/components/empty/empty'

	const {
		proxy
	} = getCurrentInstance()
	const amount = ref('0.00')
	const tab = ref(0)
	const list = ref([])
	const withdrawList = ref([])
	const page = ref(1)
	const pages = ref(1)

	const goNav = (url) => {
		uni.navigateTo({
			url
		})
	}
	const formatTime = (t) => t ? String(t).slice(0, 16) : ''
	const statusText = (s) => {
		if (s === 2) return '已到账'
		if (s === 1) return '待审核'
		if (s === 3) return '已驳回'
		return '处理中'
	}
	const payChannelIcon = (channel) => {
		const text = String(channel || '').toLowerCase()
		if (text.includes('微信') || text.includes('wx')) return '/static/image/public/wxPay.png'
		if (text.includes('支付宝') || text.includes('ali')) return '/static/image/public/zfbPay.png'
		return '/static/image/public/lqPay.png'
	}
	/** 退款、充值记为收入（+），支付扣款记为支出（-） */
	const isIncome = (item) => {
		if (!item) return false
		if (item.recordType === 2) return true
		if (item.bizType === 'recharge') return true
		const text = item.recordTypeText || ''
		return text.includes('充值')
	}

	/** 后端未升级时的兜底文案 */
	const recordTitle = (item) => {
		if (!item) return '支付'
		if (item.recordTypeText) return item.recordTypeText
		const refund = item.recordType === 2
		if (item.bizType === 'recharge') return refund ? '充值退款' : '零钱充值'
		if (item.bizType === 'vip') return refund ? '会员退款' : '购买会员'
		if (item.bizType === 'indent') return refund ? '订单退款' : '订单支付'
		return refund ? '退款' : '支付'
	}

	const switchTab = (i) => {
		tab.value = i
		if (i === 0) loadList(true)
		else loadWithdraw(true)
	}

	const loadWallet = () => {
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				amount.value = Number(res.data.amount || 0).toFixed(2)
			}
		}).catch(() => {})
	}
	const loadList = (reset) => {
		if (reset) page.value = 1
		proxy.$http.postJson('/app/payRecord/page', {
			page: page.value,
			limit: 10,
			detailRole: 1,
			// 仅展示已成功的支付/充值/退款，排除处理中、失败
			status: 2
		}).then(res => {
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1
				const rows = res.data.records || []
				list.value = reset ? rows : list.value.concat(rows)
			}
		}).catch(() => {})
	}
	const loadWithdraw = (reset) => {
		if (reset) page.value = 1
		proxy.$http.postJson('/app/withdrawRecord/page', {
			page: page.value,
			limit: 10,
			walletType: 1
		}).then(res => {
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1
				const rows = (res.data.records || []).map(r => ({
					id: r.id,
					accountMask: r.accountNumber || r.phone || '微信零钱',
					icon: Number(r.accountType) === 2 ? '/static/image/public/zfbPay.png' : '/static/image/public/wxPay.png',
					time: r.withdrawTime || r.createTime || '',
					amount: Number(r.amount || 0).toFixed(2),
					status: r.status || 1
				}))
				withdrawList.value = reset ? rows : withdrawList.value.concat(rows)
			}
		}).catch(() => {})
	}

	onShow(() => {
		loadWallet()
		if (tab.value === 1) loadWithdraw(true)
		else loadList(true)
	})
	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1
			if (tab.value === 1) loadWithdraw(false)
			else loadList(false)
		}
	})
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
	}
	.hero {
		margin: 24rpx;
		padding: 40rpx 32rpx;
		background: linear-gradient(135deg, #4C7CFF, #2F6F9E);
		border-radius: 24rpx;
		color: #fff;
		.label { font-size: 26rpx; opacity: .9; }
		.amount { font-size: 56rpx; font-weight: 700; margin: 16rpx 0 28rpx; }
		.btns { gap: 20rpx; }
		.hint { margin-top: 20rpx; font-size: 22rpx; opacity: .85; line-height: 1.4; }
		.btn {
			flex: 1;
			height: 72rpx;
			border-radius: 36rpx;
			background: #fff;
			color: #2F6F9E;
			text-align: center;
			line-height: 72rpx;
			font-weight: 600;
			&.ghost {
				background: rgba(255,255,255,.2);
				color: #fff;
			}
		}
	}
	.tabs {
		padding: 8rpx 32rpx 16rpx;
		.tabs-i {
			margin-right: 40rpx;
			color: #999;
			font-size: 28rpx;
			&.active {
				color: #2F6F9E;
				font-weight: bold;
			}
		}
	}
	.row {
		margin: 0 24rpx 16rpx;
		padding: 24rpx;
		background: #fff;
		border-radius: 16rpx;
		.title { font-size: 28rpx; color: #333; }
		.sub { font-size: 22rpx; color: #999; margin-top: 8rpx; }
		.money { font-weight: 600; }
		.out { color: #333; }
		.in { color: #01C3C5; }
	}
	.row-main { min-width: 0; }
	.record-icon { width: 48rpx; height: 48rpx; margin-right: 16rpx; flex-shrink: 0; }
</style>
