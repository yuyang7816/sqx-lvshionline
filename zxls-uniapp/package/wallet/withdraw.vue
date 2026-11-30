<template>
	<view class="page">
		<!-- 余额头卡 -->
		<view class="hero">
			<view class="heroLabel">{{ walletType === 1 ? '零钱提现' : '收益提现' }}</view>
			<view class="heroAmount">¥{{ balance }}</view>
			<view class="heroHint">{{ balanceLabel }}，提交申请后进入审核，审核通过后按收款方式到账。</view>
		</view>

		<!-- 提现方式 -->
		<view class="card">
			<view class="cardHead flex align-center justify-between">
				<text class="cardTitle">提现方式</text>
				<text class="manageLink" @tap="goManageAccount">管理收款账户</text>
			</view>
			<view class="channelTabs flex align-center">
				<view class="channelTab" :class="{ active: accountType === 2 }" @tap="switchChannel(2)">支付宝</view>
				<view class="channelTab" :class="{ active: accountType === 1 }" @tap="switchChannel(1)">微信收款</view>
			</view>
			<view class="accountLine">
				<template v-if="currentAccount">
					<template v-if="accountType === 1">
						<view class="wxAccount flex align-center">
							<image v-if="isImageUrl(currentAccount.accountNumber)" class="wxThumb"
								:src="currentAccount.accountNumber" mode="aspectFill"
								@tap.stop="previewQrcode(currentAccount.accountNumber)"></image>
							<view class="wxMeta">
								<text class="wxName">微信收款码</text>
								<text class="wxTip">已绑定，点击可预览</text>
							</view>
						</view>
					</template>
					<template v-else>
						{{ currentAccount.accountName || '未命名' }} / {{ currentAccount.accountNumber || '—' }}
					</template>
				</template>
				<template v-else>
					<text class="accountEmpty">尚未绑定该渠道收款账户，</text>
					<text class="manageLink" @tap="goManageAccount">去绑定</text>
				</template>
			</view>
		</view>

		<!-- 提现金额 -->
		<view class="card">
			<view class="cardTitle">提现金额</view>
			<view class="amountInput flex align-center">
				<input class="amountField" type="digit" v-model="amount" placeholder="请输入提现金额" />
			</view>
			<view class="metaRow flex align-center justify-between">
				<text class="metaMuted">单次提现 ¥{{ minAmount }} ~ ¥{{ maxAmount }}</text>
				<text class="manageLink" @tap="withdrawAll">全部提现</text>
			</view>
			<view class="metaMuted feeLine">
				手续费 {{ feeRatePercent }}%，实际到账 ¥{{ actualAmountText }}
			</view>
			<view class="metaMuted tipLine">提现申请提交后将进入审核，审核通过后到账。</view>
		</view>

		<view class="submit" @tap="submitWithdraw">提交提现申请</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const amount = ref('')
	const balance = ref('0.00')
	/** 与提现记录一致：1微信 2支付宝 */
	const accountType = ref(2)
	/** 1消费零钱 2律师收益 */
	const walletType = ref(2)
	const wxAccount = ref(null)
	const aliAccount = ref(null)
	const feeRate = ref(0)
	const minAmount = ref('1')
	const maxAmount = ref('5000')

	const balanceLabel = computed(() => walletType.value === 1 ? '可提现零钱' : '可提现收益')
	const overLimitTip = computed(() => walletType.value === 1 ? '超过可提现零钱' : '超过可提现收益')
	const afterSuccessUrl = computed(() =>
		walletType.value === 1 ? '/package/wallet/balance' : '/package/wallet/income?tab=1'
	)
	const currentAccount = computed(() => accountType.value === 1 ? wxAccount.value : aliAccount.value)
	const feeRatePercent = computed(() => {
		const n = Number(feeRate.value || 0)
		return (n * 100).toFixed(n > 0 && n < 0.01 ? 2 : (n * 100 % 1 === 0 ? 0 : 1))
	})
	const actualAmountText = computed(() => {
		const val = Number(amount.value)
		if (!val || val <= 0) return '0.00'
		const fee = val * Number(feeRate.value || 0)
		const actual = Math.max(0, val - fee)
		return actual.toFixed(2)
	})

	const isImageUrl = (v) => {
		const s = String(v || '')
		return /^https?:\/\//i.test(s) || s.indexOf('/upload/') === 0 || /\.(png|jpe?g|webp|gif)(\?|$)/i.test(s)
	}

	const previewQrcode = (url) => {
		if (!url) return
		uni.previewImage({
			urls: [url],
			current: url
		})
	}

	onLoad((option) => {
		const t = option && option.walletType != null ? Number(option.walletType) : 2
		walletType.value = t === 1 ? 1 : 2
		loadConfig()
	})
	onShow(() => {
		loadBalance()
		loadAccounts()
	})

	const loadConfig = () => {
		const loadKey = (key, setter, fallback) => {
			proxy.$http.postJson('/app/config/info', {
				key
			}).then(res => {
				if (res && res.code === 0 && res.data && res.data.value != null && res.data.value !== '') {
					setter(res.data.value)
				} else if (fallback != null) {
					setter(fallback)
				}
			}).catch(() => {
				if (fallback != null) setter(fallback)
			})
		}
		loadKey('sys_withdraw_rate', (v) => {
			feeRate.value = Number(v) || 0
		}, 0)
		loadKey('sys_withdraw_min', (v) => {
			minAmount.value = String(v)
		}, '1')
		loadKey('sys_withdraw_max', (v) => {
			maxAmount.value = String(v)
		}, '5000')
	}

	const loadBalance = () => {
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				const v = walletType.value === 1
					? (res.data.amount != null ? res.data.amount : 0)
					: (res.data.incomeAmount != null ? res.data.incomeAmount : 0)
				balance.value = Number(v).toFixed(2)
			}
		}).catch(() => {
			balance.value = '0.00'
		})
	}

	const loadAccount = (type) => {
		return proxy.$http.getT('/app/withdrawalAccount/getUserWithdrawalAccount', {
			type
		}).then(res => {
			if (res.code == 0 && res.data && res.data.accountNumber) {
				return res.data
			}
			return null
		}).catch(() => null)
	}

	const loadAccounts = () => {
		Promise.all([loadAccount(1), loadAccount(2)]).then(([wx, ali]) => {
			wxAccount.value = wx
			aliAccount.value = ali
		})
	}

	const switchChannel = (type) => {
		accountType.value = type
	}

	const goManageAccount = () => {
		uni.navigateTo({
			url: `/package/wallet/withdrawAccount?type=${accountType.value}`
		})
	}

	const withdrawAll = () => {
		amount.value = balance.value
	}

	const submitWithdraw = () => {
		const val = Number(amount.value)
		if (!val || val <= 0) {
			uni.showToast({
				title: '请输入提现金额',
				icon: 'none'
			})
			return
		}
		if (val > Number(balance.value)) {
			uni.showToast({
				title: overLimitTip.value,
				icon: 'none'
			})
			return
		}
		if (val < Number(minAmount.value)) {
			uni.showToast({
				title: `单次最少提现 ¥${minAmount.value}`,
				icon: 'none'
			})
			return
		}
		if (val > Number(maxAmount.value)) {
			uni.showToast({
				title: `单次最多提现 ¥${maxAmount.value}`,
				icon: 'none'
			})
			return
		}
		if (!currentAccount.value) {
			uni.showToast({
				title: '请先绑定收款账户',
				icon: 'none'
			})
			return
		}
		uni.showLoading({
			title: '提交中'
		})
		proxy.$http.postJson('/app/withdrawRecord/save', {
			amount: val,
			accountType: accountType.value,
			walletType: walletType.value
		}).then(res => {
			uni.hideLoading()
			if (res.code == 0) {
				uni.showToast({
					title: '已提交提现',
					icon: 'success'
				})
				setTimeout(() => {
					uni.redirectTo({
						url: afterSuccessUrl.value
					})
				}, 800)
			} else {
				uni.showToast({
					title: res.msg || '提交失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.hideLoading()
			uni.showToast({
				title: '网络异常，请稍后重试',
				icon: 'none'
			})
		})
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 24rpx 28rpx calc(48rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.hero {
		background: linear-gradient(145deg, #1E4F73 0%, #4A8BB5 100%);
		border-radius: 28rpx;
		padding: 36rpx 32rpx;
		box-shadow: 0 16rpx 36rpx rgba(47, 111, 158, 0.22);
	}

	.heroLabel {
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.82);
	}

	.heroAmount {
		margin-top: 12rpx;
		font-size: 56rpx;
		font-weight: 700;
		color: #fff;
		font-variant-numeric: tabular-nums;
	}

	.heroHint {
		margin-top: 16rpx;
		font-size: 22rpx;
		line-height: 1.55;
		color: rgba(255, 255, 255, 0.78);
	}

	.card {
		margin-top: 24rpx;
		background: #fff;
		border-radius: 24rpx;
		padding: 28rpx;
	}

	.cardHead {
		margin-bottom: 8rpx;
	}

	.cardTitle {
		font-size: 30rpx;
		font-weight: 700;
		color: #1A2333;
	}

	.manageLink {
		font-size: 26rpx;
		color: #2F6F9E;
		font-weight: 500;
	}

	.channelTabs {
		margin-top: 16rpx;
		gap: 40rpx;
	}

	.channelTab {
		position: relative;
		padding-bottom: 14rpx;
		font-size: 28rpx;
		color: #8A97A8;
	}

	.channelTab.active {
		color: #2F6F9E;
		font-weight: 650;
	}

	.channelTab.active::after {
		content: '';
		position: absolute;
		left: 50%;
		bottom: 0;
		width: 40rpx;
		height: 6rpx;
		margin-left: -20rpx;
		border-radius: 3rpx;
		background: #2F6F9E;
	}

	.accountLine {
		margin-top: 22rpx;
		font-size: 28rpx;
		color: #3D4B63;
		line-height: 1.5;
	}

	.wxAccount {
		gap: 16rpx;
	}

	.wxThumb {
		width: 72rpx;
		height: 72rpx;
		border-radius: 12rpx;
		background: #EAF3F8;
		flex-shrink: 0;
	}

	.wxMeta {
		display: flex;
		flex-direction: column;
		gap: 4rpx;
	}

	.wxName {
		font-size: 28rpx;
		color: #1A2333;
		font-weight: 600;
	}

	.wxTip {
		font-size: 22rpx;
		color: #8A97A8;
	}

	.accountEmpty {
		color: #8A97A8;
		font-size: 26rpx;
	}

	.amountInput {
		margin-top: 20rpx;
		height: 88rpx;
		padding: 0 24rpx;
		background: #EAF3F8;
		border-radius: 16rpx;
	}

	.amountField {
		flex: 1;
		height: 88rpx;
		font-size: 32rpx;
		color: #1A2333;
	}

	.metaRow {
		margin-top: 20rpx;
	}

	.metaMuted {
		font-size: 24rpx;
		color: #8A97A8;
	}

	.feeLine {
		margin-top: 12rpx;
	}

	.tipLine {
		margin-top: 12rpx;
		line-height: 1.5;
	}

	.submit {
		margin-top: 48rpx;
		height: 92rpx;
		border-radius: 46rpx;
		background: linear-gradient(135deg, #2F6F9E 0%, #4A8BB5 100%);
		color: #fff;
		font-size: 32rpx;
		font-weight: 700;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 12rpx 28rpx rgba(47, 111, 158, 0.3);
	}
</style>
