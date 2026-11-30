<template>
	<view class="page">
		<!-- 团队数据头卡 -->
		<view class="hero">
			<view class="heroBadge">团队数据</view>
			<view class="heroDesc">邀请好友加入，实时查看团队规模</view>
			<view class="statCard flex align-center">
				<view class="statCol">
					<view class="statNum">{{ inviteTotal }}</view>
					<view class="statLabel">邀请好友 (人)</view>
				</view>
				<view class="statSplit"></view>
				<view class="statCol statCol--link" @tap="goReferral">
					<view class="statNum">{{ formatMoney(earnAmount) }}</view>
					<view class="statLabel">我的收益</view>
				</view>
			</view>
			<view class="ruleBox">
				<view class="ruleTitle">返佣说明</view>
				<view class="ruleLine">一级好友消费奖励 {{ formatRate(zhiRate) }}</view>
				<view class="ruleLine">二级好友消费奖励 {{ formatRate(feiRate) }}</view>
			</view>
			<view class="inviteBtn" @tap="goInvite">邀请好友</view>
		</view>

		<!-- 层级切换 -->
		<view class="tabs flex align-center">
			<view class="tab" :class="{ active: level === 1 }" @tap="switchLevel(1)">
				一级 ({{ firstCount != null ? firstCount : 0 }})
			</view>
			<view class="tab" :class="{ active: level === 2 }" @tap="switchLevel(2)">
				二级 ({{ secondCount != null ? secondCount : 0 }})
			</view>
		</view>

		<!-- 成员列表 -->
		<view class="panel">
			<view class="panelTitle">团队成员</view>
			<view class="panelSub">按邀请层级查看成员加入时间</view>
			<view class="tableHead flex align-center">
				<text class="col-idx">编号</text>
				<text class="col-av">头像</text>
				<text class="col-name">昵称</text>
				<text class="col-time">时间</text>
			</view>
			<template v-if="list.length">
				<view class="tableRow flex align-center" v-for="(item, index) in list" :key="item.userId || index">
					<text class="col-idx">{{ index + 1 }}</text>
					<view class="col-av">
						<image class="avatar" :src="item.avatar || '/static/logo.png'" mode="aspectFill"></image>
					</view>
					<text class="col-name">{{ item.userName || item.phone || '用户' }}</text>
					<text class="col-time">{{ formatDate(item.createTime) }}</text>
				</view>
				<view class="moreTip" v-if="hasMore" @tap="loadMore">加载更多</view>
				<view class="moreTip muted" v-else-if="list.length > 0">没有更多了</view>
			</template>
			<empty v-else contont="暂无邀请成员" />
		</view>
	</view>
</template>

<script setup>
	import empty from '@/components/empty/empty'
	import {
		ref,
		reactive,
		computed,
		getCurrentInstance
	} from 'vue'
	import {
		onLoad,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const level = ref(1)
	const firstCount = ref(0)
	const secondCount = ref(0)
	const earnAmount = ref(0)
	const zhiRate = ref(null)
	const feiRate = ref(null)
	const list = reactive([])
	const page = ref(1)
	const limit = 10
	const hasMore = ref(false)
	const loading = ref(false)

	const inviteTotal = computed(() => Number(firstCount.value || 0) + Number(secondCount.value || 0))

	const formatMoney = (v) => Number(v || 0).toFixed(2)
	const formatRate = (v) => {
		if (v == null || v === '') return '-'
		const n = Number(v)
		if (Number.isNaN(n)) return '-'
		return (n * 100).toFixed(0) + '%'
	}
	const formatDate = (t) => {
		if (!t) return '-'
		return String(t).replace('T', ' ').slice(0, 10)
	}

	const goInvite = () => {
		uni.navigateTo({
			url: '/package/tools/invite'
		})
	}

	const goReferral = () => {
		uni.navigateTo({
			url: '/package/tools/referral'
		})
	}

	const loadCounts = () => {
		proxy.$http.get('/app/referral/userCommission/info').then(res => {
			if (res.code === 0 && res.data) {
				const d = res.data
				firstCount.value = Number(d.firstInviteCount != null ? d.firstInviteCount : (d.inviteCount || 0))
				secondCount.value = Number(d.secondInviteCount || 0)
				earnAmount.value = d.inviteMoney != null ? d.inviteMoney : (d.totalCommission || 0)
				zhiRate.value = d.zhiRate
				feiRate.value = d.feiRate
			}
		}).catch(() => {})
	}

	const loadList = (reset = true) => {
		if (loading.value) return
		if (reset) {
			page.value = 1
			list.splice(0, list.length)
		}
		loading.value = true
		proxy.$http.get('/app/referral/userCommission/referralUserList', {
			level: level.value,
			page: page.value,
			limit
		}).then(res => {
			loading.value = false
			uni.stopPullDownRefresh()
			if (res.code !== 0 || !res.data) {
				hasMore.value = false
				return
			}
			const data = res.data
			const records = data.records || (Array.isArray(data) ? data : [])
			if (reset) list.splice(0, list.length, ...records)
			else list.push(...records)
			const current = Number(data.current || page.value)
			const pages = Number(data.pages || 0)
			const total = Number(data.total || 0)
			if (pages > 0) hasMore.value = current < pages
			else if (total > 0) hasMore.value = list.length < total
			else hasMore.value = records.length >= limit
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
		loadCounts()
		loadList(true)
	})
	onPullDownRefresh(() => {
		loadCounts()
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
		padding: 28rpx;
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

	.statCol--link:active {
		opacity: 0.85;
	}

	.statNum {
		font-size: 40rpx;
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
	}

	.ruleBox {
		margin-top: 20rpx;
		padding: 20rpx 24rpx;
		border-radius: 16rpx;
		background: rgba(0, 0, 0, 0.14);
	}

	.ruleTitle {
		font-size: 24rpx;
		font-weight: 650;
		color: #fff;
		margin-bottom: 8rpx;
	}

	.ruleLine {
		font-size: 22rpx;
		line-height: 1.6;
		color: rgba(255, 255, 255, 0.88);
	}

	.inviteBtn {
		margin-top: 24rpx;
		height: 84rpx;
		border-radius: 42rpx;
		background: #fff;
		color: #2F6F9E;
		font-size: 30rpx;
		font-weight: 700;
		display: flex;
		align-items: center;
		justify-content: center;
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
		background: #EAF3F8;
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

	.col-time {
		width: 180rpx;
		flex-shrink: 0;
		text-align: right;
		font-size: 24rpx;
		color: #8A97A8;
		font-variant-numeric: tabular-nums;
	}

	.moreTip {
		text-align: center;
		padding: 20rpx 0 8rpx;
		font-size: 26rpx;
		color: #2F6F9E;
	}

	.moreTip.muted {
		color: #B8C0CC;
	}
</style>
