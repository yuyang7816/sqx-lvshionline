<template>
	<view class="page">
		<view class="incomeHero" v-if="!yesterdayOnly">
			<view class="incomeHero-head flex align-center justify-between">
				<view>
					<view class="incomeHero-label">律师可提现收益</view>
					<view class="incomeHero-amount"><text>¥</text>{{ incomeBalance }}</view>
				</view>
				<view class="withdrawBtn" @click="goWithdraw">立即提现</view>
			</view>
			<view class="incomeHero-hint">咨询订单完成并结算后自动计入，无需充值</view>
		</view>

		<view class="tabs flex align-center" v-if="!yesterdayOnly">
			<view class="tabs-i flex align-center" :class="{ active: tab === 0 }" @click="switchTab(0)">
				收入明细
			</view>
			<view class="tabs-i flex align-center" :class="{ active: tab === 1 }" @click="switchTab(1)">
				提现记录
			</view>
		</view>

		<!-- 收入明细：收益、会员消费等 -->
		<template v-if="tab === 0">
			<view class="card flex align-center justify-between" v-for="(item, index) in incomeList" :key="index">
				<view class="card-l flex align-center">
					<image :src="item.icon || item.avatar || '/static/logo.png'" mode="aspectFit"></image>
					<view>
						<view class="name">{{ item.name }}</view>
						<view class="sub">{{ item.type }} {{ item.date }}</view>
					</view>
				</view>
				<view class="amount" :class="{ out: item.direction === 2 }">
					{{ item.direction === 2 ? '-' : '+' }}{{ item.amount }}
				</view>
			</view>
			<empty v-if="incomeList.length === 0" contont="暂无收入明细" />
		</template>

		<!-- 提现记录 -->
		<template v-else>
			<view class="card flex align-center justify-between" v-for="(item, index) in withdrawList" :key="index">
				<view class="card-l flex align-center">
					<image class="payIcon" :src="item.icon" mode="aspectFit"></image>
					<view>
						<view class="name">{{ item.accountMask }}</view>
						<view class="sub">{{ item.time }}</view>
					</view>
				</view>
				<view class="right">
					<view class="amount blue">{{ item.amount }}元</view>
					<view class="status" :class="'s' + item.status">{{ statusText(item.status) }}</view>
				</view>
			</view>
			<empty v-if="withdrawList.length === 0" contont="暂无提现记录" />
		</template>
	</view>
</template>

<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app'
	import empty from '@/components/empty/empty'

	const {
		proxy
	} = getCurrentInstance()
	const tab = ref(0)
	const incomeBalance = ref('0.00')
	const page = ref(1)
	const pages = ref(1)
	const incomeList = reactive([])
	const withdrawList = reactive([])
	/** 工作台「昨日收益」入口：只看昨天一整天收入 */
	const yesterdayOnly = ref(false)

	onLoad((option) => {
		if (option && option.tab === '1') tab.value = 1
		if (option && option.range === 'yesterday') {
			yesterdayOnly.value = true
			tab.value = 0
			uni.setNavigationBarTitle({
				title: '昨日收益'
			})
		}
	})
	onShow(() => {
		if (!yesterdayOnly.value) loadBalance()
		if (tab.value === 1) loadWithdraw(true)
		else loadIncome()
	})
	onPullDownRefresh(() => {
		if (tab.value === 1) loadWithdraw(true)
		else {
			loadIncome()
			uni.stopPullDownRefresh()
		}
	})
	onReachBottom(() => {
		if (tab.value === 1 && page.value < pages.value) {
			page.value += 1
			loadWithdraw(false)
		}
	})

	const switchTab = (i) => {
		tab.value = i
		if (i === 1) loadWithdraw(true)
		else loadIncome()
	}

	const goWithdraw = () => {
		uni.navigateTo({
			url: '/package/wallet/withdraw?walletType=2'
		})
	}

	const loadBalance = () => {
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				incomeBalance.value = Number(res.data.incomeAmount || 0).toFixed(2)
			}
		}).catch(() => {
			incomeBalance.value = '0.00'
		})
	}

	const statusText = (s) => {
		if (s === 2) return '已到账'
		if (s === 1) return '待审核'
		if (s === 3) return '已驳回'
		return '处理中'
	}

	const isWalletChannel = (ch) => {
		const c = String(ch || '').toLowerCase()
		return c === 'wallet' || c === 'balance'
	}
	const payChannelIcon = (channel) => {
		const text = String(channel || '').toLowerCase()
		if (text.includes('微信') || text.includes('wx')) return '/static/image/public/wxPay.png'
		if (text.includes('支付宝') || text.includes('ali')) return '/static/image/public/zfbPay.png'
		return '/static/image/public/lqPay.png'
	}

	const loadIncome = () => {
		const walletBody = {
			page: 1,
			limit: 10
		}
		// 与工作台「昨日收益」同一口径：服务端按 Asia/Shanghai 昨天一整天统计
		if (yesterdayOnly.value) {
			walletBody.range = 'yesterday'
		}
		const walletReq = proxy.$http.postJson('/app/practitioner/income/page', walletBody)
		const reqs = [walletReq]
		if (!yesterdayOnly.value) {
			reqs.push(proxy.$http.postJson('/app/payRecord/page', {
				page: 1,
				limit: 10,
				detailRole: 2,
				status: 2
			}))
		}
		Promise.all(reqs).then(([walletRes, payRes]) => {
			const rows = []
			if (walletRes.code == 0 && walletRes.data && Array.isArray(walletRes.data.records)) {
				walletRes.data.records.forEach(r => {
					const isOrder = r.orderId && r.consultTypeText && r.name && r.sex && r.sex !== '-'
					rows.push({
						name: isOrder
							? `${r.name} | ${r.sex || '-'} | ${r.age != null ? r.age : '-'}岁`
							: (r.title || r.name || '资金变动'),
						type: r.consultTypeText || r.title || '资金变动',
						date: (r.date || r.createTime || '').toString().slice(0, 16),
						amount: Number(r.amount || 0).toFixed(2),
						avatar: r.avatar || '/static/logo.png',
						direction: r.direction === 2 ? 2 : 1,
						sortTime: r.date || r.createTime || ''
					})
				})
			}
			if (!yesterdayOnly.value && payRes && payRes.code == 0 && payRes.data && Array.isArray(payRes.data.records)) {
				payRes.data.records.forEach(r => {
					if (isWalletChannel(r.channel)) return
					const isRefund = r.recordType === 2
					const isRecharge = r.bizType === 'recharge' || (r.recordTypeText || '').includes('充值')
					rows.push({
						name: r.recordTypeText || (isRefund ? '退款' : '支付'),
						type: `${r.channelText || r.channel || ''}`.trim() || '外部支付',
						date: (r.createTime || '').toString().slice(0, 16),
						amount: Number(r.amount || 0).toFixed(2),
						icon: payChannelIcon(r.channel || r.channelText),
						direction: (isRefund || isRecharge) ? 1 : 2,
						sortTime: r.createTime || ''
					})
				})
			}
			rows.sort((a, b) => String(b.sortTime).localeCompare(String(a.sortTime)))
			incomeList.splice(0, incomeList.length, ...rows)
		}).catch(() => {
			incomeList.splice(0, incomeList.length)
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const loadWithdraw = (reset) => {
		if (reset) {
			page.value = 1
			uni.showLoading({
				title: '加载中'
			})
		}
		proxy.$http.postJson('/app/withdrawRecord/page', {
			page: page.value,
			limit: 10,
			walletType: 2
		}).then(res => {
			uni.hideLoading()
			uni.stopPullDownRefresh()
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1
				const rows = (res.data.records || []).map(r => ({
					accountType: r.accountType || 1,
					icon: Number(r.accountType) === 2 ? '/static/image/public/zfbPay.png' : '/static/image/public/wxPay.png',
					accountMask: r.accountNumber || r.phone || '微信零钱',
					time: r.withdrawTime || r.createTime || '',
					amount: Number(r.amount || 0).toFixed(2),
					status: r.status || 1
				}))
				if (page.value === 1) {
					withdrawList.splice(0, withdrawList.length, ...rows)
				} else {
					withdrawList.push(...rows)
				}
			}
		}).catch(() => {
			uni.hideLoading()
			uni.stopPullDownRefresh()
			if (page.value === 1) {
				withdrawList.splice(0, withdrawList.length)
			}
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
	}

	.incomeHero {
		margin: 24rpx 28rpx 0;
		padding: 32rpx 30rpx 26rpx;
		border-radius: 22rpx;
		background: #2F6F9E;
		box-shadow: 0 14rpx 30rpx rgba(47, 111, 158, .2);
	}

	.incomeHero-head {
		min-width: 0;
	}

	.incomeHero-label {
		color: rgba(255, 255, 255, .82);
		font-size: 23rpx;
		line-height: 1.4;
	}

	.incomeHero-amount {
		margin-top: 10rpx;
		color: #FFFFFF;
		font-size: 48rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.incomeHero-amount text {
		margin-right: 5rpx;
		font-size: 25rpx;
	}

	.withdrawBtn {
		min-width: 130rpx;
		height: 60rpx;
		flex-shrink: 0;
		margin-left: 20rpx;
		border-radius: 10rpx;
		background: #FFFFFF;
		color: #2F6F9E;
		font-size: 24rpx;
		font-weight: 600;
		line-height: 60rpx;
		text-align: center;
	}

	.incomeHero-hint {
		margin-top: 20rpx;
		padding-top: 18rpx;
		border-top: 1px solid rgba(255, 255, 255, .2);
		color: rgba(255, 255, 255, .72);
		font-size: 21rpx;
		line-height: 1.45;
	}

	.tabs {
		padding: 24rpx 32rpx;
		background: #ffffff;

		.tabs-i {
			margin-right: 48rpx;
			color: #999999;
			font-size: 28rpx;

			&.active {
				color: #2F6F9E;
				font-weight: bold;
			}
		}
	}

	.card {
		width: calc(686rpx - 60rpx);
		margin: 20rpx auto 0;
		padding: 28rpx 30rpx;
		background: #ffffff;
		border-radius: 24rpx;

		.card-l {
			image,
			.payIcon {
				width: 80rpx;
				height: 80rpx;
				border-radius: 50%;
				margin-right: 20rpx;
			}

			.payIcon {
				display: flex;
				align-items: center;
				justify-content: center;
				color: #ffffff;
				font-size: 28rpx;
				border-radius: 16rpx;

				&.wx {
					background: #09BB07;
				}

				&.ali {
					background: #1677FF;
				}
			}

			.name {
				color: #333333;
				font-size: 28rpx;
				font-weight: bold;
			}

			.sub {
				margin-top: 8rpx;
				color: #999999;
				font-size: 24rpx;
			}
		}

		.amount {
			color: #2F6F9E;
			font-size: 32rpx;
			font-weight: bold;

			&.out {
				color: #333333;
			}
		}

		.right {
			text-align: right;

			.status {
				margin-top: 8rpx;
				font-size: 22rpx;
				color: #999999;

				&.s1 {
					color: #2F6F9E;
				}

				&.s2 {
					color: #999999;
				}

				&.s3 {
					color: #FF4D4F;
				}
			}
		}
	}
</style>
