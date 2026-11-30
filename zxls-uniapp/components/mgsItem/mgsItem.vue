<template>
	<view class="listItem" @click="goChat">
		<view class="listItem-box">
			<view class="listItem-box-info">
				<view class="listItem-box-info-l">
					<image :src="avatarSrc" mode="aspectFill" @error="onAvatarError"></image>
					<view v-if="item.unreadCount > 0" class="listItem-box-info-l-badge">
						{{ item.unreadCount > 99 ? '99+' : item.unreadCount }}
					</view>
				</view>
				<view class="listItem-box-info-r">
					<view class="sessionHeader flex align-center justify-between">
						<view class="sessionIdentity flex align-center">
							<text class="sessionName">{{ item.peerName || '匿名' }}</text>
							<text v-if="item.consultTypeText" class="sessionType">{{ item.consultTypeText }}</text>
						</view>
						<text class="sessionTime">{{ formatTime(item.lastTime) }}</text>
					</view>
					<text class="sessionPreview">{{ item.lastContent || '暂无消息' }}</text>
					<view class="sessionMeta flex align-center">
						<text>{{ formatDate(item.lastTime) }}</text>
						<text v-if="item.troubleName" class="sessionTrouble">{{ item.troubleName }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		watch
	} from 'vue'
	const props = defineProps({
		item: {
			type: Object,
			default: () => ({})
		},
	})

	const avatarSrc = ref('/static/logo.png')
	watch(() => props.item && props.item.peerAvatar, (v) => {
		avatarSrc.value = v || '/static/logo.png'
	}, {
		immediate: true
	})
	const onAvatarError = () => {
		avatarSrc.value = '/static/logo.png'
	}

	const formatTime = (time) => {
		if (!time) return '';
		const str = String(time);
		if (str.length >= 16) return str.slice(11, 16);
		return str;
	};

	const formatDate = (time) => {
		if (!time) return '';
		const str = String(time);
		if (str.length >= 10) return str.slice(0, 10);
		return str;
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
		})
	}
</script>

<style lang="scss" scoped>
	.listItem {
		width: 100%;
		height: auto;

		.listItem-box {
			width: 100%;
			height: 100%;
			box-sizing: border-box;
			background: #FFFFFF;
			border: 1px solid #D4E6F0;
			border-radius: 24rpx;
			box-shadow: 0 6rpx 18rpx rgba(40, 76, 128, .04);
			padding: 24rpx;
		}

		.listItem-box-info {
			display: flex;
			justify-content: space-between;
			align-items: center;
		}

		.listItem-box-info-l {
			width: 84rpx;
			height: 84rpx;
			position: relative;
			flex-shrink: 0;

			image {
				width: 84rpx;
				height: 84rpx;
				border-radius: 50%;
				background: #EAF3F8;
			}

			.listItem-box-info-l-badge {
				position: absolute;
				top: -6rpx;
				right: -6rpx;
				min-width: 32rpx;
				height: 32rpx;
				padding: 0 8rpx;
				background-color: #FF0000;
				border-radius: 16rpx;
				color: #ffffff;
				font-size: 20rpx;
				line-height: 32rpx;
				text-align: center;
			}
		}

		.listItem-box-info-r {
			width: calc(100% - 106rpx);
			min-width: 0;
		}

		.sessionHeader {
			min-width: 0;
		}

		.sessionIdentity {
			min-width: 0;
			flex: 1;
		}

		.sessionName {
			max-width: 210rpx;
			overflow: hidden;
			white-space: nowrap;
			text-overflow: ellipsis;
			color: #1E2C43;
			font-size: 28rpx;
			font-weight: 700;
		}

		.sessionType {
			max-width: 116rpx;
			margin-left: 10rpx;
			padding: 3rpx 8rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
			border-radius: 5rpx;
			background: #EAF3F8;
			color: #2F6F9E;
			font-size: 20rpx;
		}

		.sessionTime {
			flex-shrink: 0;
			margin-left: 12rpx;
			color: #98A3B5;
			font-size: 22rpx;
		}

		.sessionPreview {
			display: block;
			margin-top: 8rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
			color: #5E6B7F;
			font-size: 25rpx;
		}

		.sessionMeta {
			margin-top: 8rpx;
			color: #98A3B5;
			font-size: 21rpx;
		}

		.sessionTrouble {
			max-width: 190rpx;
			margin-left: 12rpx;
			padding-left: 12rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
			border-left: 1px solid #D9E1EC;
		}
	}
</style>
