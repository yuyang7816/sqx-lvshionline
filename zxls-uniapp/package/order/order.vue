<template>
	<view style="padding-bottom: calc(300rpx + env(safe-area-inset-bottom));">
		<!-- 咨询方式 -->
		<view class="typeInfo flex align-center justify-center">
			<view class="typeInfo-box">
				<view class="typeInfo-box-title flex align-center">
					咨询方式
					<image src="/package/static/image/baohu.png" mode=""></image>
					<text>隐私保护·未接单超时退·不满意可申诉</text>
				</view>
				<view class="typeInfo-box-list flex align-center flex-wrap">
					<view @click="setConsultType(1)"
						:class="consultType === 1 ? 'typeInfo-box-list-i typeInfo-box-list-active' : 'typeInfo-box-list-i typeInfo-box-list-normal'"
						class="flex align-center justify-center">
						<up-icon name="photo-fill" :color="consultType === 1 ? '#2F6F9E' : '#999999'" size="28"></up-icon>
						图文咨询
					</view>
					<view @click="setConsultType(2)"
						:class="consultType === 2 ? 'typeInfo-box-list-i typeInfo-box-list-active' : 'typeInfo-box-list-i typeInfo-box-list-normal'"
						class="flex align-center justify-center">
						<up-icon name="phone-fill" :color="consultType === 2 ? '#2F6F9E' : '#999999'" size="28"></up-icon>
						电话咨询
					</view>
				</view>
			</view>
		</view>
		<!-- 会员 -->
		<vipCardComp />
		<view v-if="orderBlocked" class="forbidBanner flex align-center justify-center">
			<view class="forbidBanner-box">{{ orderBlockTip }}</view>
		</view>
		<!-- 当事人 -->
		<view class="setUser flex align-center justify-center">
			<view class="setUser-box">
				<view class="setUser-box-title flex align-center justify-between">
					<text>当事人</text>
					<view @click="goNav('/package/consulting/consulting')"
						class="setUser-box-title-r flex align-center">
						<up-icon style="margin-right: 6rpx;" name="plus-circle" color="#A8C8DB" size="22"></up-icon>
						选择当事人
					</view>
				</view>
				<view class="setUser-box-list flex align-center" v-if="selectedProfile.id">
					<view class="setUser-box-list-i">
						<view class="setUser-box-list-i-title flex align-center">
							{{ selectedProfile.name }}
							<up-icon style="margin-left: 6rpx;" name="share-square" color="#2F6F9E" size="22"></up-icon>
						</view>
						<view class="setUser-box-list-i-sex">
							<text v-if="selectedProfile.sex === 1 || selectedProfile.sex === 2">{{ selectedProfile.sex === 1 ? '男' : '女' }}</text>
							<text v-if="(selectedProfile.sex === 1 || selectedProfile.sex === 2) && selectedProfile.age"> · </text>
							<text v-if="selectedProfile.age">{{ selectedProfile.age }}岁</text>
						</view>
					</view>
				</view>
				<view class="setUser-box-list flex align-center" v-else>
					<view class="setUser-box-list-i" style="color:#999;">
						请选择当事人
					</view>
				</view>
			</view>
		</view>
		<!-- 情况描述 -->
		<view class="qkms flex align-center justify-center">
			<view class="qkms-box">
				<view class="qkms-box-title">
					情况描述
				</view>
				<view class="qkms-box-txt">
					<up-textarea border="none" count v-model="value"
						placeholder="请详细描述你的法律问题、案件情况以及希望获得的帮助（最少10个字）"></up-textarea>
				</view>
				<view class="qkms-box-tips">
					上传历史报告或者图片(选填)
				</view>
				<view class="qkms-box-tipss">
					最多上传5张照片，每张图片不超过10M
				</view>
				<view class="qkms-box-upload flex align-center flex-wrap">
					<view class="qkms-box-upload-i" v-for="(item,index) in imgList" :key="index">
						<image :src="item" mode="aspectFill"></image>
						<view @click="removeImg(index)" class="qkms-box-upload-i-close">
							<up-icon name="close-circle" color="red" size="20"></up-icon>
						</view>
					</view>
					<view v-if="imgList.length<5" @click="chooseImage" class="qkms-box-upload-is flex align-center justify-center">
						<up-icon name="plus" color="#333333" size="20"></up-icon>
					</view>
				</view>
			</view>
		</view>
		<!-- 预约时间 -->
		<view class="times flex align-center justify-center">
			<view class="times-box">
				<view class="times-box-title">
					预约时间
				</view>
				<view class="times-box-times flex align-center justify-between" @click="openTimePicker">
					<view class="times-box-times-l">
						<text v-if="appointTimeText">{{ appointTimeText }}</text>
						<text v-else>请选择预约时间</text>
					</view>
					<up-icon name="arrow-right" color="#5D5E5E" size="16"></up-icon>
				</view>
				<view class="times-box-txt flex align-center" @click="toggleSkipTime">
					<up-checkbox usedAlone shape="circle" activeColor="#2F6F9E" :checked="skipAppointTime"
						@change="onSkipTimeChange" @click.stop>
					</up-checkbox>
					暂不选择,下单后与律师协商时间
				</view>
				<view v-if="isPractitionerOffline && Number(consultType) === 2" class="times-box-offline-tip">
					律师当前离线，协商可能较慢，建议先选择预约时间
				</view>
			</view>
		</view>
		<!-- 优惠券 -->
		<view class="coupon flex align-center justify-center">
			<view class="coupon-box flex align-center justify-between">
				<view class="coupon-box-title">
					优惠券
				</view>
				<view @click="showComp = true" class="coupon-box-name flex align-center justify-center">
					{{ couponLabel }}
					<up-icon style="margin-left: 10rpx;" name="arrow-right" color="#5D5E5E" size="16"></up-icon>
				</view>
			</view>
		</view>
		<!-- 支付方式 -->
		<view class="payType flex align-center justify-center">
			<view class="payType-box">
				<view class="payType-box-title">
					支付方式
				</view>
				<view class="payType-box-list">
					<up-radio-group v-model="payClassify" placement="row">
						<view v-for="(item,index) in payList" :key="index"
							class="payType-box-list-i flex align-center justify-between">
							<view class="payType-box-list-i-l flex align-center">
								<image :src="item.icon" mode="aspectFit"></image>
								{{item.name}}
								<text v-if="item.type === 0" style="margin-left: 12rpx;color:#999;font-size: 24rpx;">余额 ¥{{ walletAmount }}</text>
							</view>
							<up-radio size="24" :name="item.type">
							</up-radio>
						</view>

					</up-radio-group>
				</view>
			</view>
		</view>
		<view class="bottomBtn safe-fixed-bottom flex align-center justify-center">
			<view class="bottomBtn-box">
				<view class="bottomBtn-box-xy flex align-center" @click="toggleXieyi">
					<up-checkbox usedAlone shape="circle" activeColor="#2F6F9E" :checked="xieyiAgreed"
						@change="onXieyiChange" @click.stop>
					</up-checkbox>
					<view class="bottomBtn-box-xy-r">
						我已阅读并同意
						<template v-for="(item, index) in orderAgreements" :key="item.type">
							<text v-if="index > 0 && index === orderAgreements.length - 1">及</text>
							<text @click.stop="goAgreement(item)">{{ agreementTitle(item.name) }}</text>
						</template>
					</view>
				</view>
				<view class="bottomBtn-box-boom flex align-center justify-between">
					<view class="bottomBtn-box-boom-l">
						<view class="bottomBtn-box-boom-l-t">
							合计<text>¥</text><text>{{ payAmountText }}</text>
						</view>
						<view class="bottomBtn-box-boom-l-b">
							优惠券减¥{{ couponAmountText }}
						</view>
					</view>
					<view @click="submitOrder"
						:class="['bottomBtn-box-boom-r', 'flex', 'align-center', 'justify-center', orderBlocked ? 'bottomBtn-disabled' : '']">
						{{ orderBlocked ? '不可下单' : '确认支付' }}
					</view>
				</view>
			</view>
		</view>
		<!-- 选择时间组件 -->
		<selectTimeComp :show="showTime" :practitionerId="practitionerId" @close="showTime = false"
			@confirm="handleConfirmTime" />
		<couponPopComp :show="showComp" :practitionerId="practitionerId" :consultType="consultType"
			:originalAmount="preview.originalAmount" @close="showComp = false" @confirm="handleSelectCoupon"
			@clear="handleClearCoupon" />
	</view>
</template>

<script setup>
	import {
		reactive,
		ref,
		computed,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import vipCardComp from '@/components/vipCardComp/vipCardComp'
	import selectTimeComp from '@/components/selectTimeComp/selectTimeComp'
	import couponPopComp from '@/components/couponPopComp/couponPopComp'
	import {
		uploadFilePath
	} from '@/common/upload.js'
	import {
		filterPayOptions,
		runPayFlow
	} from '@/common/pay.js'
	import {
		ORDER_AGREEMENT_TYPES,
		agreementTitle,
		fetchAgreementMetas,
		openAgreement
	} from '@/common/agreements.js'

	const {
		proxy
	} = getCurrentInstance()
	const orderAgreements = ref(ORDER_AGREEMENT_TYPES.map((type) => ({
		type,
		name: '协议'
	})))
	const loadOrderAgreements = () => {
		fetchAgreementMetas(proxy.$http, ORDER_AGREEMENT_TYPES).then((list) => {
			if (list && list.length) {
				orderAgreements.value = list
			}
		})
	}
	const value = ref('');
	const imgList = reactive([]);
	const skipAppointTime = ref(false);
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
	];
	const payList = computed(() => filterPayOptions(payListAll));
	const payClassify = ref(payList.value[0] ? payList.value[0].type : 0);
	const walletAmount = ref('0.00');
	const xieyiAgreed = ref(false);
	const toggleXieyi = () => {
		xieyiAgreed.value = !xieyiAgreed.value
	}
	const onXieyiChange = (checked) => {
		xieyiAgreed.value = !!checked
	}
	const openTimePicker = () => {
		skipAppointTime.value = false
		offlineNegotiateAck.value = false
		showTime.value = true
	}
	/** 离线场景下用户已确认「仍要走协商下单」 */
	const offlineNegotiateAck = ref(false)

	const confirmOfflineNegotiate = () => {
		return new Promise((resolve) => {
			uni.showModal({
				title: '律师当前离线',
				content: '暂不选时间需要对方尽快联系你协商。对方离线时可能响应较慢，建议先选择预约时间。',
				cancelText: '去选时间',
				confirmText: '仍要下单',
				success: (res) => resolve(!!res.confirm),
				fail: () => resolve(false)
			})
		})
	}

	const showTime = ref(false);
	const showComp = ref(false);
	const practitionerId = ref('');
	const consultType = ref(1);
	const selectedProfile = reactive({});
	const appointTime = ref('');
	const appointTimeText = ref('');
	const couponId = ref(null);
	const couponLabel = ref('请选择优惠券');
	const preview = reactive({
		payAmount: 0,
		couponAmount: 0,
		originalAmount: 0,
		canOrder: true,
		forbidReason: '',
		onlineStatus: 1
	});

	const isPractitionerOffline = computed(() => Number(preview.onlineStatus) !== 1)

	const applySkipAppointTime = (wantSkip) => {
		if (!wantSkip) {
			skipAppointTime.value = false
			offlineNegotiateAck.value = false
			return
		}
		const turnOn = (acked) => {
			skipAppointTime.value = true
			appointTime.value = ''
			appointTimeText.value = ''
			offlineNegotiateAck.value = !!acked
		}
		// 仅电话 + 离线时强提示
		if (Number(consultType.value) === 2 && isPractitionerOffline.value) {
			confirmOfflineNegotiate().then((ok) => {
				if (ok) {
					turnOn(true)
				} else {
					skipAppointTime.value = false
					offlineNegotiateAck.value = false
					showTime.value = true
				}
			})
			return
		}
		turnOn(false)
	}

	const toggleSkipTime = () => {
		applySkipAppointTime(!skipAppointTime.value)
	}
	const onSkipTimeChange = (checked) => {
		applySkipAppointTime(!!checked)
	}

	const payAmountText = computed(() => {
		const n = Number(preview.payAmount || 0)
		return n.toFixed(2)
	})
	const couponAmountText = computed(() => {
		const n = Number(preview.couponAmount || 0)
		return n.toFixed(2)
	})
	const orderBlocked = computed(() => preview.canOrder === false)
	const orderBlockTip = computed(() => preview.forbidReason || '当前不可下单')

	onLoad((option) => {
		if (option.practitionerId) practitionerId.value = option.practitionerId
		if (option.consultType != null && option.consultType !== '') {
			consultType.value = Number(option.consultType) || 1
		}
		if (!practitionerId.value) {
			uni.showToast({
				title: '请先选择律师',
				icon: 'none'
			})
			setTimeout(() => {
				uni.navigateBack({
					fail: () => {
						uni.switchTab({
							url: '/pages/index/index'
						})
					}
				})
			}, 800)
			return
		}
		loadDefaultProfile()
		loadPreview()
		loadOrderAgreements()
	})
	onShow(() => {
		const picked = uni.getStorageSync('selectedConsultingProfile')
		if (picked && picked.id) {
			Object.assign(selectedProfile, picked)
			uni.removeStorageSync('selectedConsultingProfile')
		}
		loadWallet()
	})

	const loadWallet = () => {
		if (!uni.getStorageSync('token')) return
		proxy.$http.getT('/app/userWallet/wallet').then(res => {
			if (res.code == 0 && res.data) {
				const amt = res.data.amount
				walletAmount.value = amt != null ? Number(amt).toFixed(2) : '0.00'
			}
		}).catch(() => {})
	}

	const setConsultType = (type) => {
		if (consultType.value === type) return
		consultType.value = type
		loadPreview()
	}

	const loadDefaultProfile = () => {
		proxy.$http.postJson('/app/consultingProfile/page', {
			page: 1,
			limit: 1
		}).then(res => {
			if (res.code == 0 && res.data && res.data.records && res.data.records.length) {
				Object.assign(selectedProfile, res.data.records[0])
			}
		})
	}

	const loadPreview = () => {
		if (!practitionerId.value) return
		proxy.$http.postJson('/app/indent/preview', {
			practitionerId: Number(practitionerId.value),
			consultType: consultType.value,
			couponId: couponId.value
		}).then(res => {
			if (res.code == 0 && res.data) {
				Object.assign(preview, res.data)
			} else {
				uni.showToast({
					title: res.msg || '计价失败',
					icon: 'none'
				})
			}
		})
	}

	const goNav = (url) => {
		uni.navigateTo({
			url: url
		})
	};
	const goAgreement = (item) => {
		if (!item || !item.type) return
		openAgreement(item.type, item.name)
	};
	const removeImg = (index) => {
		imgList.splice(index, 1)
	};
	const chooseImage = () => {
		uni.chooseImage({
			count: 5 - imgList.length,
			success: (ret) => {
				const paths = ret.tempFilePaths || []
				paths.forEach(path => {
					uni.showLoading({
						title: '上传中...'
					})
					uploadFilePath(path).then((url) => {
						uni.hideLoading()
						imgList.push(url)
					}).catch(() => {
						uni.hideLoading()
						uni.showToast({
							title: '上传失败',
							icon: 'none'
						})
					})
				})
			}
		})
	}
	const handleConfirmTime = (data) => {
		if (data && data.appointTime) {
			appointTime.value = data.appointTime
			appointTimeText.value = data.text || data.appointTime
			skipAppointTime.value = false
			offlineNegotiateAck.value = false
		}
		showTime.value = false;
	};
	const handleSelectCoupon = (item) => {
		couponId.value = item.id || item.couponId
		couponLabel.value = item.name || '已选优惠券'
		showComp.value = false
		loadPreview()
	}
	const handleClearCoupon = () => {
		couponId.value = null
		couponLabel.value = '请选择优惠券'
		showComp.value = false
		loadPreview()
	}
	const submitOrder = () => {
		if (orderBlocked.value) {
			uni.showToast({
				title: orderBlockTip.value,
				icon: 'none'
			})
			return
		}
		if (!xieyiAgreed.value) {
			uni.showToast({
				title: '请先同意协议',
				icon: 'none'
			})
			return
		}
		if (!selectedProfile.id) {
			uni.showToast({
				title: '请选择当事人',
				icon: 'none'
			})
			return
		}
		if (!value.value || value.value.length < 10) {
			uni.showToast({
				title: '情况描述至少10个字',
				icon: 'none'
			})
			return
		}
		if (!practitionerId.value) {
			uni.showToast({
				title: '缺少律师信息',
				icon: 'none'
			})
			return
		}
		if (Number(consultType.value) === 2 && !skipAppointTime.value && !appointTime.value) {
			uni.showToast({
				title: '请选择预约时间，或勾选暂不选择',
				icon: 'none'
			})
			return
		}
		const needOfflineConfirm = Number(consultType.value) === 2
			&& skipAppointTime.value
			&& isPractitionerOffline.value
			&& !offlineNegotiateAck.value
		if (needOfflineConfirm) {
			confirmOfflineNegotiate().then((ok) => {
				if (ok) {
					offlineNegotiateAck.value = true
					doCreateAndPay()
				} else {
					skipAppointTime.value = false
					showTime.value = true
				}
			})
			return
		}
		doCreateAndPay()
	}

	const doCreateAndPay = () => {
		uni.showLoading({
			title: '提交中...'
		})
		const clientRequestId = 'c_' + Date.now() + '_' + Math.random().toString(36).slice(2, 8)
		proxy.$http.postJson('/app/indent/create', {
			practitionerId: Number(practitionerId.value),
			consultType: Number(consultType.value),
			profileId: Number(selectedProfile.id),
			description: value.value,
			imageUrls: [...imgList],
			appointTime: skipAppointTime.value ? null : (appointTime.value || null),
			couponId: couponId.value ? Number(couponId.value) : null,
			clientRequestId
		}).then(res => {
			if (res.code != 0) {
				uni.hideLoading()
				uni.showToast({
					title: res.msg || '下单失败',
					icon: 'none'
				})
				return
			}
			const orderId = res.data.orderId || res.data.id
			const allowed = payList.value.some((i) => Number(i.type) === Number(payClassify.value))
			if (!allowed) {
				uni.hideLoading()
				uni.showToast({
					title: '当前环境不支持该支付方式',
					icon: 'none'
				})
				return
			}
			return runPayFlow({
				http: proxy.$http,
				payType: payClassify.value,
				redirectHashPath: '/package/order/orderList',
				orderId,
				createPayFn: (openId, meta) => proxy.$http.postJson('/app/indent/pay', {
					orderId,
					channel: meta.channel,
					tradeType: meta.tradeType,
					wxScene: meta.wxScene || '',
					openId: openId || '',
					redirectUri: meta.redirectUri
				})
			}).then(() => {
				uni.hideLoading()
				setTimeout(() => {
					uni.redirectTo({
						url: '/package/order/orderList'
					})
				}, 800)
			}).catch(() => {
				uni.hideLoading()
			})
		}).catch(() => {
			uni.hideLoading()
			uni.showToast({
				title: '下单失败',
				icon: 'none'
			})
		})
	}
</script>

<style lang="scss">
	.typeInfo {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.typeInfo-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background-color: #ffffff;
			border-radius: 24rpx;
			padding: 30rpx;
		}

		.typeInfo-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;

			image {
				width: 18rpx;
				height: 22rpx;
				margin: 0 8rpx;
			}

			text {
				color: #666666;
				font-size: 24rpx;
				font-weight: normal;
			}
		}

		.typeInfo-box-list {
			gap: 20rpx;

			.typeInfo-box-list-i {
				width: 265rpx;
				height: 100rpx;
				border-radius: 18rpx;
				margin-top: 20rpx;
				font-size: 30rpx;
			}

			.typeInfo-box-list-active {
				background-color: #EAF3F8;
				border: 1px solid #2F6F9E;
				color: #2F6F9E;
			}

			.typeInfo-box-list-normal {
				background-color: #F5F5F5;
				border: 1px solid #F5F5F5;
				color: #666666;
			}
		}
	}

	.setUser {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.setUser-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			padding: 30rpx;
			border-radius: 24rpx;
			background-color: #ffffff;
		}

		.setUser-box-title {
			text {
				color: #333333;
				font-size: 32rpx;
				font-weight: bold;
			}

			.setUser-box-title-r {
				color: #666666;
				font-size: 26rpx;
				font-weight: 500;
			}
		}

		.setUser-box-list {
			margin-top: 20rpx;

			.setUser-box-list-i {
				padding: 26rpx 40rpx;
				background: #EAF3F8;
				border-radius: 18rpx;
				border: 1px solid #2F6F9E;
				flex-direction: column;

				.setUser-box-list-i-title {
					color: #333333;
					font-size: 30rpx;
					font-weight: 500;
				}

				.setUser-box-list-i-sex {
					color: #999999;
					font-size: 26rpx;

					text {
						margin-right: 13rpx;
					}
				}
			}
		}
	}

	.qkms {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.qkms-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			padding: 30rpx;
			background-color: #ffffff;
			border-radius: 24rpx;
		}

		.qkms-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;

		}

		.qkms-box-txt {
			margin-top: 20rpx;
			background-color: #EAF3F8;
			border-radius: 24rpx;

			::v-deep .u-textarea {
				background-color: #EAF3F8 !important;
			}

			::v-deep .u-textarea__count {
				background-color: #EAF3F8 !important;
			}
		}

		.qkms-box-tips {
			margin-top: 30rpx;
			color: #666666;
			font-size: 30rpx;
			font-weight: bold;
		}

		.qkms-box-tipss {
			color: #999999;
			font-size: 26rpx;
		}

		.qkms-box-upload {
			.qkms-box-upload-i {
				width: 135rpx;
				height: 135rpx;
				border-radius: 12rpx;
				margin-top: 20rpx;
				margin-right: 20rpx;
				position: relative;

				image {
					width: 100%;
					height: 100%;
					border-radius: 12rpx;
				}

				.qkms-box-upload-i-close {
					position: absolute;
					top: -10rpx;
					right: -10rpx;
				}
			}

			.qkms-box-upload-is {
				width: 135rpx;
				height: 135rpx;
				border-radius: 12rpx;
				border: 1px solid #999999;
				margin-top: 20rpx;
				background-color: #EAF3F8;
			}
		}
	}

	.times {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.times-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			padding: 30rpx;
			background-color: #ffffff;
			border-radius: 24rpx;
		}

		.times-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;
		}

		.times-box-times {
			width: calc(636rpx - 40rpx);
			height: 72rpx;
			background: #EAF3F8;
			border-radius: 12rpx;
			margin-top: 20rpx;
			padding: 0 20rpx;
			box-sizing: border-box;

			.times-box-times-l {
				flex: 1;
				min-width: 0;
				color: #333333;
				font-size: 30rpx;
				font-weight: bold;

				text:nth-of-type(1) {
					margin-right: 20rpx;
				}
			}
		}

		.times-box-txt {
			color: #CCCCCC;
			font-size: 26rpx;
			margin-top: 20rpx;
			gap: 8rpx;
		}

		.times-box-offline-tip {
			margin-top: 12rpx;
			font-size: 22rpx;
			color: #E6A23C;
			line-height: 1.4;
		}
	}

	.coupon {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.coupon-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			padding: 30rpx;
			background-color: #ffffff;
			border-radius: 24rpx;

		}

		.coupon-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;
		}

		.coupon-box-name {
			color: #999999;
			font-size: 26rpx;
		}
	}

	.payType {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.payType-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			padding: 30rpx;
			border-radius: 24rpx;
			background-color: #ffffff;
		}

		.payType-box-title {
			color: #333333;
			font-size: 32rpx;
			font-weight: bold;
		}

		.payType-box-list {
			margin-top: 40rpx;

			.payType-box-list-i {
				width: 100%;
			}

			.payType-box-list-i-l {
				image {
					width: 56rpx;
					height: 56rpx;
					flex-shrink: 0;
					margin-right: 20rpx;
				}

				color: #333333;
				font-size: 30rpx;
			}
		}
	}

	.bottomBtn {
		width: 100%;
		position: fixed;
		bottom: 0;
		left: 0;
		background-color: #ffffff;
		padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;

		.bottomBtn-box {
			width: 686rpx;
			// height: 80rpx;
			// border-radius: 40rpx;
			// background-color: #2F6F9E;
			// color: #ffffff;
			// font-size: 30rpx;
			// font-weight: 500;
			margin-top: 40rpx;
		}

		.bottomBtn-box-xy {
			border-bottom: 1px solid #F5F5F5;
			padding-bottom: 20rpx;

			.bottomBtn-box-xy-r {
				font-size: 24rpx;
				color: #666666;

				text {
					color: #2F6F9E;
				}
			}
		}

		.bottomBtn-box-boom {
			margin-top: 20rpx;
			margin-bottom: 40rpx;

			.bottomBtn-box-boom-l-t {
				color: #333333;
				font-size: 32rpx;
				font-weight: bold;

				text:nth-of-type(1) {
					color: #FF0000;
					font-size: 24rpx;
					font-weight: normal;
					margin-left: 10rpx;
				}

				text:nth-of-type(2) {
					color: #FF0000;
					font-size: 40rpx;
				}
			}

			.bottomBtn-box-boom-l-b {
				color: #666666;
				font-size: 26rpx;
				margin-top: 6rpx;
			}
		}

		.bottomBtn-box-boom-r {
			width: 340rpx;
			height: 88rpx;
			background: #2F6F9E;
			border-radius: 44rpx;
			font-weight: bold;
			font-size: 28rpx;
			color: #FFFFFF;
		}

		.bottomBtn-disabled {
			background: #B0C4DE !important;
		}
	}

	.forbidBanner {
		width: 100%;
		margin-top: 20rpx;

		.forbidBanner-box {
			width: calc(686rpx - 48rpx);
			padding: 20rpx 24rpx;
			background: #FFF4E5;
			color: #E6A23C;
			font-size: 26rpx;
			border-radius: 16rpx;
			line-height: 1.5;
		}
	}
</style>