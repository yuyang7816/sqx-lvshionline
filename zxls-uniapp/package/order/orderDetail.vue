<template>
	<view class="detailPage" :class="{ 'detailPage--actions': actionButtons.length }">
		<!-- 状态主视觉：一屏一意图，状态即标题 -->
		<view class="statusHero" :class="statusToneClass">
			<view class="statusHero-inner">
				<view class="statusHero-row flex align-center justify-between">
					<view class="statusHero-main">
						<text class="statusHero-label">订单状态</text>
						<text class="statusHero-title">{{ info.orderStatusText || '—' }}</text>
						<text class="statusHero-hint">{{ statusHint }}</text>
					</view>
					<view class="statusHero-amount">
						<text class="statusHero-amountLabel">实付</text>
						<view class="statusHero-amountValue">
							<text class="yen">¥</text>{{ payAmountText }}
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 律师 -->
		<view class="section">
			<view class="section-label">服务律师</view>
			<view class="doctorRow flex align-center justify-between" @tap="goDoctor">
				<view class="doctorRow-l flex align-center">
					<image class="doctorAvatar" :src="info.realAvatar || '/static/logo.png'" mode="aspectFill"></image>
					<view class="doctorMeta">
						<text class="doctorName">{{ info.doctorName || '匿名律师' }}</text>
						<text class="doctorTitle">{{ info.doctorTitle || '律师' }}</text>
					</view>
				</view>
				<up-icon name="arrow-right" color="#B8C0CC" size="14"></up-icon>
			</view>
		</view>

		<!-- 咨询信息 -->
		<view class="section">
			<view class="section-label">咨询信息</view>
			<view class="kvList">
				<view class="kv flex align-center justify-between">
					<text class="kv-k">咨询形式</text>
					<text class="kv-v">{{ info.consultTypeText || '—' }}</text>
				</view>
				<view class="kv flex align-center justify-between">
					<text class="kv-k">委托人</text>
					<text class="kv-v">{{ patientText }}</text>
				</view>
				<view v-if="info.appointTime" class="kv flex align-center justify-between">
					<text class="kv-k">预约时间</text>
					<text class="kv-v">{{ formatTime(info.appointTime) }}</text>
				</view>
				<view v-if="info.phoneMask || info.phoneNumber" class="kv flex align-center justify-between">
					<text class="kv-k">联系电话</text>
					<view class="kv-vPhone flex align-center" @tap.stop="onCall">
						<text class="kv-v">{{ info.phoneNumber || info.phoneMask }}</text>
						<text v-if="info.phoneNumber" class="kv-link">拨打</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 咨询描述 -->
		<view class="section">
			<view class="section-label">咨询描述</view>
			<view class="descBlock">
				<text class="descText">{{ info.description || '暂未填写咨询描述' }}</text>
			</view>
			<view v-if="imageList.length" class="imgGrid flex flex-wrap">
				<image v-for="(url, idx) in imageList" :key="idx" class="imgGrid-i" :src="url"
					mode="aspectFill" @tap="previewImage(idx)"></image>
			</view>
		</view>

		<!-- 订单明细 -->
		<view class="section">
			<view class="section-label">订单明细</view>
			<view class="kvList">
				<view class="kv flex align-center justify-between">
					<text class="kv-k">订单号</text>
					<view class="kv-vPhone flex align-center" @tap="copyOrderNo">
						<text class="kv-v kv-mono">{{ info.orderNo || info.indentNumber || '—' }}</text>
						<text class="kv-link">复制</text>
					</view>
				</view>
				<view class="kv flex align-center justify-between">
					<text class="kv-k">下单时间</text>
					<text class="kv-v">{{ formatTime(info.createTime) || '—' }}</text>
				</view>
				<view v-if="info.payChannelText" class="kv flex align-center justify-between">
					<text class="kv-k">支付方式</text>
					<view class="kv-pay-channel flex align-center">
						<image :src="payChannelIcon" mode="aspectFit"></image>
						<text class="kv-v">{{ info.payChannelText }}</text>
					</view>
				</view>
				<view v-if="hasOriginalDiff" class="kv flex align-center justify-between">
					<text class="kv-k">原价</text>
					<text class="kv-v kv-strike">¥{{ originalAmountText }}</text>
				</view>
				<view class="kv flex align-center justify-between">
					<text class="kv-k">实付金额</text>
					<text class="kv-v kv-price">¥{{ payAmountText }}</text>
				</view>
			</view>
		</view>

		<!-- 评价 -->
		<view v-if="evaluate" class="section">
			<view class="section-label">我的评价</view>
			<view class="evalBlock">
				<view class="evalStars flex align-center">
					<up-rate :count="5" :modelValue="evaluate.star || evaluate.satisfactionFlag || 0" readonly
						inactiveIcon="star-fill" activeColor="#2F6F9E" inactiveColor="#D8E2F0" :size="18"></up-rate>
				</view>
				<view v-if="evaluateTags.length" class="evalTags flex flex-wrap">
					<text class="evalTag" v-for="(tag, i) in evaluateTags" :key="i">{{ tag }}</text>
				</view>
				<text v-if="evaluate.content || evaluate.evaluateMessage" class="evalContent">
					{{ evaluate.content || evaluate.evaluateMessage }}
				</text>
			</view>
		</view>

		<!-- 会话入口（有 session 时） -->
		<view v-if="canEnterChat" class="section section--tap" @tap="goChat">
			<view class="chatEntry flex align-center justify-between">
				<view class="chatEntry-l flex align-center">
					<view class="chatEntry-icon flex align-center justify-center">
						<up-icon name="chat" color="#2F6F9E" size="18"></up-icon>
					</view>
					<view>
						<text class="chatEntry-title">查看咨询会话</text>
						<text class="chatEntry-sub">继续沟通或回看记录</text>
					</view>
				</view>
				<up-icon name="arrow-right" color="#B8C0CC" size="14"></up-icon>
			</view>
		</view>

		<!-- 底栏操作 -->
		<view v-if="actionButtons.length" class="actionBar safe-fixed-bottom">
			<view class="actionBar-inner flex align-center justify-end">
				<view v-for="(btn, idx) in actionButtons" :key="idx"
					:class="['actionBtn', btn === 'pay' ? 'actionBtn--primary' : 'actionBtn--ghost']"
					@tap="onButtonClick(btn)">
					{{ buttonText(btn) }}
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
		copyText
	} from '@/common/inviteShare.js'

	const {
		proxy
	} = getCurrentInstance()

	const orderId = ref('')
	const info = reactive({})
	const loaded = ref(false)
	const payChannelIcon = computed(() => {
		const channel = String(info.payChannelText || '')
		if (channel.includes('微信')) return '/static/image/public/wxPay.png'
		if (channel.includes('支付宝')) return '/static/image/public/zfbPay.png'
		return '/static/image/public/lqPay.png'
	})

	const STATUS_HINT = {
		0: '请尽快完成支付，超时未付将自动取消',
		1: '已支付，等待律师接单或按预约开始',
		2: '咨询进行中，可进入会话继续沟通',
		3: '咨询已结束，欢迎留下评价',
		4: '订单已完成，感谢使用',
		5: '订单已取消，如有疑问可联系客服',
		6: '退款审核中，请耐心等待',
		7: '退款已完成'
	}

	const sexText = (sex) => {
		if (sex === 1) return '男'
		if (sex === 2) return '女'
		return ''
	}

	const formatTime = (time) => {
		if (!time) return ''
		const str = String(time)
		return str.length >= 16 ? str.slice(0, 16) : str
	}

	const payAmountText = computed(() => {
		const amount = info.payAmount
		if (amount == null || amount === '') return '0.00'
		return Number(amount).toFixed(2)
	})

	const originalAmountText = computed(() => {
		const amount = info.originalAmount
		if (amount == null || amount === '') return '0.00'
		return Number(amount).toFixed(2)
	})

	const hasOriginalDiff = computed(() => {
		if (info.originalAmount == null || info.payAmount == null) return false
		return Number(info.originalAmount) > Number(info.payAmount)
	})

	const patientText = computed(() => {
		const parts = []
		if (info.patientName) parts.push(info.patientName)
		if (info.patientAge != null) parts.push(`${info.patientAge}岁`)
		const sex = sexText(info.patientSex)
		if (sex) parts.push(sex)
		return parts.length ? parts.join(' ') : '未填写'
	})

	const imageList = computed(() => Array.isArray(info.images) ? info.images.filter(Boolean) : [])

	const evaluate = computed(() => info.evaluateObj || info.evaluate || null)

	const evaluateTags = computed(() => {
		const raw = (evaluate.value && (evaluate.value.tags || evaluate.value.evaluateTags)) || ''
		if (!raw) return []
		return String(raw).split(/[,，]/).map(s => s.trim()).filter(Boolean)
	})

	const statusHint = computed(() => STATUS_HINT[info.orderStatus] || '订单详情')

	const statusToneClass = computed(() => {
		const s = Number(info.orderStatus)
		if (s === 0) return 'tone-warn'
		if (s === 1 || s === 2) return 'tone-primary'
		if (s === 3 || s === 4) return 'tone-success'
		if (s === 6) return 'tone-warn'
		return 'tone-muted'
	})

	const actionButtons = computed(() => {
		const list = Array.isArray(info.buttons) ? [...info.buttons] : []
		return list.filter(b => b !== 'call')
	})

	const canEnterChat = computed(() => {
		const s = Number(info.orderStatus)
		return !!(info.sessionId || s === 2 || s === 3 || s === 4)
	})

	const buttonText = (code) => {
		const map = {
			pay: '立即支付',
			cancel: '取消订单',
			refund: '申请退款',
			finish: '进入会话',
			evaluate: '去评价',
			call: '拨打电话'
		}
		return map[code] || code
	}

	const loadDetail = () => {
		if (!orderId.value) return
		proxy.$http.getT('/app/indent/getIndentInfo', {
			orderId: orderId.value
		}).then(res => {
			if (res.code == 0 && res.data) {
				Object.keys(info).forEach(k => delete info[k])
				Object.assign(info, res.data)
				loaded.value = true
				uni.setNavigationBarTitle({
					title: '订单详情'
				})
			} else {
				uni.showToast({
					title: (res && res.msg) || '加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const goDoctor = () => {
		if (!info.practitionerId) return
		uni.navigateTo({
			url: `/package/Info/Info?id=${info.practitionerId}`
		})
	}

	const goChat = () => {
		const oid = info.orderId || info.indentId || orderId.value
		const sid = info.sessionId || ''
		uni.navigateTo({
			url: `/pages/msg/msgInfo?orderId=${oid || ''}&sessionId=${sid || ''}`
		})
	}

	const copyOrderNo = () => {
		const no = info.orderNo || info.indentNumber
		if (!no) return
		copyText(String(no), '订单号已复制')
	}

	const previewImage = (idx) => {
		uni.previewImage({
			urls: imageList.value,
			current: imageList.value[idx]
		})
	}

	const onCall = () => {
		const phone = info.phoneNumber
		if (!phone) return
		uni.makePhoneCall({
			phoneNumber: String(phone)
		})
	}

	const onButtonClick = (code) => {
		const oid = info.orderId || info.indentId || orderId.value
		const sid = info.sessionId
		if (code === 'cancel') {
			uni.showModal({
				title: '取消订单',
				content: '确定取消该订单吗？',
				success: (res) => {
					if (!res.confirm) return
					proxy.$http.postJson('/app/indent/cancel', {
						orderId: oid
					}).then(r => {
						if (r.code == 0) {
							uni.showToast({
								title: '已取消',
								icon: 'success'
							})
							loadDetail()
						} else {
							uni.showToast({
								title: r.msg || '取消失败',
								icon: 'none'
							})
						}
					}).catch(() => {
						uni.showToast({
							title: '取消失败',
							icon: 'none'
						})
					})
				}
			})
		} else if (code === 'pay') {
			uni.navigateTo({
				url: `/package/order/orderPay?orderId=${oid || ''}`
			})
		} else if (code === 'evaluate') {
			uni.navigateTo({
				url: `/package/evaluate/evaluate?orderId=${oid || ''}`
			})
		} else if (code === 'refund') {
			uni.showModal({
				title: '申请退款',
				editable: true,
				placeholderText: '请填写退款原因',
				success: (res) => {
					if (!res.confirm) return
					const reason = (res.content || '').trim()
					if (!reason) {
						uni.showToast({
							title: '请填写退款原因',
							icon: 'none'
						})
						return
					}
					proxy.$http.postJson('/app/indent/refundApply', {
						orderId: oid,
						reason
					}).then(r => {
						if (r.code == 0) {
							uni.showToast({
								title: '已提交退款申请',
								icon: 'success'
							})
							loadDetail()
						} else {
							uni.showToast({
								title: r.msg || '申请失败',
								icon: 'none'
							})
						}
					}).catch(() => {
						uni.showToast({
							title: '申请失败',
							icon: 'none'
						})
					})
				}
			})
		} else if (code === 'finish') {
			goChat()
		}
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
		loadDetail()
	})

	onShow(() => {
		if (orderId.value && loaded.value) {
			loadDetail()
		}
	})
</script>

<style lang="scss" scoped>
	.detailPage {
		min-height: 100vh;
		background:
			radial-gradient(120% 60% at 0% 0%, rgba(47, 111, 158, 0.10), transparent 55%),
			radial-gradient(90% 50% at 100% 8%, rgba(140, 182, 249, 0.12), transparent 50%),
			#EAF3F8;
		padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.detailPage--actions {
		padding-bottom: calc(140rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
	}

	.statusHero {
		padding: 36rpx 32rpx 8rpx;
	}

	.statusHero-inner {
		padding: 36rpx 32rpx;
		border-radius: 28rpx;
		background: linear-gradient(145deg, #1E4F73 0%, #4A8BB5 55%, #7AB0FF 100%);
		box-shadow: 0 18rpx 40rpx rgba(47, 111, 158, 0.22);
	}

	.tone-warn .statusHero-inner {
		background: linear-gradient(145deg, #E8872A 0%, #F0A34A 100%);
		box-shadow: 0 18rpx 40rpx rgba(232, 135, 42, 0.2);
	}

	.tone-success .statusHero-inner {
		background: linear-gradient(145deg, #1FA88E 0%, #3CC4AB 100%);
		box-shadow: 0 18rpx 40rpx rgba(31, 168, 142, 0.2);
	}

	.tone-muted .statusHero-inner {
		background: linear-gradient(145deg, #6B7788 0%, #8E99A8 100%);
		box-shadow: 0 18rpx 40rpx rgba(107, 119, 136, 0.18);
	}

	.statusHero-label {
		display: block;
		font-size: 22rpx;
		color: rgba(255, 255, 255, 0.72);
		letter-spacing: 0.04em;
	}

	.statusHero-title {
		display: block;
		margin-top: 8rpx;
		font-size: 44rpx;
		font-weight: 700;
		color: #FFFFFF;
		letter-spacing: 0.02em;
	}

	.statusHero-hint {
		display: block;
		margin-top: 12rpx;
		font-size: 24rpx;
		line-height: 1.5;
		color: rgba(255, 255, 255, 0.78);
		max-width: 420rpx;
	}

	.statusHero-amount {
		text-align: right;
		flex-shrink: 0;
		margin-left: 24rpx;
	}

	.statusHero-amountLabel {
		display: block;
		font-size: 22rpx;
		color: rgba(255, 255, 255, 0.7);
	}

	.statusHero-amountValue {
		margin-top: 6rpx;
		font-size: 44rpx;
		font-weight: 700;
		color: #FFFFFF;
		font-variant-numeric: tabular-nums;
	}

	.yen {
		font-size: 26rpx;
		margin-right: 4rpx;
		font-weight: 600;
	}

	.section {
		margin: 24rpx 32rpx 0;
		padding: 28rpx 28rpx 8rpx;
		background: rgba(255, 255, 255, 0.92);
		border-radius: 24rpx;
		border: 1rpx solid rgba(226, 233, 244, 0.9);
	}

	.section--tap:active {
		opacity: 0.92;
	}

	.section-label {
		font-size: 24rpx;
		font-weight: 600;
		color: #8A97A8;
		letter-spacing: 0.06em;
		margin-bottom: 8rpx;
	}

	.doctorRow {
		padding: 20rpx 0 24rpx;
	}

	.doctorAvatar {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
		margin-right: 20rpx;
		background: #EAF3F8;
	}

	.doctorName {
		display: block;
		font-size: 30rpx;
		font-weight: 650;
		color: #1A2333;
	}

	.doctorTitle {
		display: block;
		margin-top: 6rpx;
		font-size: 24rpx;
		color: #8A97A8;
	}

	.kvList {
		padding-bottom: 12rpx;
	}

	.kv {
		padding: 22rpx 0;
		border-bottom: 1rpx solid #F0F3F8;
	}

	.kv:last-child {
		border-bottom: none;
	}

	.kv-k {
		font-size: 26rpx;
		color: #8A97A8;
		flex-shrink: 0;
	}

	.kv-v {
		font-size: 26rpx;
		color: #1F2B3E;
		text-align: right;
		max-width: 440rpx;
	}

	.kv-pay-channel image {
		width: 34rpx;
		height: 34rpx;
		margin-right: 10rpx;
	}

	.kv-mono {
		font-variant-numeric: tabular-nums;
		letter-spacing: 0.02em;
	}

	.kv-price {
		color: #E8872A;
		font-weight: 650;
	}

	.kv-strike {
		text-decoration: line-through;
		color: #A8B2C0;
	}

	.kv-vPhone {
		gap: 16rpx;
	}

	.kv-link {
		font-size: 24rpx;
		color: #2F6F9E;
		font-weight: 500;
	}

	.descBlock {
		padding: 12rpx 0 24rpx;
	}

	.descText {
		font-size: 28rpx;
		line-height: 1.7;
		color: #2A3548;
		white-space: pre-wrap;
		word-break: break-word;
	}

	.imgGrid {
		gap: 16rpx;
		padding-bottom: 24rpx;
	}

	.imgGrid-i {
		width: 196rpx;
		height: 196rpx;
		border-radius: 16rpx;
		background: #EAF3F8;
	}

	.evalBlock {
		padding: 12rpx 0 24rpx;
	}

	.evalTags {
		gap: 12rpx;
		margin-top: 16rpx;
	}

	.evalTag {
		padding: 6rpx 16rpx;
		font-size: 22rpx;
		color: #2F6F9E;
		background: rgba(47, 111, 158, 0.08);
		border-radius: 8rpx;
	}

	.evalContent {
		display: block;
		margin-top: 16rpx;
		font-size: 26rpx;
		line-height: 1.65;
		color: #4A5568;
	}

	.chatEntry {
		padding: 16rpx 0 24rpx;
	}

	.chatEntry-icon {
		width: 68rpx;
		height: 68rpx;
		border-radius: 18rpx;
		background: rgba(47, 111, 158, 0.1);
		margin-right: 20rpx;
	}

	.chatEntry-title {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #1A2333;
	}

	.chatEntry-sub {
		display: block;
		margin-top: 4rpx;
		font-size: 22rpx;
		color: #8A97A8;
	}

	.actionBar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 20;
		background: rgba(255, 255, 255, 0.96);
		border-top: 1rpx solid #E8EEF6;
		backdrop-filter: blur(12px);
	}

	.actionBar-inner {
		padding: 16rpx 32rpx;
		gap: 16rpx;
	}

	.actionBtn {
		min-width: 180rpx;
		height: 80rpx;
		line-height: 80rpx;
		text-align: center;
		border-radius: 40rpx;
		font-size: 28rpx;
		font-weight: 600;
		padding: 0 36rpx;
		box-sizing: border-box;
	}

	.actionBtn--ghost {
		color: #3D4B63;
		background: #F2F5FA;
	}

	.actionBtn--primary {
		color: #FFFFFF;
		background: linear-gradient(135deg, #2F6F9E 0%, #4A8BB5 100%);
		box-shadow: 0 10rpx 24rpx rgba(47, 111, 158, 0.28);
	}
</style>
