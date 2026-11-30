<template>
	<view class="consulting-page">
		<!-- #ifdef H5 -->
		<view class="page-head">
			<view class="page-head-copy">
				<view class="page-title-row">
					<view class="page-title-mark"></view>
					<text class="page-title">我的咨询</text>
				</view>
			</view>
			<view class="page-count">
				<text class="page-count-number">{{ total }}</text>
				<text class="page-count-label">次咨询</text>
			</view>
		</view>
		<!-- #endif -->

		<view v-if="list.length" class="consulting-list">
			<myConsultingItem :item="item" v-for="(item,index) in list" :key="item.orderId || index"
				@refresh="loadList(true)" />
		</view>
		<empty contont="暂无咨询" v-else />
	</view>
</template>

<script setup>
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
	import myConsultingItem from '@/components/myConsultingItem/myConsultingItem'
	import empty from '@/components/empty/empty'

	const {
		proxy
	} = getCurrentInstance();
	const list = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const total = ref(0);

	onLoad(() => {
		loadList(true);
	});
	onShow(() => {
		loadList(true);
	});
	onPullDownRefresh(() => {
		loadList(true);
	});
	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1;
			loadList(false);
		}
	});

	const loadList = (reset) => {
		if (reset) {
			page.value = 1;
		}
		proxy.$http.postJson('/app/indent/myConsultingPage', {
			page: page.value,
			limit: limit.value
		}).then(res => {
			uni.stopPullDownRefresh();
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1;
				const records = res.data.records || [];
				total.value = Number(res.data.total ?? res.data.totalCount ?? records.length)
				if (page.value === 1) {
					list.splice(0, list.length, ...records);
				} else {
					list.push(...records);
				}
			} else {
				total.value = 0;
				list.splice(0, list.length);
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				});
			}
		}).catch(() => {
			uni.stopPullDownRefresh();
			total.value = 0;
			list.splice(0, list.length);
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			});
		});
	};
</script>

<style lang="scss">
	.consulting-page {
		min-height: 100vh;
		padding: 0 24rpx calc(48rpx + env(safe-area-inset-bottom));
		background: #EAF3F8;
		box-sizing: border-box;
	}

	.page-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx 8rpx 28rpx;
	}

	.page-head-copy {
		min-width: 0;
	}

	.page-title-row {
		display: flex;
		align-items: center;
	}

	.page-title-mark {
		width: 8rpx;
		height: 32rpx;
		margin-right: 14rpx;
		border-radius: 6rpx;
		background: #2F6F9E;
	}

	.page-title {
		color: #172033;
		font-size: 36rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.page-count {
		display: flex;
		align-items: baseline;
		padding: 12rpx 16rpx;
		border: 1rpx solid #D4E6F0;
		border-radius: 12rpx;
		background: #FFFFFF;
		white-space: nowrap;
	}

	.page-count-number {
		color: #2F6F9E;
		font-size: 32rpx;
		font-weight: 700;
		line-height: 1;
	}

	.page-count-label {
		margin-left: 4rpx;
		color: #6D7D94;
		font-size: 21rpx;
	}

	.consulting-list {
		display: flex;
		flex-direction: column;
		gap: 14rpx;
	}
</style>
