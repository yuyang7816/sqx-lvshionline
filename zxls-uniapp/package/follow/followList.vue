<template>
	<view class="follow-page">
		<!-- #ifdef H5 -->
		<view class="page-head">
			<view class="page-head-copy">
				<view class="page-title-row">
					<view class="page-title-mark"></view>
					<text class="page-title">我的关注</text>
				</view>
			</view>
			<view class="page-count">
				<text class="page-count-number">{{ total }}</text>
				<text class="page-count-label">位律师</text>
			</view>
		</view>
		<!-- #endif -->

		<view v-if="list.length" class="follow-list">
			<followList :item="item" v-for="(item,index) in list" :key="index" />
		</view>
		<empty v-else contont="暂无关注" />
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
	import followList from '@/components/followList/followList'
	import empty from '@/components/empty/empty'
	const {
		proxy
	} = getCurrentInstance();
	const list = reactive([]);
	const page = ref(1);
	const pages = ref(1);
	const limit = ref(10);
	const total = ref(0);

	onShow(() => {
		uni.showLoading({
			title: '加载中'
		})
		page.value = 1
		myFollowList();
	});
	onPullDownRefresh(() => {
		page.value = 1
		myFollowList();
	});
	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1
			myFollowList();
		}
	});
	//我的关注列表
	const myFollowList = () => {
		let data = {
			page: page.value,
			limit: limit.value
		}
		proxy.$http.getT('/app/userFollow/myFollowList', data).then(res => {
			uni.stopPullDownRefresh()
			uni.hideLoading()
			if (res.code == 0) {
				pages.value = res.data.pages
				total.value = Number(res.data.total ?? res.data.totalCount ?? res.data.records?.length ?? 0)
				if (page.value === 1) {
					list.splice(0, list.length, ...res.data.records)
				} else {
					list.push(...res.data.records)
				}
			}
		})

	};
</script>

<style lang="scss">
	.follow-page {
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

	.follow-list {
		display: flex;
		flex-direction: column;
		gap: 18rpx;
	}
</style>
