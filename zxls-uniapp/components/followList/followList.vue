<template>
	<view class="follow-card">
		<view class="follow-main">
			<view class="follow-avatar-wrap">
				<image class="follow-avatar" :src="item.practitionerAvatar ? item.practitionerAvatar : '/static/logo.png'" mode="aspectFill"></image>
			</view>
			<view class="follow-content">
				<view class="follow-name-row">
					<text class="follow-name">{{ item.practitionerName ? item.practitionerName : '匿名' }}</text>
					<text v-if="item.workYears || item.licenseYear" class="follow-years">从业{{ item.workYears || item.licenseYear }}年</text>
				</view>
				<text class="follow-title">{{ item.professionalTitle || '律师' }}</text>
				<view class="follow-meta">
					<view class="follow-rating flex align-center">
						<up-icon name="star-fill" color="#2F6F9E" size="14"></up-icon>
						<text>{{ scoreText }}分</text>
					</view>
					<view class="follow-served flex align-center">
						<image src="/static/image/index/servedIcon.png" mode="aspectFit"></image>
						<text>{{ servedCount }}人服务</text>
					</view>
				</view>
			</view>
		</view>
		<view class="follow-tags">
			<view class="follow-tag" v-for="(ite,ind) in (item.troubles || item.troubleNames || [])" :key="ind">
				{{ ite.troubleName || ite.name || ite }}
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed
	} from 'vue'
	const props = defineProps({
		item: {
			type: Object,
			default: () => ({})
		},
	})
	const servedCount = computed(() => {
		const d = props.item || {}
		const n = d.served ?? d.serviceCount
		if (n !== undefined && n !== null && n !== '') {
			return Number(n) || 0
		}
		return Number(d.followCount) || 0
	})
	const scoreText = computed(() => {
		const raw = props.item?.finalScore ?? props.item?.score
		const n = Number(raw)
		if (!Number.isFinite(n) || n <= 0) return '5.0'
		return n.toFixed(1)
	})
</script>

<style lang="scss" scoped>
	.follow-card {
		padding: 24rpx;
		border: 1rpx solid #E3ECF8;
		border-radius: 16rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 22rpx rgba(39, 83, 145, 0.05);
	}

	.follow-main {
		display: flex;
		align-items: flex-start;
	}

	.follow-avatar-wrap {
		width: 112rpx;
		height: 112rpx;
		padding: 4rpx;
		border: 2rpx solid #D7E8FF;
		border-radius: 50%;
		box-sizing: border-box;
		flex-shrink: 0;
	}

	.follow-avatar {
		width: 100%;
		height: 100%;
		border-radius: 50%;
	}

	.follow-content {
		min-width: 0;
		flex: 1;
		margin-left: 20rpx;
	}

	.follow-name-row {
		display: flex;
		align-items: center;
		min-width: 0;
	}

	.follow-name {
		max-width: 240rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #172033;
		font-size: 32rpx;
		font-weight: 700;
		line-height: 1.25;
	}

	.follow-years {
		margin-left: 12rpx;
		padding: 5rpx 10rpx;
		border-radius: 6rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 20rpx;
		line-height: 1;
		white-space: nowrap;
	}

	.follow-title {
		display: block;
		margin-top: 10rpx;
		white-space: normal;
		word-break: break-all;
		color: #6D7D94;
		font-size: 24rpx;
		line-height: 1.4;
	}

	.follow-meta {
		display: flex;
		align-items: center;
		margin-top: 14rpx;
	}

	.follow-rating,
	.follow-served {
		color: #52647D;
		font-size: 22rpx;
		line-height: 1;
	}

	.follow-rating text {
		margin-left: 4rpx;
		color: #2F6F9E;
		font-weight: 600;
	}

	.follow-served {
		margin-left: 20rpx;
		padding-left: 20rpx;
		border-left: 1rpx solid #DDE7F3;
	}

	.follow-served image {
		width: 26rpx;
		height: 26rpx;
		margin-right: 6rpx;
	}

	.follow-tags {
		display: flex;
		flex-wrap: wrap;
		margin: 20rpx 0 0 132rpx;
	}

	.follow-tag {
		margin: 0 10rpx 10rpx 0;
		padding: 8rpx 12rpx;
		border: 1rpx solid #D9E9FF;
		border-radius: 8rpx;
		background: #F2F7FF;
		color: #2F6F9E;
		font-size: 22rpx;
		line-height: 1.2;
		white-space: nowrap;
	}
</style>
