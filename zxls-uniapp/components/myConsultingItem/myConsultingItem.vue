<template>
	<view class="consult-card" @click="goChat">
		<view class="consult-card-head">
			<view class="consult-person">
				<image class="consult-avatar" :src="item.practitionerAvatar || '/static/logo.png'" mode="aspectFill"></image>
				<view class="consult-person-copy">
					<view class="consult-name-line">
						<text class="consult-name">{{ item.practitionerName || '匿名' }}</text>
						<text class="consult-type">{{ item.consultTypeText || '咨询服务' }}</text>
					</view>
					<view class="consult-meta">
						<text>{{ formatDate(item.createTime) }}</text>
						<view class="consult-meta-dot"></view>
						<text class="consult-status">{{ item.orderStatusText || '进行中' }}</text>
					</view>
				</view>
			</view>
			<view v-if="item.buttons && item.buttons.includes('evaluate')" class="evaluate-btn" @click.stop="goEvaluate">
				<text>去评价</text>
				<up-icon name="arrow-right" color="#2F6F9E" size="12"></up-icon>
			</view>
		</view>
		<view class="consult-description">{{ item.description || '暂无咨询内容' }}</view>
	</view>
</template>

<script setup>
	const props = defineProps({
		item: {
			type: Object,
			default: () => ({})
		},
	});
	const emit = defineEmits(['refresh']);

	const formatDate = (time) => {
		if (!time) return '';
		const str = String(time);
		return str.length >= 10 ? str.slice(0, 10) : str;
	};

	const goChat = () => {
		const {
			orderId,
			sessionId
		} = props.item;
		if (!orderId && !sessionId) {
			uni.showToast({
				title: '会话信息不完整',
				icon: 'none'
			});
			return;
		}
		uni.navigateTo({
			url: `/pages/msg/msgInfo?orderId=${orderId || ''}&sessionId=${sessionId || ''}`
		});
	};

	const goEvaluate = () => {
		uni.navigateTo({
			url: `/package/evaluate/evaluate?orderId=${props.item.orderId || ''}`
		});
	};
</script>

<style lang="scss" scoped>
	.consult-card {
		padding: 22rpx 24rpx;
		border: 1rpx solid #E3ECF8;
		border-radius: 16rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 20rpx rgba(39, 83, 145, 0.04);
	}

	.consult-card-head {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
	}

	.consult-person {
		display: flex;
		align-items: center;
		min-width: 0;
		flex: 1;
	}

	.consult-avatar {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
		background: #EFF5FC;
		flex-shrink: 0;
	}

	.consult-person-copy {
		min-width: 0;
		flex: 1;
		margin-left: 18rpx;
	}

	.consult-name-line {
		display: flex;
		align-items: center;
		min-width: 0;
	}

	.consult-name {
		max-width: 190rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #172033;
		font-size: 28rpx;
		font-weight: 700;
		line-height: 1.3;
	}

	.consult-type {
		margin-left: 12rpx;
		padding: 6rpx 10rpx;
		border-radius: 6rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 21rpx;
		line-height: 1;
		white-space: nowrap;
	}

	.consult-meta {
		display: flex;
		align-items: center;
		margin-top: 10rpx;
		color: #8A97A9;
		font-size: 22rpx;
		line-height: 1;
	}

	.consult-meta-dot {
		width: 6rpx;
		height: 6rpx;
		margin: 0 10rpx;
		border-radius: 50%;
		background: #C6D3E3;
	}

	.consult-status {
		color: #5B7EA8;
	}

	.evaluate-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		min-width: 100rpx;
		height: 48rpx;
		margin-left: 12rpx;
		padding: 0 12rpx;
		border: 1rpx solid #2F6F9E;
		border-radius: 24rpx;
		box-sizing: border-box;
		color: #2F6F9E;
		font-size: 22rpx;
		white-space: nowrap;
	}

	.evaluate-btn text {
		white-space: nowrap;
	}

	.consult-description {
		margin: 18rpx 0 0 106rpx;
		overflow: hidden;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		color: #35445B;
		font-size: 25rpx;
		line-height: 1.65;
	}
</style>
