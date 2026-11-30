/**
* 优惠券列表组件
*/
<template>
	<view class="couponItem">
		<image v-if="Number(type) === 2 || Number(type) === 3" src="/static/image/public/couponBg_.png" mode=""></image>
		<image v-else src="/static/image/public/couponBg.png" mode=""></image>
		<view v-if="Number(type)===0" class="couponItem-l flex align-center justify-center">
			<view class="couponItem-l-t">
				<text>{{ amountText }}</text>元
			</view>
			<view class="couponItem-l-b">
				{{ thresholdText }}
			</view>
		</view>
		<view v-else style="border-color: #DBDBDB;" class="couponItem-l flex align-center justify-center">
			<view style="color: #666666;" class="couponItem-l-t">
				<text>{{ amountText }}</text>元
			</view>
			<view style="color: #999999;" class="couponItem-l-b">
				{{ thresholdText }}
			</view>
		</view>
		<view class="couponItem-r">
			<view :style="{borderColor:Number(type)===2 || Number(type)===1 || Number(type)===3?'#DBDBDB':''}"
				class="couponItem-r-t flex align-center justify-between">
				<view class="couponItem-r-t-l">
					<view class="couponItem-r-t-l-name">
						{{ item.name || '' }}
						<text v-if="Number(item.vipOnly) === 1" class="vipTag">会员专属</text>
					</view>
					<view class="couponItem-r-t-l-time">
						{{ timeRangeText }}
					</view>
				</view>
				<view v-if="Number(type) === 0" class="couponItem-r-t-r">
					立即使用
				</view>
				<view v-if="Number(type) === 1" style="background-color: #FFBAAE;" class="couponItem-r-t-r">
					已使用
				</view>
				<view v-if="Number(type) === 2" style="background-color: #999999;" class="couponItem-r-t-r">
					已过期
				</view>
				<view v-if="Number(type) === 3" style="background-color: #999999;" class="couponItem-r-t-r">
					已作废
				</view>
			</view>
			<view class="couponItem-r-b flex align-center justify-between">
				{{ item.description || item.useRule || '使用说明' }}
				<image src="/static/image/public/rightYIcon.png" mode=""></image>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed
	} from 'vue';

	// 0:未使用 1:已使用 2:已过期 3:已作废
	const props = defineProps({
		type: {
			type: [String, Number],
			default: 0
		},
		item: {
			type: Object,
			default: () => ({})
		}
	});

	const amountText = computed(() => {
		const amount = props.item.amount;
		if (amount == null || amount === '') return '0';
		const num = Number(amount);
		return Number.isInteger(num) ? String(num) : num.toFixed(2);
	});

	const thresholdText = computed(() => {
		const threshold = props.item.thresholdAmount;
		if (threshold == null || Number(threshold) === 0) return '无门槛';
		return `满${Number(threshold)}元可用`;
	});

	const formatDateDot = (time) => {
		if (!time) return '';
		const str = String(time);
		return str.length >= 10 ? str.slice(0, 10).replace(/-/g, '.') : str;
	};

	const timeRangeText = computed(() => {
		const start = formatDateDot(props.item.startTime);
		const end = formatDateDot(props.item.endTime);
		if (start && end) return `${start}-${end}`;
		return start || end || '';
	});
</script>

<style lang="scss">
	.couponItem {
		width: 100%;
		margin-bottom: 20rpx;
		position: relative;

		image {
			width: 100%;
			height: 150rpx;
		}

		.couponItem-l {
			width: 150rpx;
			height: 125rpx;
			position: absolute;
			left: 0;
			top: 12.5rpx;
			border-right: 1px dashed #CF8175;
			flex-direction: column;
		}

		.couponItem-l-t {
			color: #FF4A2D;
			font-size: 28rpx;

			text {
				font-size: 60rpx;
				font-weight: bold;
			}
		}

		.couponItem-l-b {
			color: #FF4A2D;
			font-size: 24rpx;
		}

		.couponItem-r {
			position: absolute;
			width: calc(100% - 150rpx);
			height: 150rpx;
			top: 0;
			right: 0;

			.couponItem-r-t {
				width: calc(100% - 30rpx);
				height: 100rpx;
				border-bottom: 1px dashed #CF8175;
				margin-left: 20rpx;
			}

			.couponItem-r-b {
				width: calc(100% - 30rpx);
				height: calc(100% - 100rpx);
				margin-left: 20rpx;
				color: #CCCCCC;
				font-size: 24rpx;

				image {
					width: 30rpx;
					height: 30rpx;
				}
			}

			.couponItem-r-t-l-name {
				color: #666666;
				font-size: 26rpx;

				.vipTag {
					margin-left: 10rpx;
					padding: 2rpx 10rpx;
					border-radius: 6rpx;
					background: #FFF3E8;
					color: #E68A2E;
					font-size: 20rpx;
				}
			}

			.couponItem-r-t-l-time {
				color: #B3B3B3;
				font-size: 22rpx;
			}

			.couponItem-r-t-r {
				background: #FD664B;
				border-radius: 30rpx;
				padding: 10rpx 20rpx;
				color: #FFFFFF;
				font-size: 26rpx;
				font-weight: 500;
			}
		}
	}
</style>
