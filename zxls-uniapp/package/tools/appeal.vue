<template>
	<view class="page">
		<view class="appealHero">
			<text class="heroTitle">投诉复核与申诉</text>
			<text class="heroDesc">如对投诉内容有异议，请及时提交事实说明与相关材料，平台将重新核实。</text>
			<view class="heroMeta flex align-center">
				<view class="heroMetaItem flex align-center">
					<up-icon name="file-text" color="#2F6F9E" size="14"></up-icon>
					<text>材料可补充</text>
				</view>
				<view class="heroMetaDivider"></view>
				<view class="heroMetaItem flex align-center">
					<up-icon name="clock" color="#2F6F9E" size="14"></up-icon>
					<text>结果可追踪</text>
				</view>
			</view>
		</view>

		<view class="contentWrap">
			<view v-if="loading" class="loadingState">
				<up-loading-icon color="#2F6F9E" size="25"></up-loading-icon>
				<text>正在加载申诉案件</text>
			</view>

			<template v-else-if="list.length">
				<view class="listHeading flex align-center justify-between">
					<text>案件记录</text>
					<text class="listCount">当前 {{ list.length }} 条</text>
				</view>

				<view class="appealCard" v-for="(item, index) in list" :key="item.id || index">
					<view class="cardHead flex align-start justify-between">
						<view class="numberBlock">
							<text class="numberLabel">投诉编号</text>
							<text class="numberValue">{{ item.reportNo || '-' }}</text>
						</view>
						<text class="appealBadge" :class="appealClass(item.appealStatus)">{{ appealText(item.appealStatus) }}</text>
					</view>

					<view class="reasonBlock">
						<text class="blockLabel">投诉原因</text>
						<text class="reasonValue">{{ item.reasonText || '-' }}</text>
					</view>

					<view class="descriptionBlock" v-if="item.content">
						<text class="blockLabel">投诉内容</text>
						<text class="descriptionText">{{ item.content }}</text>
					</view>

					<view class="statusList">
						<view class="statusRow flex align-center justify-between">
							<text class="statusLabel">投诉处理</text>
							<text class="statusValue" :class="reportStatusClass(item.status)">{{ statusText(item.status) }}</text>
						</view>
						<view class="statusRow flex align-center justify-between">
							<text class="statusLabel">公示状态</text>
							<text class="statusValue publicValue">{{ publicStatusText(item) }}</text>
						</view>
						<view class="statusRow flex align-center justify-between">
							<text class="statusLabel">投诉时间</text>
							<text class="statusValue timeValue">{{ item.createTime || '-' }}</text>
						</view>
					</view>

					<view class="appealStatement" v-if="item.appealContent">
						<text class="blockLabel">我的申诉说明</text>
						<text class="descriptionText">{{ item.appealContent }}</text>
					</view>

					<view class="actionBar flex align-center justify-between" v-if="canAppeal(item)">
						<text>{{ Number(item.appealStatus) === 3 ? '可补充材料后再次申诉' : '请在处理前提交事实说明' }}</text>
						<view class="appealBtn flex align-center" @click="goAppeal(item)">
							<text>{{ Number(item.appealStatus) === 3 ? '再次申诉' : '提交申诉' }}</text>
							<up-icon name="arrow-right" color="#FFFFFF" size="13"></up-icon>
						</view>
					</view>
				</view>
			</template>

			<view v-else class="emptyState">
				<empty contont="暂无投诉记录" />
				<text>当前没有需要处理或复核的投诉</text>
			</view>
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
		onShow,
		onPullDownRefresh,
		onReachBottom
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()
	const list = reactive([])
	const loading = ref(true)
	const page = reactive({
		page: 1,
		limit: 10,
		pages: 1
	})

	const statusText = (status) => {
		const map = {
			0: '待处理',
			1: '已处理',
			2: '已驳回'
		}
		return map[status] || '处理中'
	}

	const appealText = (status) => {
		const map = {
			0: '未申诉',
			1: '申诉中',
			2: '申诉通过',
			3: '申诉驳回'
		}
		return map[status] || '未申诉'
	}

	const appealClass = (status) => {
		const code = Number(status)
		if (code === 1) return 'appealPending'
		if (code === 2) return 'appealPassed'
		if (code === 3) return 'appealRejected'
		return 'appealNone'
	}

	const reportStatusClass = (status) => {
		const code = Number(status)
		if (code === 1) return 'reportDone'
		if (code === 2) return 'reportRejected'
		return 'reportPending'
	}

	const canAppeal = (item) => {
		if (!item || Number(item.hidden) === 1) return false
		const status = item.appealStatus == null ? 0 : Number(item.appealStatus)
		return status === 0 || status === 3
	}

	const publicStatusText = (item) => {
		if (!item) return '-'
		if (Number(item.hidden) === 1 || Number(item.appealStatus) === 2) return '已取消公示'
		if (Number(item.status) === 0) return '平台处理中，暂不公示'
		return '用户端公示中'
	}

	const goAppeal = (item) => {
		uni.navigateTo({
			url: `/package/tools/appealSubmit?id=${item.id}&reasonText=${encodeURIComponent(item.reasonText || '')}`
		})
	}

	const loadList = (reset) => {
		if (reset) {
			page.page = 1
			if (!list.length) loading.value = true
		}
		proxy.$http.postJson('/app/report/targetPage', {
			page: page.page,
			limit: page.limit
		}).then(res => {
			if (res.code === 0 && res.data) {
				page.pages = res.data.pages || 1
				const records = res.data.records || []
				if (page.page === 1) list.splice(0, list.length, ...records)
				else list.push(...records)
			} else if (res.code !== 401) {
				if (page.page === 1) list.splice(0, list.length)
				uni.showToast({
					title: res.msg || '加载失败',
					icon: 'none'
				})
			}
		}).catch(() => {
			if (page.page === 1) list.splice(0, list.length)
		}).finally(() => {
			loading.value = false
			uni.stopPullDownRefresh()
		})
	}

	onShow(() => loadList(true))
	onPullDownRefresh(() => loadList(true))
	onReachBottom(() => {
		if (page.page < page.pages) {
			page.page += 1
			loadList(false)
		}
	})
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		padding-bottom: calc(56rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		background: #EAF3F8;
	}

	.appealHero {
		position: relative;
		overflow: hidden;
		padding: 34rpx 32rpx 28rpx;
		border-bottom: 8rpx solid #EAF3F8;
		background: #FFFFFF;
	}

	.appealHero::before {
		position: absolute;
		top: 34rpx;
		left: 0;
		width: 8rpx;
		height: 52rpx;
		background: #2F6F9E;
		content: '';
	}

	.heroTitle,
	.heroDesc,
	.numberLabel,
	.numberValue,
	.blockLabel,
	.reasonValue,
	.descriptionText {
		display: block;
	}

	.heroTitle {
		color: #172033;
		font-size: 38rpx;
		font-weight: 700;
		line-height: 1.35;
	}

	.heroDesc {
		max-width: 650rpx;
		margin-top: 20rpx;
		color: #627086;
		font-size: 23rpx;
		line-height: 1.55;
	}

	.heroMeta {
		margin-top: 24rpx;
		padding-top: 20rpx;
		border-top: 1px solid #E2ECFA;
	}

	.heroMetaItem {
		color: #536176;
		font-size: 21rpx;
		font-weight: 500;
	}

	.heroMetaItem text {
		margin-left: 7rpx;
	}

	.heroMetaDivider {
		width: 1px;
		height: 24rpx;
		margin: 0 24rpx;
		background: #D8E4F4;
	}

	.contentWrap {
		padding: 28rpx 28rpx 0;
	}

	.loadingState {
		display: flex;
		min-height: 400rpx;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		color: #8793A5;
		font-size: 23rpx;
	}

	.loadingState text {
		margin-top: 18rpx;
	}

	.listHeading {
		margin-bottom: 18rpx;
		padding: 0 4rpx;
		color: #172033;
		font-size: 30rpx;
		font-weight: 700;
	}

	.listCount {
		color: #8793A5;
		font-size: 21rpx;
		font-weight: 400;
	}

	.appealCard {
		margin-bottom: 20rpx;
		padding: 26rpx;
		border: 1px solid #E1E8F2;
		border-radius: 18rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 22rpx rgba(46, 73, 112, .05);
	}

	.numberBlock {
		min-width: 0;
		flex: 1;
		padding-right: 16rpx;
	}

	.numberLabel,
	.blockLabel,
	.statusLabel {
		color: #8793A5;
		font-size: 20rpx;
		line-height: 1.4;
	}

	.numberValue {
		margin-top: 5rpx;
		overflow: hidden;
		color: #536176;
		font-size: 22rpx;
		line-height: 1.4;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.appealBadge {
		flex-shrink: 0;
		padding: 7rpx 13rpx;
		border-radius: 7rpx;
		font-size: 20rpx;
		font-weight: 600;
		line-height: 1.2;
	}

	.appealNone {
		background: #F0F2F5;
		color: #697586;
	}

	.appealPending {
		background: #EAF3F8;
		color: #2F6F9E;
	}

	.appealPassed {
		background: #E8F7EF;
		color: #27845A;
	}

	.appealRejected {
		background: #FFF0F0;
		color: #C94C4C;
	}

	.reasonBlock {
		margin-top: 24rpx;
		padding-top: 22rpx;
		border-top: 1px solid #EAF3F8;
	}

	.reasonValue {
		margin-top: 8rpx;
		color: #1D2A3D;
		font-size: 29rpx;
		font-weight: 700;
		line-height: 1.5;
	}

	.descriptionBlock,
	.appealStatement {
		margin-top: 20rpx;
		padding-left: 18rpx;
		border-left: 4rpx solid #BFD7FB;
	}

	.appealStatement {
		border-left-color: #88CDAA;
	}

	.descriptionText {
		margin-top: 7rpx;
		color: #536176;
		font-size: 24rpx;
		line-height: 1.7;
		word-break: break-all;
	}

	.statusList {
		margin-top: 24rpx;
		border-top: 1px solid #EAF3F8;
	}

	.statusRow {
		min-height: 70rpx;
		border-bottom: 1px solid #EEF2F7;
	}

	.statusValue {
		max-width: 470rpx;
		margin-left: 20rpx;
		color: #536176;
		font-size: 22rpx;
		font-weight: 500;
		line-height: 1.45;
		text-align: right;
	}

	.reportPending {
		color: #A96B00;
	}

	.reportDone {
		color: #27845A;
	}

	.reportRejected {
		color: #697586;
	}

	.publicValue {
		color: #2F6F9E;
	}

	.timeValue {
		color: #697586;
		font-weight: 400;
	}

	.actionBar {
		min-height: 82rpx;
		margin-top: 24rpx;
		padding-top: 20rpx;
		border-top: 1px solid #EAF3F8;
		color: #8793A5;
		font-size: 20rpx;
	}

	.appealBtn {
		min-height: 56rpx;
		flex-shrink: 0;
		margin-left: 18rpx;
		padding: 0 18rpx;
		border-radius: 9rpx;
		background: #2F6F9E;
		color: #FFFFFF;
		font-size: 22rpx;
		font-weight: 600;
	}

	.appealBtn text {
		margin-right: 4rpx;
	}

	.emptyState {
		padding-top: 30rpx;
		text-align: center;
	}

	.emptyState > text {
		display: block;
		margin-top: -20rpx;
		color: #8793A5;
		font-size: 22rpx;
		line-height: 1.5;
	}

	@media screen and (min-width: 768px) {
		.page {
			max-width: 750px;
			margin: 0 auto;
		}
	}
</style>
