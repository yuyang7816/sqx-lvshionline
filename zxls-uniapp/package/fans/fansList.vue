<template>
	<view class="fans-page">
		<!-- #ifdef H5 -->
		<view class="page-head">
			<view class="page-title-row">
				<view class="page-title-mark"></view>
				<text class="page-title">我的粉丝</text>
			</view>
			<view class="page-count">
				<text class="page-count-number">{{ total }}</text>
				<text class="page-count-label">位粉丝</text>
			</view>
		</view>
		<!-- #endif -->

		<view v-if="list.length" class="fans-list">
			<view class="fan-card" v-for="(item, index) in list" :key="index">
				<image class="fan-avatar" :src="item.userAvatar || '/static/logo.png'" mode="aspectFill"></image>
				<view class="fan-info">
					<view class="fan-name-row">
						<text class="fan-name">{{ item.userName || '匿名用户' }}</text>
						<text class="fan-demographic" v-if="item.ageText || item.sexText">{{ item.ageText }} {{ item.sexText }}</text>
					</view>
					<view class="fan-time flex align-center">
						<up-icon name="clock" color="#8A97A9" size="13"></up-icon>
						<text>关注于 {{ item.followTime || '近期' }}</text>
					</view>
				</view>
				<view class="fan-status flex align-center">
					<view class="fan-status-dot"></view>
					<text>已关注</text>
				</view>
			</view>
		</view>
		<empty v-else contont="暂无粉丝" />
	</view>
</template>

<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance
	} from 'vue'
	import {
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app'
	import empty from '@/components/empty/empty'

	const {
		proxy
	} = getCurrentInstance()

	const list = reactive([])
	const page = ref(1)
	const pages = ref(1)
	const total = ref(0)

	const loadList = (reset) => {
		if (reset) page.value = 1
		proxy.$http.postJson('/app/practitioner/fans/page', {
			page: page.value,
			limit: 10
		}).then(res => {
			uni.stopPullDownRefresh()
			if (res.code == 0 && res.data) {
				pages.value = res.data.pages || 1
				total.value = Number(res.data.total ?? res.data.totalCount ?? res.data.records?.length ?? 0)
				const rows = (res.data.records || []).map(r => ({
					userName: r.userName,
					userAvatar: r.userAvatar,
					sexText: r.sex === 1 ? '男' : r.sex === 2 ? '女' : '',
					ageText: r.age != null && r.age !== '' ? `${r.age}岁` : '',
					followTime: (r.followTime || '').slice(0, 10)
				}))
				if (page.value === 1) {
					list.splice(0, list.length, ...rows)
				} else {
					list.push(...rows)
				}
			} else if (page.value === 1) {
				total.value = 0
				list.splice(0, list.length)
				uni.showToast({
					title: (res && res.msg) || '加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			uni.stopPullDownRefresh()
			if (page.value === 1) {
				total.value = 0
				list.splice(0, list.length)
			}
			uni.showToast({
				title: '加载失败',
				icon: 'none'
			})
		})
	}

	onShow(() => {
		loadList(true)
	})

	onPullDownRefresh(() => {
		loadList(true)
	})

	onReachBottom(() => {
		if (page.value < pages.value) {
			page.value += 1
			loadList(false)
		}
	})
</script>

<style lang="scss" scoped>
	.fans-page {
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

	.fans-list {
		display: flex;
		flex-direction: column;
		gap: 14rpx;
	}

	.fan-card {
		display: flex;
		align-items: center;
		padding: 22rpx 24rpx;
		border: 1rpx solid #EAF3F8;
		border-radius: 16rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 20rpx rgba(39, 83, 145, 0.04);
	}

	.fan-avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
		background: #EFF5FC;
		flex-shrink: 0;
	}

	.fan-info {
		min-width: 0;
		flex: 1;
		margin-left: 18rpx;
	}

	.fan-name-row {
		display: flex;
		align-items: center;
		min-width: 0;
	}

	.fan-name {
		max-width: 260rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #172033;
		font-size: 29rpx;
		font-weight: 600;
	}

	.fan-demographic {
		margin-left: 12rpx;
		color: #6D7D94;
		font-size: 22rpx;
		white-space: nowrap;
	}

	.fan-time {
		margin-top: 12rpx;
		color: #8A97A9;
		font-size: 22rpx;
		line-height: 1;
	}

	.fan-time text {
		margin-left: 6rpx;
	}

	.fan-status {
		margin-left: 12rpx;
		padding: 8rpx 12rpx;
		border-radius: 8rpx;
		background: #EAF3F8;
		color: #2F6F9E;
		font-size: 21rpx;
		white-space: nowrap;
	}

	.fan-status-dot {
		width: 8rpx;
		height: 8rpx;
		margin-right: 6rpx;
		border-radius: 50%;
		background: #2F6F9E;
	}
</style>
