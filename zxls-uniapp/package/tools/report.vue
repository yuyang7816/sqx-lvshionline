<template>
	<view class="page">
		<view class="governanceHero">
			<text class="heroTitle">{{ receivedMode ? '收到的投诉' : '我的举报' }}</text>
			<text class="heroDesc">{{ heroDesc }}</text>
			<view class="heroMeta flex align-center">
				<view class="heroMetaItem flex align-center">
					<up-icon name="checkmark-circle" color="#2F6F9E" size="14"></up-icon>
					<text>平台核实</text>
				</view>
				<view class="heroMetaDivider"></view>
				<view class="heroMetaItem flex align-center">
					<up-icon name="clock" color="#2F6F9E" size="14"></up-icon>
					<text>进度可查</text>
				</view>
			</view>
		</view>

		<view class="contentWrap">
			<view v-if="loading" class="loadingState">
				<up-loading-icon color="#2F6F9E" size="25"></up-loading-icon>
				<text>正在加载处理记录</text>
			</view>

			<template v-else-if="list.length">
				<view class="listHeading flex align-center justify-between">
					<text>处理记录</text>
					<text class="listCount">当前 {{ list.length }} 条</text>
				</view>
				<view class="reportCard" v-for="(item, index) in list" :key="item.id || index">
					<view class="cardHead flex align-start justify-between">
						<view class="numberBlock">
							<text class="numberLabel">举报编号</text>
							<text class="numberValue">{{ item.reportNo || '-' }}</text>
						</view>
						<text class="statusBadge" :class="statusClass(item.status)">{{ statusText(item.status) }}</text>
					</view>

					<view class="reasonBlock">
						<text class="blockLabel">举报原因</text>
						<text class="reasonValue">{{ item.reasonText || item.reason || '-' }}</text>
					</view>

					<view class="descriptionBlock" v-if="item.content">
						<text class="blockLabel">情况说明</text>
						<text class="descriptionText">{{ item.content }}</text>
					</view>

					<view class="cardFoot flex align-center justify-between">
						<view class="timeMeta flex align-center" v-if="item.createTime">
							<up-icon name="clock" color="#8793A5" size="13"></up-icon>
							<text>{{ item.createTime }}</text>
						</view>
						<view v-if="Number(item.hidden) === 1" class="visibilityMeta flex align-center">
							<up-icon name="checkmark-circle" color="#2E9B66" size="13"></up-icon>
							<text>已取消公示</text>
						</view>
					</view>
				</view>
			</template>

			<view v-else class="emptyState">
				<empty :contont="emptyText" />
				<text>{{ emptyHint }}</text>
			</view>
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
		getAppViewRole
	} from '@/common/practitioner.js'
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
	const receivedMode = computed(() => getAppViewRole() === 'practitioner')
	const emptyText = computed(() => receivedMode.value ? '暂无投诉记录' : '暂无举报记录')
	const heroDesc = computed(() => receivedMode.value
		? '平台会记录用户提交的投诉，您可前往申诉中心补充说明。'
		: '每一条举报都会进入平台核实流程，处理进度将在这里持续更新。')
	const emptyHint = computed(() => receivedMode.value
		? '当前没有需要关注的用户投诉'
		: '如需举报律师，请在律师详情页选择“举报”')

	const statusText = (status) => {
		const map = {
			0: '待处理',
			1: '已处理',
			2: '已驳回'
		}
		return map[status] || '处理中'
	}

	const statusClass = (status) => {
		const code = Number(status)
		if (code === 1) return 'statusDone'
		if (code === 2) return 'statusRejected'
		return 'statusPending'
	}

	const loadList = (reset) => {
		if (reset) {
			page.page = 1
			if (!list.length) loading.value = true
		}
		const apiPath = receivedMode.value ? '/app/report/targetPage' : '/app/report/myPage'
		proxy.$http.postJson(apiPath, {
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

	.governanceHero {
		position: relative;
		overflow: hidden;
		padding: 34rpx 32rpx 28rpx;
		border-bottom: 8rpx solid #EAF3F8;
		background: #FFFFFF;
	}

	.governanceHero::before {
		position: absolute;
		top: 34rpx;
		left: 0;
		width: 8rpx;
		height: 52rpx;
		background: #2F6F9E;
		content: '';
	}

	.heroTitle,
	.heroDesc {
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

	.reportCard {
		margin-bottom: 20rpx;
		padding: 26rpx 26rpx 22rpx;
		border: 1px solid #E1E8F2;
		border-radius: 18rpx;
		background: #FFFFFF;
		box-shadow: 0 8rpx 22rpx rgba(46, 73, 112, .05);
	}

	.cardHead {
		min-width: 0;
	}

	.numberBlock {
		min-width: 0;
		flex: 1;
		padding-right: 16rpx;
	}

	.numberLabel,
	.numberValue,
	.blockLabel,
	.reasonValue,
	.descriptionText {
		display: block;
	}

	.numberLabel,
	.blockLabel {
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

	.statusBadge {
		flex-shrink: 0;
		padding: 7rpx 13rpx;
		border-radius: 7rpx;
		font-size: 20rpx;
		font-weight: 600;
		line-height: 1.2;
	}

	.statusPending {
		background: #FFF4D8;
		color: #A96B00;
	}

	.statusDone {
		background: #E8F7EF;
		color: #27845A;
	}

	.statusRejected {
		background: #F0F2F5;
		color: #697586;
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

	.descriptionBlock {
		margin-top: 20rpx;
		padding-left: 18rpx;
		border-left: 4rpx solid #BFD7FB;
	}

	.descriptionText {
		margin-top: 7rpx;
		color: #536176;
		font-size: 24rpx;
		line-height: 1.7;
		word-break: break-all;
	}

	.cardFoot {
		min-height: 40rpx;
		margin-top: 22rpx;
		padding-top: 18rpx;
		border-top: 1px solid #EEF2F7;
	}

	.timeMeta,
	.visibilityMeta {
		color: #8793A5;
		font-size: 20rpx;
		line-height: 1.4;
	}

	.timeMeta text,
	.visibilityMeta text {
		margin-left: 7rpx;
	}

	.visibilityMeta {
		margin-left: 16rpx;
		color: #2E9B66;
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
