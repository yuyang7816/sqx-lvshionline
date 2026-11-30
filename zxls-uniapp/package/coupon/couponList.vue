<template>
	<view>
		<up-sticky :customNavHeight="0">
			<view class="tabs flex align-center">
				<up-tabs :activeStyle="activeStyle" :inactiveStyle="inactiveStyle" :list="tabs" @click="clickTab"
					:current="current"></up-tabs>
			</view>
		</up-sticky>
		<view class="list flex align-center justify-center">
			<view class="list-box">
				<template v-if="current === 0">
					<view v-for="(item,index) in claimList" :key="item.couponTemplateId || index" class="claimCard">
						<couponItem :type="0" :item="toCouponItem(item)" />
						<view class="claimAction flex align-center justify-end">
							<view
								class="claimBtn"
								:class="{ claimBtnDisabled: !item.claimable }"
								@click="receiveCoupon(item)"
							>
								{{ claimBtnText(item) }}
							</view>
						</view>
					</view>
					<empty v-if="claimList.length === 0" contont="暂无可领优惠券" />
				</template>
				<template v-else>
					<couponItem :type="current - 1" :item="item" v-for="(item,index) in list" :key="item.id || index" />
					<empty v-if="list.length === 0" contont="暂无优惠券" />
				</template>
			</view>
		</view>
	</view>
</template>

<script setup>
	import couponItem from '@/components/couponItem/couponItem'
	import empty from '@/components/empty/empty'
	import {
		reactive,
		ref,
		getCurrentInstance
	} from 'vue';
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app';

	const {
		proxy
	} = getCurrentInstance();

	const tabs = reactive([{
			name: '领券中心'
		},
		{
			name: '未使用'
		},
		{
			name: '已使用'
		},
		{
			name: '已过期'
		},
		{
			name: '已作废'
		},
	]);
	const current = ref(0);
	const list = reactive([]);
	const claimList = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const receiving = ref(false);
	const inactiveStyle = ref({
		color: '#999999',
		fontWeight: '500'
	})
	const activeStyle = ref({
		color: '#2F6F9E',
		fontWeight: 'bold'
	})

	onLoad((option) => {
		if (option && (option.tab === 'mine' || option.tab === 'unused')) {
			current.value = 1
		} else if (option && option.tab === 'claim') {
			current.value = 0
		} else if (option && option.tab === 'voided') {
			current.value = 4
		}
		loadData(true);
	});
	onShow(() => {
		loadData(true);
	});
	onPullDownRefresh(() => {
		loadData(true);
	});
	onReachBottom(() => {
		if (current.value === 0) return
		if (page.value < pages.value) {
			page.value += 1;
			loadMine(false);
		}
	});

	const clickTab = (e) => {
		current.value = e.index;
		loadData(true);
	};

	const loadData = (reset) => {
		if (current.value === 0) {
			loadClaimable()
		} else {
			loadMine(reset)
		}
	}

	const toCouponItem = (item) => ({
		name: item.name,
		amount: item.amount,
		thresholdAmount: item.thresholdAmount,
		description: item.description || item.useRule || (item.vipOnly === 1 ? '会员专属优惠券' : '优惠券'),
		useRule: item.useRule,
		vipOnly: item.vipOnly,
		startTime: item.startTime,
		endTime: item.endTime
	})

	const claimBtnText = (item) => {
		if (item.claimable) return '立即领取'
		return item.reason || '不可领取'
	}

	const loadClaimable = () => {
		proxy.$http.postJson('/app/coupon/claimable', {}).then(res => {
			uni.stopPullDownRefresh();
			if (res.code == 0) {
				const records = res.data || []
				claimList.splice(0, claimList.length, ...records)
			} else {
				claimList.splice(0, claimList.length)
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.stopPullDownRefresh();
			claimList.splice(0, claimList.length)
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const receiveCoupon = (item) => {
		if (!item || !item.claimable || receiving.value) {
			if (item && !item.claimable && item.reason) {
				uni.showToast({
					title: item.reason,
					icon: 'none'
				})
			}
			return
		}
		receiving.value = true
		proxy.$http.postJson('/app/coupon/receive', {
			couponTemplateId: item.couponTemplateId
		}).then(res => {
			receiving.value = false
			if (res.code == 0) {
				uni.showToast({
					title: '领取成功',
					icon: 'success'
				})
				loadClaimable()
			} else {
				uni.showToast({
					title: res.msg || '领取失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			receiving.value = false
			uni.showToast({
				title: '领取失败',
				icon: 'none'
			})
		})
	}

	const loadMine = (reset) => {
		if (reset) {
			page.value = 1;
		}
		proxy.$http.postJson('/app/coupon/myPage', {
			page: page.value,
			limit: limit.value,
			status: current.value - 1
		}).then(res => {
			uni.stopPullDownRefresh();
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1;
				const records = res.data.records || res.data.list || [];
				if (page.value === 1) {
					list.splice(0, list.length, ...records);
				} else {
					list.push(...records);
				}
			} else {
				list.splice(0, list.length);
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				});
			}
		}).catch(() => {
			uni.stopPullDownRefresh();
			list.splice(0, list.length);
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			});
		});
	};
</script>

<style lang="scss">
	.tabs {
		width: 100%;
		background: #FFFFFF;
	}

	.list {
		width: 100%;
		padding: 20rpx 0 40rpx;
	}

	.list-box {
		width: 690rpx;
	}

	.claimCard {
		margin-bottom: 12rpx;
	}

	.claimAction {
		margin-top: -8rpx;
		margin-bottom: 20rpx;
		padding-right: 8rpx;
	}

	.claimBtn {
		min-width: 160rpx;
		height: 56rpx;
		padding: 0 24rpx;
		border-radius: 28rpx;
		background: #2F6F9E;
		color: #FFFFFF;
		font-size: 26rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.claimBtnDisabled {
		background: #CCCCCC;
	}
</style>
