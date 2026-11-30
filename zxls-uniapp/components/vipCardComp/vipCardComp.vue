<template>
	<view @click="goVipPage" class="vipCard flex align-center justify-center" v-if="!hideCard">
		<view class="vipCard-box flex align-center justify-between">
			<view class="vipCard-box-main">
				<text class="vipCard-box-title">{{ cardTitle }}</text>
				<view class="vipCard-box-tips">
					<template v-if="isVip && rightsBrief">
						{{ rightsBrief }}
					</template>
					<template v-else>
						{{ emptyTips }}
					</template>
				</view>
			</view>
			<view class="vipCard-box-right">
				<up-icon name="arrow-right" color="#C57036" size="16"></up-icon>
			</view>
		</view>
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

	const props = defineProps({
		/** user | practitioner */
		audience: {
			type: String,
			default: 'user'
		}
	})

	const {
		proxy
	} = getCurrentInstance()
	const isVip = ref(false)
	const rightsBrief = ref('')
	const hideCard = ref(false)

	const isPractitioner = computed(() => props.audience === 'practitioner')

	const cardTitle = computed(() => {
		if (isPractitioner.value) {
			return isVip.value ? 'VIP会员' : '开通VIP会员'
		}
		return isVip.value ? '会员权益' : '开通会员'
	})

	const emptyTips = computed(() => {
		return isPractitioner.value
			? '让患者第一时间找到你'
			: '开通会员享更多咨询权益'
	})

	const myInfoPath = computed(() => {
		return isPractitioner.value ? '/app/practitioner/vip/myInfo' : '/app/vip/myInfo'
	})

	const vipPageUrl = computed(() => {
		return isPractitioner.value
			? '/package/vip/vip?audience=practitioner'
			: '/package/vip/vip'
	})

	const loadVip = () => {
		if (!uni.getStorageSync('token')) {
			isVip.value = false
			rightsBrief.value = ''
			return
		}
		proxy.$http.getT(myInfoPath.value).then(res => {
			if (res.code == 0 && res.data) {
				isVip.value = !!res.data.isVip
				rightsBrief.value = res.data.rightsBrief || ''
			}
		}).catch(() => {})
	}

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
			url: vipPageUrl.value
		})
	}
</script>

<style lang="scss">
	.vipCard {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.vipCard-box {
			width: 686rpx;
			min-height: 80rpx;
			box-sizing: border-box;
			padding: 16rpx 34rpx 16rpx 28rpx;
			border-radius: 16rpx;
			overflow: hidden;
			background: linear-gradient(90deg, #FFF3E8 0%, #FFE8D4 100%);
			box-shadow: 0 4rpx 16rpx rgba(200, 117, 62, 0.12);
		}

		.vipCard-box-main {
			flex: 1;
			min-width: 0;
			display: flex;
			align-items: center;
		}

		.vipCard-box-title {
			flex-shrink: 0;
			color: #C8753E;
			font-size: 24rpx;
			font-weight: bold;
			margin-right: 16rpx;
		}

		.vipCard-box-tips {
			flex: 1;
			min-width: 0;
			color: #333333;
			font-size: 26rpx;
			font-weight: 500;
			overflow: hidden;
			white-space: nowrap;
			text-overflow: ellipsis;
		}

		.vipCard-box-right {
			flex-shrink: 0;
			margin-left: 12rpx;
		}
	}
</style>
