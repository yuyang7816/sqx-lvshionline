<template>
	<view class="page">
		<!-- 顶栏概览 -->
		<view class="hero">
			<view class="heroBadge">收益概览</view>
			<view class="heroDesc">清晰区分团队贡献结构，便于快速查看返佣来源</view>
			<view class="statCard flex align-center">
				<view class="statCol">
					<view class="statNum">{{ formatMoney(totalEarn) }}</view>
					<view class="statLabel">总收益</view>
				</view>
				<view class="statSplit"></view>
				<view class="statCol">
					<view class="statNum">{{ formatMoney(firstEarn) }}</view>
					<view class="statLabel">一级收益</view>
				</view>
				<view class="statSplit"></view>
				<view class="statCol">
					<view class="statNum">{{ formatMoney(secondEarn) }}</view>
					<view class="statLabel">二级收益</view>
				</view>
			</view>
		</view>

		<!-- 层级切换 -->
		<view class="tabs flex align-center">
			<view class="tab" :class="{ active: level === 1 }" @tap="switchLevel(1)">
				一级 ({{ firstCount }})
			</view>
			<view class="tab" :class="{ active: level === 2 }" @tap="switchLevel(2)">
				二级 ({{ secondCount }})
			</view>
		</view>

		<!-- 明细 -->
		<view class="panel">
			<view class="panelTitle">收益明细</view>
			<view class="panelSub">按邀请层级查看单笔奖励记录</view>
			<view class="tableHead flex align-center">
				<text class="col-idx">编号</text>
				<text class="col-av">头像</text>
				<text class="col-name">昵称</text>
				<text class="col-amt">奖励</text>
			</view>
			<template v-if="list.length">
				<view class="tableRow flex align-center" v-for="(item, index) in list" :key="item.id || index">
					<text class="col-idx">{{ index + 1 }}</text>
					<view class="col-av">
						<image class="avatar" :src="rowAvatar(item)" mode="aspectFill"></image>
					</view>
					<text class="col-name">{{ rowName(item) }}</text>
					<text class="col-amt">¥{{ formatMoney(item.amount) }}</text>
				</view>
				<view class="moreTip" v-if="hasMore" @tap="loadMore">加载更多</view>
			</template>
			<empty v-else contont="暂无数据" />
		</view>
	</view>
</template>

<script setup>
	import empty from '@/components/empty/empty'
	import {
		ref,
		reactive,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onReachBottom,
		onPullDownRefresh
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const level = ref(1)
	const totalEarn = ref(0)
	const firstEarn = ref(0)
	const secondEarn = ref(0)
	const firstCount = ref(0)
	const secondCount = ref(0)
	const list = reactive([])
	const page = ref(1)
	const limit = 20
	const hasMore = ref(false)
	const loading = ref(false)

	const formatMoney = (v) => Number(v || 0).toFixed(2)

	const rowAvatar = (item) => {
		const u = item && item.userEntity
		return (item && item.avatar) || (u && u.avatar) || '/static/logo.png'
	}

	const rowName = (item) => {
		const u = item && item.userEntity
		return (item && item.userName) || (u && (u.userName || u.phone)) || item.title || '用户'
	}

	const sumLevel = (lv) => {
		return proxy.$http.postJson('/app/referral/commission/page', {
			page: 1,
			limit: 200,
			level: lv
		}).then(res => {
			if (res.code !== 0 || !res.data) return 0
			const records = res.data.records || []
			return records.reduce((s, r) => s + Number(r.amount || 0), 0)
		}).catch(() => 0)
	}

	const loadOverview = () => {
		proxy.$http.get('/app/referral/userCommission/info').then(res => {
			if (res.code === 0 && res.data) {
				const d = res.data
				totalEarn.value = d.totalCommission != null ? d.totalCommission : (d.inviteMoney || 0)
				firstCount.value = Number(d.firstInviteCount != null ? d.firstInviteCount : (d.inviteCount || 0))
				secondCount.value = Number(d.secondInviteCount || 0)
			}
		}).catch(() => {})
		Promise.all([sumLevel(1), sumLevel(2)]).then(([a, b]) => {
			firstEarn.value = a
			secondEarn.value = b
			if (!Number(totalEarn.value)) {
				totalEarn.value = Number(a) + Number(b)
			}
		})
	}

	const loadList = (reset = true) => {
		if (loading.value) return
		if (reset) {
			page.value = 1
			list.splice(0, list.length)
		}
		loading.value = true
		proxy.$http.postJson('/app/referral/commission/page', {
			page: page.value,
			limit,
			level: level.value
		}).then(res => {
			loading.value = false
			uni.stopPullDownRefresh()
			if (res.code !== 0 || !res.data) {
				hasMore.value = false
				return
			}
			const records = res.data.records || []
			if (reset) list.splice(0, list.length, ...records)
			else list.push(...records)
			const current = Number(res.data.current || page.value)
			const pages = Number(res.data.pages || 0)
			hasMore.value = pages > 0 ? current < pages : records.length >= limit
		}).catch(() => {
			loading.value = false
			uni.stopPullDownRefresh()
			hasMore.value = false
		})
	}

	const switchLevel = (lv) => {
		if (level.value === lv) return
		level.value = lv
		loadList(true)
	}

	const loadMore = () => {
		if (!hasMore.value || loading.value) return
		page.value += 1
		loadList(false)
	}

	onLoad(() => {
		loadOverview()
		loadList(true)
	})
	onPullDownRefresh(() => {
		loadOverview()
		loadList(true)
	})
	onReachBottom(() => loadMore())
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #EAF3F8;
		padding: 24rpx 28rpx calc(48rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.hero {
		background: linear-gradient(145deg, #1E4F73 0%, #4A8BB5 100%);
		border-radius: 28rpx;
		padding: 28rpx 28rpx 32rpx;
		box-shadow: 0 16rpx 36rpx rgba(47, 111, 158, 0.22);
	}

	.heroBadge {
		display: inline-flex;
		padding: 8rpx 20rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.96);
		color: #2F6F9E;
		font-size: 22rpx;
		font-weight: 650;
	}

	.heroDesc {
		margin-top: 16rpx;
		font-size: 24rpx;
		line-height: 1.55;
		color: rgba(255, 255, 255, 0.88);
	}

	.statCard {
		margin-top: 24rpx;
		background: #fff;
		border-radius: 20rpx;
		padding: 28rpx 8rpx;
	}

	.statCol {
		flex: 1;
		text-align: center;
	}

	.statNum {
		font-size: 36rpx;
		font-weight: 700;
		color: #2F6F9E;
		font-variant-numeric: tabular-nums;
	}

	.statLabel {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #8A97A8;
	}

	.statSplit {
		width: 1rpx;
		height: 56rpx;
		background: #E8EEF6;
		flex-shrink: 0;
	}

	.tabs {
		margin-top: 24rpx;
		background: #fff;
		border-radius: 999rpx;
		padding: 8rpx;
	}

	.tab {
		flex: 1;
		height: 72rpx;
		border-radius: 999rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		color: #7A8699;
	}

	.tab.active {
		background: #2F6F9E;
		color: #fff;
		font-weight: 650;
		box-shadow: 0 8rpx 20rpx rgba(47, 111, 158, 0.28);
	}

	.panel {
		margin-top: 24rpx;
		background: #fff;
		border-radius: 24rpx;
		padding: 28rpx 24rpx 20rpx;
	}

	.panelTitle {
		font-size: 32rpx;
		font-weight: 700;
		color: #1A2333;
	}

	.panelSub {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #8A97A8;
	}

	.tableHead {
		margin-top: 24rpx;
		padding: 18rpx 12rpx;
		background: rgba(47, 111, 158, 0.08);
		border-radius: 12rpx;
		font-size: 24rpx;
		color: #5B6B82;
		font-weight: 600;
	}

	.tableRow {
		padding: 22rpx 12rpx;
		border-bottom: 1rpx solid #F0F3F8;
	}

	.tableRow:last-child {
		border-bottom: none;
	}

	.col-idx {
		width: 72rpx;
		flex-shrink: 0;
		text-align: center;
		font-size: 24rpx;
		color: #8A97A8;
	}

	.col-av {
		width: 88rpx;
		flex-shrink: 0;
		display: flex;
		justify-content: center;
	}

	.avatar {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background: #EAF3F8;
	}

	.col-name {
		flex: 1;
		min-width: 0;
		font-size: 26rpx;
		color: #1F2B3E;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		padding: 0 8rpx;
	}

	.col-amt {
		width: 140rpx;
		flex-shrink: 0;
		text-align: right;
		font-size: 26rpx;
		font-weight: 650;
		color: #2F6F9E;
		font-variant-numeric: tabular-nums;
	}

	.tableHead .col-amt {
		font-size: 22rpx;
		font-weight: 600;
		color: #2F6F9E;
	}

	.tableHead .col-idx,
	.tableHead .col-av,
	.tableHead .col-name {
		color: #7B8CA3;
		font-size: 22rpx;
		font-weight: 500;
	}

	.moreTip {
		text-align: center;
		padding: 20rpx 0 8rpx;
		font-size: 26rpx;
		color: #2F6F9E;
	}
</style>
