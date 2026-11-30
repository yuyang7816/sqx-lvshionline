<template>
	<view class="vip-avatar" :style="wrapStyle">
		<slot></slot>
		<view v-if="show" class="vip-avatar-badge" :class="[badgeClass, placementClass]" :style="badgeStyle">
			<image v-if="vipBadgeIcon" class="vip-avatar-icon" :src="vipBadgeIcon" mode="aspectFit"></image>
			<text v-else class="vip-avatar-text">会</text>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		onMounted
	} from 'vue'
	import {
		vipBadgeIcon,
		ensureVipAssets
	} from '@/common/vipAssets.js'

	const props = defineProps({
		/** 是否展示会员角标 */
		show: {
			type: Boolean,
			default: false
		},
		/** user | practitioner */
		audience: {
			type: String,
			default: 'user'
		},
		/** 头像边长，如 78rpx / 96rpx */
		size: {
			type: String,
			default: '78rpx'
		},
		/** br 右下 / tr 右上 */
		placement: {
			type: String,
			default: 'br'
		}
	})

	const {
		proxy
	} = getCurrentInstance() || {}

	onMounted(() => {
		if (proxy && proxy.$http) ensureVipAssets(proxy.$http)
	})

	const wrapStyle = computed(() => ({
		width: props.size,
		height: props.size
	}))

	const badgeClass = computed(() =>
		props.audience === 'practitioner' ? 'vip-avatar-badge-pro' : 'vip-avatar-badge-user'
	)

	const placementClass = computed(() =>
		props.placement === 'tr' ? 'vip-avatar-badge-tr' : 'vip-avatar-badge-br'
	)

	const badgeStyle = computed(() => {
		const n = parseFloat(props.size)
		const badge = Math.max(Math.round(n * 0.42), 22)
		return {
			width: badge + 'rpx',
			height: badge + 'rpx'
		}
	})
</script>

<style lang="scss" scoped>
	.vip-avatar {
		position: relative;
		display: inline-flex;
		flex-shrink: 0;
	}

	.vip-avatar-badge {
		position: absolute;
		z-index: 2;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 50%;
		overflow: hidden;
	}

	.vip-avatar-badge-br {
		right: -4rpx;
		bottom: -2rpx;
	}

	.vip-avatar-badge-tr {
		right: -4rpx;
		top: -2rpx;
	}

	.vip-avatar-badge-user {
		background: transparent;
	}

	.vip-avatar-badge-pro {
		background: linear-gradient(135deg, #3D2A1A 0%, #1A120C 100%);
		border: 2rpx solid #F0C28A;
	}

	.vip-avatar-icon {
		width: 100%;
		height: 100%;
	}

	.vip-avatar-text {
		color: #F0C28A;
		font-size: 18rpx;
		font-weight: 700;
		line-height: 1;
	}
</style>
