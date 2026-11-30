<template>
	<view class="listItem">
		<view class="listItem-box">
			<view class="listItem-box-info">
				<view class="listItem-box-info-l">
					<vipAvatar :show="!!item.isVip || !!item.practitionerIsVip" audience="practitioner" size="140rpx"
						placement="tr">
						<image class="vip-avatar-img" :src="item.avatar?item.avatar:'/static/logo.png'" mode="aspectFill"></image>
					</vipAvatar>
					<view v-if="item.online === 1" class="listItem-box-info-l-status">
						<view class="listItem-box-info-l-statuss"></view>
						在线
					</view>
					<view v-else style="background-color: #cccccc;" class="listItem-box-info-l-status">
						<view class="listItem-box-info-l-statuss"></view>
						离线
					</view>
				</view>
				<view class="listItem-box-info-r">
					<view class="listItem-box-info-r-t">
						<view class="listItem-box-info-r-tl flex align-center">
							<text class="name">{{item.name?item.name:'匿名'}}</text>
							<text v-if="item.isVip || item.practitionerIsVip" class="vipTag">会员</text>
							<up-line length="22rpx" margin="0 10rpx" color="#DFE6E1" direction="col"></up-line>
							<text v-if="item.licenseYear || item.workYears" class="years">从业{{item.licenseYear || item.workYears}}年</text>
						</view>
						<view class="listItem-box-info-r-tr served-stat">
							<image class="served-stat-icon" src="/static/image/index/servedIcon.png" mode="aspectFit"></image>
							<text class="served-stat-num">{{ servedCount }}</text>
							<text class="served-stat-unit">人</text>
						</view>
					</view>
					<view v-if="item.professionalTitle" class="listItem-box-info-r-c">
						{{item.professionalTitle}}
					</view>
					<view v-if="troubleTags.length"
						class="listItem-box-info-r-l flex align-center flex-wrap">
						<view class="listItem-box-info-r-l-i" v-for="(ite,ind) in troubleTags" :key="ind">
							{{ite.troubleName || ite.name}}
						</view>
					</view>
				</view>
			</view>
			<view class="listItem-box-bottom flex align-center justify-between">
				<view class="listItem-box-bottom-l">
					<text class="price-yen">¥</text>
					<text class="price-num">{{ displayPrice }}</text>
					<text class="price-suffix">起</text>
				</view>
				<view class="listItem-box-bottom-r flex align-center justify-center">
					立即咨询
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed
	} from 'vue'
	import vipAvatar from '@/components/vipAvatar/vipAvatar'
	const props = defineProps({
		item: {
			type: Object,
			default: () => ({})
		},
	})
	const troubleTags = computed(() => {
		const raw = props.item.practitionerTroubles || props.item.troubles || []
		return Array.isArray(raw) ? raw.slice(0, 3) : []
	})
	/** 服务人数：优先 served，兼容旧字段 */
	const servedCount = computed(() => {
		const d = props.item || {}
		const n = d.served ?? d.serviceCount
		if (n !== undefined && n !== null && n !== '') return Number(n) || 0
		return Number(d.followCount) || 0
	})
	/** 起步价：图文价 / 电话价取较小值（后端 minPrice / price） */
	const displayPrice = computed(() => {
		const raw = props.item.price ?? props.item.minPrice ?? 0
		const n = Number(raw)
		if (!Number.isFinite(n)) return 0
		return Number.isInteger(n) ? n : Number(n.toFixed(2))
	})
</script>

<style lang="scss" scoped>
	.listItem {
		width: 100%;
		height: auto;
		display: flex;
		align-items: center;
		justify-content: center;

		.listItem-box {
			width: calc(686rpx - 60rpx);
			height: 100%;
			background: #FFFFFF;
			border: 1px solid #E3EAF5;
			border-radius: 16rpx;
			box-shadow: 0 10rpx 28rpx rgba(41, 76, 128, 0.08);
			margin-bottom: 20rpx;
			padding: 30rpx;
		}

		.listItem-box-info {
			display: flex;
			justify-content: space-between;
		}

		.listItem-box-info-l {
			width: 140rpx;
			height: 140rpx;
			position: relative;
			flex-shrink: 0;
			background: #EAF3F8;
			border-radius: 50%;

			.vip-avatar {
				width: 140rpx;
				height: 140rpx;
			}

			.vip-avatar-img {
				width: 140rpx;
				height: 140rpx;
				border-radius: 50%;
				background: #EAF3F8;
			}

			.listItem-box-info-l-status {
				width: 80rpx;
				height: 40rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				position: absolute;
				bottom: 0;
				left: 50%;
				transform: translate(-50%, 0);
				background-color: #2F6F9E;
				color: #ffffff;
				border-radius: 6rpx;
				font-size: 24rpx;
			}

			.listItem-box-info-l-statuss {
				width: 10rpx;
				height: 10rpx;
				border-radius: 50%;
				background-color: #ffffff;
				margin-right: 4rpx;
			}
		}

		.listItem-box-info-r {
			width: calc(100% - 160rpx);
			min-width: 0;

			.listItem-box-info-r-t {
				display: flex;
				justify-content: space-between;
				align-items: flex-start;
			}

			.listItem-box-info-r-tl {
				min-width: 0;
				flex: 1;
				padding-right: 12rpx;

				.name {
					color: #333333;
					font-size: 32rpx;
					font-weight: bold;
					max-width: 220rpx;
					overflow: hidden;
					text-overflow: ellipsis;
					white-space: nowrap;
				}

				.vipTag {
					flex-shrink: 0;
					margin-left: 10rpx;
					padding: 2rpx 10rpx;
					border-radius: 8rpx;
					font-size: 18rpx;
					font-weight: 600;
					line-height: 1.4;
					color: #F3D2B6;
					background: linear-gradient(90deg, #3A3D45 0%, #2A2C31 100%);
				}

				.years {
					color: #333333;
					font-size: 24rpx;
					font-weight: 600;
					flex-shrink: 0;
				}
			}

			.listItem-box-info-r-tr.served-stat {
				flex-shrink: 0;
				display: inline-flex;
				align-items: center;
				padding: 6rpx 14rpx 6rpx 12rpx;
				background: #F5F7FA;
				border-radius: 999rpx;
				line-height: 1;
			}

			.served-stat-icon {
				width: 32rpx;
				height: 32rpx;
				margin-right: 6rpx;
				flex-shrink: 0;
			}

			.served-stat-num {
				color: #5C6370;
				font-size: 24rpx;
				font-weight: 600;
				font-variant-numeric: tabular-nums;
			}

			.served-stat-unit {
				margin-left: 2rpx;
				color: #8C93A3;
				font-size: 20rpx;
				font-weight: 400;
			}
		}

		.listItem-box-info-r-c {
			color: #666666;
			font-size: 26rpx;
			margin-top: 10rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			display: -webkit-box;
			-webkit-line-clamp: 1;
			-webkit-box-orient: vertical;
			line-height: 1.4;
			word-break: break-all;
			white-space: normal;
		}

		.listItem-box-info-r-l {
			.listItem-box-info-r-l-i {
				background-color: #EAF3F8;
				padding: 10rpx;
				border-radius: 8rpx;
				color: #2F6F9E;
				font-size: 24rpx;
				margin-right: 10rpx;
				margin-top: 10rpx;
				max-width: 180rpx;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
			}
		}

		.listItem-box-bottom {
			margin-top: 32rpx;

			.listItem-box-bottom-l {
				display: flex;
				align-items: baseline;

				.price-yen {
					color: #FF0000;
					font-size: 24rpx;
					line-height: 1;
				}

				.price-num {
					color: #FF0000;
					font-size: 38rpx;
					font-weight: bold;
					line-height: 1;
				}

				.price-suffix {
					color: #999999;
					font-size: 24rpx;
					line-height: 1;
					margin-left: 2rpx;
				}
			}

			.listItem-box-bottom-r {
				width: 172rpx;
				height: 64rpx;
				background: #2F6F9E;
				border-radius: 32rpx;
				color: #FFFFFF;
				font-size: 26rpx;
				font-weight: 500;
			}
		}
	}
</style>
