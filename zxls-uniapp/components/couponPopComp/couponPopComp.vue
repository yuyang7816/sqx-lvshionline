<template>
	<up-popup :show="show" @close="close" mode="bottom">
		<view class="couponPopComp">
			<view class="couponPopComp-title flex align-center justify-between">
				选择优惠券
				<view class="couponPopComp-title-close" @click="clearCoupon">
					清空优惠券
				</view>
			</view>
			<view class="couponPopComp-list">
				<scroll-view scroll-y="true" class="couponPopComp-lists">
					<view v-for="(item,index) in list" :key="item.id || index" @click="selectItem(item)">
						<couponItem :item="item" />
					</view>
					<empty v-if="list.length === 0" />
				</scroll-view>
			</view>
		</view>
	</up-popup>
</template>

<script setup>
	import couponItem from '@/components/couponItem/couponItem'
	import empty from '@/components/empty/empty'
	import {
		ref,
		watch,
		getCurrentInstance
	} from 'vue';

	const props = defineProps({
		show: {
			type: Boolean,
			default: false
		},
		practitionerId: {
			type: [String, Number],
			default: ''
		},
		consultType: {
			type: [String, Number],
			default: 1
		},
		originalAmount: {
			type: [String, Number],
			default: 0
		}
	});

	const emit = defineEmits(['close', 'confirm', 'clear']);
	const {
		proxy
	} = getCurrentInstance();
	const list = ref([]);

	watch(() => props.show, (val) => {
		if (val) loadCoupons()
	})

	const loadCoupons = () => {
		if (!props.practitionerId) {
			list.value = []
			return
		}
		proxy.$http.postJson('/app/coupon/available', {
			practitionerId: Number(props.practitionerId),
			consultType: Number(props.consultType) || 1,
			originalAmount: Number(props.originalAmount) > 0 ? Number(props.originalAmount) : 0.01
		}).then(res => {
			if (res.code == 0 && res.data) {
				list.value = res.data.available || []
			} else {
				list.value = []
				uni.showToast({
					title: res.msg || '加载优惠券失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			list.value = []
			uni.showToast({
				title: '加载优惠券失败',
				icon: 'none'
			})
		})
	}

	const selectItem = (item) => {
		emit('confirm', item);
	}

	const clearCoupon = () => {
		emit('clear');
	}

	const close = () => {
		emit('close');
	};
</script>

<style lang="scss">
	.couponPopComp {
		padding: 30rpx;
	}

	.couponPopComp-title {
		font-size: 32rpx;
		color: #333333;
		font-weight: bold;
	}

	.couponPopComp-title-close {
		color: #999999;
		font-size: 26rpx;
	}

	.couponPopComp-lists {
		width: 100%;
		max-height: 500rpx;
		margin-top: 30rpx;
	}
</style>
