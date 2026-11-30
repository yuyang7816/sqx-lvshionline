<template>
	<view class="payPage" :class="{ 'payPage--bar': true }">
		<view class="hero">
			<view class="heroLabel">待付款订单</view>
			<view class="heroAmount">
				<text class="yen">¥</text>{{ payAmountText }}
			</view>
			<view class="heroHint">请选择支付方式完成付款，超时未付将自动取消</view>
		</view>

		<view class="card">
			<view class="kv flex align-center justify-between">
				<text class="k">订单号</text>
				<text class="v mono">{{ info.orderNo || info.indentNumber || '—' }}</text>
			</view>
			<view class="kv flex align-center justify-between">
				<text class="k">服务律师</text>
				<text class="v">{{ info.doctorName || info.practitionerName || '—' }}</text>
			</view>
			<view class="kv flex align-center justify-between">
				<text class="k">咨询形式</text>
				<text class="v">{{ info.consultTypeText || '—' }}</text>
			</view>
			<view v-if="info.expireTime" class="kv flex align-center justify-between">
				<text class="k">支付截止</text>
				<text class="v warn">{{ formatTime(info.expireTime) }}</text>
			</view>
		</view>

		<view class="card">
			<view class="cardTitle">支付方式</view>
			<template v-if="payList.length">
				<view v-for="(item, index) in payList" :key="index"
					class="payItem flex align-center justify-between"
					:class="{ active: payClassify === item.type }"
					@tap="payClassify = item.type">
					<view class="payMain flex align-center">
						<image class="payIcon" :src="item.icon" mode="aspectFit"></image>
						<view>
							<view class="payName">{{ item.name }}</view>
							<view v-if="item.type === 0" class="paySub">余额 ¥{{ walletAmount }}</view>
						</view>
					</view>
					<view class="check" :class="{ on: payClassify === item.type }">
						<up-icon v-if="payClassify === item.type" name="checkmark" color="#fff" size="12"></up-icon>
					</view>
				</view>
			</template>
			<view v-else class="payEmpty">当前环境暂无可用支付方式</view>
		</view>

		<view class="actionBar safe-fixed-bottom">
			<view class="actionBar-inner flex align-center justify-between">
				<view class="sum">
					合计 <text class="sumYen">¥</text><text class="sumNum">{{ payAmountText }}</text>
				</view>
				<view class="payBtn flex align-center justify-center" :class="{ disabled: paying }" @tap="submitPay">
					{{ paying ? '支付中...' : '立即支付' }}
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		reactive,
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import {
		ensureWxOpenId,
		filterPayOptions,
		isWeixinBrowser,
		isWxPayEnabled,
		runPayFlow
	} from '@/common/pay.js'

	const {
		proxy
	} = getCurrentInstance()

	const orderId = ref('')
	const info = reactive({})
	const paying = ref(false)
	const walletAmount = ref('0.00')
	const payListAll = [{
			name: '零钱',
			icon: '/static/image/public/lqPay.png',
			type: 0
		},
		{
			name: '微信支付',
			icon: '/static/image/public/wxPay.png',
			type: 2
		},
		{
			name: '支付宝支付',
			icon: '/static/image/public/zfbPay.png',
			type: 1
		}
	]
	const payList = computed(() => filterPayOptions(payListAll))
	const payClassify = ref(payList.value[0] ? payList.value[0].type : 0)

	const payAmountText = computed(() => {
		const amount = info.payAmount
		if (amount == null || amount === '') return '0.00'
		return Number(amount).toFixed(2)
	})

	const formatTime = (time) => {
		if (!time) return ''
		const str = String(time)
		return str.length >= 16 ? str.slice(0, 16) : str
	}

	const loadWallet = () => {
		if (!uni.getStorageSync('token')) return
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				const amt = res.data.amount
				walletAmount.value = amt != null ? Number(amt).toFixed(2) : '0.00'
			}
		}).catch(() => {})
	}

	const loadDetail = () => {
		if (!orderId.value) return
		proxy.$http.getT('/app/indent/getIndentInfo', {
			orderId: orderId.value
		}).then(res => {
			if (res.code == 0 && res.data) {
				Object.keys(info).forEach(k => delete info[k])
				Object.assign(info, res.data)
				if (Number(info.orderStatus) !== 0) {
					uni.showToast({
						title: '订单已非待付款状态',
						icon: 'none'
					})
					setTimeout(() => {
						uni.redirectTo({
							url: `/package/order/orderDetail?orderId=${orderId.value}`
						})
					}, 600)
				}
			} else {
				uni.showToast({
					title: (res && res.msg) || '订单加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '订单加载失败',
				icon: 'none'
			})
		})
	}

	const submitPay = () => {
		if (paying.value) return
		if (!orderId.value) {
			uni.showToast({
				title: '订单不存在',
				icon: 'none'
			})
			return
		}
		if (Number(info.orderStatus) !== 0) {
			uni.showToast({
				title: '当前订单不可支付',
				icon: 'none'
			})
			return
		}
		const allowed = payList.value.some((i) => Number(i.type) === Number(payClassify.value))
		if (!allowed) {
			uni.showToast({
				title: '当前环境不支持该支付方式',
				icon: 'none'
			})
			return
		}
		paying.value = true
		uni.showLoading({
			title: '支付中...'
		})
		runPayFlow({
			http: proxy.$http,
			payType: payClassify.value,
			redirectHashPath: '/package/order/orderList',
			orderId: orderId.value,
			createPayFn: (openId, meta) => proxy.$http.postJson('/app/indent/pay', {
				orderId: Number(orderId.value),
				channel: meta.channel,
				tradeType: meta.tradeType,
				wxScene: meta.wxScene || '',
				openId: openId || '',
				redirectUri: meta.redirectUri
			})
		}).then((ok) => {
			uni.hideLoading()
			paying.value = false
			setTimeout(() => {
				if (ok) {
					uni.redirectTo({
						url: `/package/order/orderDetail?orderId=${orderId.value}`
					})
				} else {
					uni.redirectTo({
						url: '/package/order/orderList?status=0'
					})
				}
			}, 800)
		}).catch(() => {
			uni.hideLoading()
			paying.value = false
			uni.showToast({
				title: '支付失败',
				icon: 'none'
			})
		})
	}

	onLoad((option) => {
		orderId.value = (option && (option.orderId || option.indentId)) || ''
		if (!orderId.value) {
			uni.showToast({
				title: '订单不存在',
				icon: 'none'
			})
			return
		}
		if (payList.value[0]) {
			payClassify.value = payList.value[0].type
		}
		loadDetail()
		loadWallet()
	})

	onShow(() => {
		loadWallet()
		if (isWxPayEnabled() && isWeixinBrowser()) {
			ensureWxOpenId(proxy.$http).catch(() => {})
		}
		if (orderId.value && info.orderId) {
			loadDetail()
		}
	})
</script>

<style lang="scss" scoped>
	.payPage {
		min-height: 100vh;
		background:
			radial-gradient(120% 60% at 0% 0%, rgba(47, 111, 158, 0.10), transparent 55%),
			#EAF3F8;
		padding: 24rpx 28rpx calc(40rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.payPage--bar {
		padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
	}

	.hero {
		background: linear-gradient(145deg, #1E4F73 0%, #4A8BB5 100%);
		border-radius: 24rpx;
		padding: 36rpx 32rpx;
		box-shadow: 0 16rpx 36rpx rgba(47, 111, 158, 0.22);
	}

	.heroLabel {
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.82);
	}

	.heroAmount {
		margin-top: 10rpx;
		color: #fff;
		font-size: 56rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.yen {
		margin-right: 4rpx;
		font-size: 32rpx;
		font-weight: 600;
	}

	.heroHint {
		margin-top: 12rpx;
		font-size: 22rpx;
		color: rgba(255, 255, 255, 0.75);
	}

	.card {
		margin-top: 20rpx;
		background: #fff;
		border-radius: 20rpx;
		padding: 8rpx 28rpx 20rpx;
		border: 1rpx solid #E5EBF3;
	}

	.cardTitle {
		padding: 20rpx 0 8rpx;
		font-size: 30rpx;
		font-weight: 600;
		color: #1D2A3F;
	}

	.kv {
		padding: 22rpx 0;
		border-bottom: 1rpx solid #F0F3F7;

		&:last-child {
			border-bottom: none;
		}
	}

	.k {
		color: #8B96A7;
		font-size: 26rpx;
	}

	.v {
		color: #344158;
		font-size: 26rpx;
		max-width: 420rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.mono {
		font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
	}

	.warn {
		color: #D77925;
	}

	.payItem {
		padding: 22rpx 0;
		border-bottom: 1rpx solid #F0F3F7;

		&:last-child {
			border-bottom: none;
		}

		&.active .payName {
			color: #2F6F9E;
			font-weight: 600;
		}
	}

	.payIcon {
		width: 44rpx;
		height: 44rpx;
		margin-right: 16rpx;
	}

	.payName {
		font-size: 28rpx;
		color: #1D2A3F;
	}

	.paySub {
		margin-top: 4rpx;
		font-size: 22rpx;
		color: #98A3B3;
	}

	.check {
		width: 36rpx;
		height: 36rpx;
		border-radius: 50%;
		border: 2rpx solid #C9D1DC;
		box-sizing: border-box;
		display: flex;
		align-items: center;
		justify-content: center;

		&.on {
			background: #2F6F9E;
			border-color: #2F6F9E;
		}
	}

	.payEmpty {
		padding: 28rpx 0;
		text-align: center;
		color: #98A3B3;
		font-size: 26rpx;
	}

	.actionBar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		background: #fff;
		border-top: 1rpx solid #E5EBF3;
		padding-bottom: constant(safe-area-inset-bottom);
		padding-bottom: env(safe-area-inset-bottom);
	}

	.actionBar-inner {
		padding: 18rpx 28rpx;
	}

	.sum {
		color: #657286;
		font-size: 26rpx;
	}

	.sumYen,
	.sumNum {
		color: #ED6949;
		font-weight: 700;
	}

	.sumYen {
		margin-left: 6rpx;
		font-size: 24rpx;
	}

	.sumNum {
		font-size: 36rpx;
	}

	.payBtn {
		min-width: 240rpx;
		height: 80rpx;
		padding: 0 36rpx;
		border-radius: 12rpx;
		background: #2F6F9E;
		color: #fff;
		font-size: 30rpx;
		font-weight: 600;

		&.disabled {
			opacity: 0.6;
		}
	}
</style>
