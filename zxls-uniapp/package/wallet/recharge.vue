<template>
	<view class="page">
		<!-- 账户余额头卡 -->
		<view class="hero">
			<view class="heroLabel">账户充值</view>
			<view class="heroAmount">¥{{ balance }}</view>
			<view class="heroHint">充值后可用于咨询订单余额支付，实时到账。</view>
		</view>

		<!-- 充值金额 -->
		<view class="card">
			<view class="cardTitle">充值金额</view>
			<view class="amountInput flex align-center">
				<input class="amountField" type="digit" v-model="amount" placeholder="请输入充值金额" />
			</view>
			<view class="quickRow flex align-center flex-wrap">
				<view class="quickBtn" v-for="n in quickAmounts" :key="n"
					:class="{ active: String(amount) === String(n) }" @tap="amount = String(n)">
					¥{{ n }}
				</view>
			</view>
			<view class="rangeTip">单次充值 ¥{{ minAmount }} ~ ¥{{ maxAmount }}</view>
		</view>

		<!-- 支付方式 -->
		<view class="card">
			<view class="cardTitle">支付方式</view>
			<template v-if="payList.length">
				<view class="payItem flex align-center justify-between" v-for="(item, index) in payList" :key="index"
					:class="{ active: payClassify === item.type }" @tap="payClassify = item.type">
					<view class="payMain">
						<view class="payName flex align-center">
							<image class="payIcon" :src="item.icon" mode="aspectFit"></image>
							{{ item.name }}
						</view>
						<view class="paySub">{{ payHint(item) }}</view>
					</view>
					<view class="check" :class="{ on: payClassify === item.type }">
						<up-icon v-if="payClassify === item.type" name="checkmark" color="#fff" size="12"></up-icon>
					</view>
				</view>
			</template>
			<view v-else class="payEmpty">当前环境暂无可用支付方式</view>
		</view>

		<view class="submit" @tap="submit">确认充值</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		getCurrentInstance
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import {
		filterPayOptions,
		runPayFlow
	} from '@/common/pay.js'

	const {
		proxy
	} = getCurrentInstance()
	const amount = ref('')
	const balance = ref('0.00')
	const quickAmounts = [50, 100, 200, 500]
	const minAmount = 1
	const maxAmount = 5000

	/** 充值仅微信/支付宝，不含零钱；普通 H5 仅支付宝，微信内仅微信，APP 两者皆可 */
	const payListAll = [{
			name: '支付宝支付',
			icon: '/static/image/public/zfbPay.png',
			type: 1,
			hint: '浏览器拉起支付宝收银台'
		},
		{
			name: '微信支付',
			icon: '/static/image/public/wxPay.png',
			type: 2,
			hint: '微信内完成支付'
		}
	]
	const payList = computed(() => filterPayOptions(payListAll))
	const payClassify = ref(payList.value[0] ? payList.value[0].type : null)

	const payHint = (item) => {
		if (item && item.hint) return item.hint
		if (item && item.type === 1) return '拉起支付宝收银台完成支付'
		if (item && item.type === 2) return '拉起微信支付完成充值'
		return ''
	}

	onShow(() => {
		loadBalance()
		if (payClassify.value == null && payList.value[0]) {
			payClassify.value = payList.value[0].type
		}
	})

	const loadBalance = () => {
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				balance.value = Number(res.data.amount != null ? res.data.amount : 0).toFixed(2)
			}
		}).catch(() => {
			balance.value = '0.00'
		})
	}

	const submit = () => {
		const money = Number(amount.value)
		if (!money || money <= 0) {
			uni.showToast({
				title: '请输入充值金额',
				icon: 'none'
			})
			return
		}
		if (money < minAmount || money > maxAmount) {
			uni.showToast({
				title: `单次充值 ¥${minAmount} ~ ¥${maxAmount}`,
				icon: 'none'
			})
			return
		}
		if (payClassify.value == null || !payList.value.some((i) => i.type === payClassify.value)) {
			uni.showToast({
				title: '请选择支付方式',
				icon: 'none'
			})
			return
		}
		uni.showLoading({
			title: '提交中...'
		})
		runPayFlow({
			http: proxy.$http,
			payType: payClassify.value,
			redirectHashPath: '/package/wallet/balance',
			successTitle: '请完成支付',
			pendingTitle: '请完成支付',
			createPayFn: (openId, meta) => proxy.$http.postJson('/app/userWallet/recharge', {
				amount: money,
				channel: meta.channel,
				tradeType: meta.tradeType,
				wxScene: meta.wxScene || '',
				openId: openId || '',
				redirectUri: meta.redirectUri
			})
		}).then(() => {
			uni.hideLoading()
			setTimeout(() => {
				uni.navigateBack()
			}, 800)
		}).catch((err) => {
			uni.hideLoading()
			uni.showToast({
				title: (err && err.message) || '充值失败',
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

	.cardTitle {
		font-size: 30rpx;
		font-weight: 700;
		color: #1A2333;
		margin-bottom: 20rpx;
	}

	.amountInput {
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

	.quickRow {
		margin-top: 20rpx;
		gap: 16rpx;
	}

	.quickBtn {
		min-width: 120rpx;
		height: 64rpx;
		padding: 0 22rpx;
		border-radius: 14rpx;
		background: #EAF3F8;
		color: #4A5568;
		font-size: 26rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		box-sizing: border-box;
	}

	.quickBtn.active {
		background: rgba(47, 111, 158, 0.12);
		color: #2F6F9E;
		font-weight: 650;
	}

	.rangeTip {
		margin-top: 16rpx;
		font-size: 22rpx;
		color: #8A97A8;
	}

	.payItem {
		padding: 24rpx;
		border-radius: 18rpx;
		background: #F7F9FC;
		margin-bottom: 16rpx;
	}

	.payItem:last-child {
		margin-bottom: 0;
	}

	.payItem.active {
		background: rgba(47, 111, 158, 0.08);
		border: 1rpx solid rgba(47, 111, 158, 0.22);
	}

	.payName {
		font-size: 28rpx;
		font-weight: 650;
		color: #1A2333;
		gap: 14rpx;
	}

	.payIcon {
		width: 44rpx;
		height: 44rpx;
		flex-shrink: 0;
	}

	.paySub {
		margin-top: 8rpx;
		margin-left: 58rpx;
		font-size: 22rpx;
		color: #8A97A8;
	}

	.check {
		width: 40rpx;
		height: 40rpx;
		border-radius: 50%;
		border: 2rpx solid #C5CEDA;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		box-sizing: border-box;
	}

	.check.on {
		background: #2F6F9E;
		border-color: #2F6F9E;
	}

	.payEmpty {
		padding: 24rpx 0;
		color: #999;
		font-size: 26rpx;
		text-align: center;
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
