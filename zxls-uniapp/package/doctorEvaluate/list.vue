<template>
	<view class="doctor-evaluate-page">
		<!-- #ifdef H5 -->
		<view class="page-head">
			<view class="page-title-row">
				<view class="page-title-mark"></view>
				<text class="page-title">{{ yesterdayOnly ? '昨日评价' : '我的评价' }}</text>
			</view>
			<view class="page-count">
				<text class="page-count-number">{{ total }}</text>
				<text class="page-count-label">条评价</text>
			</view>
		</view>
		<!-- #endif -->

		<view class="filter-panel">
			<view class="filter-tabs">
				<view class="filter-tab" :class="{ active: filter === item.value }" v-for="item in filters" :key="item.value"
					@tap="changeFilter(item.value)">
					{{ item.label }}
				</view>
			</view>
		</view>

		<view v-if="list.length" class="evaluate-list">
			<evaluateItem width="100%" :item="item" v-for="(item, index) in list" :key="index" />
		</view>
		<empty v-else :contont="yesterdayOnly ? '昨日暂无评价' : '暂无评价'" />

	</view>
</template>

<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onShow,
		onPullDownRefresh
	} from '@dcloudio/uni-app'
	import evaluateItem from '@/components/evaluateItem/evaluateItem'
	import empty from '@/components/empty/empty'

	const {
		proxy
	} = getCurrentInstance()

	const filter = ref('all')
	const list = reactive([])
	const total = ref(0)
	/** 工作台「昨日数据-委托人评价」入口：只看昨天一整天 */
	const yesterdayOnly = ref(false)
	const filters = [{
			label: '全部',
			value: 'all'
		},
		{
			label: '好评',
			value: 'good'
		},
		{
			label: '中/差评',
			value: 'bad'
		}
	]
	const mapItem = (r) => ({
		userName: r.userName,
		userAvatar: r.userAvatar,
		isVip: r.isVip ? 1 : 0,
		star: r.star,
		content: r.content,
		practitionerId: r.consultType === 2 ? 1 : 0,
		createTime: (r.createTime || '').slice(0, 10)
	})

	const loadList = () => {
		const body = {
			page: 1,
			limit: 10,
			filter: filter.value
		}
		// 与工作台「昨日评价」同一口径：服务端按 Asia/Shanghai 昨天一整天统计
		if (yesterdayOnly.value) {
			body.range = 'yesterday'
		}
		proxy.$http.postJson('/app/practitioner/comment/page', body).then(res => {
			uni.stopPullDownRefresh()
			if (res.code == 0 && res.data && Array.isArray(res.data.records)) {
				const records = res.data.records.map(mapItem)
				total.value = Number(res.data.total ?? res.data.totalCount ?? records.length)
				list.splice(0, list.length, ...records)
			} else {
				total.value = 0
				list.splice(0, list.length)
			}
		}).catch(() => {
			uni.stopPullDownRefresh()
			total.value = 0
			list.splice(0, list.length)
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	const changeFilter = (val) => {
		filter.value = val
		loadList()
	}

	onLoad((option) => {
		if (option && option.range === 'yesterday') {
			yesterdayOnly.value = true
			uni.setNavigationBarTitle({
				title: '昨日评价'
			})
		}
	})

	onShow(() => {
		loadList()
	})

	onPullDownRefresh(() => {
		loadList()
	})

</script>

<style lang="scss" scoped>
	.doctor-evaluate-page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 0 24rpx;
		padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.page-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx 8rpx 28rpx;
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

	.filter-panel {
		padding: 8rpx;
		border: 1rpx solid #E0EAF7;
		border-radius: 14rpx;
		background: #FFFFFF;
	}

	.filter-tabs {
		display: flex;
		width: 100%;
	}

	.filter-tab {
		flex: 1;
		height: 60rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 10rpx;
		color: #718199;
		font-size: 23rpx;
		white-space: nowrap;
	}

	.filter-tab.active {
		background: #EAF3F8;
		color: #2F6F9E;
		font-weight: 600;
	}

	.evaluate-list {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
		margin-top: 18rpx;
	}
</style>
