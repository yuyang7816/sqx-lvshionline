<template>
	<view class="evaluateItem flex align-center justify-center">
		<view class="evaluateItem-box" :style="{width:'calc('+(width)+' - 60rpx)'}">
			<view class="evaluateItem-box-info flex align-center justify-between">
				<view class="evaluateItem-box-info-user flex align-center">
					<vipAvatar :show="!!item.isVip" audience="user" size="70rpx">
						<image class="vip-avatar-img evaluateItem-box-info-avatar"
							:src="item.userAvatar?item.userAvatar:'/static/logo.png'" mode="aspectFill"></image>
					</vipAvatar>
					<view class="evaluateItem-box-info-r">
						<view class="evaluateItem-box-info-r-t flex align-center">
							{{item.userName?item.userName:'匿名用户'}}
							<image v-if="item.isVip && vipBadgeIcon" :src="vipBadgeIcon" mode=""></image>
						</view>
					</view>
				</view>
				<view class="evaluateItem-box-rate flex align-center">
					<up-rate readonly inactiveIcon="star-fill" activeColor="#2F6F9E" inactiveColor="#E2E2E2"
						:count="count" v-model="item.star"></up-rate>
				</view>
			</view>
			<view class="evaluateItem-box-contont">
				{{ item.content || '暂无评价内容' }}
			</view>
			<view class="evaluateItem-box-time flex align-center justify-between">
				<view class="evaluateItem-box-time-i evaluateType flex align-center">
					<up-icon name="chat" color="#2F6F9E" size="13"></up-icon>
					<text>{{ item.practitionerId == 0 ? '图文咨询' : '电话咨询' }}</text>
				</view>
				<view class="evaluateItem-box-time-i evaluateTime flex align-center">
					<up-icon name="clock" color="#8A97A9" size="13"></up-icon>
					<text>{{ item.createTime || '' }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance,
		onMounted
	} from 'vue';
	import vipAvatar from '@/components/vipAvatar/vipAvatar'
	import {
		vipBadgeIcon,
		ensureVipAssets
	} from '@/common/vipAssets.js'

	const { proxy } = getCurrentInstance()
	onMounted(() => { ensureVipAssets(proxy.$http) })

	defineProps({
		item: {
			type: Object,
			default: () => ({})
		},
		width: {
			type: String,
			default: '686rpx'
		}
	});
	const count = ref(5);
</script>

<style lang="scss" scoped>
	.evaluateItem {
		width: 100%;
		height: auto;
		border-bottom: none;

		.evaluateItem-box {
			height: 100%;
			padding: 24rpx;
			border: 1rpx solid #EAF3F8;
			border-radius: 16rpx;
			background-color: #FFFFFF;
			box-shadow: 0 8rpx 20rpx rgba(39, 83, 145, 0.04);
			box-sizing: border-box;
		}

		.evaluateItem-box-info {
			.evaluateItem-box-info-user {
				min-width: 0;
				flex: 1;
			}

			.evaluateItem-box-info-avatar {
				width: 70rpx;
				height: 70rpx;
				border-radius: 50%;
			}

			.evaluateItem-box-info-r {
				min-width: 0;
				margin-left: 16rpx;

				.evaluateItem-box-info-r-t {
					color: #172033;
					font-size: 28rpx;
					font-weight: 600;
					padding-left: 0;

					image {
						width: 80rpx;
						height: 30rpx;
						margin-left: 16rpx;
					}
				}
			}

			.evaluateItem-box-rate {
				flex-shrink: 0;
				margin-left: 16rpx;
			}
		}

		.evaluateItem-box-contont {
			margin-top: 20rpx;
			padding: 16rpx 18rpx;
			border-left: 4rpx solid #CFE2FF;
			border-radius: 0 8rpx 8rpx 0;
			background: #EAF3F8;
			color: #35445B;
			font-size: 26rpx;
			font-weight: 400;
			line-height: 1.65;
		}

		.evaluateItem-box-time {
			margin-top: 20rpx;

			.evaluateItem-box-time-i {
				color: #8A97A9;
				font-size: 22rpx;
				font-weight: 400;

				text {
					margin-left: 6rpx;
				}
			}

			.evaluateType {
				color: #2F6F9E;
			}
		}
	}
</style>
