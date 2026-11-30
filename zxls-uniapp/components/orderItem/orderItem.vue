<template>
	<view class="orderItem" @tap="goDetail">
		<view class="orderItem-info flex align-center justify-between">
			<view class="orderItem-info-l flex align-center">
				<image :src="item.practitionerAvatar || '/static/logo.png'" mode="aspectFill"></image>
				<view class="practitionerInfo">
					<text class="practitionerName">{{ item.practitionerName || '匿名律师' }}</text>
					<text v-if="item.orderNo" class="orderNo">订单号 {{ item.orderNo }}</text>
				</view>
			</view>
			<view :class="['orderItem-info-r', orderStatusClass]">
				{{ item.orderStatusText || '' }}
			</view>
		</view>
		<view class="orderItem-list">
			<view class="descriptionBlock">
				<view class="descriptionLabel">咨询描述</view>
				<view class="descriptionText">{{ item.description || '暂未填写咨询描述' }}</view>
			</view>
			<view class="orderMeta">
				<view class="metaItem">
					<text class="metaLabel">委托人</text>
					<text class="metaValue">{{ patientInfoText || '未填写' }}</text>
				</view>
				<view class="metaItem">
					<text class="metaLabel">咨询形式</text>
					<text class="metaValue">{{ item.consultTypeText || '未设置' }}</text>
				</view>
			</view>
			<view class="orderSummary flex align-end justify-between">
				<view class="orderTime">
					<text>下单时间</text>
					<text>{{ formatTime(item.createTime) || '-' }}</text>
				</view>
				<view class="orderAmount">
					<text>订单费用</text>
					<view><text class="amountSymbol">¥</text>{{ payAmountText }}</view>
				</view>
			</view>
		</view>
		<view v-if="item.buttons && item.buttons.length" class="orderItem-btn flex align-center justify-end">
			<view v-for="(btn, idx) in item.buttons" :key="idx"
				:class="['orderItem-btn-i', btn === 'pay' ? 'orderItem-btn-i2' : 'orderItem-btn-i1']"
				@click.stop="onButtonClick(btn)">
				{{ buttonText(btn) }}
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance
	} from 'vue';

	const {
		proxy
	} = getCurrentInstance();

	const props = defineProps({
		item: {
			type: Object,
			default: () => ({})
		}
	});
	const emit = defineEmits(['refresh']);

	const goDetail = () => {
		const oid = props.item && props.item.orderId
		if (!oid) {
			uni.showToast({
				title: '订单信息不完整',
				icon: 'none'
			})
			return
		}
		uni.navigateTo({
			url: `/package/order/orderDetail?orderId=${oid}`
		})
	}

	const sexText = (sex) => {
		if (sex === 1) return '男';
		if (sex === 2) return '女';
		return '';
	};

	const patientInfoText = computed(() => {
		const parts = [];
		if (props.item.patientName) parts.push(props.item.patientName);
		if (props.item.patientAge != null) parts.push(`${props.item.patientAge}岁`);
		const sex = sexText(props.item.patientSex);
		if (sex) parts.push(sex);
		return parts.join(' ');
	});

	const payAmountText = computed(() => {
		const amount = props.item.payAmount;
		if (amount == null || amount === '') return '0';
		return Number(amount).toFixed(2);
	});

	const orderStatusClass = computed(() => {
		const status = String(props.item.orderStatusText || '')
		if (status.includes('取消') || status.includes('退款') || status.includes('关闭')) return 'status-muted'
		if (status.includes('付款')) return 'status-warning'
		if (status.includes('完成') || status.includes('评价')) return 'status-success'
		return 'status-primary'
	})

	const formatTime = (time) => {
		if (!time) return '';
		const str = String(time);
		return str.length >= 16 ? str.slice(0, 16) : str;
	};

	const buttonText = (code) => {
		const map = {
			pay: '立即支付',
			cancel: '取消订单',
			refund: '申请退款',
			finish: '结束咨询',
			evaluate: '去评价',
			call: '拨打电话'
		};
		return map[code] || code;
	};

	const onButtonClick = (code) => {
		const {
			orderId,
			sessionId
		} = props.item;
		if (code === 'cancel') {
			uni.showModal({
				title: '提示',
				content: '确定取消该订单吗？',
				success: (res) => {
					if (res.confirm) {
						proxy.$http.postJson('/app/indent/cancel', {
							orderId
						}).then(r => {
							if (r.code == 0) {
								uni.showToast({
									title: '已取消',
									icon: 'success'
								});
								emit('refresh');
							} else {
								uni.showToast({
									title: r.msg || '取消失败',
									icon: 'none'
								});
							}
						}).catch(() => {
							uni.showToast({
								title: '取消失败',
								icon: 'none'
							});
						});
					}
				}
			});
		} else if (code === 'pay') {
			uni.navigateTo({
				url: `/package/order/orderPay?orderId=${orderId || ''}`
			});
		} else if (code === 'evaluate') {
			uni.navigateTo({
				url: `/package/evaluate/evaluate?orderId=${orderId || ''}`
			});
		} else if (code === 'refund') {
			uni.showModal({
				title: '申请退款',
				editable: true,
				placeholderText: '请填写退款原因',
				success: (res) => {
					if (!res.confirm) return
					const reason = (res.content || '').trim()
					if (!reason) {
						uni.showToast({
							title: '请填写退款原因',
							icon: 'none'
						})
						return
					}
					proxy.$http.postJson('/app/indent/refundApply', {
						orderId,
						reason
					}).then(r => {
						if (r.code == 0) {
							uni.showToast({
								title: '已提交退款申请',
								icon: 'success'
							})
							emit('refresh')
						} else {
							uni.showToast({
								title: r.msg || '申请失败',
								icon: 'none'
							})
						}
					}).catch(() => {
						uni.showToast({
							title: '申请失败',
							icon: 'none'
						})
					})
				}
			})
		} else if (code === 'call') {
			const phone = props.item.phoneNumber
			if (!phone) {
				uni.showToast({
					title: '暂无可拨打号码',
					icon: 'none'
				})
				return
			}
			uni.makePhoneCall({
				phoneNumber: String(phone)
			})
		} else if (code === 'finish') {
			if (sessionId) {
				uni.navigateTo({
					url: `/pages/msg/msgInfo?orderId=${orderId || ''}&sessionId=${sessionId || ''}`
				});
			} else {
				uni.showToast({
					title: '暂无法进入会话',
					icon: 'none'
				});
			}
		}
	};
</script>

<style lang="scss" scoped>
	.orderItem {
		width: 100%;
		box-sizing: border-box;
		padding: 28rpx 26rpx 26rpx;
		margin-top: 20rpx;
		background: #FFFFFF;
		border: 1rpx solid #E5EBF3;
		border-radius: 14rpx;
		box-shadow: 0 8rpx 20rpx rgba(42, 70, 110, 0.04);

		&:first-child {
			margin-top: 0;
		}

		.orderItem-info {
			padding-bottom: 24rpx;
			border-bottom: 1rpx solid #EAF3F8;

			.orderItem-info-l {
				min-width: 0;

				image {
					width: 72rpx;
					height: 72rpx;
					border-radius: 50%;
					margin-right: 16rpx;
					background: #EAF3F8;
					border: 1rpx solid #D8E7FC;
				}
			}

			.practitionerInfo {
				display: flex;
				flex-direction: column;
				min-width: 0;
			}

			.practitionerName {
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
				color: #1D2A3F;
				font-size: 30rpx;
				font-weight: 600;
			}

			.orderNo {
				margin-top: 5rpx;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
				color: #98A3B3;
				font-size: 21rpx;
			}

			.orderItem-info-r {
				flex-shrink: 0;
				margin-left: 16rpx;
				padding: 6rpx 12rpx;
				border-radius: 6rpx;
				font-size: 22rpx;
				font-weight: 600;
			}

			.status-primary {
				color: #2F6F9E;
				background: #EAF3F8;
			}

			.status-warning {
				color: #D77925;
				background: #FFF4E8;
			}

			.status-success {
				color: #2E9E72;
				background: #EBF8F1;
			}

			.status-muted {
				color: #8894A5;
				background: #F1F3F6;
			}
		}

		.orderItem-list {
			padding-top: 22rpx;

			.descriptionBlock {
				padding: 18rpx 20rpx;
				background: #F7F9FC;
				border-radius: 8rpx;
			}

			.descriptionLabel,
			.metaLabel,
			.orderTime text:first-child,
			.orderAmount > text {
				display: block;
				color: #8B96A7;
				font-size: 22rpx;
				font-weight: 500;
			}

			.descriptionText {
				margin-top: 8rpx;
				color: #47546A;
				font-size: 26rpx;
				line-height: 1.55;
			}

			.orderMeta {
				display: flex;
				margin-top: 20rpx;
			}

			.metaItem {
				width: 50%;
				min-width: 0;
			}

			.metaValue {
				display: block;
				margin-top: 7rpx;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
				color: #344158;
				font-size: 25rpx;
			}

			.orderSummary {
				margin-top: 22rpx;
				padding-top: 20rpx;
				border-top: 1rpx solid #EAF3F8;
			}

			.orderTime text:last-child {
				display: block;
				margin-top: 7rpx;
				color: #68758A;
				font-size: 23rpx;
			}

			.orderAmount {
				text-align: right;
			}

			.orderAmount > view {
				margin-top: 4rpx;
				color: #ED6949;
				font-size: 34rpx;
				font-weight: 700;
			}

			.amountSymbol {
				margin-right: 3rpx;
				font-size: 23rpx;
			}
		}

		.orderItem-btn {
			margin-top: 24rpx;
			padding-top: 22rpx;
			border-top: 1rpx solid #EAF3F8;

			.orderItem-btn-i {
				min-width: 148rpx;
				height: 60rpx;
				padding: 0 20rpx;
				box-sizing: border-box;
				border-radius: 8rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 24rpx;
				font-weight: 500;
				margin-left: 14rpx;
			}

			.orderItem-btn-i1 {
				border: 1rpx solid #C9D1DC;
				color: #657286;
			}

			.orderItem-btn-i2 {
				background-color: #2F6F9E;
				color: #ffffff;
			}
		}
	}
</style>
