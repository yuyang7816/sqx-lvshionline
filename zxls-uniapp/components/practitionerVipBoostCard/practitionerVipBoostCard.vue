<template>
	<view v-if="visible" @click="goVipPage" class="vipBoost flex align-center justify-center">
		<view class="vipBoost-box flex align-center justify-between">
			<view class="vipBoost-main">
				<view class="vipBoost-title-row flex align-center">
					<text class="vipBoost-title">{{ cardTitle }}</text>
					<text v-if="isVip" class="vipBoost-tag">生效中</text>
				</view>
				<view class="vipBoost-tips">{{ tipsText }}</view>
			</view>
			<view class="vipBoost-right flex align-center">
				<text v-if="!isVip" class="vipBoost-action">去开通</text>
				<up-icon name="arrow-right" color="#C57036" size="16"></up-icon>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		getCurrentInstance,
		onMounted
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import {
		getPractitionerStatus
	} from '@/common/practitioner.js'

	const props = defineProps({
		/** 入驻状态：0未申请 1审核中 2已通过 3已拒绝；-1 表示从本地缓存读取 */
		auditStatus: {
			type: Number,
			default: -1
		}
	})

	const VIP_PAGE = '/package/vip/vip?audience=practitioner'
	const MY_INFO_PATH = '/app/practitioner/vip/myInfo'

	const {
		proxy
	} = getCurrentInstance()
	const isVip = ref(false)

	const resolvedAuditStatus = computed(() => {
		if (props.auditStatus >= 0) {
			return props.auditStatus
		}
		return getPractitionerStatus().auditStatus ?? 0
	})

	const visible = computed(() => resolvedAuditStatus.value !== 2)

	const cardTitle = computed(() => (isVip.value ? '已开通加速审核' : '开通 VIP 加速审核'))

	const tipsText = computed(() => {
		if (isVip.value) {
			if (resolvedAuditStatus.value === 1) {
				return '您的申请已加入优先审核队列，请耐心等待'
			}
			if (resolvedAuditStatus.value === 3) {
				return '重新提交后将优先进入审核队列'
			}
			return '提交入驻后将优先进入审核队列'
		}
		return '审核优先处理；通过后还可享曝光加权与专属标识'
	})

	const loadVip = () => {
		if (!uni.getStorageSync('token') || !proxy || !proxy.$http) {
			isVip.value = false
			return
		}
		proxy.$http.getT(MY_INFO_PATH).then(res => {
			if (res.code == 0 && res.data) {
				isVip.value = !!res.data.isVip
			}
		}).catch(() => {
			isVip.value = false
		})
	}

	onMounted(() => {
		loadVip()
	})

	onShow(() => {
		loadVip()
	})

	const goVipPage = () => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/pages/public/login'
			})
			return
		}
		uni.navigateTo({
			url: VIP_PAGE
		})
	}
</script>

<style lang="scss">
	.vipBoost {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.vipBoost-box {
			width: 686rpx;
			box-sizing: border-box;
			padding: 20rpx 28rpx;
			border-radius: 16rpx;
			background: linear-gradient(90deg, #FFF3E8 0%, #FFE8D4 100%);
			box-shadow: 0 4rpx 16rpx rgba(200, 117, 62, 0.12);
		}

		.vipBoost-main {
			flex: 1;
			min-width: 0;
		}

		.vipBoost-title-row {
			margin-bottom: 8rpx;
		}

		.vipBoost-title {
			color: #C8753E;
			font-size: 28rpx;
			font-weight: bold;
		}

		.vipBoost-tag {
			margin-left: 12rpx;
			padding: 2rpx 12rpx;
			border-radius: 8rpx;
			background: rgba(200, 117, 62, 0.15);
			color: #C8753E;
			font-size: 20rpx;
			line-height: 1.4;
		}

		.vipBoost-tips {
			color: #666666;
			font-size: 24rpx;
			line-height: 1.45;
		}

		.vipBoost-right {
			flex-shrink: 0;
			margin-left: 16rpx;
		}

		.vipBoost-action {
			margin-right: 6rpx;
			color: #C8753E;
			font-size: 24rpx;
			font-weight: 500;
		}
	}
</style>
